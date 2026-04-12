package in.gymflow.modules.member.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEvent;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.modules.member.domain.DuplicateHandling;
import in.gymflow.modules.member.domain.ImportErrorCode;
import in.gymflow.modules.member.domain.ImportStatus;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberImportFailure;
import in.gymflow.modules.member.domain.MemberImportSession;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberImportFailureRepository;
import in.gymflow.modules.member.infra.MemberImportSessionRepository;
import in.gymflow.modules.member.infra.MemberRepository;

@Service
public class ProcessMemberImportService {

	private static final Logger log = LoggerFactory.getLogger(ProcessMemberImportService.class);

	private final MemberImportSessionRepository importSessionRepository;

	private final MemberImportFailureRepository importFailureRepository;

	private final MemberRepository memberRepository;

	private final BulkCreateMemberHelper bulkCreateMemberHelper;

	private final AuditLogService auditLogService;

	private final DomainEventPublisher domainEventPublisher;

	private final PlatformTransactionManager transactionManager;

	private final MemberProperties memberProperties;

	public ProcessMemberImportService(
			MemberImportSessionRepository importSessionRepository,
			MemberImportFailureRepository importFailureRepository,
			MemberRepository memberRepository,
			BulkCreateMemberHelper bulkCreateMemberHelper,
			AuditLogService auditLogService,
			DomainEventPublisher domainEventPublisher,
			PlatformTransactionManager transactionManager,
			MemberProperties memberProperties) {
		this.importSessionRepository = importSessionRepository;
		this.importFailureRepository = importFailureRepository;
		this.memberRepository = memberRepository;
		this.bulkCreateMemberHelper = bulkCreateMemberHelper;
		this.auditLogService = auditLogService;
		this.domainEventPublisher = domainEventPublisher;
		this.transactionManager = transactionManager;
		this.memberProperties = memberProperties;
	}

	@Async("importExecutor")
	public void processImportAsync(UUID importSessionId, byte[] csvBytes, UUID organizationId, UUID initiatedBy) {
		log.info("Async processing started for import session {}", importSessionId);

		try {
			this.importSessionRepository.markProcessing(importSessionId);

			MemberImportSession session = this.importSessionRepository.findById(importSessionId)
				.orElseThrow(() -> new IllegalStateException("Import session not found: " + importSessionId));

			// Pre-load existing duplicates for O(1) lookup
			Set<String> existingEmails = new HashSet<>(this.memberRepository.findAllEmailsByOrganizationId(organizationId));
			Set<String> existingPhones = new HashSet<>(this.memberRepository.findAllComparablePhonesByOrganizationId(organizationId));
			Set<String> existingCodes = new HashSet<>(this.memberRepository.findAllMemberCodesByOrganizationId(organizationId));

			// Within-file dedup sets
			Set<String> fileEmails = new HashSet<>();
			Set<String> filePhones = new HashSet<>();
			Set<String> fileCodes = new HashSet<>();

			// Parse CSV from byte[]
			CsvFileParser.ParsedCsv parsedCsv = CsvFileParser.parse(csvBytes);

			// Publish import-started event
			this.publishImportStartedEvent(session, organizationId, initiatedBy);

			// Process rows in batches
			int batchSize = this.memberProperties.getImportConfig().getBatchSize();
			List<ProcessedRow> currentBatch = new ArrayList<>(batchSize);

			for (CsvFileParser.ParsedRow parsedRow : parsedCsv.rows()) {
				ProcessedRow processedRow = this.validateAndPrepareRow(
						parsedRow, organizationId, session,
						existingEmails, existingPhones, existingCodes,
						fileEmails, filePhones, fileCodes);
				currentBatch.add(processedRow);

				if (currentBatch.size() >= batchSize) {
					this.flushBatch(currentBatch, session, organizationId, initiatedBy);
					currentBatch = new ArrayList<>(batchSize);
				}
			}

			// Flush remaining rows
			if (!currentBatch.isEmpty()) {
				this.flushBatch(currentBatch, session, organizationId, initiatedBy);
			}

			// Determine terminal status
			session = this.importSessionRepository.findById(importSessionId)
				.orElseThrow();
			String terminalStatus;
			if (session.isValidateOnly()) {
				terminalStatus = ImportStatus.VALIDATED.name();
			}
			else if (session.getFailedRows() > 0 || session.getSkippedRows() > 0) {
				terminalStatus = ImportStatus.COMPLETED_WITH_FAILURES.name();
			}
			else {
				terminalStatus = ImportStatus.COMPLETED.name();
			}

			this.importSessionRepository.updateTerminalStatus(
					importSessionId, terminalStatus, null, Instant.now());

			// Publish completion event
			this.publishImportCompletedEvent(importSessionId, organizationId, session, terminalStatus);

			// Audit import completion
			this.auditImportCompletion(importSessionId, organizationId, initiatedBy, session, terminalStatus);

			log.info("Import session {} completed with status {}: {} succeeded, {} failed, {} skipped",
					importSessionId, terminalStatus, session.getSucceededRows(),
					session.getFailedRows(), session.getSkippedRows());
		}
		catch (Exception exception) {
			log.error("Import session {} failed catastrophically", importSessionId, exception);
			try {
				this.importSessionRepository.updateTerminalStatus(
						importSessionId, ImportStatus.FAILED.name(),
						exception.getMessage() != null ? exception.getMessage().substring(0, Math.min(exception.getMessage().length(), 500)) : "Unknown error",
						Instant.now());
			}
			catch (Exception updateException) {
				log.error("Failed to update import session {} to FAILED status", importSessionId, updateException);
			}
		}
	}

	private ProcessedRow validateAndPrepareRow(
			CsvFileParser.ParsedRow parsedRow, UUID organizationId, MemberImportSession session,
			Set<String> existingEmails, Set<String> existingPhones, Set<String> existingCodes,
			Set<String> fileEmails, Set<String> filePhones, Set<String> fileCodes) {

		Map<String, String> rowData = parsedRow.data();
		List<ImportRowError> errors = new ArrayList<>();

		// Step 1: Validate row fields
		errors.addAll(ImportRowValidator.validate(rowData));
		if (!errors.isEmpty()) {
			return ProcessedRow.failed(parsedRow.rowNumber(), rowData, errors);
		}

		// Step 2: Normalize via adapter
		ImportInputAdapter.NormalizationResult fullNameResult = ImportInputAdapter.normalizeFullName(rowData.getOrDefault("full_name", ""));
		if (fullNameResult.hasError()) {
			errors.add(fullNameResult.error());
		}

		ImportInputAdapter.NormalizationResult emailResult = ImportInputAdapter.normalizeEmail(rowData.getOrDefault("email", ""));
		if (emailResult.hasError()) {
			errors.add(emailResult.error());
		}

		ImportInputAdapter.NormalizationResult phoneResult = ImportInputAdapter.normalizePhoneNumber(rowData.getOrDefault("phone_number", ""));
		if (phoneResult.hasError()) {
			errors.add(phoneResult.error());
		}

		ImportInputAdapter.NormalizationResult comparablePhoneResult = null;
		if (!phoneResult.hasError()) {
			comparablePhoneResult = ImportInputAdapter.comparablePhoneNumber(phoneResult.value());
			if (comparablePhoneResult.hasError()) {
				errors.add(comparablePhoneResult.error());
			}
		}

		if (!errors.isEmpty()) {
			return ProcessedRow.failed(parsedRow.rowNumber(), rowData, errors);
		}

		String normalizedFullName = fullNameResult.value();
		String normalizedEmail = emailResult.value();
		String normalizedPhone = phoneResult.value();
		String comparablePhone = comparablePhoneResult.value();

		String memberCode = rowData.getOrDefault("member_code", "").trim();
		if (memberCode.isEmpty()) {
			memberCode = null;
		}

		String statusStr = rowData.getOrDefault("status", "").trim();
		MemberStatus memberStatus = statusStr.isEmpty() ? MemberStatus.ACTIVE : MemberStatus.valueOf(statusStr.toUpperCase(Locale.ROOT));

		// Step 3: Check within-file duplicates
		boolean isDuplicate = false;
		if (normalizedEmail != null && !normalizedEmail.isBlank()) {
			String emailLower = normalizedEmail.toLowerCase(Locale.ROOT);
			if (!fileEmails.add(emailLower)) {
				isDuplicate = true;
				errors.add(new ImportRowError("email", ImportErrorCode.DUPLICATE_IN_FILE, "Duplicate email within file"));
			}
		}

		if (comparablePhone != null && !filePhones.add(comparablePhone)) {
			isDuplicate = true;
			errors.add(new ImportRowError("phone_number", ImportErrorCode.DUPLICATE_IN_FILE, "Duplicate phone number within file"));
		}

		if (memberCode != null && !fileCodes.add(memberCode)) {
			isDuplicate = true;
			errors.add(new ImportRowError("member_code", ImportErrorCode.DUPLICATE_IN_FILE, "Duplicate member code within file"));
		}

		// Step 4: Check system duplicates
		if (!isDuplicate && normalizedEmail != null && !normalizedEmail.isBlank()) {
			if (existingEmails.contains(normalizedEmail.toLowerCase(Locale.ROOT))) {
				isDuplicate = true;
				errors.add(new ImportRowError("email", ImportErrorCode.DUPLICATE_IN_SYSTEM,
						"Email already registered in this organization"));
			}
		}

		if (!isDuplicate && comparablePhone != null) {
			if (existingPhones.contains(comparablePhone)) {
				isDuplicate = true;
				errors.add(new ImportRowError("phone_number", ImportErrorCode.DUPLICATE_IN_SYSTEM,
						"Phone number already registered in this organization"));
			}
		}

		if (!isDuplicate && memberCode != null) {
			if (existingCodes.contains(memberCode)) {
				isDuplicate = true;
				errors.add(new ImportRowError("member_code", ImportErrorCode.MEMBER_CODE_EXISTS,
						"Member code already in use in this organization"));
			}
		}

		// Step 5: Apply duplicate handling
		if (isDuplicate) {
			if (session.getDuplicateHandling() == DuplicateHandling.SKIP) {
				return ProcessedRow.skipped(parsedRow.rowNumber(), rowData, errors);
			}
			return ProcessedRow.failed(parsedRow.rowNumber(), rowData, errors);
		}

		// Row is valid — register in dedup sets
		if (normalizedEmail != null && !normalizedEmail.isBlank()) {
			existingEmails.add(normalizedEmail.toLowerCase(Locale.ROOT));
		}
		if (comparablePhone != null) {
			existingPhones.add(comparablePhone);
		}
		if (memberCode != null) {
			existingCodes.add(memberCode);
		}

		return ProcessedRow.success(parsedRow.rowNumber(), rowData, normalizedFullName, normalizedEmail,
				normalizedPhone, memberStatus, memberCode);
	}

	private void flushBatch(List<ProcessedRow> batch, MemberImportSession session,
			UUID organizationId, UUID initiatedBy) {

		int succeeded = 0;
		int failed = 0;
		int skipped = 0;
		List<MemberImportFailure> failureRecords = new ArrayList<>();

		// Separate rows by outcome
		List<ProcessedRow> toCreate = new ArrayList<>();
		for (ProcessedRow row : batch) {
			switch (row.outcome) {
				case SUCCESS -> toCreate.add(row);
				case FAILED -> {
					failed++;
					failureRecords.addAll(this.createFailureRecords(session.getId(), row));
				}
				case SKIPPED -> {
					skipped++;
					failureRecords.addAll(this.createFailureRecords(session.getId(), row));
				}
			}
		}

		// Persist failures in their own transaction
		if (!failureRecords.isEmpty()) {
			TransactionTemplate failureTx = new TransactionTemplate(this.transactionManager);
			failureTx.execute(status -> {
				this.importFailureRepository.saveAll(failureRecords);
				return null;
			});
		}

		// Create members (if not validate-only)
		if (!session.isValidateOnly() && !toCreate.isEmpty()) {
			try {
				succeeded = this.persistMemberBatch(toCreate, session, organizationId, initiatedBy);
			}
			catch (Exception exception) {
				log.warn("Batch insert failed for import session {}, retrying row-by-row", session.getId(), exception);
				succeeded = this.persistRowByRow(toCreate, session, organizationId, initiatedBy);
				failed += (toCreate.size() - succeeded);
			}
		}
		else {
			succeeded = toCreate.size();
		}

		// Update counters atomically
		this.importSessionRepository.incrementCounters(
				session.getId(), succeeded, failed, skipped, batch.size());
	}

	private int persistMemberBatch(List<ProcessedRow> rows, MemberImportSession session,
			UUID organizationId, UUID initiatedBy) {
		Set<String> existingCodes = new HashSet<>(this.memberRepository.findAllMemberCodesByOrganizationId(organizationId));
		TransactionTemplate tx = new TransactionTemplate(this.transactionManager);
		return tx.execute(status -> {
			int count = 0;
			for (ProcessedRow row : rows) {
				Member member = this.bulkCreateMemberHelper.createMember(
						organizationId, row.normalizedFullName, row.normalizedEmail,
						row.normalizedPhone, row.memberStatus, row.memberCode,
						session.getId(), existingCodes);
				this.memberRepository.saveAndFlush(member);

				this.recordMemberAudit(organizationId, initiatedBy, member, session.getId());
				this.publishMemberRegisteredEvent(organizationId, member, session.getId());
				count++;
			}
			return count;
		});
	}

	private int persistRowByRow(List<ProcessedRow> rows, MemberImportSession session,
			UUID organizationId, UUID initiatedBy) {
		Set<String> existingCodes = new HashSet<>(this.memberRepository.findAllMemberCodesByOrganizationId(organizationId));
		int succeeded = 0;
		for (ProcessedRow row : rows) {
			try {
				TransactionTemplate tx = new TransactionTemplate(this.transactionManager);
				tx.execute(status -> {
					Member member = this.bulkCreateMemberHelper.createMember(
							organizationId, row.normalizedFullName, row.normalizedEmail,
							row.normalizedPhone, row.memberStatus, row.memberCode,
							session.getId(), existingCodes);
					this.memberRepository.saveAndFlush(member);
					this.recordMemberAudit(organizationId, initiatedBy, member, session.getId());
					this.publishMemberRegisteredEvent(organizationId, member, session.getId());
					return null;
				});
				succeeded++;
			}
			catch (DataIntegrityViolationException exception) {
				log.warn("Row {} failed during row-by-row retry: {}", row.rowNumber, exception.getMessage());
				List<ImportRowError> errors = List.of(
						new ImportRowError(null, ImportErrorCode.INTERNAL_ERROR,
								"Database constraint violation: " + extractConstraintName(exception)));
				List<MemberImportFailure> failures = this.createFailureRecords(session.getId(),
						new ProcessedRow(row.rowNumber, RowOutcome.FAILED, row.rowData, errors,
								null, null, null, null, null));
				TransactionTemplate failureTx = new TransactionTemplate(this.transactionManager);
				failureTx.execute(status -> {
					this.importFailureRepository.saveAll(failures);
					return null;
				});
			}
			catch (Exception exception) {
				log.warn("Row {} failed during row-by-row retry: {}", row.rowNumber, exception.getMessage());
				List<ImportRowError> errors = List.of(
						new ImportRowError(null, ImportErrorCode.INTERNAL_ERROR, "Unexpected error: " + exception.getMessage()));
				List<MemberImportFailure> failures = this.createFailureRecords(session.getId(),
						new ProcessedRow(row.rowNumber, RowOutcome.FAILED, row.rowData, errors,
								null, null, null, null, null));
				TransactionTemplate failureTx = new TransactionTemplate(this.transactionManager);
				failureTx.execute(status -> {
					this.importFailureRepository.saveAll(failures);
					return null;
				});
			}
		}
		return succeeded;
	}

	private List<MemberImportFailure> createFailureRecords(UUID importSessionId, ProcessedRow row) {
		Map<String, String> maskedData = maskRowData(row.rowData);
		List<MemberImportFailure> failures = new ArrayList<>();
		for (ImportRowError error : row.errors) {
			MemberImportFailure failure = new MemberImportFailure();
			failure.setId(UUID.randomUUID());
			failure.setImportSessionId(importSessionId);
			failure.setRowNumber(row.rowNumber);
			failure.setRawData(maskedData);
			failure.setFieldName(error.fieldName());
			failure.setErrorCode(error.errorCode().name());
			failure.setErrorDetail(error.detail());
			failure.setCreatedAt(Instant.now());
			failures.add(failure);
		}
		return failures;
	}

	private void recordMemberAudit(UUID organizationId, UUID initiatedBy, Member member, UUID importSessionId) {
		Map<String, Object> details = new LinkedHashMap<>();
		details.put("memberCode", member.getMemberCode());
		details.put("status", member.getStatus().name());
		details.put("email", MemberAuditSupport.maskEmail(member.getEmail()));
		details.put("phoneNumber", MemberAuditSupport.maskPhoneNumber(member.getPhoneNumber()));
		details.put("profilePhoto", MemberAuditSupport.photoState(member.getProfilePhotoObjectKey()));
		details.put("source", "bulk-import");
		details.put("importSessionId", importSessionId.toString());

		this.auditLogService.record(new AuditEntry(
				organizationId, null, initiatedBy,
				"member.created", "member", member.getId(), details));
	}

	private void publishMemberRegisteredEvent(UUID organizationId, Member member, UUID importSessionId) {
		this.domainEventPublisher.publish(new DomainEvent(
				"member", member.getId(), "member.registered",
				Map.of(
						"organizationId", organizationId.toString(),
						"memberCode", member.getMemberCode(),
						"status", member.getStatus().name(),
						"source", "bulk-import",
						"importSessionId", importSessionId.toString()),
				null));
	}

	private void publishImportStartedEvent(MemberImportSession session, UUID organizationId, UUID initiatedBy) {
		TransactionTemplate tx = new TransactionTemplate(this.transactionManager);
		tx.execute(status -> {
			this.domainEventPublisher.publish(new DomainEvent(
					"member_import_session", session.getId(), "member.bulk-import-started",
					Map.of(
							"importSessionId", session.getId().toString(),
							"organizationId", organizationId.toString(),
							"totalRows", String.valueOf(session.getTotalRows()),
							"initiatedBy", initiatedBy.toString()),
					null));
			return null;
		});
	}

	private void publishImportCompletedEvent(UUID importSessionId, UUID organizationId,
			MemberImportSession session, String terminalStatus) {
		TransactionTemplate tx = new TransactionTemplate(this.transactionManager);
		tx.execute(status -> {
			this.domainEventPublisher.publish(new DomainEvent(
					"member_import_session", importSessionId, "member.bulk-import-completed",
					Map.of(
							"importSessionId", importSessionId.toString(),
							"organizationId", organizationId.toString(),
							"succeeded", String.valueOf(session.getSucceededRows()),
							"failed", String.valueOf(session.getFailedRows()),
							"skipped", String.valueOf(session.getSkippedRows()),
							"status", terminalStatus),
					null));
			return null;
		});
	}

	private void auditImportCompletion(UUID importSessionId, UUID organizationId, UUID initiatedBy,
			MemberImportSession session, String terminalStatus) {
		TransactionTemplate tx = new TransactionTemplate(this.transactionManager);
		tx.execute(status -> {
			Map<String, Object> details = new LinkedHashMap<>();
			details.put("fileName", session.getFileName());
			details.put("totalRows", session.getTotalRows());
			details.put("succeeded", session.getSucceededRows());
			details.put("failed", session.getFailedRows());
			details.put("skipped", session.getSkippedRows());
			details.put("duplicateHandling", session.getDuplicateHandling().name());
			details.put("validateOnly", session.isValidateOnly());
			details.put("status", terminalStatus);
			details.put("initiatedBy", initiatedBy.toString());

			this.auditLogService.record(new AuditEntry(
					organizationId, null, initiatedBy,
					"member.bulk-import-completed", "member_import_session",
					importSessionId, details));
			return null;
		});
	}

	private static Map<String, String> maskRowData(Map<String, String> rowData) {
		if (rowData == null) {
			return Map.of();
		}
		Map<String, String> masked = new LinkedHashMap<>();
		for (Map.Entry<String, String> entry : rowData.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			masked.put(key, switch (key) {
				case "email" -> MemberAuditSupport.maskEmail(value);
				case "phone_number" -> MemberAuditSupport.maskPhoneNumber(value);
				default -> value;
			});
		}
		return masked;
	}

	private static String extractConstraintName(DataIntegrityViolationException exception) {
		Throwable current = exception;
		while (current != null) {
			String message = current.getMessage();
			if (message != null) {
				for (String constraint : List.of("uk_members_org_email", "uk_members_org_phone_number",
						"uk_members_org_member_code", "uk_members_org_check_in_identity",
						"uk_members_org_phone_number_comparable")) {
					if (message.contains(constraint)) {
						return constraint;
					}
				}
			}
			current = current.getCause();
		}
		return "unknown";
	}

	private enum RowOutcome {
		SUCCESS, FAILED, SKIPPED
	}

	private record ProcessedRow(
			int rowNumber,
			RowOutcome outcome,
			Map<String, String> rowData,
			List<ImportRowError> errors,
			String normalizedFullName,
			String normalizedEmail,
			String normalizedPhone,
			MemberStatus memberStatus,
			String memberCode) {

		static ProcessedRow success(int rowNumber, Map<String, String> rowData, String fullName,
				String email, String phone, MemberStatus status, String memberCode) {
			return new ProcessedRow(rowNumber, RowOutcome.SUCCESS, rowData, List.of(),
					fullName, email, phone, status, memberCode);
		}

		static ProcessedRow failed(int rowNumber, Map<String, String> rowData, List<ImportRowError> errors) {
			return new ProcessedRow(rowNumber, RowOutcome.FAILED, rowData, errors,
					null, null, null, null, null);
		}

		static ProcessedRow skipped(int rowNumber, Map<String, String> rowData, List<ImportRowError> errors) {
			return new ProcessedRow(rowNumber, RowOutcome.SKIPPED, rowData, errors,
					null, null, null, null, null);
		}
	}

}

package in.gymflow.modules.member.application;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.api.ImportSessionResponse;
import in.gymflow.modules.member.application.command.InitiateImportCommand;
import in.gymflow.modules.member.domain.MemberImportSession;
import in.gymflow.modules.member.infra.MemberImportSessionRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class InitiateMemberImportService {

	private static final Logger log = LoggerFactory.getLogger(InitiateMemberImportService.class);

	private static final Set<String> ACCEPTED_CONTENT_TYPES = Set.of("text/csv", "application/csv", "application/vnd.ms-excel");

	private final MemberImportSessionRepository importSessionRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	private final ProcessMemberImportService processMemberImportService;

	private final MemberProperties memberProperties;

	public InitiateMemberImportService(
			MemberImportSessionRepository importSessionRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			CurrentUserAccountResolver currentUserAccountResolver,
			ProcessMemberImportService processMemberImportService,
			MemberProperties memberProperties) {
		this.importSessionRepository = importSessionRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.currentUserAccountResolver = currentUserAccountResolver;
		this.processMemberImportService = processMemberImportService;
		this.memberProperties = memberProperties;
	}

	@Transactional
	public ImportSessionResponse handle(MultipartFile file, InitiateImportCommand command, UUID idempotencyKey) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		UUID initiatedBy = this.currentUserAccountResolver.currentUserAccountId()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unable to resolve current user"));

		// Copy file bytes — MultipartFile InputStream is invalid after 202 return
		byte[] csvBytes;
		try {
			csvBytes = file.getBytes();
		}
		catch (java.io.IOException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to read uploaded file");
		}

		validateFile(file, csvBytes);

		String fileHash = computeSha256(csvBytes);

		// Idempotency check
		var existingSession = this.importSessionRepository
			.findByOrganizationIdAndIdempotencyKey(organizationId, idempotencyKey);
		if (existingSession.isPresent()) {
			MemberImportSession existing = existingSession.get();
			if (existing.getFileHash().equals(fileHash)) {
				log.info("Idempotent replay for import session {}", existing.getId());
				return toInitiateResponse(existing);
			}
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Idempotency key already used with a different file");
		}

		// Parse and validate CSV structure
		CsvFileParser.ParsedCsv parsedCsv;
		try {
			parsedCsv = CsvFileParser.parse(csvBytes);
		}
		catch (CsvParseException exception) {
			throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage());
		}

		if (parsedCsv.rows().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV file contains no data rows");
		}

		int maxRows = this.memberProperties.getImportConfig().getMaxRows();
		if (parsedCsv.rows().size() > maxRows) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"CSV file exceeds maximum of " + maxRows + " rows");
		}

		// Create import session
		MemberImportSession session = new MemberImportSession();
		session.setId(UUID.randomUUID());
		session.setOrganizationId(organizationId);
		session.setIdempotencyKey(idempotencyKey);
		session.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "import.csv");
		session.setFileSizeBytes(csvBytes.length);
		session.setFileHash(fileHash);
		session.setTotalRows(parsedCsv.rows().size());
		session.setDuplicateHandling(command.duplicateHandling());
		session.setValidateOnly(command.validateOnly());
		session.setInitiatedBy(initiatedBy);

		try {
			this.importSessionRepository.saveAndFlush(session);
		}
		catch (DataIntegrityViolationException exception) {
			// Concurrent idempotency key collision — re-check and return existing session
			var concurrentSession = this.importSessionRepository
				.findByOrganizationIdAndIdempotencyKey(organizationId, idempotencyKey);
			if (concurrentSession.isPresent()) {
				MemberImportSession existing = concurrentSession.get();
				if (existing.getFileHash().equals(fileHash)) {
					log.info("Concurrent idempotent replay for import session {}", existing.getId());
					return toInitiateResponse(existing);
				}
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"Idempotency key already used with a different file");
			}
			throw exception;
		}

		log.info("Created import session {} with {} rows for organization {}",
				session.getId(), parsedCsv.rows().size(), organizationId);

		// Dispatch async processing only after the transaction commits
		// so the session row is visible to the async thread
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				InitiateMemberImportService.this.processMemberImportService.processImportAsync(
						session.getId(), csvBytes, organizationId, initiatedBy);
			}
		});

		return toInitiateResponse(session);
	}

	private void validateFile(MultipartFile file, byte[] csvBytes) {
		if (file.isEmpty() || csvBytes.length == 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is empty");
		}

		long maxFileSize = this.memberProperties.getImportConfig().getMaxFileSizeBytes();
		if (csvBytes.length > maxFileSize) {
			throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
					"File size exceeds maximum of " + (maxFileSize / (1024 * 1024)) + " MB");
		}

		String contentType = file.getContentType();
		String originalFilename = file.getOriginalFilename();
		boolean isCsvByExtension = originalFilename != null && originalFilename.toLowerCase().endsWith(".csv");
		boolean isCsvByContentType = contentType != null && ACCEPTED_CONTENT_TYPES.contains(contentType.toLowerCase());
		if (!isCsvByExtension && !isCsvByContentType) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Invalid file format. Only CSV files are accepted");
		}
	}

	private ImportSessionResponse toInitiateResponse(MemberImportSession session) {
		return new ImportSessionResponse(
				session.getId(),
				session.getStatus().name(),
				session.getFileName(),
				session.getTotalRows(),
				session.getCreatedAt(),
				session.getCompletedAt(),
				new ImportSessionResponse.ImportOptionsResponse(
						session.getDuplicateHandling().name(),
						session.isValidateOnly()),
				new ImportSessionResponse.ImportProgressResponse(
						session.getProcessedRows(),
						session.getSucceededRows(),
						session.getFailedRows(),
						session.getSkippedRows()),
				java.util.List.of(),
				false,
				java.util.Map.of("self", "/api/v1/members/import/" + session.getId()));
	}

	static String computeSha256(byte[] data) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(data);
			return HexFormat.of().formatHex(hash);
		}
		catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 not available", exception);
		}
	}

}

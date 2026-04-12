package in.gymflow.modules.member.application;

import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEvent;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class CreateMemberService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final DomainEventPublisher domainEventPublisher;

	private final MemberPhotoStorageService memberPhotoStorageService;

	private final TransactionOperations transactionOperations;

	private final CurrentUserProvider currentUserProvider;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public CreateMemberService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			AuditLogService auditLogService,
			DomainEventPublisher domainEventPublisher,
			MemberPhotoStorageService memberPhotoStorageService,
			TransactionOperations transactionOperations,
			CurrentUserProvider currentUserProvider,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.auditLogService = auditLogService;
		this.domainEventPublisher = domainEventPublisher;
		this.memberPhotoStorageService = memberPhotoStorageService;
		this.transactionOperations = transactionOperations;
		this.currentUserProvider = currentUserProvider;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	public MemberProfile handle(CreateMemberCommand command) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		String fullName = MemberInputNormalizer.normalizeFullName(command.fullName());
		String email = MemberInputNormalizer.normalizeEmail(command.email());
		String phoneNumber = MemberInputNormalizer.normalizePhoneNumber(command.phoneNumber());
		String comparablePhoneNumber = MemberInputNormalizer.comparablePhoneNumber(phoneNumber);

		this.ensureNoDuplicateMember(organizationId, email, phoneNumber, comparablePhoneNumber);

		Member member = new Member();
		member.setId(UUID.randomUUID());
		member.setOrganizationId(organizationId);
		member.setMemberCode(this.generateMemberCode(organizationId));
		member.setCheckInIdentity(UUID.randomUUID().toString());
		member.setFullName(fullName);
		member.setEmail(email);
		member.setPhoneNumber(phoneNumber);
		member.setStatus(MemberStatus.ACTIVE);
		String uploadedObjectKey = this.memberPhotoStorageService.storeProfilePhoto(organizationId, member.getId(), command.photo());
		member.setProfilePhotoObjectKey(uploadedObjectKey);
		AtomicBoolean rollbackCleanupRegistered = new AtomicBoolean(false);

		try {
			return this.transactionOperations.execute(status -> {
				rollbackCleanupRegistered.set(this.registerRollbackCleanup(uploadedObjectKey, "member creation rollback"));
				try {
					Member savedMember = this.memberRepository.saveAndFlush(member);
					Map<String, Object> auditDetails = new LinkedHashMap<>();
					auditDetails.put("memberCode", savedMember.getMemberCode());
					auditDetails.put("status", savedMember.getStatus().name());
					auditDetails.put("email", MemberAuditSupport.maskEmail(savedMember.getEmail()));
					auditDetails.put("phoneNumber", MemberAuditSupport.maskPhoneNumber(savedMember.getPhoneNumber()));
					auditDetails.put("profilePhoto", MemberAuditSupport.photoState(savedMember.getProfilePhotoObjectKey()));
					this.currentUserProvider.currentSubject().ifPresent(subject -> auditDetails.put("actorSubject", subject));
					UUID actorUserAccountId = this.currentUserAccountResolver.currentUserAccountId()
						.orElse(null);

					this.auditLogService.record(new AuditEntry(
							organizationId,
							null,
							actorUserAccountId,
							"member.created",
							"member",
							savedMember.getId(),
							auditDetails));

					this.domainEventPublisher.publish(new DomainEvent(
							"member",
							savedMember.getId(),
							"member.registered",
							Map.of(
									"organizationId", organizationId.toString(),
									"memberCode", savedMember.getMemberCode(),
									"status", savedMember.getStatus().name()),
							null));

					return MemberViewMapper.toProfile(savedMember);
				}
				catch (RuntimeException exception) {
					if (exception instanceof DataIntegrityViolationException dataIntegrityViolationException
							&& isUniqueMemberConstraintViolation(dataIntegrityViolationException)) {
						throw new ResponseStatusException(HttpStatus.CONFLICT,
								"A member with the same email, phone number, or member code already exists in this organization",
								dataIntegrityViolationException);
					}
					throw exception;
				}
			});
		}
		catch (RuntimeException exception) {
			if (!rollbackCleanupRegistered.get()) {
				this.memberPhotoStorageService.cleanupObjectQuietly(uploadedObjectKey, "member creation rollback");
			}
			throw exception;
		}
	}

	private void ensureNoDuplicateMember(UUID organizationId, String email, String phoneNumber, String comparablePhoneNumber) {
		if (StringUtils.hasText(email) && this.memberRepository.existsByOrganizationIdAndEmailIgnoreCase(organizationId, email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"A member with the same email, phone number, or member code already exists in this organization");
		}

		if (this.memberRepository.existsByOrganizationIdAndComparablePhoneNumber(organizationId, comparablePhoneNumber)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"A member with the same email, phone number, or member code already exists in this organization");
		}
	}

	private String generateMemberCode(UUID organizationId) {
		for (int attempt = 0; attempt < 5; attempt++) {
			String candidate = "MBR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
			if (!this.memberRepository.existsByOrganizationIdAndMemberCode(organizationId, candidate)) {
				return candidate;
			}
		}

		throw new IllegalStateException("Unable to allocate a unique member code");
	}

	private boolean registerRollbackCleanup(String objectKey, String reason) {
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			return false;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status == STATUS_ROLLED_BACK) {
					memberPhotoStorageService.cleanupObjectQuietly(objectKey, reason);
				}
			}
		});
		return true;
	}

	static boolean isUniqueMemberConstraintViolation(DataIntegrityViolationException exception) {
		return exceptionMessageContains(exception, "uk_members_org_member_code")
				|| exceptionMessageContains(exception, "uk_members_org_check_in_identity")
				|| exceptionMessageContains(exception, "uk_members_org_email")
				|| exceptionMessageContains(exception, "uk_members_org_phone_number")
				|| exceptionMessageContains(exception, "uk_members_org_phone_number_comparable");
	}

	private static boolean exceptionMessageContains(Throwable throwable, String fragment) {
		Throwable current = throwable;
		while (current != null) {
			String message = current.getMessage();
			if (message != null && message.contains(fragment)) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}

}

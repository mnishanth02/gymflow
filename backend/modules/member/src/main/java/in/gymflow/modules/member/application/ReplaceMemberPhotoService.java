package in.gymflow.modules.member.application;

import java.util.List;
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
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEvent;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class ReplaceMemberPhotoService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final MemberPhotoStorageService memberPhotoStorageService;

	private final TransactionOperations transactionOperations;

	private final AuditLogService auditLogService;

	private final DomainEventPublisher domainEventPublisher;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public ReplaceMemberPhotoService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			MemberPhotoStorageService memberPhotoStorageService,
			TransactionOperations transactionOperations,
			AuditLogService auditLogService,
			DomainEventPublisher domainEventPublisher,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.memberPhotoStorageService = memberPhotoStorageService;
		this.transactionOperations = transactionOperations;
		this.auditLogService = auditLogService;
		this.domainEventPublisher = domainEventPublisher;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	public void handle(UUID memberId, MemberPhotoUpload photoUpload) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		String newObjectKey = this.memberPhotoStorageService.storeProfilePhoto(organizationId, memberId, photoUpload);
		AtomicBoolean rollbackCleanupRegistered = new AtomicBoolean(false);

		try {
			this.transactionOperations.execute(status -> {
				Member member = this.memberRepository.findByIdAndOrganizationIdForUpdate(memberId, organizationId)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
							"Member '" + memberId + "' was not found in this organization"));
				String previousObjectKey = member.getProfilePhotoObjectKey();
				member.setProfilePhotoObjectKey(newObjectKey);
				rollbackCleanupRegistered.set(this.registerRollbackCleanup(newObjectKey, "member profile photo replacement rollback"));
				try {
					Member savedMember = this.memberRepository.saveAndFlush(member);
					Map<String, Object> photoChange = new LinkedHashMap<>(MemberAuditSupport.change(
							MemberAuditSupport.photoState(previousObjectKey),
							MemberAuditSupport.photoState(newObjectKey)));
					photoChange.put("action", MemberAuditSupport.photoAction(previousObjectKey, newObjectKey));
					Map<String, Object> changes = MemberAuditSupport.immutableChanges(Map.of(
							"profilePhotoObjectKey",
							photoChange));
					Map<String, Object> eventPayload = Map.of(
							"organizationId", organizationId.toString(),
							"changedFields", List.of("profilePhotoObjectKey"));
					this.auditLogService.record(new AuditEntry(
							organizationId,
							null,
							this.currentUserAccountResolver.currentUserAccountId().orElse(null),
							"member.profile-updated",
							"member",
							savedMember.getId(),
							Map.of("changes", changes)));
					this.domainEventPublisher.publish(new DomainEvent(
							"member",
							savedMember.getId(),
							"member.profile-updated",
							eventPayload,
							null));
					this.registerAfterCommitCleanup(previousObjectKey, newObjectKey, "member profile photo replacement");
				}
				catch (RuntimeException exception) {
					if (exception instanceof DataIntegrityViolationException dataIntegrityViolationException
							&& CreateMemberService.isUniqueMemberConstraintViolation(dataIntegrityViolationException)) {
						throw new ResponseStatusException(HttpStatus.CONFLICT,
								"A member with the same email or phone number already exists in this organization",
								exception);
					}
					throw exception;
				}
				return null;
			});
		}
		catch (RuntimeException exception) {
			if (!rollbackCleanupRegistered.get()) {
				this.memberPhotoStorageService.cleanupObjectQuietly(newObjectKey, "member profile photo replacement rollback");
			}
			throw exception;
		}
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

	private void registerAfterCommitCleanup(String previousObjectKey, String newObjectKey, String reason) {
		if (previousObjectKey == null || previousObjectKey.equals(newObjectKey) || !TransactionSynchronizationManager.isSynchronizationActive()) {
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				memberPhotoStorageService.cleanupObjectQuietly(previousObjectKey, reason);
			}
		});
	}

}

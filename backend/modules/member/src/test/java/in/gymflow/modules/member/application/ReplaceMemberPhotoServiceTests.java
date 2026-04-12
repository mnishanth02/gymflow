package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class ReplaceMemberPhotoServiceTests {

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	@Mock
	private MemberPhotoStorageService memberPhotoStorageService;

	@Mock
	private TransactionOperations transactionOperations;

	@Mock
	private AuditLogService auditLogService;

	@Mock
	private DomainEventPublisher domainEventPublisher;

	@Mock
	private CurrentUserAccountResolver currentUserAccountResolver;

	private ReplaceMemberPhotoService replaceMemberPhotoService;

	@BeforeEach
	void setUp() {
		this.replaceMemberPhotoService = new ReplaceMemberPhotoService(
				this.memberRepository,
				this.requiredOrganizationScopeResolver,
				this.memberPhotoStorageService,
				this.transactionOperations,
				this.auditLogService,
				this.domainEventPublisher,
				this.currentUserAccountResolver);
		when(this.transactionOperations.execute(any())).thenAnswer(invocation -> executeInTransaction(invocation.getArgument(0)));
	}

	@Test
	void replacesPhotoAndDeletesPreviousObjectOnlyAfterCommit() {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		UUID actorUserAccountId = UUID.randomUUID();
		Member member = existingMember(memberId, organizationId, "organizations/old-photo.jpg");
		MemberPhotoUpload photoUpload = new MemberPhotoUpload("member.png", "image/png", new byte[] {1, 2, 3});
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(actorUserAccountId));
		when(this.memberRepository.findByIdAndOrganizationIdForUpdate(memberId, organizationId)).thenReturn(Optional.of(member));
		when(this.memberPhotoStorageService.storeProfilePhoto(organizationId, memberId, photoUpload))
			.thenReturn("organizations/new-photo.png");
		when(this.memberRepository.saveAndFlush(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

		this.replaceMemberPhotoService.handle(memberId, photoUpload);

		verify(this.auditLogService).record(argThat(entry -> actorUserAccountId.equals(entry.actorUserAccountId())
				&& "member.profile-updated".equals(entry.action())
				&& hasPhotoChange(entry.details())));
		verify(this.domainEventPublisher).publish(argThat(event -> "member.profile-updated".equals(event.eventType())
				&& organizationId.toString().equals(event.payload().get("organizationId"))
				&& List.of("profilePhotoObjectKey").equals(event.payload().get("changedFields"))));
		verify(this.memberPhotoStorageService).cleanupObjectQuietly("organizations/old-photo.jpg", "member profile photo replacement");
	}

	@Test
	void cleansUpNewObjectOnRollback() {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		Member member = existingMember(memberId, organizationId, "organizations/old-photo.jpg");
		MemberPhotoUpload photoUpload = new MemberPhotoUpload("member.png", "image/png", new byte[] {1, 2, 3});
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.findByIdAndOrganizationIdForUpdate(memberId, organizationId)).thenReturn(Optional.of(member));
		when(this.memberPhotoStorageService.storeProfilePhoto(organizationId, memberId, photoUpload))
			.thenReturn("organizations/new-photo.png");
		when(this.memberRepository.saveAndFlush(any(Member.class))).thenThrow(new RuntimeException("boom"));

		assertThatThrownBy(() -> this.replaceMemberPhotoService.handle(memberId, photoUpload))
			.isInstanceOf(RuntimeException.class);

		verify(this.memberPhotoStorageService).cleanupObjectQuietly("organizations/new-photo.png", "member profile photo replacement rollback");
		verify(this.memberPhotoStorageService, never())
			.cleanupObjectQuietly("organizations/old-photo.jpg", "member profile photo replacement");
	}

	private static boolean hasPhotoChange(Map<String, Object> details) {
		Object changesObject = details.get("changes");
		if (!(changesObject instanceof Map<?, ?> changes)) {
			return false;
		}
		Object changeObject = changes.get("profilePhotoObjectKey");
		if (!(changeObject instanceof Map<?, ?> change)) {
			return false;
		}
		return "present".equals(change.get("before"))
				&& "present".equals(change.get("after"))
				&& "replaced".equals(change.get("action"));
	}

	@SuppressWarnings("unchecked")
	private <T> T executeInTransaction(TransactionCallback<T> callback) {
		TransactionSynchronizationManager.initSynchronization();
		try {
			T result = callback.doInTransaction(org.mockito.Mockito.mock(TransactionStatus.class));
			TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
			return result;
		}
		catch (RuntimeException exception) {
			TransactionSynchronizationManager.getSynchronizations()
				.forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
			throw exception;
		}
		finally {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	private static Member existingMember(UUID memberId, UUID organizationId, String objectKey) {
		Member member = new Member();
		member.setId(memberId);
		member.setOrganizationId(organizationId);
		member.setMemberCode("MBR-1A2B3C4D");
		member.setCheckInIdentity("check-in-identity");
		member.setFullName("Jane Doe");
		member.setEmail("jane@example.com");
		member.setPhoneNumber("+919876543210");
		member.setProfilePhotoObjectKey(objectKey);
		member.setStatus(MemberStatus.ACTIVE);
		member.setCreatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		member.setUpdatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		return member;
	}

}

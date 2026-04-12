package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class CreateMemberServiceTests {

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	@Mock
	private AuditLogService auditLogService;

	@Mock
	private DomainEventPublisher domainEventPublisher;

	@Mock
	private MemberPhotoStorageService memberPhotoStorageService;

	@Mock
	private TransactionOperations transactionOperations;

	@Mock
	private CurrentUserProvider currentUserProvider;

	@Mock
	private CurrentUserAccountResolver currentUserAccountResolver;

	private CreateMemberService createMemberService;

	@BeforeEach
	void setUp() {
		this.createMemberService = new CreateMemberService(
				this.memberRepository,
				this.requiredOrganizationScopeResolver,
				this.auditLogService,
				this.domainEventPublisher,
				this.memberPhotoStorageService,
				this.transactionOperations,
				this.currentUserProvider,
				this.currentUserAccountResolver);
		lenient().when(this.transactionOperations.execute(any()))
			.thenAnswer(invocation -> executeInTransaction(invocation.getArgument(0)));
	}

	@Test
	void createsMemberWithinOrganizationScopeAndStoresPhoto() {
		UUID organizationId = UUID.randomUUID();
		UUID actorUserAccountId = UUID.randomUUID();
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.currentUserProvider.currentSubject()).thenReturn(Optional.of("user|123"));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(actorUserAccountId));
		when(this.memberRepository.existsByOrganizationIdAndEmailIgnoreCase(organizationId, "jane@example.com"))
			.thenReturn(false);
		when(this.memberRepository.existsByOrganizationIdAndComparablePhoneNumber(organizationId, "9876543210"))
			.thenReturn(false);
		when(this.memberRepository.existsByOrganizationIdAndMemberCode(any(), any())).thenReturn(false);
		when(this.memberPhotoStorageService.storeProfilePhoto(any(), any(), any()))
			.thenReturn("organizations/org/members/member/profile-photo/photo.png");
		when(this.memberRepository.saveAndFlush(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

		MemberProfile profile = this.createMemberService.handle(
				new CreateMemberCommand(
						"  Jane   Doe  ",
						" Jane@example.com ",
						"9876543210",
						new MemberPhotoUpload("member.png", "image/png", new byte[] {1, 2, 3})));

		assertThat(profile.organizationId()).isEqualTo(organizationId);
		assertThat(profile.fullName()).isEqualTo("Jane Doe");
		assertThat(profile.email()).isEqualTo("jane@example.com");
		assertThat(profile.phoneNumber()).isEqualTo("+919876543210");
		assertThat(profile.status().name()).isEqualTo("ACTIVE");
		assertThat(profile.memberCode()).startsWith("MBR-");

		verify(this.auditLogService).record(argThat(entry -> actorUserAccountId.equals(entry.actorUserAccountId())
				&& "user|123".equals(entry.details().get("actorSubject"))));
		verify(this.domainEventPublisher).publish(any());
		verify(this.memberPhotoStorageService).storeProfilePhoto(any(), any(), any());
	}

	@Test
	void rejectsCrossFormatDuplicatePhoneNumbers() {
		UUID organizationId = UUID.randomUUID();
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.existsByOrganizationIdAndComparablePhoneNumber(organizationId, "9876543210"))
			.thenReturn(true);

		assertThatThrownBy(() -> this.createMemberService.handle(
				new CreateMemberCommand(
						"Jane Doe",
						"jane@example.com",
						"+91 98765 43210",
						new MemberPhotoUpload("member.png", "image/png", new byte[] {1, 2, 3}))))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));

		verify(this.memberPhotoStorageService, never()).storeProfilePhoto(any(), any(), any());
	}

	@Test
	void mapsDatabaseUniquenessViolationsToConflictResponsesAndCleansUpUpload() {
		UUID organizationId = UUID.randomUUID();
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.existsByOrganizationIdAndEmailIgnoreCase(organizationId, "jane@example.com"))
			.thenReturn(false);
		when(this.memberRepository.existsByOrganizationIdAndComparablePhoneNumber(organizationId, "9876543210"))
			.thenReturn(false);
		when(this.memberRepository.existsByOrganizationIdAndMemberCode(any(), any())).thenReturn(false);
		when(this.memberPhotoStorageService.storeProfilePhoto(any(), any(), any())).thenReturn("photo-key");
		when(this.memberRepository.saveAndFlush(any(Member.class)))
			.thenThrow(new DataIntegrityViolationException("constraint uk_members_org_email violated"));

		assertThatThrownBy(() -> this.createMemberService.handle(
				new CreateMemberCommand(
						"Jane Doe",
						"jane@example.com",
						"+91 (98765) 43210",
						new MemberPhotoUpload("member.png", "image/png", new byte[] {1, 2, 3}))))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));

		verify(this.memberPhotoStorageService).cleanupObjectQuietly("photo-key", "member creation rollback");
		verify(this.auditLogService, never()).record(any());
		verify(this.domainEventPublisher, never()).publish(any());
	}

	@Test
	void rethrowsNonUniqueDatabaseFailures() {
		UUID organizationId = UUID.randomUUID();
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.existsByOrganizationIdAndEmailIgnoreCase(organizationId, "jane@example.com"))
			.thenReturn(false);
		when(this.memberRepository.existsByOrganizationIdAndComparablePhoneNumber(organizationId, "9876543210"))
			.thenReturn(false);
		when(this.memberRepository.existsByOrganizationIdAndMemberCode(any(), any())).thenReturn(false);
		when(this.memberPhotoStorageService.storeProfilePhoto(any(), any(), any())).thenReturn("photo-key");
		when(this.memberRepository.saveAndFlush(any(Member.class))).thenThrow(new DataIntegrityViolationException("fk_members_org"));

		assertThatThrownBy(() -> this.createMemberService.handle(
				new CreateMemberCommand(
						"Jane Doe",
						"jane@example.com",
						"+91 (98765) 43210",
						new MemberPhotoUpload("member.png", "image/png", new byte[] {1, 2, 3}))))
			.isInstanceOf(DataIntegrityViolationException.class);

		verify(this.memberPhotoStorageService).cleanupObjectQuietly("photo-key", "member creation rollback");
		verify(this.auditLogService, never()).record(any());
		verify(this.domainEventPublisher, never()).publish(any());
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

}

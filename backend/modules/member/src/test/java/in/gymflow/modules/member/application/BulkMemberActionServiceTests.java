package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.api.BulkMemberActionResponse;
import in.gymflow.modules.member.domain.BulkMemberActionType;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberBulkAction;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberBulkActionRepository;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.modules.member.infra.MemberTagAssignmentRepository;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class BulkMemberActionServiceTests {

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private MemberTagRepository memberTagRepository;

	@Mock
	private MemberTagAssignmentRepository memberTagAssignmentRepository;

	@Mock
	private MemberBulkActionRepository memberBulkActionRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	@Mock
	private CurrentUserAccountResolver currentUserAccountResolver;

	@Mock
	private CurrentUserProvider currentUserProvider;

	@Mock
	private AuditLogService auditLogService;

	private BulkMemberActionService bulkMemberActionService;

	@BeforeEach
	void setUp() {
		this.bulkMemberActionService = new BulkMemberActionService(
				this.memberRepository,
				this.memberTagRepository,
				this.memberTagAssignmentRepository,
				this.memberBulkActionRepository,
				this.requiredOrganizationScopeResolver,
				this.currentUserAccountResolver,
				this.currentUserProvider,
				this.auditLogService);
	}

	@Test
	void returnsExistingBulkActionWhenReservationAlreadyExistsForSameRequest() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		UUID tagId = UUID.randomUUID();
		UUID idempotencyKey = UUID.randomUUID();
		BulkMemberActionCommand command = BulkMemberActionCommand.create(
				List.of(memberId),
				BulkMemberActionType.ASSIGN_TAG,
				tagId);
		MemberBulkAction existingAction = new MemberBulkAction();
		existingAction.setId(UUID.randomUUID());
		existingAction.setOrganizationId(organizationId);
		existingAction.setIdempotencyKey(idempotencyKey);
		existingAction.setRequestHash(command.requestHash());
		existingAction.setActionType(BulkMemberActionType.ASSIGN_TAG);
		existingAction.setRequestedCount(1);
		existingAction.setAffectedCount(1);
		existingAction.setExecutedBy(userAccountId);

		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.memberBulkActionRepository.findByOrganizationIdAndIdempotencyKey(organizationId, idempotencyKey))
			.thenReturn(Optional.empty())
			.thenReturn(Optional.of(existingAction));
		when(this.memberRepository.findAllByOrganizationIdAndIdIn(organizationId, List.of(memberId)))
			.thenReturn(List.of(member(memberId, organizationId)));
		when(this.memberTagRepository.findByIdAndOrganizationIdForUpdate(tagId, organizationId))
			.thenReturn(Optional.of(tag(tagId, organizationId, false)));
		when(this.memberBulkActionRepository.insertIgnore(
				any(UUID.class),
				eq(organizationId),
				eq(idempotencyKey),
				eq(command.requestHash()),
				eq(BulkMemberActionType.ASSIGN_TAG.name()),
				eq(tagId),
				eq(1),
				eq(0),
				eq(userAccountId)))
			.thenReturn(0);

		BulkMemberActionResponse response = this.bulkMemberActionService.handle(command, idempotencyKey);

		assertThat(response.action()).isEqualTo(BulkMemberActionType.ASSIGN_TAG);
		assertThat(response.requestedCount()).isEqualTo(1);
		assertThat(response.affectedCount()).isEqualTo(1);
		verify(this.memberTagAssignmentRepository, never()).insertIgnore(any(UUID.class), any(UUID.class), any(UUID.class), any(UUID.class));
		verify(this.memberBulkActionRepository, never()).updateAffectedCount(any(UUID.class), any(UUID.class), any(Integer.class));
	}

	@Test
	void rejectsReusedIdempotencyKeyWithDifferentRequestAfterReservationConflict() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		UUID tagId = UUID.randomUUID();
		UUID idempotencyKey = UUID.randomUUID();
		BulkMemberActionCommand command = BulkMemberActionCommand.create(
				List.of(memberId),
				BulkMemberActionType.ASSIGN_TAG,
				tagId);
		MemberBulkAction existingAction = new MemberBulkAction();
		existingAction.setId(UUID.randomUUID());
		existingAction.setOrganizationId(organizationId);
		existingAction.setIdempotencyKey(idempotencyKey);
		existingAction.setRequestHash("different-hash");
		existingAction.setActionType(BulkMemberActionType.ASSIGN_TAG);
		existingAction.setRequestedCount(1);
		existingAction.setAffectedCount(1);
		existingAction.setExecutedBy(userAccountId);

		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.memberBulkActionRepository.findByOrganizationIdAndIdempotencyKey(organizationId, idempotencyKey))
			.thenReturn(Optional.empty())
			.thenReturn(Optional.of(existingAction));
		when(this.memberRepository.findAllByOrganizationIdAndIdIn(organizationId, List.of(memberId)))
			.thenReturn(List.of(member(memberId, organizationId)));
		when(this.memberTagRepository.findByIdAndOrganizationIdForUpdate(tagId, organizationId))
			.thenReturn(Optional.of(tag(tagId, organizationId, false)));
		when(this.memberBulkActionRepository.insertIgnore(
				any(UUID.class),
				eq(organizationId),
				eq(idempotencyKey),
				eq(command.requestHash()),
				eq(BulkMemberActionType.ASSIGN_TAG.name()),
				eq(tagId),
				eq(1),
				eq(0),
				eq(userAccountId)))
			.thenReturn(0);

		assertThatThrownBy(() -> this.bulkMemberActionService.handle(command, idempotencyKey))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	private static Member member(UUID memberId, UUID organizationId) {
		Member member = new Member();
		member.setId(memberId);
		member.setOrganizationId(organizationId);
		member.setMemberCode("MBR-1A2B3C4D");
		member.setCheckInIdentity("CHK-1A2B3C4D");
		member.setFullName("Jane Doe");
		member.setPhoneNumber("+919876543210");
		member.setStatus(MemberStatus.ACTIVE);
		return member;
	}

	private static MemberTag tag(UUID tagId, UUID organizationId, boolean archived) {
		MemberTag tag = new MemberTag();
		tag.setId(tagId);
		tag.setOrganizationId(organizationId);
		tag.setName("vip");
		if (archived) {
			tag.setArchivedAt(java.time.Instant.parse("2026-04-12T09:30:00Z"));
		}
		return tag;
	}
}

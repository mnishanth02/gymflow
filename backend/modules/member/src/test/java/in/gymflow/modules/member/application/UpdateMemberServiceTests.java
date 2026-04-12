package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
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

import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class UpdateMemberServiceTests {

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	@Mock
	private AuditLogService auditLogService;

	@Mock
	private DomainEventPublisher domainEventPublisher;

	@Mock
	private CurrentUserAccountResolver currentUserAccountResolver;

	private UpdateMemberService updateMemberService;

	@BeforeEach
	void setUp() {
		this.updateMemberService = new UpdateMemberService(
				this.memberRepository,
				this.requiredOrganizationScopeResolver,
				this.auditLogService,
				this.domainEventPublisher,
				this.currentUserAccountResolver);
	}

	@Test
	void updatesMemberProfileWithRedactedAuditAndEvent() {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		UUID actorUserAccountId = UUID.randomUUID();
		Member member = existingMember(memberId, organizationId);
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(actorUserAccountId));
		when(this.memberRepository.findByIdAndOrganizationIdForUpdate(memberId, organizationId)).thenReturn(Optional.of(member));
		when(this.memberRepository.existsByOrganizationIdAndComparablePhoneNumberAndIdNot(organizationId, "9998887776", memberId))
			.thenReturn(false);
		when(this.memberRepository.saveAndFlush(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

		MemberProfile profile = this.updateMemberService.handle(memberId, new UpdateMemberCommand(
				"  Janet   Doe ",
				true,
				null,
				true,
				"9998887776",
				true));

		assertThat(profile.fullName()).isEqualTo("Janet Doe");
		assertThat(profile.email()).isNull();
		assertThat(profile.phoneNumber()).isEqualTo("+919998887776");
		verify(this.auditLogService).record(argThat(entry -> actorUserAccountId.equals(entry.actorUserAccountId())
				&& "member.profile-updated".equals(entry.action())
				&& hasChange(entry.details(), "fullName", "Jane Doe", "Janet Doe")
				&& hasChange(entry.details(), "email", "j***@example.com", null)
				&& hasChange(entry.details(), "phoneNumber", "+91******3210", "+91******7776")));
		verify(this.domainEventPublisher).publish(argThat(event -> "member.profile-updated".equals(event.eventType())
				&& organizationId.toString().equals(event.payload().get("organizationId"))
				&& List.of("fullName", "email", "phoneNumber").equals(event.payload().get("changedFields"))));
	}

	@Test
	void ignoresSelfEquivalentPhoneNumberAcrossFormats() {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		Member member = existingMember(memberId, organizationId);
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.findByIdAndOrganizationIdForUpdate(memberId, organizationId)).thenReturn(Optional.of(member));

		MemberProfile profile = this.updateMemberService.handle(memberId, new UpdateMemberCommand(
				null,
				false,
				null,
				false,
				"9876543210",
				true));

		assertThat(profile.phoneNumber()).isEqualTo("+919876543210");
		verify(this.memberRepository, never()).existsByOrganizationIdAndComparablePhoneNumberAndIdNot(any(), any(), any());
		verify(this.memberRepository, never()).saveAndFlush(any(Member.class));
		verify(this.auditLogService, never()).record(any());
		verify(this.domainEventPublisher, never()).publish(any());
	}

	private static boolean hasChange(Map<String, Object> details, String field, String before, String after) {
		Object changesObject = details.get("changes");
		if (!(changesObject instanceof Map<?, ?> changes)) {
			return false;
		}
		Object changeObject = changes.get(field);
		if (!(changeObject instanceof Map<?, ?> change)) {
			return false;
		}
		return java.util.Objects.equals(before, change.get("before"))
				&& java.util.Objects.equals(after, change.get("after"));
	}

	private static Member existingMember(UUID memberId, UUID organizationId) {
		Member member = new Member();
		member.setId(memberId);
		member.setOrganizationId(organizationId);
		member.setMemberCode("MBR-1A2B3C4D");
		member.setCheckInIdentity("check-in-identity");
		member.setFullName("Jane Doe");
		member.setEmail("jane@example.com");
		member.setPhoneNumber("+919876543210");
		member.setStatus(MemberStatus.ACTIVE);
		member.setCreatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		member.setUpdatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		return member;
	}

}

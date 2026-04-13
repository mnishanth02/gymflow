package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.domain.MemberTagAssignment;
import in.gymflow.modules.member.infra.MemberSearchRepository;
import in.gymflow.modules.member.infra.MemberTagAssignmentRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class ListMembersServiceTests {

	@Mock
	private MemberSearchRepository memberSearchRepository;

	@Mock
	private MemberTagAssignmentRepository memberTagAssignmentRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private ListMembersService listMembersService;

	@BeforeEach
	void setUp() {
		this.listMembersService = new ListMembersService(
				this.memberSearchRepository,
				this.memberTagAssignmentRepository,
				this.requiredOrganizationScopeResolver);
	}

	@Test
	void returnsPaginatedMemberSummariesWithTags() {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		UUID tagId = UUID.randomUUID();
		Member member = new Member();
		member.setId(memberId);
		member.setOrganizationId(organizationId);
		member.setMemberCode("MBR-1A2B3C4D");
		member.setFullName("Jane Doe");
		member.setEmail("jane@example.com");
		member.setPhoneNumber("+919876543210");
		member.setStatus(MemberStatus.ACTIVE);
		member.setCreatedAt(Instant.parse("2026-04-12T09:30:00Z"));

		MemberTag tag = new MemberTag();
		tag.setId(tagId);
		tag.setOrganizationId(organizationId);
		tag.setName("vip");

		MemberTagAssignment assignment = new MemberTagAssignment();
		assignment.setId(UUID.randomUUID());
		assignment.setOrganizationId(organizationId);
		assignment.setMember(member);
		assignment.setTag(tag);

		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberSearchRepository.search(eq(organizationId), any()))
			.thenReturn(new MemberSearchRepository.SearchResultPage(List.of(member), true, "cursor-1"));
		when(this.memberTagAssignmentRepository.findAllWithTagByOrganizationIdAndMemberIds(organizationId, List.of(memberId)))
			.thenReturn(List.of(assignment));

		MemberSearchPage page = this.listMembersService.handle(
				MemberSearchCriteria.create("Jane", List.of(MemberStatus.ACTIVE), null, null, List.of(), 20, null));

		assertThat(page.members()).hasSize(1);
		assertThat(page.members().getFirst().fullName()).isEqualTo("Jane Doe");
		assertThat(page.members().getFirst().tags())
			.containsExactly(new MemberTagSummary(tagId, "vip"));
		assertThat(page.pageInfo().hasNextPage()).isTrue();
		assertThat(page.pageInfo().endCursor()).isEqualTo("cursor-1");
		verify(this.memberSearchRepository).search(eq(organizationId), any());
	}

}

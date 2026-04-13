package in.gymflow.modules.member.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.gymflow.modules.member.infra.MemberSearchRepository;
import in.gymflow.modules.member.infra.MemberTagAssignmentRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class ListMembersService {

	private final MemberSearchRepository memberSearchRepository;

	private final MemberTagAssignmentRepository memberTagAssignmentRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public ListMembersService(
			MemberSearchRepository memberSearchRepository,
			MemberTagAssignmentRepository memberTagAssignmentRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.memberSearchRepository = memberSearchRepository;
		this.memberTagAssignmentRepository = memberTagAssignmentRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	@Transactional(readOnly = true)
	public MemberSearchPage handle(MemberSearchCriteria criteria) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		var searchResult = this.memberSearchRepository.search(organizationId, criteria);

		Map<UUID, List<MemberTagSummary>> tagsByMemberId = this.loadTagsByMemberId(organizationId, searchResult.members());

		List<MemberSummary> members = searchResult.members().stream()
			.map(member -> MemberViewMapper.toSummary(
					member,
					tagsByMemberId.getOrDefault(member.getId(), List.of())))
			.toList();

		return new MemberSearchPage(
				members,
				new MemberSearchPage.PageInfo(searchResult.hasNextPage(), searchResult.endCursor()));
	}

	private Map<UUID, List<MemberTagSummary>> loadTagsByMemberId(UUID organizationId, List<in.gymflow.modules.member.domain.Member> members) {
		Map<UUID, List<MemberTagSummary>> tagsByMemberId = new LinkedHashMap<>();
		if (members.isEmpty()) {
			return tagsByMemberId;
		}

		List<UUID> memberIds = members.stream()
			.map(in.gymflow.modules.member.domain.Member::getId)
			.toList();
		memberIds.forEach(memberId -> tagsByMemberId.put(memberId, new ArrayList<>()));

		this.memberTagAssignmentRepository.findAllWithTagByOrganizationIdAndMemberIds(organizationId, memberIds)
			.forEach(assignment -> tagsByMemberId.computeIfAbsent(assignment.getMember().getId(), ignored -> new ArrayList<>())
				.add(new MemberTagSummary(
						assignment.getTag().getId(),
						assignment.getTag().getName())));

		return tagsByMemberId;
	}

}

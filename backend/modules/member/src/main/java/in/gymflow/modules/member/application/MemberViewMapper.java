package in.gymflow.modules.member.application;

import java.util.List;

import in.gymflow.modules.member.domain.Member;

final class MemberViewMapper {

	private MemberViewMapper() {
	}

	static MemberSummary toSummary(Member member) {
		return new MemberSummary(
				member.getId(),
				member.getMemberCode(),
				member.getFullName(),
				member.getEmail(),
				member.getPhoneNumber(),
				member.getStatus(),
				member.getCreatedAt(),
				List.of());
	}

	static MemberSummary toSummary(Member member, List<MemberTagSummary> tags) {
		return new MemberSummary(
				member.getId(),
				member.getMemberCode(),
				member.getFullName(),
				member.getEmail(),
				member.getPhoneNumber(),
				member.getStatus(),
				member.getCreatedAt(),
				List.copyOf(tags));
	}

	static MemberProfile toProfile(Member member) {
		return new MemberProfile(
				member.getId(),
				member.getOrganizationId(),
				member.getMemberCode(),
				member.getFullName(),
				member.getEmail(),
				member.getPhoneNumber(),
				member.getStatus(),
				member.getCreatedAt(),
				member.getUpdatedAt());
	}

}

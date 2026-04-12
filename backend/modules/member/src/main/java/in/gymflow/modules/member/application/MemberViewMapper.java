package in.gymflow.modules.member.application;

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
				member.getCreatedAt());
	}

	static MemberProfile toProfile(Member member) {
		return new MemberProfile(
				member.getId(),
				member.getOrganizationId(),
				member.getMemberCode(),
				member.getCheckInIdentity(),
				member.getFullName(),
				member.getEmail(),
				member.getPhoneNumber(),
				member.getStatus(),
				member.getCreatedAt(),
				member.getUpdatedAt());
	}

}

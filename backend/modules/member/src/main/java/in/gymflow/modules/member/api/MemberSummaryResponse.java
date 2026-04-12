package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.UUID;

import in.gymflow.modules.member.application.MemberSummary;
import in.gymflow.modules.member.domain.MemberStatus;

public record MemberSummaryResponse(
		UUID id,
		String memberCode,
		String fullName,
		String email,
		String phoneNumber,
		MemberStatus status,
		Instant createdAt) {

	public static MemberSummaryResponse from(MemberSummary summary) {
		return new MemberSummaryResponse(
				summary.id(),
				summary.memberCode(),
				summary.fullName(),
				summary.email(),
				summary.phoneNumber(),
				summary.status(),
				summary.createdAt());
	}

}

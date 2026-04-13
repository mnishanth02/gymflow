package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.List;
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
		Instant createdAt,
		List<MemberTagResponse> tags) {

	public static MemberSummaryResponse from(MemberSummary summary) {
		return new MemberSummaryResponse(
				summary.id(),
				summary.memberCode(),
				summary.fullName(),
				summary.email(),
				summary.phoneNumber(),
				summary.status(),
				summary.createdAt(),
				summary.tags().stream()
					.map(tag -> new MemberTagResponse(tag.id(), tag.name()))
					.toList());
	}

	public record MemberTagResponse(
			UUID id,
			String name) {
	}

}

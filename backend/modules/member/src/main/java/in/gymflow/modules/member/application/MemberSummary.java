package in.gymflow.modules.member.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import in.gymflow.modules.member.domain.MemberStatus;

public record MemberSummary(
		UUID id,
		String memberCode,
		String fullName,
		String email,
		String phoneNumber,
		MemberStatus status,
		Instant createdAt,
		List<MemberTagSummary> tags) {
}

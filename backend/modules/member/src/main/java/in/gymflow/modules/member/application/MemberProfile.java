package in.gymflow.modules.member.application;

import java.time.Instant;
import java.util.UUID;

import in.gymflow.modules.member.domain.MemberStatus;

public record MemberProfile(
		UUID id,
		UUID organizationId,
		String memberCode,
		String checkInIdentity,
		String fullName,
		String email,
		String phoneNumber,
		MemberStatus status,
		Instant createdAt,
		Instant updatedAt) {
}

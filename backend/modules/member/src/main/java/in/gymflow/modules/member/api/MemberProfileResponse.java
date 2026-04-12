package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.UUID;

import in.gymflow.modules.member.application.MemberProfile;
import in.gymflow.modules.member.domain.MemberStatus;

public record MemberProfileResponse(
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

	public static MemberProfileResponse from(MemberProfile profile) {
		return new MemberProfileResponse(
				profile.id(),
				profile.organizationId(),
				profile.memberCode(),
				profile.checkInIdentity(),
				profile.fullName(),
				profile.email(),
				profile.phoneNumber(),
				profile.status(),
				profile.createdAt(),
				profile.updatedAt());
	}

}

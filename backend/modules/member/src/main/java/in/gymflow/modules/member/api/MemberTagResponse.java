package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.UUID;

import in.gymflow.modules.member.domain.MemberTag;

public record MemberTagResponse(
		UUID id,
		String name,
		Instant archivedAt,
		Instant createdAt,
		Instant updatedAt) {

	public static MemberTagResponse from(MemberTag tag) {
		return new MemberTagResponse(
				tag.getId(),
				tag.getName(),
				tag.getArchivedAt(),
				tag.getCreatedAt(),
				tag.getUpdatedAt());
	}

}

package in.gymflow.modules.member.api;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AssignMemberTagRequest(
		@NotNull UUID tagId) {
}

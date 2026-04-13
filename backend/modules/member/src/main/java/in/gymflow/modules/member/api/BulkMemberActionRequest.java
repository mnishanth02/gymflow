package in.gymflow.modules.member.api;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import in.gymflow.modules.member.domain.BulkMemberActionType;

public record BulkMemberActionRequest(
		@NotEmpty @Size(max = 100) List<UUID> memberIds,
		@NotNull BulkMemberActionType action,
		@NotNull UUID tagId) {
}

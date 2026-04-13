package in.gymflow.modules.member.api;

import in.gymflow.modules.member.domain.BulkMemberActionType;

public record BulkMemberActionResponse(
		BulkMemberActionType action,
		int requestedCount,
		int affectedCount) {
}

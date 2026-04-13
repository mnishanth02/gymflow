package in.gymflow.modules.member.application;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.domain.BulkMemberActionType;

public record BulkMemberActionCommand(
		List<UUID> memberIds,
		BulkMemberActionType action,
		UUID tagId) {

	public static BulkMemberActionCommand create(List<UUID> memberIds, BulkMemberActionType action, UUID tagId) {
		if (memberIds == null || memberIds.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one memberId is required");
		}
		if (memberIds.stream().anyMatch(Objects::isNull)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "memberIds cannot contain null values");
		}
		List<UUID> distinctMemberIds = memberIds.stream()
			.distinct()
			.toList();
		if (distinctMemberIds.size() > 100) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No more than 100 memberIds are allowed per request");
		}
		if (action == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bulk action is required");
		}
		if (tagId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tagId is required for member bulk tag actions");
		}
		return new BulkMemberActionCommand(distinctMemberIds, action, tagId);
	}

	public String requestHash() {
		String canonicalRequest = this.action.name()
				+ "|"
				+ this.tagId
				+ "|"
				+ this.memberIds.stream()
					.sorted()
					.map(UUID::toString)
					.reduce((left, right) -> left + "," + right)
					.orElse("");
		return InitiateMemberImportService.computeSha256(canonicalRequest.getBytes(StandardCharsets.UTF_8));
	}

}

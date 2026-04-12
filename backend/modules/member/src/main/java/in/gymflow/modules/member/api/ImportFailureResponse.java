package in.gymflow.modules.member.api;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ImportFailureResponse(
		UUID importId,
		List<FailureRowResponse> failures,
		PageInfoResponse pageInfo) {

	public record FailureRowResponse(int row, Map<String, String> maskedData, List<FailureErrorResponse> errors) {
	}

	public record FailureErrorResponse(String field, String errorCode, String detail) {
	}

	public record PageInfoResponse(boolean hasNextPage, String endCursor) {
	}

}

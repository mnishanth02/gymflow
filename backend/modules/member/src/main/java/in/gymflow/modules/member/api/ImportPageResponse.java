package in.gymflow.modules.member.api;

import java.util.List;

public record ImportPageResponse(
		List<ImportSessionSummaryResponse> imports,
		PageInfoResponse pageInfo) {

	public record PageInfoResponse(boolean hasNextPage, String endCursor) {
	}

}

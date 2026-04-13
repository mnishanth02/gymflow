package in.gymflow.modules.member.application;

import java.util.List;

public record MemberSearchPage(
		List<MemberSummary> members,
		PageInfo pageInfo) {

	public record PageInfo(
			boolean hasNextPage,
			String endCursor) {
	}

}

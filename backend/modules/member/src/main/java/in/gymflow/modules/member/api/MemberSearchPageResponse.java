package in.gymflow.modules.member.api;

import java.util.List;

import in.gymflow.modules.member.application.MemberSearchPage;

public record MemberSearchPageResponse(
		List<MemberSummaryResponse> members,
		PageInfoResponse pageInfo) {

	public static MemberSearchPageResponse from(MemberSearchPage page) {
		return new MemberSearchPageResponse(
				page.members().stream()
					.map(MemberSummaryResponse::from)
					.toList(),
				new PageInfoResponse(page.pageInfo().hasNextPage(), page.pageInfo().endCursor()));
	}

	public record PageInfoResponse(
			boolean hasNextPage,
			String endCursor) {
	}

}

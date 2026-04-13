package in.gymflow.modules.member.infra;

import java.util.List;
import java.util.UUID;

import in.gymflow.modules.member.application.MemberSearchCriteria;
import in.gymflow.modules.member.domain.Member;

public interface MemberSearchRepository {

	SearchResultPage search(UUID organizationId, MemberSearchCriteria criteria);

	record SearchResultPage(
			List<Member> members,
			boolean hasNextPage,
			String endCursor) {
	}

}

package in.gymflow.modules.member.infra;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import in.gymflow.modules.member.application.MemberSearchCriteria;
import in.gymflow.modules.member.domain.Member;

@Repository
public class JpaMemberSearchRepository implements MemberSearchRepository {

	private final EntityManager entityManager;

	public JpaMemberSearchRepository(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	public SearchResultPage search(UUID organizationId, MemberSearchCriteria criteria) {
		StringBuilder queryBuilder = new StringBuilder("""
				select member
				from Member member
				where member.organizationId = :organizationId
				""");

		if (criteria.escapedQuery() != null) {
			queryBuilder.append("""
					 and (
						lower(member.fullName) like lower(concat('%', :query, '%')) escape '\\'
						or (member.email is not null
							and lower(member.email) like lower(concat('%', :query, '%')) escape '\\')
						or lower(member.memberCode) like lower(concat('%', :query, '%')) escape '\\'
				""");
			if (criteria.phoneQuery() != null) {
				queryBuilder.append("""
						or member.phoneNumber like concat('%', :phoneQuery, '%')
				""");
			}
			queryBuilder.append("""
					 )
					""");
		}

		if (!criteria.statuses().isEmpty()) {
			queryBuilder.append("""
					 and member.status in :statuses
					""");
		}
		if (criteria.createdFrom() != null) {
			queryBuilder.append("""
					 and member.createdAt >= :createdFrom
					""");
		}
		if (criteria.createdTo() != null) {
			queryBuilder.append("""
					 and member.createdAt < :createdTo
					""");
		}
		if (!criteria.tagIds().isEmpty()) {
			queryBuilder.append("""
					 and exists (
						select assignment.id
						from MemberTagAssignment assignment
						where assignment.organizationId = :organizationId
						  and assignment.member.id = member.id
						  and assignment.tag.id in :tagIds
					 )
					""");
		}
		if (criteria.after() != null) {
			queryBuilder.append("""
					 and (
						member.createdAt < :afterCreatedAt
						or (member.createdAt = :afterCreatedAt and member.id < :afterId)
					 )
					""");
		}

		queryBuilder.append("""
				order by member.createdAt desc, member.id desc
				""");

		var query = this.entityManager.createQuery(queryBuilder.toString(), Member.class)
			.setParameter("organizationId", organizationId)
			.setMaxResults(criteria.limit() + 1);

		if (criteria.escapedQuery() != null) {
			query.setParameter("query", criteria.escapedQuery());
			if (criteria.phoneQuery() != null) {
				query.setParameter("phoneQuery", criteria.phoneQuery());
			}
		}
		if (!criteria.statuses().isEmpty()) {
			query.setParameter("statuses", criteria.statuses());
		}
		if (criteria.createdFrom() != null) {
			query.setParameter("createdFrom", criteria.createdFrom());
		}
		if (criteria.createdTo() != null) {
			query.setParameter("createdTo", criteria.createdTo());
		}
		if (!criteria.tagIds().isEmpty()) {
			query.setParameter("tagIds", criteria.tagIds());
		}
		if (criteria.after() != null) {
			query.setParameter("afterCreatedAt", criteria.after().createdAt());
			query.setParameter("afterId", criteria.after().id());
		}

		List<Member> results = query.getResultList();
		boolean hasNextPage = results.size() > criteria.limit();
		List<Member> page = hasNextPage ? results.subList(0, criteria.limit()) : results;
		String endCursor = null;
		if (hasNextPage && !page.isEmpty()) {
			Member lastMember = page.getLast();
			endCursor = MemberSearchCriteria.encodeCursor(lastMember.getCreatedAt(), lastMember.getId());
		}

		return new SearchResultPage(page, hasNextPage, endCursor);
	}

}

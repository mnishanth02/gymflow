package in.gymflow.modules.member.infra;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.gymflow.modules.member.domain.MemberBulkAction;

public interface MemberBulkActionRepository extends JpaRepository<MemberBulkAction, UUID> {

	Optional<MemberBulkAction> findByOrganizationIdAndIdempotencyKey(UUID organizationId, UUID idempotencyKey);

	@Modifying
	@Query(value = """
			insert into member_bulk_actions (
				id,
				organization_id,
				idempotency_key,
				request_hash,
				action_type,
				tag_id,
				requested_count,
				affected_count,
				executed_by,
				created_at,
				updated_at
			)
			values (
				:id,
				:organizationId,
				:idempotencyKey,
				:requestHash,
				cast(:actionType as varchar),
				:tagId,
				:requestedCount,
				:affectedCount,
				:executedBy,
				now(),
				now()
			)
			on conflict (organization_id, idempotency_key) do nothing
			""", nativeQuery = true)
	int insertIgnore(
			@Param("id") UUID id,
			@Param("organizationId") UUID organizationId,
			@Param("idempotencyKey") UUID idempotencyKey,
			@Param("requestHash") String requestHash,
			@Param("actionType") String actionType,
			@Param("tagId") UUID tagId,
			@Param("requestedCount") int requestedCount,
			@Param("affectedCount") int affectedCount,
			@Param("executedBy") UUID executedBy);

	@Modifying
	@Query("""
			update MemberBulkAction action
			set action.affectedCount = :affectedCount,
				action.updatedAt = current_timestamp
			where action.id = :id
			  and action.organizationId = :organizationId
			""")
	int updateAffectedCount(
			@Param("id") UUID id,
			@Param("organizationId") UUID organizationId,
			@Param("affectedCount") int affectedCount);
}

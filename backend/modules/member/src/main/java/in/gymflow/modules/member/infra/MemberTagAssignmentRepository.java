package in.gymflow.modules.member.infra;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.gymflow.modules.member.domain.MemberTagAssignment;

public interface MemberTagAssignmentRepository extends JpaRepository<MemberTagAssignment, UUID> {

	Optional<MemberTagAssignment> findByOrganizationIdAndMember_IdAndTag_Id(UUID organizationId, UUID memberId, UUID tagId);

	@Query("""
			select assignment
			from MemberTagAssignment assignment
			join fetch assignment.tag tag
			where assignment.organizationId = :organizationId
				and assignment.member.id in :memberIds
			order by lower(tag.name), assignment.id
			""")
	List<MemberTagAssignment> findAllWithTagByOrganizationIdAndMemberIds(
			@Param("organizationId") UUID organizationId,
			@Param("memberIds") Collection<UUID> memberIds);

	@Query("""
			select assignment
			from MemberTagAssignment assignment
			join fetch assignment.member member
			where assignment.organizationId = :organizationId
				and member.id in :memberIds
				and assignment.tag.id = :tagId
			""")
	List<MemberTagAssignment> findAllByOrganizationIdAndMemberIdsAndTagId(
			@Param("organizationId") UUID organizationId,
			@Param("memberIds") Collection<UUID> memberIds,
			@Param("tagId") UUID tagId);

	@Modifying
	@Query(value = """
			insert into member_tag_assignments (id, organization_id, member_id, tag_id, created_at, updated_at)
			values (:id, :organizationId, :memberId, :tagId, now(), now())
			on conflict (member_id, tag_id) do nothing
			""", nativeQuery = true)
	int insertIgnore(
			@Param("id") UUID id,
			@Param("organizationId") UUID organizationId,
			@Param("memberId") UUID memberId,
			@Param("tagId") UUID tagId);

	@Modifying
	@Query("""
			delete
			from MemberTagAssignment assignment
			where assignment.organizationId = :organizationId
				and assignment.member.id in :memberIds
				and assignment.tag.id = :tagId
			""")
	int deleteByOrganizationIdAndMemberIdsAndTagId(
			@Param("organizationId") UUID organizationId,
			@Param("memberIds") Collection<UUID> memberIds,
			@Param("tagId") UUID tagId);
}

package in.gymflow.modules.member.infra;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.gymflow.modules.member.domain.MemberTag;

public interface MemberTagRepository extends JpaRepository<MemberTag, UUID> {

	Optional<MemberTag> findByIdAndOrganizationId(UUID id, UUID organizationId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select tag
			from MemberTag tag
			where tag.id = :id
			  and tag.organizationId = :organizationId
			""")
	Optional<MemberTag> findByIdAndOrganizationIdForUpdate(@Param("id") UUID id, @Param("organizationId") UUID organizationId);

	List<MemberTag> findAllByOrganizationIdOrderByNameAsc(UUID organizationId);

	List<MemberTag> findAllByOrganizationIdAndArchivedAtIsNullOrderByNameAsc(UUID organizationId);

	@Query("""
			select count(tag) > 0
			from MemberTag tag
			where tag.organizationId = :organizationId
				and lower(tag.name) = lower(:name)
			""")
	boolean existsByOrganizationIdAndNameIgnoreCase(@Param("organizationId") UUID organizationId, @Param("name") String name);

	@Query("""
			select count(tag) > 0
			from MemberTag tag
			where tag.organizationId = :organizationId
				and lower(tag.name) = lower(:name)
				and tag.id <> :tagId
			""")
	boolean existsByOrganizationIdAndNameIgnoreCaseAndIdNot(
			@Param("organizationId") UUID organizationId,
			@Param("name") String name,
			@Param("tagId") UUID tagId);

	long countByOrganizationIdAndIdIn(UUID organizationId, Collection<UUID> ids);
}

package in.gymflow.modules.member.infra;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.gymflow.modules.member.domain.MemberSearchPreset;

public interface MemberSearchPresetRepository extends JpaRepository<MemberSearchPreset, UUID> {

	List<MemberSearchPreset> findAllByOrganizationIdAndUserAccountIdOrderByNameAsc(UUID organizationId, UUID userAccountId);

	Optional<MemberSearchPreset> findByIdAndOrganizationIdAndUserAccountId(UUID id, UUID organizationId, UUID userAccountId);

	@Query("""
			select count(preset) > 0
			from MemberSearchPreset preset
			where preset.organizationId = :organizationId
				and preset.userAccountId = :userAccountId
				and lower(preset.name) = lower(:name)
			""")
	boolean existsByScopeAndNameIgnoreCase(
			@Param("organizationId") UUID organizationId,
			@Param("userAccountId") UUID userAccountId,
			@Param("name") String name);

	@Query("""
			select count(preset) > 0
			from MemberSearchPreset preset
			where preset.organizationId = :organizationId
				and preset.userAccountId = :userAccountId
				and lower(preset.name) = lower(:name)
				and preset.id <> :presetId
			""")
	boolean existsByScopeAndNameIgnoreCaseAndIdNot(
			@Param("organizationId") UUID organizationId,
			@Param("userAccountId") UUID userAccountId,
			@Param("name") String name,
			@Param("presetId") UUID presetId);
}

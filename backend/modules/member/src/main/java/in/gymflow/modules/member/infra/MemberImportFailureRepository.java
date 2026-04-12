package in.gymflow.modules.member.infra;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;

import in.gymflow.modules.member.domain.MemberImportFailure;

public interface MemberImportFailureRepository extends JpaRepository<MemberImportFailure, UUID> {

	@Query("""
			select failure
			from MemberImportFailure failure
			where failure.importSessionId = :importSessionId
			order by failure.rowNumber asc, failure.id asc
			""")
	List<MemberImportFailure> findByImportSessionIdOrderByRowNumberAscIdAsc(
			@Param("importSessionId") UUID importSessionId);

	@Query("""
			select failure
			from MemberImportFailure failure
			where failure.importSessionId = :importSessionId
			order by failure.rowNumber asc, failure.id asc
			""")
	List<MemberImportFailure> findByImportSessionIdOrderByRowNumberAscIdAsc(
			@Param("importSessionId") UUID importSessionId, Pageable pageable);

	long countByImportSessionId(UUID importSessionId);

}

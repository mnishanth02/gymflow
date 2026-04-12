package in.gymflow.modules.member.infra;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import in.gymflow.modules.member.domain.ImportStatus;
import in.gymflow.modules.member.domain.MemberImportSession;

public interface MemberImportSessionRepository extends JpaRepository<MemberImportSession, UUID> {

	Optional<MemberImportSession> findByOrganizationIdAndIdempotencyKey(UUID organizationId, UUID idempotencyKey);

	Optional<MemberImportSession> findByIdAndOrganizationId(UUID id, UUID organizationId);

	@Query(value = """
			select session
			from MemberImportSession session
			where session.organizationId = :organizationId
			order by session.createdAt desc, session.id desc
			""")
	List<MemberImportSession> findByOrganizationIdOrderByCreatedAtDescIdDesc(
			@Param("organizationId") UUID organizationId);

	@Query(value = """
			select session
			from MemberImportSession session
			where session.organizationId = :organizationId
			order by session.createdAt desc, session.id desc
			""")
	List<MemberImportSession> findByOrganizationIdOrderByCreatedAtDescIdDesc(
			@Param("organizationId") UUID organizationId, Pageable pageable);

	@Query(value = """
			select session
			from MemberImportSession session
			where session.organizationId = :organizationId
				and session.status = :status
			order by session.createdAt desc, session.id desc
			""")
	List<MemberImportSession> findByOrganizationIdAndStatusOrderByCreatedAtDescIdDesc(
			@Param("organizationId") UUID organizationId,
			@Param("status") ImportStatus status);

	@Query(value = """
			select session
			from MemberImportSession session
			where session.organizationId = :organizationId
				and session.status = :status
			order by session.createdAt desc, session.id desc
			""")
	List<MemberImportSession> findByOrganizationIdAndStatusOrderByCreatedAtDescIdDesc(
			@Param("organizationId") UUID organizationId,
			@Param("status") ImportStatus status,
			Pageable pageable);

	@Transactional
	@Modifying
	@Query(value = """
			update member_import_sessions
			set succeeded_rows = succeeded_rows + :succeeded,
				failed_rows = failed_rows + :failed,
				skipped_rows = skipped_rows + :skipped,
				processed_rows = processed_rows + :processed,
				updated_at = now()
			where id = :sessionId
			""", nativeQuery = true)
	void incrementCounters(
			@Param("sessionId") UUID sessionId,
			@Param("succeeded") int succeeded,
			@Param("failed") int failed,
			@Param("skipped") int skipped,
			@Param("processed") int processed);

	@Transactional
	@Modifying
	@Query(value = """
			update member_import_sessions
			set status = :status,
				error_message = :errorMessage,
				completed_at = :completedAt,
				updated_at = now()
			where id = :sessionId
			""", nativeQuery = true)
	void updateTerminalStatus(
			@Param("sessionId") UUID sessionId,
			@Param("status") String status,
			@Param("errorMessage") String errorMessage,
			@Param("completedAt") Instant completedAt);

	@Transactional
	@Modifying
	@Query(value = """
			update member_import_sessions
			set status = 'PROCESSING',
				updated_at = now()
			where id = :sessionId
			""", nativeQuery = true)
	void markProcessing(@Param("sessionId") UUID sessionId);

}

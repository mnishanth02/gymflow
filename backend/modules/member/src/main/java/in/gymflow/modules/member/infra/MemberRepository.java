package in.gymflow.modules.member.infra;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import in.gymflow.modules.member.domain.Member;

public interface MemberRepository extends JpaRepository<Member, UUID> {

	boolean existsByOrganizationIdAndEmailIgnoreCase(UUID organizationId, String email);

	boolean existsByOrganizationIdAndPhoneNumber(UUID organizationId, String phoneNumber);

	boolean existsByOrganizationIdAndMemberCode(UUID organizationId, String memberCode);

	List<Member> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

	Optional<Member> findByIdAndOrganizationId(UUID id, UUID organizationId);

	@Query("""
			select member
			from Member member
			where member.organizationId = :organizationId
				and (
					lower(member.fullName) like lower(concat('%', :query, '%')) escape '\\'
					or lower(coalesce(member.email, '')) like lower(concat('%', :query, '%')) escape '\\'
					or lower(member.memberCode) like lower(concat('%', :query, '%')) escape '\\'
					or (:phoneQuery is not null and member.phoneNumber like concat('%', :phoneQuery, '%'))
				)
			order by member.createdAt desc
			""")
	List<Member> searchByOrganizationId(UUID organizationId, String query, String phoneQuery);

}

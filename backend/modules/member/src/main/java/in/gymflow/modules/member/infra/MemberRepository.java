package in.gymflow.modules.member.infra;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.gymflow.modules.member.domain.Member;

public interface MemberRepository extends JpaRepository<Member, UUID> {

	boolean existsByOrganizationIdAndEmailIgnoreCase(UUID organizationId, String email);

	boolean existsByOrganizationIdAndEmailIgnoreCaseAndIdNot(UUID organizationId, String email, UUID id);

	boolean existsByOrganizationIdAndMemberCode(UUID organizationId, String memberCode);

	@Query(value = """
			select exists(
				select 1
				from members member
				where member.organization_id = :organizationId
				  and case
						when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^091\\d{10}$'
							then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 4)
						when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^0\\d{10}$'
							then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 2)
						when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^91\\d{10}$'
							then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 3)
						else case
								when left(coalesce(member.phone_number, ''), 1) = '+'
									then '+' || regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g')
								else regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g')
							end
					  end = :comparablePhoneNumber
			)
			""", nativeQuery = true)
	boolean existsByOrganizationIdAndComparablePhoneNumber(
			@Param("organizationId") UUID organizationId,
			@Param("comparablePhoneNumber") String comparablePhoneNumber);

	@Query(value = """
			select exists(
				select 1
				from members member
				where member.organization_id = :organizationId
				  and member.id <> :memberId
				  and case
						when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^091\\d{10}$'
							then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 4)
						when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^0\\d{10}$'
							then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 2)
						when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^91\\d{10}$'
							then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 3)
						else case
								when left(coalesce(member.phone_number, ''), 1) = '+'
									then '+' || regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g')
								else regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g')
							end
					  end = :comparablePhoneNumber
			)
			""", nativeQuery = true)
	boolean existsByOrganizationIdAndComparablePhoneNumberAndIdNot(
			@Param("organizationId") UUID organizationId,
			@Param("comparablePhoneNumber") String comparablePhoneNumber,
			@Param("memberId") UUID memberId);

	List<Member> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

	List<Member> findAllByOrganizationIdAndIdIn(UUID organizationId, java.util.Collection<UUID> ids);

	Optional<Member> findByIdAndOrganizationId(UUID id, UUID organizationId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select member
			from Member member
			where member.id = :id
				and member.organizationId = :organizationId
			""")
	Optional<Member> findByIdAndOrganizationIdForUpdate(@Param("id") UUID id, @Param("organizationId") UUID organizationId);

	@Query("""
			select member
			from Member member
			where member.organizationId = :organizationId
				and (
					lower(member.fullName) like lower(concat('%', :query, '%')) escape '\\'
					or lower(coalesce(member.email, '')) like lower(concat('%', :query, '%')) escape '\\'
					or lower(member.memberCode) like lower(concat('%', :query, '%')) escape '\\'
					or (cast(:phoneQuery as string) is not null and member.phoneNumber like concat('%', cast(:phoneQuery as string), '%'))
				)
			order by member.createdAt desc
			""")
	List<Member> searchByOrganizationId(@Param("organizationId") UUID organizationId, @Param("query") String query, @Param("phoneQuery") String phoneQuery);

	@Query("select lower(member.email) from Member member where member.organizationId = :organizationId and member.email is not null")
	List<String> findAllEmailsByOrganizationId(@Param("organizationId") UUID organizationId);

	@Query(value = """
			select case
				when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^091\\d{10}$'
					then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 4)
				when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^0\\d{10}$'
					then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 2)
				when regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') ~ '^91\\d{10}$'
					then substring(regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g') from 3)
				else case
						when left(coalesce(member.phone_number, ''), 1) = '+'
							then '+' || regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g')
						else regexp_replace(coalesce(member.phone_number, ''), '\\D', '', 'g')
					end
			end
			from members member
			where member.organization_id = :organizationId
			""", nativeQuery = true)
	List<String> findAllComparablePhonesByOrganizationId(@Param("organizationId") UUID organizationId);

	@Query("select member.memberCode from Member member where member.organizationId = :organizationId")
	List<String> findAllMemberCodesByOrganizationId(@Param("organizationId") UUID organizationId);

}

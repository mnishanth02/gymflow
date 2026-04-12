package in.gymflow.modules.member.application;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BulkCreateMemberHelperTests {

	@Mock
	private MemberRepository memberRepository;

	private BulkCreateMemberHelper bulkCreateMemberHelper;

	@BeforeEach
	void setUp() {
		this.bulkCreateMemberHelper = new BulkCreateMemberHelper(this.memberRepository);
	}

	@Test
	void createsMemberWithExplicitValues() {
		UUID orgId = UUID.randomUUID();
		UUID importSessionId = UUID.randomUUID();

		Member member = this.bulkCreateMemberHelper.createMember(
				orgId, "Rahul Sharma", "rahul@example.com", "+919876543210",
				MemberStatus.ACTIVE, "MBR-CUSTOM01", importSessionId, new HashSet<>());

		assertThat(member.getId()).isNotNull();
		assertThat(member.getOrganizationId()).isEqualTo(orgId);
		assertThat(member.getFullName()).isEqualTo("Rahul Sharma");
		assertThat(member.getEmail()).isEqualTo("rahul@example.com");
		assertThat(member.getPhoneNumber()).isEqualTo("+919876543210");
		assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
		assertThat(member.getMemberCode()).isEqualTo("MBR-CUSTOM01");
		assertThat(member.getCheckInIdentity()).isNotNull();
		assertThat(member.getProfilePhotoObjectKey()).isNull();
		assertThat(member.getImportSessionId()).isEqualTo(importSessionId);
	}

	@Test
	void generatesMemberCodeWhenNotProvided() {
		UUID orgId = UUID.randomUUID();
		when(this.memberRepository.existsByOrganizationIdAndMemberCode(eq(orgId), any()))
			.thenReturn(false);

		Member member = this.bulkCreateMemberHelper.createMember(
				orgId, "Rahul", null, "+919876543210",
				null, null, UUID.randomUUID(), new HashSet<>());

		assertThat(member.getMemberCode()).startsWith("MBR-");
		assertThat(member.getMemberCode()).hasSize(12);
	}

	@Test
	void defaultsToActiveStatus() {
		Member member = this.bulkCreateMemberHelper.createMember(
				UUID.randomUUID(), "Rahul", null, "+919876543210",
				null, "MBR-TEST01", UUID.randomUUID(), new HashSet<>());

		assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
	}

	@Test
	void setsNullProfilePhotoObjectKey() {
		Member member = this.bulkCreateMemberHelper.createMember(
				UUID.randomUUID(), "Rahul", null, "+919876543210",
				MemberStatus.ACTIVE, "MBR-TEST01", UUID.randomUUID(), new HashSet<>());

		assertThat(member.getProfilePhotoObjectKey()).isNull();
	}

	@Test
	void generatedCodeAddedToExistingCodesSet() {
		UUID orgId = UUID.randomUUID();
		Set<String> existingCodes = new HashSet<>();
		when(this.memberRepository.existsByOrganizationIdAndMemberCode(eq(orgId), any()))
			.thenReturn(false);

		this.bulkCreateMemberHelper.createMember(
				orgId, "Rahul", null, "+919876543210",
				null, null, UUID.randomUUID(), existingCodes);

		assertThat(existingCodes).hasSize(1);
	}

	@Test
	void setsNullEmailWhenNotProvided() {
		Member member = this.bulkCreateMemberHelper.createMember(
				UUID.randomUUID(), "Rahul", null, "+919876543210",
				MemberStatus.ACTIVE, "MBR-TEST01", UUID.randomUUID(), new HashSet<>());

		assertThat(member.getEmail()).isNull();
	}

}

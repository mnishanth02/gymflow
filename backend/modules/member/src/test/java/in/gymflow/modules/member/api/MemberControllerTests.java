package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import in.gymflow.modules.member.application.CreateMemberService;
import in.gymflow.modules.member.application.GetMemberProfileService;
import in.gymflow.modules.member.application.ListMembersService;
import in.gymflow.modules.member.application.MemberProfile;
import in.gymflow.modules.member.application.MemberSummary;
import in.gymflow.modules.member.domain.MemberStatus;

@ExtendWith(MockitoExtension.class)
class MemberControllerTests {

	@Mock
	private CreateMemberService createMemberService;

	@Mock
	private ListMembersService listMembersService;

	@Mock
	private GetMemberProfileService getMemberProfileService;

	private MemberController memberController;

	private Validator validator;

	@BeforeEach
	void setUp() {
		this.memberController = new MemberController(
				this.createMemberService,
				this.listMembersService,
				this.getMemberProfileService);
		this.validator = Validation.buildDefaultValidatorFactory().getValidator();
	}

	@AfterEach
	void tearDown() {
		RequestContextHolder.resetRequestAttributes();
	}

	@Test
	void createsMemberAndReturnsCreatedResponse() {
		UUID memberId = UUID.fromString("8b2367b2-9202-4c1b-bb7d-77a36d8f64df");
		UUID organizationId = UUID.fromString("11111111-1111-1111-1111-111111111111");
		Instant createdAt = Instant.parse("2026-04-12T09:30:00Z");
		Instant updatedAt = Instant.parse("2026-04-12T09:30:00Z");
		RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest("POST", "/api/v1/members")));

		when(this.createMemberService.handle(any())).thenReturn(new MemberProfile(
				memberId,
				organizationId,
				"MBR-1A2B3C4D",
				"7b9f6f5d-ec0b-44ad-9861-4b2f5f1fdf99",
				"Jane Doe",
				"jane@example.com",
				"+919876543210",
				MemberStatus.ACTIVE,
				createdAt,
				updatedAt));

		var response = this.memberController.createMember(new CreateMemberRequest(
				"Jane Doe",
				"jane@example.com",
				"+91 98765 43210"));

		assertThat(response.getStatusCode().value()).isEqualTo(201);
		assertThat(response.getHeaders().getLocation()).hasToString("http://localhost/api/v1/members/" + memberId);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().id()).isEqualTo(memberId);
		assertThat(response.getBody().memberCode()).isEqualTo("MBR-1A2B3C4D");
		assertThat(response.getBody().status()).isEqualTo(MemberStatus.ACTIVE);
	}

	@Test
	void listsMembersForTheCurrentQuery() {
		UUID memberId = UUID.fromString("8b2367b2-9202-4c1b-bb7d-77a36d8f64df");
		Instant createdAt = Instant.parse("2026-04-12T09:30:00Z");
		when(this.listMembersService.handle(eq("jane"))).thenReturn(List.of(new MemberSummary(
				memberId,
				"MBR-1A2B3C4D",
				"Jane Doe",
				"jane@example.com",
				"+919876543210",
				MemberStatus.ACTIVE,
				createdAt)));

		List<MemberSummaryResponse> response = this.memberController.listMembers("jane");

		assertThat(response).hasSize(1);
		assertThat(response.getFirst().id()).isEqualTo(memberId);
		assertThat(response.getFirst().fullName()).isEqualTo("Jane Doe");
		assertThat(response.getFirst().status()).isEqualTo(MemberStatus.ACTIVE);
	}

	@Test
	void validatesCreateMemberRequestConstraints() {
		CreateMemberRequest request = new CreateMemberRequest("", "not-an-email", "");

		Set<String> invalidFields = this.validator.validate(request)
			.stream()
			.map(violation -> violation.getPropertyPath().toString())
			.collect(java.util.stream.Collectors.toSet());

		assertThat(invalidFields).containsExactlyInAnyOrder("fullName", "email", "phoneNumber");
	}

}

package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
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
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.application.CreateMemberService;
import in.gymflow.modules.member.application.GetMemberProfileService;
import in.gymflow.modules.member.application.GetMemberQrCodeService;
import in.gymflow.modules.member.application.ListMembersService;
import in.gymflow.modules.member.application.MemberProfile;
import in.gymflow.modules.member.application.MemberSummary;
import in.gymflow.modules.member.application.ReplaceMemberPhotoService;
import in.gymflow.modules.member.application.UpdateMemberService;
import in.gymflow.modules.member.domain.MemberStatus;

@ExtendWith(MockitoExtension.class)
class MemberControllerTests {

	@Mock
	private CreateMemberService createMemberService;

	@Mock
	private ListMembersService listMembersService;

	@Mock
	private GetMemberProfileService getMemberProfileService;

	@Mock
	private UpdateMemberService updateMemberService;

	@Mock
	private ReplaceMemberPhotoService replaceMemberPhotoService;

	@Mock
	private GetMemberQrCodeService getMemberQrCodeService;

	private MemberController memberController;

	private Validator validator;

	@BeforeEach
	void setUp() {
		this.memberController = new MemberController(
				this.createMemberService,
				this.listMembersService,
				this.getMemberProfileService,
				this.updateMemberService,
				this.replaceMemberPhotoService,
				this.getMemberQrCodeService);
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
				"Jane Doe",
				"jane@example.com",
				"+919876543210",
				MemberStatus.ACTIVE,
				createdAt,
				updatedAt));

		var response = this.memberController.createMember(
				new CreateMemberProfileRequest("Jane Doe", "jane@example.com", "+91 98765 43210"),
				new MockMultipartFile("photo", "member.png", "image/png", new byte[] {1, 2, 3}));

		assertThat(response.getStatusCode().value()).isEqualTo(201);
		assertThat(response.getHeaders().getLocation()).hasToString("http://localhost/api/v1/members/" + memberId);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().id()).isEqualTo(memberId);
		assertThat(response.getBody().organizationId()).isEqualTo(organizationId);
		assertThat(response.getBody().memberCode()).isEqualTo("MBR-1A2B3C4D");
		assertThat(response.getBody().status()).isEqualTo(MemberStatus.ACTIVE);
		verify(this.createMemberService).handle(any());
	}

	@Test
	void rejectsMissingProfilePhoto() {
		assertThatThrownBy(() -> this.memberController.createMember(
				new CreateMemberProfileRequest("Jane Doe", "jane@example.com", "+91 98765 43210"),
				new MockMultipartFile("photo", "member.png", "image/png", new byte[0])))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void patchesMemberProfile() {
		UUID memberId = UUID.randomUUID();
		UUID organizationId = UUID.randomUUID();
		Instant now = Instant.parse("2026-04-12T09:30:00Z");
		UpdateMemberRequest request = new UpdateMemberRequest();
		request.setEmail(null);

		when(this.updateMemberService.handle(eq(memberId), any())).thenReturn(new MemberProfile(
				memberId,
				organizationId,
				"MBR-1A2B3C4D",
				"Jane Doe",
				null,
				"+919876543210",
				MemberStatus.ACTIVE,
				now,
				now));

		MemberProfileResponse response = this.memberController.updateMember(memberId, request);

		assertThat(response.email()).isNull();
		verify(this.updateMemberService).handle(eq(memberId), any());
	}

	@Test
	void replacesMemberPhoto() {
		UUID memberId = UUID.randomUUID();

		var response = this.memberController.replaceMemberPhoto(
				memberId,
				new MockMultipartFile("photo", "member.png", "image/png", new byte[] {1, 2, 3}));

		assertThat(response.getStatusCode().value()).isEqualTo(204);
		verify(this.replaceMemberPhotoService).handle(eq(memberId), any());
	}

	@Test
	void returnsQrPngResponse() {
		UUID memberId = UUID.randomUUID();
		byte[] qrBytes = new byte[] {1, 2, 3, 4};
		when(this.getMemberQrCodeService.handle(memberId)).thenReturn(qrBytes);

		var response = this.memberController.getMemberQrCode(memberId);

		assertThat(response.getStatusCode().value()).isEqualTo(200);
		assertThat(response.getHeaders().getCacheControl()).contains("no-store");
		assertThat(response.getHeaders().getContentType()).hasToString("image/png");
		assertThat(response.getBody()).isEqualTo(qrBytes);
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
	void validatesCreateMemberProfileRequestConstraints() {
		CreateMemberProfileRequest request = new CreateMemberProfileRequest("", "not-an-email", "");

		Set<String> invalidFields = this.validator.validate(request)
			.stream()
			.map(violation -> violation.getPropertyPath().toString())
			.collect(java.util.stream.Collectors.toSet());

		assertThat(invalidFields).containsExactlyInAnyOrder("fullName", "email", "phoneNumber");
	}

}

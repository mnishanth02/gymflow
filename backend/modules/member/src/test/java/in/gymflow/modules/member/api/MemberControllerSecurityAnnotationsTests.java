package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

class MemberControllerSecurityAnnotationsTests {

	@Test
	void memberEndpointsExposeMethodSecurityHooks() throws NoSuchMethodException {
		assertThat(preAuthorizeValue(MemberController.class, "createMember", CreateMemberProfileRequest.class, MultipartFile.class))
			.isEqualTo("@memberAuthorization.canCreateMembers()");
		assertThat(preAuthorizeValue(MemberController.class, "listMembers", String.class, List.class, Instant.class, Instant.class, List.class, Integer.class,
				String.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberController.class, "getMember", UUID.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberController.class, "updateMember", UUID.class, UpdateMemberRequest.class))
			.isEqualTo("@memberAuthorization.canUpdateMembers()");
		assertThat(preAuthorizeValue(MemberController.class, "replaceMemberPhoto", UUID.class, MultipartFile.class))
			.isEqualTo("@memberAuthorization.canUpdateMembers()");
		assertThat(preAuthorizeValue(MemberController.class, "getMemberQrCode", UUID.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberController.class, "bulkMemberAction", BulkMemberActionRequest.class, UUID.class))
			.isEqualTo("@memberAuthorization.canManageMemberTags()");
	}

	@Test
	void memberTagEndpointsExposeMethodSecurityHooks() throws NoSuchMethodException {
		assertThat(preAuthorizeValue(MemberTagController.class, "listMemberTags", boolean.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberTagController.class, "createMemberTag", CreateMemberTagRequest.class))
			.isEqualTo("@memberAuthorization.canManageMemberTags()");
		assertThat(preAuthorizeValue(MemberTagController.class, "updateMemberTag", UUID.class, UpdateMemberTagRequest.class))
			.isEqualTo("@memberAuthorization.canManageMemberTags()");
		assertThat(preAuthorizeValue(MemberTagController.class, "assignMemberTag", UUID.class, AssignMemberTagRequest.class))
			.isEqualTo("@memberAuthorization.canManageMemberTags()");
		assertThat(preAuthorizeValue(MemberTagController.class, "removeMemberTag", UUID.class, UUID.class))
			.isEqualTo("@memberAuthorization.canManageMemberTags()");
	}

	@Test
	void memberSearchPresetEndpointsExposeMethodSecurityHooks() throws NoSuchMethodException {
		assertThat(preAuthorizeValue(MemberSearchPresetController.class, "listPresets"))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberSearchPresetController.class, "createPreset", CreateMemberSearchPresetRequest.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberSearchPresetController.class, "updatePreset", UUID.class, UpdateMemberSearchPresetRequest.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue(MemberSearchPresetController.class, "deletePreset", UUID.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
	}

	private String preAuthorizeValue(Class<?> controllerClass, String methodName, Class<?>... parameterTypes)
			throws NoSuchMethodException {
		Method method = controllerClass.getMethod(methodName, parameterTypes);
		PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
		assertThat(preAuthorize).isNotNull();
		return preAuthorize.value();
	}

}

package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

class MemberControllerSecurityAnnotationsTests {

	@Test
	void memberEndpointsExposeMethodSecurityHooks() throws NoSuchMethodException {
		assertThat(preAuthorizeValue("createMember", CreateMemberProfileRequest.class, MultipartFile.class))
			.isEqualTo("@memberAuthorization.canCreateMembers()");
		assertThat(preAuthorizeValue("listMembers", String.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue("getMember", UUID.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
		assertThat(preAuthorizeValue("updateMember", UUID.class, UpdateMemberRequest.class))
			.isEqualTo("@memberAuthorization.canUpdateMembers()");
		assertThat(preAuthorizeValue("replaceMemberPhoto", UUID.class, MultipartFile.class))
			.isEqualTo("@memberAuthorization.canUpdateMembers()");
		assertThat(preAuthorizeValue("getMemberQrCode", UUID.class))
			.isEqualTo("@memberAuthorization.canReadMembers()");
	}

	private String preAuthorizeValue(String methodName, Class<?>... parameterTypes) throws NoSuchMethodException {
		Method method = MemberController.class.getMethod(methodName, parameterTypes);
		PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
		assertThat(preAuthorize).isNotNull();
		return preAuthorize.value();
	}

}

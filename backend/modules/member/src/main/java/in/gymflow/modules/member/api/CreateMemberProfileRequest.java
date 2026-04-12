package in.gymflow.modules.member.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMemberProfileRequest(
		@NotBlank @Size(max = 255) String fullName,
		@Email @Size(max = 320) String email,
		@NotBlank @Size(max = 30) String phoneNumber) {
}

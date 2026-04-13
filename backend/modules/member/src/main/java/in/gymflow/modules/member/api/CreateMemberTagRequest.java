package in.gymflow.modules.member.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMemberTagRequest(
		@NotBlank @Size(max = 80) String name) {
}

package in.gymflow.modules.member.api;

import jakarta.validation.constraints.Size;

public record UpdateMemberTagRequest(
		@Size(max = 80) String name,
		Boolean archived) {
}

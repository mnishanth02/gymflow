package in.gymflow.modules.member.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMemberSearchPresetRequest(
		@NotBlank @Size(max = 120) String name,
		@Valid @NotNull MemberSearchPresetFiltersRequest filters) {
}

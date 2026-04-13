package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import in.gymflow.modules.member.domain.MemberStatus;

public record MemberSearchPresetFiltersRequest(
		@Min(1) @Max(1) Integer schemaVersion,
		String q,
		List<MemberStatus> status,
		Instant createdFrom,
		Instant createdTo,
		List<UUID> tagId) {

	public int effectiveSchemaVersion() {
		return this.schemaVersion() != null ? this.schemaVersion() : 1;
	}

}

package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import in.gymflow.modules.member.domain.MemberSearchPreset;

public record MemberSearchPresetResponse(
		UUID id,
		String name,
		Map<String, Object> filters,
		Instant createdAt,
		Instant updatedAt) {

	public static MemberSearchPresetResponse from(MemberSearchPreset preset) {
		Map<String, Object> filters = new LinkedHashMap<>();
		filters.put("schemaVersion", preset.getSchemaVersion());
		filters.putAll(preset.getFilters());
		return new MemberSearchPresetResponse(
				preset.getId(),
				preset.getName(),
				java.util.Collections.unmodifiableMap(filters),
				preset.getCreatedAt(),
				preset.getUpdatedAt());
	}

}

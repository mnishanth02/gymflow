package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.api.MemberSearchPresetFiltersRequest;
import in.gymflow.modules.member.infra.MemberTagRepository;

@Component
class MemberSearchPresetSupport {

	private final MemberTagRepository memberTagRepository;

	MemberSearchPresetSupport(MemberTagRepository memberTagRepository) {
		this.memberTagRepository = memberTagRepository;
	}

	PreparedPresetFilters prepare(UUID organizationId, MemberSearchPresetFiltersRequest filters) {
		if (filters == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preset filters are required");
		}
		if (filters.effectiveSchemaVersion() != 1) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported preset filter schema version");
		}

		MemberSearchCriteria criteria = MemberSearchCriteria.create(
				filters.q(),
				filters.status(),
				filters.createdFrom(),
				filters.createdTo(),
				filters.tagId(),
				null,
				null);

		if (!criteria.tagIds().isEmpty()
				&& this.memberTagRepository.countByOrganizationIdAndIdIn(organizationId, criteria.tagIds()) != criteria.tagIds().size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preset filters contain tag IDs outside this organization");
		}

		LinkedHashMap<String, Object> filterMap = new LinkedHashMap<>();
		filterMap.put("q", criteria.query());
		filterMap.put("status", criteria.statuses().stream().map(Enum::name).toList());
		filterMap.put("createdFrom", criteria.createdFrom() != null ? criteria.createdFrom().toString() : null);
		filterMap.put("createdTo", criteria.createdTo() != null ? criteria.createdTo().toString() : null);
		filterMap.put("tagId", criteria.tagIds().stream().map(UUID::toString).toList());

		return new PreparedPresetFilters(criteria, filters.effectiveSchemaVersion(), filterMap);
	}

	record PreparedPresetFilters(
			MemberSearchCriteria criteria,
			int schemaVersion,
			Map<String, Object> filters) {
	}

}

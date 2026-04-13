package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.api.MemberSearchPresetFiltersRequest;
import in.gymflow.modules.member.domain.MemberSearchPreset;
import in.gymflow.modules.member.infra.MemberSearchPresetRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class UpdateMemberSearchPresetService {

	private final MemberSearchPresetRepository memberSearchPresetRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	private final CurrentUserProvider currentUserProvider;

	private final AuditLogService auditLogService;

	private final MemberSearchPresetSupport memberSearchPresetSupport;

	public UpdateMemberSearchPresetService(
			MemberSearchPresetRepository memberSearchPresetRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			CurrentUserAccountResolver currentUserAccountResolver,
			CurrentUserProvider currentUserProvider,
			AuditLogService auditLogService,
			MemberSearchPresetSupport memberSearchPresetSupport) {
		this.memberSearchPresetRepository = memberSearchPresetRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.currentUserAccountResolver = currentUserAccountResolver;
		this.currentUserProvider = currentUserProvider;
		this.auditLogService = auditLogService;
		this.memberSearchPresetSupport = memberSearchPresetSupport;
	}

	@Transactional
	public MemberSearchPreset handle(UUID presetId, String name, MemberSearchPresetFiltersRequest filters) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		UUID userAccountId = this.currentUserAccountResolver.currentUserAccountId()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unable to resolve current user"));
		MemberSearchPreset preset = this.memberSearchPresetRepository.findByIdAndOrganizationIdAndUserAccountId(presetId, organizationId,
				userAccountId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Preset '" + presetId + "' was not found for this user"));

		String normalizedName = MemberInputNormalizer.normalizePresetName(name);
		if (this.memberSearchPresetRepository.existsByScopeAndNameIgnoreCaseAndIdNot(
				organizationId,
				userAccountId,
				normalizedName,
				presetId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Preset already exists for this user");
		}

		var preparedFilters = this.memberSearchPresetSupport.prepare(organizationId, filters);
		LinkedHashMap<String, Object> changes = new LinkedHashMap<>();
		if (!normalizedName.equals(preset.getName())) {
			changes.put("name", MemberAuditSupport.change(preset.getName(), normalizedName));
			preset.setName(normalizedName);
		}
		if (preset.getSchemaVersion() != preparedFilters.schemaVersion()) {
			changes.put("schemaVersion", MemberAuditSupport.change(
					Integer.toString(preset.getSchemaVersion()),
					Integer.toString(preparedFilters.schemaVersion())));
			preset.setSchemaVersion(preparedFilters.schemaVersion());
		}
		if (!preset.getFilters().equals(preparedFilters.filters())) {
			changes.put("filtersUpdated", true);
			preset.setFilters(preparedFilters.filters());
		}

		try {
			MemberSearchPreset savedPreset = this.memberSearchPresetRepository.saveAndFlush(preset);
			if (!changes.isEmpty()) {
				this.currentUserProvider.currentSubject().ifPresent(subject -> changes.put("actorSubject", subject));
				this.auditLogService.record(new AuditEntry(
						organizationId,
						null,
						userAccountId,
						"member.search-preset.updated",
						"member_search_preset",
						savedPreset.getId(),
						MemberAuditSupport.immutableChanges(changes)));
			}
			return savedPreset;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Preset already exists for this user", exception);
		}
	}

}

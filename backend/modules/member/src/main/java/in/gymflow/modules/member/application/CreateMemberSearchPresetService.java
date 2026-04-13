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
public class CreateMemberSearchPresetService {

	private final MemberSearchPresetRepository memberSearchPresetRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	private final CurrentUserProvider currentUserProvider;

	private final AuditLogService auditLogService;

	private final MemberSearchPresetSupport memberSearchPresetSupport;

	public CreateMemberSearchPresetService(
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
	public MemberSearchPreset handle(String name, MemberSearchPresetFiltersRequest filters) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		UUID userAccountId = this.currentUserAccountResolver.currentUserAccountId()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unable to resolve current user"));
		String normalizedName = MemberInputNormalizer.normalizePresetName(name);
		if (this.memberSearchPresetRepository.existsByScopeAndNameIgnoreCase(organizationId, userAccountId, normalizedName)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Preset already exists for this user");
		}

		var preparedFilters = this.memberSearchPresetSupport.prepare(organizationId, filters);
		MemberSearchPreset preset = new MemberSearchPreset();
		preset.setId(UUID.randomUUID());
		preset.setOrganizationId(organizationId);
		preset.setUserAccountId(userAccountId);
		preset.setName(normalizedName);
		preset.setSchemaVersion(preparedFilters.schemaVersion());
		preset.setFilters(preparedFilters.filters());

		try {
			MemberSearchPreset savedPreset = this.memberSearchPresetRepository.saveAndFlush(preset);
			LinkedHashMap<String, Object> details = new LinkedHashMap<>();
			details.put("name", savedPreset.getName());
			details.put("schemaVersion", savedPreset.getSchemaVersion());
			this.currentUserProvider.currentSubject().ifPresent(subject -> details.put("actorSubject", subject));
			this.auditLogService.record(new AuditEntry(
					organizationId,
					null,
					userAccountId,
					"member.search-preset.created",
					"member_search_preset",
					savedPreset.getId(),
					details));
			return savedPreset;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Preset already exists for this user", exception);
		}
	}

}

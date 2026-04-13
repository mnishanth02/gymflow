package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.infra.MemberSearchPresetRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class DeleteMemberSearchPresetService {

	private final MemberSearchPresetRepository memberSearchPresetRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	private final CurrentUserProvider currentUserProvider;

	private final AuditLogService auditLogService;

	public DeleteMemberSearchPresetService(
			MemberSearchPresetRepository memberSearchPresetRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			CurrentUserAccountResolver currentUserAccountResolver,
			CurrentUserProvider currentUserProvider,
			AuditLogService auditLogService) {
		this.memberSearchPresetRepository = memberSearchPresetRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.currentUserAccountResolver = currentUserAccountResolver;
		this.currentUserProvider = currentUserProvider;
		this.auditLogService = auditLogService;
	}

	@Transactional
	public void handle(UUID presetId) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		UUID userAccountId = this.currentUserAccountResolver.currentUserAccountId()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unable to resolve current user"));
		var preset = this.memberSearchPresetRepository.findByIdAndOrganizationIdAndUserAccountId(presetId, organizationId, userAccountId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Preset '" + presetId + "' was not found for this user"));
		this.memberSearchPresetRepository.delete(preset);

		LinkedHashMap<String, Object> details = new LinkedHashMap<>();
		details.put("name", preset.getName());
		details.put("schemaVersion", preset.getSchemaVersion());
		this.currentUserProvider.currentSubject().ifPresent(subject -> details.put("actorSubject", subject));
		this.auditLogService.record(new AuditEntry(
				organizationId,
				null,
				userAccountId,
				"member.search-preset.deleted",
				"member_search_preset",
				preset.getId(),
				details));
	}

}

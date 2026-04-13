package in.gymflow.modules.member.application;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class UpdateMemberTagService {

	private final MemberTagRepository memberTagRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final CurrentUserProvider currentUserProvider;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public UpdateMemberTagService(
			MemberTagRepository memberTagRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			AuditLogService auditLogService,
			CurrentUserProvider currentUserProvider,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberTagRepository = memberTagRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.auditLogService = auditLogService;
		this.currentUserProvider = currentUserProvider;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	@Transactional
	public MemberTag handle(UUID tagId, String name, Boolean archived) {
		if (!StringUtils.hasText(name) && archived == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one tag field must be provided");
		}

		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		MemberTag tag = this.memberTagRepository.findByIdAndOrganizationIdForUpdate(tagId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Tag '" + tagId + "' was not found in this organization"));

		LinkedHashMap<String, Object> changes = new LinkedHashMap<>();

		if (StringUtils.hasText(name)) {
			String normalizedName = MemberInputNormalizer.normalizeTagName(name);
			if (this.memberTagRepository.existsByOrganizationIdAndNameIgnoreCaseAndIdNot(organizationId, normalizedName, tagId)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists in this organization");
			}
			if (!normalizedName.equals(tag.getName())) {
				changes.put("name", MemberAuditSupport.change(tag.getName(), normalizedName));
				tag.setName(normalizedName);
			}
		}

		if (archived != null) {
			boolean currentlyArchived = tag.getArchivedAt() != null;
			if (archived != currentlyArchived) {
				Instant nextArchivedAt = archived ? Instant.now() : null;
				changes.put("archived", MemberAuditSupport.change(
						tag.getArchivedAt() != null ? "true" : "false",
						nextArchivedAt != null ? "true" : "false"));
				tag.setArchivedAt(nextArchivedAt);
			}
		}

		try {
			MemberTag savedTag = this.memberTagRepository.saveAndFlush(tag);
			if (!changes.isEmpty()) {
				this.currentUserProvider.currentSubject().ifPresent(subject -> changes.put("actorSubject", subject));
				this.auditLogService.record(new AuditEntry(
						organizationId,
						null,
						this.currentUserAccountResolver.currentUserAccountId().orElse(null),
						"member.tag.updated",
						"member_tag",
						savedTag.getId(),
						MemberAuditSupport.immutableChanges(changes)));
			}
			return savedTag;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists in this organization", exception);
		}
	}

}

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
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class CreateMemberTagService {

	private final MemberTagRepository memberTagRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final CurrentUserProvider currentUserProvider;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public CreateMemberTagService(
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
	public MemberTag handle(String name) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		String normalizedName = MemberInputNormalizer.normalizeTagName(name);
		if (this.memberTagRepository.existsByOrganizationIdAndNameIgnoreCase(organizationId, normalizedName)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists in this organization");
		}

		MemberTag tag = new MemberTag();
		tag.setId(UUID.randomUUID());
		tag.setOrganizationId(organizationId);
		tag.setName(normalizedName);

		try {
			MemberTag savedTag = this.memberTagRepository.saveAndFlush(tag);
			LinkedHashMap<String, Object> details = new LinkedHashMap<>();
			details.put("name", savedTag.getName());
			this.currentUserProvider.currentSubject().ifPresent(subject -> details.put("actorSubject", subject));

			this.auditLogService.record(new AuditEntry(
					organizationId,
					null,
					this.currentUserAccountResolver.currentUserAccountId().orElse(null),
					"member.tag.created",
					"member_tag",
					savedTag.getId(),
					details));
			return savedTag;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists in this organization", exception);
		}
	}

}

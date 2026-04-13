package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.modules.member.infra.MemberTagAssignmentRepository;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class AssignMemberTagService {

	private final MemberRepository memberRepository;

	private final MemberTagRepository memberTagRepository;

	private final MemberTagAssignmentRepository memberTagAssignmentRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final CurrentUserProvider currentUserProvider;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public AssignMemberTagService(
			MemberRepository memberRepository,
			MemberTagRepository memberTagRepository,
			MemberTagAssignmentRepository memberTagAssignmentRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			AuditLogService auditLogService,
			CurrentUserProvider currentUserProvider,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberRepository = memberRepository;
		this.memberTagRepository = memberTagRepository;
		this.memberTagAssignmentRepository = memberTagAssignmentRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.auditLogService = auditLogService;
		this.currentUserProvider = currentUserProvider;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	@Transactional
	public void handle(UUID memberId, UUID tagId) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		this.memberRepository.findByIdAndOrganizationId(memberId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Member '" + memberId + "' was not found in this organization"));
		MemberTag tag = this.memberTagRepository.findByIdAndOrganizationIdForUpdate(tagId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Tag '" + tagId + "' was not found in this organization"));
		if (tag.isArchived()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Archived tags cannot be assigned");
		}

		int inserted = this.memberTagAssignmentRepository.insertIgnore(UUID.randomUUID(), organizationId, memberId, tagId);
		if (inserted == 0) {
			return;
		}

		LinkedHashMap<String, Object> details = new LinkedHashMap<>();
		details.put("tagId", tag.getId().toString());
		details.put("tagName", tag.getName());
		this.currentUserProvider.currentSubject().ifPresent(subject -> details.put("actorSubject", subject));
		this.auditLogService.record(new AuditEntry(
				organizationId,
				null,
				this.currentUserAccountResolver.currentUserAccountId().orElse(null),
				"member.tag.assigned",
				"member",
				memberId,
				details));
	}

}

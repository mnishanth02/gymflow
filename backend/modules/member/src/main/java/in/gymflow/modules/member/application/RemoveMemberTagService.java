package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.modules.member.infra.MemberTagAssignmentRepository;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class RemoveMemberTagService {

	private final MemberRepository memberRepository;

	private final MemberTagRepository memberTagRepository;

	private final MemberTagAssignmentRepository memberTagAssignmentRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final CurrentUserProvider currentUserProvider;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public RemoveMemberTagService(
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
		var tag = this.memberTagRepository.findByIdAndOrganizationId(tagId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Tag '" + tagId + "' was not found in this organization"));

		var assignment = this.memberTagAssignmentRepository.findByOrganizationIdAndMember_IdAndTag_Id(organizationId, memberId, tagId);
		if (assignment.isEmpty()) {
			return;
		}

		this.memberTagAssignmentRepository.delete(assignment.get());

		LinkedHashMap<String, Object> details = new LinkedHashMap<>();
		details.put("tagId", tag.getId().toString());
		details.put("tagName", tag.getName());
		this.currentUserProvider.currentSubject().ifPresent(subject -> details.put("actorSubject", subject));
		this.auditLogService.record(new AuditEntry(
				organizationId,
				null,
				this.currentUserAccountResolver.currentUserAccountId().orElse(null),
				"member.tag.removed",
				"member",
				memberId,
				details));
	}

}

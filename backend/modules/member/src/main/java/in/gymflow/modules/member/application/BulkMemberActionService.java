package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.api.BulkMemberActionResponse;
import in.gymflow.modules.member.domain.BulkMemberActionType;
import in.gymflow.modules.member.domain.MemberBulkAction;
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberBulkActionRepository;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.modules.member.infra.MemberTagAssignmentRepository;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class BulkMemberActionService {

	private final MemberRepository memberRepository;

	private final MemberTagRepository memberTagRepository;

	private final MemberTagAssignmentRepository memberTagAssignmentRepository;

	private final MemberBulkActionRepository memberBulkActionRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	private final CurrentUserProvider currentUserProvider;

	private final AuditLogService auditLogService;

	public BulkMemberActionService(
			MemberRepository memberRepository,
			MemberTagRepository memberTagRepository,
			MemberTagAssignmentRepository memberTagAssignmentRepository,
			MemberBulkActionRepository memberBulkActionRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			CurrentUserAccountResolver currentUserAccountResolver,
			CurrentUserProvider currentUserProvider,
			AuditLogService auditLogService) {
		this.memberRepository = memberRepository;
		this.memberTagRepository = memberTagRepository;
		this.memberTagAssignmentRepository = memberTagAssignmentRepository;
		this.memberBulkActionRepository = memberBulkActionRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.currentUserAccountResolver = currentUserAccountResolver;
		this.currentUserProvider = currentUserProvider;
		this.auditLogService = auditLogService;
	}

	@Transactional
	public BulkMemberActionResponse handle(BulkMemberActionCommand command, UUID idempotencyKey) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		UUID userAccountId = this.currentUserAccountResolver.currentUserAccountId()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unable to resolve current user"));

		String requestHash = command.requestHash();
		var existingAction = this.memberBulkActionRepository.findByOrganizationIdAndIdempotencyKey(
				organizationId,
				idempotencyKey);
		if (existingAction.isPresent()) {
			MemberBulkAction bulkAction = existingAction.get();
			if (!bulkAction.getRequestHash().equals(requestHash)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"Idempotency key already used with a different bulk action request");
			}
			return new BulkMemberActionResponse(
					bulkAction.getActionType(),
					bulkAction.getRequestedCount(),
					bulkAction.getAffectedCount());
		}

		var members = this.memberRepository.findAllByOrganizationIdAndIdIn(organizationId, command.memberIds());
		if (members.size() != command.memberIds().size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"All memberIds must belong to the current organization");
		}

		MemberTag tag = this.memberTagRepository.findByIdAndOrganizationIdForUpdate(command.tagId(), organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Bulk action tagId must belong to the current organization"));
		if (command.action() == BulkMemberActionType.ASSIGN_TAG && tag.isArchived()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Archived tags cannot be assigned");
		}

		UUID bulkActionId = UUID.randomUUID();
		int inserted = this.memberBulkActionRepository.insertIgnore(
				bulkActionId,
				organizationId,
				idempotencyKey,
				requestHash,
				command.action().name(),
				tag.getId(),
				command.memberIds().size(),
				0,
				userAccountId);
		if (inserted == 0) {
			MemberBulkAction concurrentAction = this.memberBulkActionRepository
				.findByOrganizationIdAndIdempotencyKey(organizationId, idempotencyKey)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.CONFLICT,
						"Idempotency key already used with a different bulk action request"));
			if (!concurrentAction.getRequestHash().equals(requestHash)) {
				throw new ResponseStatusException(
						HttpStatus.CONFLICT,
						"Idempotency key already used with a different bulk action request");
			}
			return new BulkMemberActionResponse(
					concurrentAction.getActionType(),
					concurrentAction.getRequestedCount(),
					concurrentAction.getAffectedCount());
		}

		int affectedCount = command.action() == BulkMemberActionType.ASSIGN_TAG
				? command.memberIds().stream()
					.mapToInt(memberId -> this.memberTagAssignmentRepository.insertIgnore(
							UUID.randomUUID(),
							organizationId,
							memberId,
							command.tagId()))
					.sum()
				: this.memberTagAssignmentRepository.deleteByOrganizationIdAndMemberIdsAndTagId(
						organizationId,
						command.memberIds(),
						command.tagId());

		this.memberBulkActionRepository.updateAffectedCount(bulkActionId, organizationId, affectedCount);

		LinkedHashMap<String, Object> details = new LinkedHashMap<>();
		details.put("action", command.action().name());
		details.put("tagId", tag.getId().toString());
		details.put("tagName", tag.getName());
		details.put("requestedCount", command.memberIds().size());
		details.put("affectedCount", affectedCount);
		details.put("memberIds", command.memberIds().stream().map(UUID::toString).toList());
		this.currentUserProvider.currentSubject().ifPresent(subject -> details.put("actorSubject", subject));
		this.auditLogService.record(new AuditEntry(
				organizationId,
				null,
				userAccountId,
				"member.bulk-action.executed",
				"member_bulk_action",
				bulkActionId,
				details));

		return new BulkMemberActionResponse(command.action(), command.memberIds().size(), affectedCount);
	}

}

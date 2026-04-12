package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.common.audit.AuditEntry;
import in.gymflow.common.audit.AuditLogService;
import in.gymflow.events.DomainEvent;
import in.gymflow.events.DomainEventPublisher;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class UpdateMemberService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final DomainEventPublisher domainEventPublisher;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public UpdateMemberService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			AuditLogService auditLogService,
			DomainEventPublisher domainEventPublisher,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.auditLogService = auditLogService;
		this.domainEventPublisher = domainEventPublisher;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	@Transactional
	public MemberProfile handle(UUID memberId, UpdateMemberCommand command) {
		if (command == null || command.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one profile field must be provided");
		}

		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		Member member = this.memberRepository.findByIdAndOrganizationIdForUpdate(memberId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Member '" + memberId + "' was not found in this organization"));

		Map<String, Object> changes = new LinkedHashMap<>();

		if (command.fullNameSet()) {
			if (command.fullName() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full name cannot be cleared");
			}
			String normalizedFullName = MemberInputNormalizer.normalizeFullName(command.fullName());
			if (!normalizedFullName.equals(member.getFullName())) {
				changes.put("fullName", MemberAuditSupport.change(
						member.getFullName(),
						normalizedFullName));
				member.setFullName(normalizedFullName);
			}
		}

		if (command.emailSet()) {
			String normalizedEmail = MemberInputNormalizer.normalizeEmail(command.email());
			if (!java.util.Objects.equals(normalizedEmail, member.getEmail())) {
				if (StringUtils.hasText(normalizedEmail)
						&& this.memberRepository.existsByOrganizationIdAndEmailIgnoreCaseAndIdNot(organizationId, normalizedEmail, memberId)) {
					throw new ResponseStatusException(HttpStatus.CONFLICT,
							"A member with the same email or phone number already exists in this organization");
				}
				changes.put("email", MemberAuditSupport.change(
						MemberAuditSupport.maskEmail(member.getEmail()),
						MemberAuditSupport.maskEmail(normalizedEmail)));
				member.setEmail(normalizedEmail);
			}
		}

		if (command.phoneNumberSet()) {
			if (command.phoneNumber() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number cannot be cleared");
			}
			String normalizedPhoneNumber = MemberInputNormalizer.normalizePhoneNumber(command.phoneNumber());
			String comparablePhoneNumber = MemberInputNormalizer.comparablePhoneNumber(normalizedPhoneNumber);
			if (!normalizedPhoneNumber.equals(member.getPhoneNumber())) {
				if (this.memberRepository.existsByOrganizationIdAndComparablePhoneNumberAndIdNot(
						organizationId,
						comparablePhoneNumber,
						memberId)) {
					throw new ResponseStatusException(HttpStatus.CONFLICT,
							"A member with the same email or phone number already exists in this organization");
				}
				changes.put("phoneNumber", MemberAuditSupport.change(
						MemberAuditSupport.maskPhoneNumber(member.getPhoneNumber()),
						MemberAuditSupport.maskPhoneNumber(normalizedPhoneNumber)));
				member.setPhoneNumber(normalizedPhoneNumber);
			}
		}

		if (changes.isEmpty()) {
			return MemberViewMapper.toProfile(member);
		}

		try {
			Member savedMember = this.memberRepository.saveAndFlush(member);
			this.auditLogService.record(new AuditEntry(
					organizationId,
					null,
					this.currentUserAccountResolver.currentUserAccountId().orElse(null),
					"member.profile-updated",
					"member",
					savedMember.getId(),
					Map.of("changes", MemberAuditSupport.immutableChanges(changes))));
			this.domainEventPublisher.publish(new DomainEvent(
					"member",
					savedMember.getId(),
					"member.profile-updated",
					Map.of(
							"organizationId", organizationId.toString(),
							"changedFields", List.copyOf(changes.keySet())),
					null));
			return MemberViewMapper.toProfile(savedMember);
		}
		catch (DataIntegrityViolationException exception) {
			if (CreateMemberService.isUniqueMemberConstraintViolation(exception)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"A member with the same email or phone number already exists in this organization",
						exception);
			}
			throw exception;
		}
	}

}

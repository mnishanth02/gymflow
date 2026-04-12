package in.gymflow.modules.member.application;

import java.util.Locale;
import java.util.LinkedHashMap;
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
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class CreateMemberService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final AuditLogService auditLogService;

	private final DomainEventPublisher domainEventPublisher;

	private final CurrentUserProvider currentUserProvider;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public CreateMemberService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			AuditLogService auditLogService,
			DomainEventPublisher domainEventPublisher,
			CurrentUserProvider currentUserProvider,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.auditLogService = auditLogService;
		this.domainEventPublisher = domainEventPublisher;
		this.currentUserProvider = currentUserProvider;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	@Transactional
	public MemberProfile handle(CreateMemberCommand command) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		String fullName = this.normalizeFullName(command.fullName());
		String email = this.normalizeEmail(command.email());
		String phoneNumber = this.normalizePhoneNumber(command.phoneNumber());

		this.ensureNoDuplicateMember(organizationId, email, phoneNumber);

		Member member = new Member();
		member.setOrganizationId(organizationId);
		member.setMemberCode(this.generateMemberCode(organizationId));
		member.setCheckInIdentity(UUID.randomUUID().toString());
		member.setFullName(fullName);
		member.setEmail(email);
		member.setPhoneNumber(phoneNumber);
		member.setStatus(MemberStatus.ACTIVE);

		Member savedMember;
		try {
			savedMember = this.memberRepository.saveAndFlush(member);
		}
		catch (DataIntegrityViolationException exception) {
			if (this.isUniqueMemberConstraintViolation(exception)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"A member with the same email, phone number, or member code already exists in this organization",
						exception);
			}
			throw exception;
		}

		Map<String, Object> auditDetails = new LinkedHashMap<>();
		auditDetails.put("memberCode", savedMember.getMemberCode());
		auditDetails.put("status", savedMember.getStatus().name());
		auditDetails.put("phoneNumber", savedMember.getPhoneNumber());
		this.currentUserProvider.currentSubject().ifPresent(subject -> auditDetails.put("actorSubject", subject));
		UUID actorUserAccountId = this.currentUserAccountResolver.currentUserAccountId()
			.orElse(null);

		this.auditLogService.record(new AuditEntry(
				organizationId,
				null,
				actorUserAccountId,
				"member.created",
				"member",
				savedMember.getId(),
				auditDetails));

		this.domainEventPublisher.publish(new DomainEvent(
				"member",
				savedMember.getId(),
				"member.registered",
				Map.of(
						"organizationId", organizationId.toString(),
						"memberCode", savedMember.getMemberCode(),
						"status", savedMember.getStatus().name()),
				null));

		return MemberViewMapper.toProfile(savedMember);
	}

	private void ensureNoDuplicateMember(UUID organizationId, String email, String phoneNumber) {
		if (StringUtils.hasText(email) && this.memberRepository.existsByOrganizationIdAndEmailIgnoreCase(organizationId, email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"A member with email '" + email + "' already exists in this organization");
		}

		if (this.memberRepository.existsByOrganizationIdAndPhoneNumber(organizationId, phoneNumber)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"A member with phone number '" + phoneNumber + "' already exists in this organization");
		}
	}

	private String generateMemberCode(UUID organizationId) {
		for (int attempt = 0; attempt < 5; attempt++) {
			String candidate = "MBR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
			if (!this.memberRepository.existsByOrganizationIdAndMemberCode(organizationId, candidate)) {
				return candidate;
			}
		}

		throw new IllegalStateException("Unable to allocate a unique member code");
	}

	private String normalizeFullName(String fullName) {
		if (!StringUtils.hasText(fullName)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full name is required");
		}
		return fullName.trim().replaceAll("\\s+", " ");
	}

	private String normalizeEmail(String email) {
		if (!StringUtils.hasText(email)) {
			return null;
		}
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private String normalizePhoneNumber(String phoneNumber) {
		if (!StringUtils.hasText(phoneNumber)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
		}
		String trimmedPhoneNumber = phoneNumber.trim();
		String digitsOnly = trimmedPhoneNumber.replaceAll("\\D", "");
		if (!StringUtils.hasText(digitsOnly)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
		}
		return trimmedPhoneNumber.startsWith("+") ? "+" + digitsOnly : digitsOnly;
	}

	private boolean isUniqueMemberConstraintViolation(DataIntegrityViolationException exception) {
		return this.exceptionMessageContains(exception, "uk_members_org_member_code")
				|| this.exceptionMessageContains(exception, "uk_members_org_check_in_identity")
				|| this.exceptionMessageContains(exception, "uk_members_org_email")
				|| this.exceptionMessageContains(exception, "uk_members_org_phone_number");
	}

	private boolean exceptionMessageContains(Throwable throwable, String fragment) {
		Throwable current = throwable;
		while (current != null) {
			String message = current.getMessage();
			if (message != null && message.contains(fragment)) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}

}

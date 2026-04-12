package in.gymflow.modules.member.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class ListMembersService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public ListMembersService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	@Transactional(readOnly = true)
	public List<MemberSummary> handle(String query) {
		var organizationId = this.requiredOrganizationScopeResolver.resolve();
		String trimmedQuery = StringUtils.hasText(query) ? query.trim() : null;
		var members = StringUtils.hasText(query)
				? this.memberRepository.searchByOrganizationId(
						organizationId,
						this.escapeLikePattern(trimmedQuery),
						this.normalizePhoneSearchQuery(trimmedQuery))
				: this.memberRepository.findAllByOrganizationIdOrderByCreatedAtDesc(organizationId);

		return members.stream()
			.map(MemberViewMapper::toSummary)
			.toList();
	}

	private String normalizePhoneSearchQuery(String query) {
		if (!StringUtils.hasText(query)) {
			return null;
		}
		String digitsOnly = query.replaceAll("\\D", "");
		if (!StringUtils.hasText(digitsOnly)) {
			return null;
		}
		return query.startsWith("+") ? "+" + digitsOnly : digitsOnly;
	}

	private String escapeLikePattern(String query) {
		return query
			.replace("\\", "\\\\")
			.replace("%", "\\%")
			.replace("_", "\\_");
	}

}

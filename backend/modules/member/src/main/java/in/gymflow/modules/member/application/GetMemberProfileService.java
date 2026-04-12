package in.gymflow.modules.member.application;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class GetMemberProfileService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public GetMemberProfileService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	@Transactional(readOnly = true)
	public MemberProfile handle(UUID memberId) {
		var organizationId = this.requiredOrganizationScopeResolver.resolve();
		var member = this.memberRepository.findByIdAndOrganizationId(memberId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Member '" + memberId + "' was not found in this organization"));
		return MemberViewMapper.toProfile(member);
	}

}

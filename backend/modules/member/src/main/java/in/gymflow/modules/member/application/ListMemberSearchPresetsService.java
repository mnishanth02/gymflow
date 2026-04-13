package in.gymflow.modules.member.application;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.domain.MemberSearchPreset;
import in.gymflow.modules.member.infra.MemberSearchPresetRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class ListMemberSearchPresetsService {

	private final MemberSearchPresetRepository memberSearchPresetRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	public ListMemberSearchPresetsService(
			MemberSearchPresetRepository memberSearchPresetRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			CurrentUserAccountResolver currentUserAccountResolver) {
		this.memberSearchPresetRepository = memberSearchPresetRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.currentUserAccountResolver = currentUserAccountResolver;
	}

	@Transactional(readOnly = true)
	public List<MemberSearchPreset> handle() {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		UUID userAccountId = this.currentUserAccountResolver.currentUserAccountId()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unable to resolve current user"));
		return this.memberSearchPresetRepository.findAllByOrganizationIdAndUserAccountIdOrderByNameAsc(organizationId, userAccountId);
	}

}

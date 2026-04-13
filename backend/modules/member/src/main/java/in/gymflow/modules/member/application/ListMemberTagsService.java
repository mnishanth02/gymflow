package in.gymflow.modules.member.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class ListMemberTagsService {

	private final MemberTagRepository memberTagRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public ListMemberTagsService(
			MemberTagRepository memberTagRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.memberTagRepository = memberTagRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	@Transactional(readOnly = true)
	public List<MemberTag> handle(boolean includeArchived) {
		var organizationId = this.requiredOrganizationScopeResolver.resolve();
		return includeArchived
				? this.memberTagRepository.findAllByOrganizationIdOrderByNameAsc(organizationId)
				: this.memberTagRepository.findAllByOrganizationIdAndArchivedAtIsNullOrderByNameAsc(organizationId);
	}

}

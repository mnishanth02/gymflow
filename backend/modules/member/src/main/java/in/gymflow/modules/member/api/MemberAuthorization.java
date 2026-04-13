package in.gymflow.modules.member.api;

import java.util.Set;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.GymflowSecurityProperties;
import in.gymflow.tenancy.TenantContextHolder;

@Component("memberAuthorization")
public class MemberAuthorization {

	private static final Set<String> CREATE_MEMBER_ROLE_CODES = Set.of(
			"SUPER_ADMIN",
			"GYM_OWNER",
			"MANAGER",
			"STAFF");

	private static final Set<String> READ_MEMBER_ROLE_CODES = Set.of(
			"SUPER_ADMIN",
			"GYM_OWNER",
			"MANAGER",
			"STAFF");

	private static final Set<String> UPDATE_MEMBER_ROLE_CODES = Set.of(
			"SUPER_ADMIN",
			"GYM_OWNER",
			"MANAGER",
			"STAFF");

	private static final Set<String> IMPORT_MEMBER_ROLE_CODES = Set.of(
			"SUPER_ADMIN",
			"GYM_OWNER",
			"MANAGER");

	private static final Set<String> MANAGE_MEMBER_TAG_ROLE_CODES = Set.of(
			"SUPER_ADMIN",
			"GYM_OWNER",
			"MANAGER");

	private final GymflowSecurityProperties securityProperties;

	private final CurrentUserAccountResolver currentUserAccountResolver;

	private final TenantContextHolder tenantContextHolder;

	private final EntityManager entityManager;

	public MemberAuthorization(
			GymflowSecurityProperties securityProperties,
			CurrentUserAccountResolver currentUserAccountResolver,
			TenantContextHolder tenantContextHolder,
			EntityManager entityManager) {
		this.securityProperties = securityProperties;
		this.currentUserAccountResolver = currentUserAccountResolver;
		this.tenantContextHolder = tenantContextHolder;
		this.entityManager = entityManager;
	}

	public boolean canCreateMembers() {
		return this.hasOrganizationRole(CREATE_MEMBER_ROLE_CODES);
	}

	public boolean canReadMembers() {
		return this.hasOrganizationRole(READ_MEMBER_ROLE_CODES);
	}

	public boolean canUpdateMembers() {
		return this.hasOrganizationRole(UPDATE_MEMBER_ROLE_CODES);
	}

	public boolean canImportMembers() {
		return this.hasOrganizationRole(IMPORT_MEMBER_ROLE_CODES);
	}

	public boolean canManageMemberTags() {
		return this.hasOrganizationRole(MANAGE_MEMBER_TAG_ROLE_CODES);
	}

	private boolean hasOrganizationRole(Set<String> roleCodes) {
		if (!this.securityProperties.isAuthenticationEnabled()) {
			return true;
		}

		UUID organizationId = this.tenantContextHolder.getCurrentTenant()
			.map(tenantContext -> tenantContext.organizationId())
			.orElse(null);

		if (organizationId == null) {
			return false;
		}

		return this.currentUserAccountResolver.currentUserAccountId()
			.map(userAccountId -> this.hasMatchingRoleAssignment(userAccountId, organizationId, roleCodes))
			.orElse(false);
	}

	private boolean hasMatchingRoleAssignment(UUID userAccountId, UUID organizationId, Set<String> roleCodes) {
		java.util.List<String> sortedRoleCodes = roleCodes.stream()
			.sorted()
			.toList();
		String roleParameterList = java.util.stream.IntStream.range(0, sortedRoleCodes.size())
			.mapToObj(index -> ":roleCode" + index)
			.collect(java.util.stream.Collectors.joining(", "));

		var query = this.entityManager.createNativeQuery("""
				select count(*)
				from role_assignments
				where user_account_id = :userAccountId
				  and organization_id = :organizationId
				  and gym_id is null
				  and upper(role_code) in (%s)
				""".formatted(roleParameterList))
			.setParameter("userAccountId", userAccountId)
			.setParameter("organizationId", organizationId);
		for (int index = 0; index < sortedRoleCodes.size(); index++) {
			query.setParameter("roleCode" + index, sortedRoleCodes.get(index));
		}

		Number matchingAssignments = (Number) query.getSingleResult();

		return matchingAssignments.longValue() > 0;
	}

}

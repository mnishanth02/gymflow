package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.GymflowSecurityProperties;
import in.gymflow.tenancy.TenantContext;
import in.gymflow.tenancy.TenantContextHolder;

@ExtendWith(MockitoExtension.class)
class MemberAuthorizationTests {

	@Mock
	private CurrentUserAccountResolver currentUserAccountResolver;

	@Mock
	private EntityManager entityManager;

	@Mock
	private Query query;

	private GymflowSecurityProperties securityProperties;

	private TenantContextHolder tenantContextHolder;

	private MemberAuthorization memberAuthorization;

	@BeforeEach
	void setUp() {
		this.securityProperties = new GymflowSecurityProperties();
		this.tenantContextHolder = new TenantContextHolder();
		this.memberAuthorization = new MemberAuthorization(
				this.securityProperties,
				this.currentUserAccountResolver,
				this.tenantContextHolder,
				this.entityManager);
	}

	@Test
	void allowsAccessWhenAuthenticationIsDisabled() {
		this.securityProperties.setAuthenticationEnabled(false);

		assertThat(this.memberAuthorization.canReadMembers()).isTrue();

		verify(this.currentUserAccountResolver, never()).currentUserAccountId();
	}

	@Test
	void deniesAccessWhenOrganizationHeaderIsMissing() {
		this.securityProperties.setAuthenticationEnabled(true);

		assertThat(this.memberAuthorization.canReadMembers()).isFalse();

		verify(this.currentUserAccountResolver, never()).currentUserAccountId();
	}

	@Test
	void deniesAccessWithoutMappedUserAccount() {
		this.securityProperties.setAuthenticationEnabled(true);
		this.tenantContextHolder.setCurrentTenant(new TenantContext(UUID.randomUUID(), null));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.empty());

		assertThat(this.memberAuthorization.canCreateMembers()).isFalse();
	}

	@Test
	void allowsAccessForMatchingOrganizationScopedOperatorRole() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		this.securityProperties.setAuthenticationEnabled(true);
		this.tenantContextHolder.setCurrentTenant(new TenantContext(organizationId, null));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.entityManager.createNativeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(this.query);
		when(this.query.setParameter("userAccountId", userAccountId)).thenReturn(this.query);
		when(this.query.setParameter("organizationId", organizationId)).thenReturn(this.query);
		when(this.query.setParameter(org.mockito.ArgumentMatchers.startsWith("roleCode"), org.mockito.ArgumentMatchers.any()))
			.thenReturn(this.query);
		when(this.query.getSingleResult()).thenReturn(1L);

		assertThat(this.memberAuthorization.canReadMembers()).isTrue();

		ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
		verify(this.entityManager).createNativeQuery(sqlCaptor.capture());
		assertThat(sqlCaptor.getValue())
			.contains("from role_assignments")
			.contains("organization_id = :organizationId")
			.contains("gym_id is null")
			.contains(":roleCode0")
			.contains(":roleCode1")
			.contains(":roleCode2")
			.contains(":roleCode3");
		ArgumentCaptor<String> parameterNameCaptor = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<Object> parameterValueCaptor = ArgumentCaptor.forClass(Object.class);
		verify(this.query, org.mockito.Mockito.atLeast(6))
			.setParameter(parameterNameCaptor.capture(), parameterValueCaptor.capture());
		assertThat(parameterNameCaptor.getAllValues()).contains("roleCode0", "roleCode1", "roleCode2", "roleCode3");
		assertThat(parameterValueCaptor.getAllValues()).containsAll(List.of("GYM_OWNER", "MANAGER", "STAFF", "SUPER_ADMIN"));
	}

	@Test
	void deniesAccessWhenNoMatchingOrganizationScopedRoleExists() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		this.securityProperties.setAuthenticationEnabled(true);
		this.tenantContextHolder.setCurrentTenant(new TenantContext(organizationId, null));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.entityManager.createNativeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(this.query);
		when(this.query.setParameter("userAccountId", userAccountId)).thenReturn(this.query);
		when(this.query.setParameter("organizationId", organizationId)).thenReturn(this.query);
		when(this.query.setParameter(org.mockito.ArgumentMatchers.startsWith("roleCode"), org.mockito.ArgumentMatchers.any()))
			.thenReturn(this.query);
		when(this.query.getSingleResult()).thenReturn(0L);

		assertThat(this.memberAuthorization.canCreateMembers()).isFalse();
	}

	@Test
	void allowsUpdatesForMatchingOrganizationScopedOperatorRole() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		this.securityProperties.setAuthenticationEnabled(true);
		this.tenantContextHolder.setCurrentTenant(new TenantContext(organizationId, null));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.entityManager.createNativeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(this.query);
		when(this.query.setParameter("userAccountId", userAccountId)).thenReturn(this.query);
		when(this.query.setParameter("organizationId", organizationId)).thenReturn(this.query);
		when(this.query.setParameter(org.mockito.ArgumentMatchers.startsWith("roleCode"), org.mockito.ArgumentMatchers.any()))
			.thenReturn(this.query);
		when(this.query.getSingleResult()).thenReturn(1L);

		assertThat(this.memberAuthorization.canUpdateMembers()).isTrue();
	}

	@Test
	void importAuthorizationExcludesStaffRole() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		this.securityProperties.setAuthenticationEnabled(true);
		this.tenantContextHolder.setCurrentTenant(new TenantContext(organizationId, null));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.entityManager.createNativeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(this.query);
		when(this.query.setParameter("userAccountId", userAccountId)).thenReturn(this.query);
		when(this.query.setParameter("organizationId", organizationId)).thenReturn(this.query);
		when(this.query.setParameter(org.mockito.ArgumentMatchers.startsWith("roleCode"), org.mockito.ArgumentMatchers.any()))
			.thenReturn(this.query);
		when(this.query.getSingleResult()).thenReturn(1L);

		assertThat(this.memberAuthorization.canImportMembers()).isTrue();

		ArgumentCaptor<String> parameterNameCaptor = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<Object> parameterValueCaptor = ArgumentCaptor.forClass(Object.class);
		verify(this.query, org.mockito.Mockito.atLeast(5))
			.setParameter(parameterNameCaptor.capture(), parameterValueCaptor.capture());
		assertThat(parameterNameCaptor.getAllValues()).contains("roleCode0", "roleCode1", "roleCode2");
		assertThat(parameterValueCaptor.getAllValues()).containsAll(List.of("GYM_OWNER", "MANAGER", "SUPER_ADMIN"));
		assertThat(parameterValueCaptor.getAllValues()).doesNotContain("STAFF");
	}

	@Test
	void tagManagementAuthorizationExcludesStaffRole() {
		UUID organizationId = UUID.randomUUID();
		UUID userAccountId = UUID.randomUUID();
		this.securityProperties.setAuthenticationEnabled(true);
		this.tenantContextHolder.setCurrentTenant(new TenantContext(organizationId, null));
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(userAccountId));
		when(this.entityManager.createNativeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(this.query);
		when(this.query.setParameter("userAccountId", userAccountId)).thenReturn(this.query);
		when(this.query.setParameter("organizationId", organizationId)).thenReturn(this.query);
		when(this.query.setParameter(org.mockito.ArgumentMatchers.startsWith("roleCode"), org.mockito.ArgumentMatchers.any()))
			.thenReturn(this.query);
		when(this.query.getSingleResult()).thenReturn(1L);

		assertThat(this.memberAuthorization.canManageMemberTags()).isTrue();

		ArgumentCaptor<String> parameterNameCaptor = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<Object> parameterValueCaptor = ArgumentCaptor.forClass(Object.class);
		verify(this.query, org.mockito.Mockito.atLeast(5))
			.setParameter(parameterNameCaptor.capture(), parameterValueCaptor.capture());
		assertThat(parameterNameCaptor.getAllValues()).contains("roleCode0", "roleCode1", "roleCode2");
		assertThat(parameterValueCaptor.getAllValues()).containsAll(List.of("GYM_OWNER", "MANAGER", "SUPER_ADMIN"));
		assertThat(parameterValueCaptor.getAllValues()).doesNotContain("STAFF");
	}

}

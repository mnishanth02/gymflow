package in.gymflow.tenancy;

import jakarta.persistence.PrePersist;

public class TenantEntityListener {

	@PrePersist
	void applyTenantScope(Object entity) {
		TenantContextHolder holder = TenancyRuntime.getTenantContextHolder();
		if (holder == null) {
			return;
		}

		holder.getCurrentTenant().ifPresent(tenantContext -> {
			if (entity instanceof OrganizationScopedEntity organizationScopedEntity
					&& organizationScopedEntity.getOrganizationId() == null) {
				organizationScopedEntity.setOrganizationId(tenantContext.organizationId());
			}
			if (entity instanceof GymTenantScopedEntity gymTenantScopedEntity && gymTenantScopedEntity.getGymId() == null) {
				gymTenantScopedEntity.setGymId(tenantContext.gymId());
			}
		});
	}

}

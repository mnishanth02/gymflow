package in.gymflow.tenancy;

import java.util.Optional;

import org.springframework.core.NamedThreadLocal;

public class TenantContextHolder {

	private final ThreadLocal<TenantContext> currentTenant = new NamedThreadLocal<>("gymflow-tenant-context");

	public Optional<TenantContext> getCurrentTenant() {
		return Optional.ofNullable(this.currentTenant.get());
	}

	public void setCurrentTenant(TenantContext tenantContext) {
		this.currentTenant.set(tenantContext);
	}

	public void clear() {
		this.currentTenant.remove();
	}

}

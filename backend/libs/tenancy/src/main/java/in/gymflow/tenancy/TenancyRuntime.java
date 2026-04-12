package in.gymflow.tenancy;

final class TenancyRuntime {

	private static TenantContextHolder tenantContextHolder;

	private TenancyRuntime() {
	}

	static TenantContextHolder getTenantContextHolder() {
		return tenantContextHolder;
	}

	static void setTenantContextHolder(TenantContextHolder tenantContextHolder) {
		TenancyRuntime.tenantContextHolder = tenantContextHolder;
	}

}

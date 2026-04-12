package in.gymflow.config;

import org.springframework.core.task.TaskDecorator;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import in.gymflow.tenancy.TenantContext;
import in.gymflow.tenancy.TenantContextHolder;

@Component
class TenantContextTaskDecorator implements TaskDecorator {

	private final TenantContextHolder tenantContextHolder;

	TenantContextTaskDecorator(TenantContextHolder tenantContextHolder) {
		this.tenantContextHolder = tenantContextHolder;
	}

	@Override
	public Runnable decorate(Runnable runnable) {
		TenantContext capturedTenantContext = this.tenantContextHolder.getCurrentTenant().orElse(null);
		SecurityContext capturedSecurityContext = SecurityContextHolder.getContext();
		return () -> {
			// Save the thread's original context (important for CallerRunsPolicy)
			TenantContext originalTenantContext = this.tenantContextHolder.getCurrentTenant().orElse(null);
			SecurityContext originalSecurityContext = SecurityContextHolder.getContext();
			try {
				if (capturedTenantContext != null) {
					this.tenantContextHolder.setCurrentTenant(capturedTenantContext);
				}
				SecurityContextHolder.setContext(capturedSecurityContext);
				runnable.run();
			}
			finally {
				// Restore original context instead of clearing unconditionally
				if (originalTenantContext != null) {
					this.tenantContextHolder.setCurrentTenant(originalTenantContext);
				}
				else {
					this.tenantContextHolder.clear();
				}
				SecurityContextHolder.setContext(originalSecurityContext);
			}
		};
	}

}

package in.gymflow.tenancy;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class RequiredOrganizationScopeResolver {

	private final TenantContextHolder tenantContextHolder;

	private final TenancyProperties tenancyProperties;

	public RequiredOrganizationScopeResolver(TenantContextHolder tenantContextHolder, TenancyProperties tenancyProperties) {
		this.tenantContextHolder = tenantContextHolder;
		this.tenancyProperties = tenancyProperties;
	}

	public UUID resolve() {
		TenantContext tenantContext = this.tenantContextHolder.getCurrentTenant()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Organization-scoped requests must include header '"
							+ this.tenancyProperties.getHeaders().getOrganizationId() + "'"));

		if (tenantContext.organizationId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Organization-scoped requests must include header '"
							+ this.tenancyProperties.getHeaders().getOrganizationId() + "'");
		}

		return tenantContext.organizationId();
	}

}

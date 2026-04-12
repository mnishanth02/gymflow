package in.gymflow.tenancy;

import java.util.UUID;

public record TenantContext(UUID organizationId, UUID gymId) {

	public boolean hasScope() {
		return this.organizationId != null || this.gymId != null;
	}

}

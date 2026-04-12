package in.gymflow.tenancy;

import java.util.UUID;

import in.gymflow.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(TenantEntityListener.class)
public abstract class OrganizationScopedEntity extends BaseEntity {

	@Column(name = "organization_id")
	private UUID organizationId;

}

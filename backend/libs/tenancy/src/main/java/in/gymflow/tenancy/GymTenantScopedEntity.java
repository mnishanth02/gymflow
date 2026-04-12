package in.gymflow.tenancy;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class GymTenantScopedEntity extends OrganizationScopedEntity {

	@Column(name = "gym_id")
	private UUID gymId;

}

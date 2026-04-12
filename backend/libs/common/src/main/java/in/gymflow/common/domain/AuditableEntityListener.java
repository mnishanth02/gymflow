package in.gymflow.common.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

public class AuditableEntityListener {

	@PrePersist
	void onCreate(BaseEntity entity) {
		Instant now = Instant.now();
		if (entity.getId() == null) {
			entity.setId(UUID.randomUUID());
		}
		if (entity.getCreatedAt() == null) {
			entity.setCreatedAt(now);
		}
		entity.setUpdatedAt(now);
	}

	@PreUpdate
	void onUpdate(BaseEntity entity) {
		entity.setUpdatedAt(Instant.now());
	}

}

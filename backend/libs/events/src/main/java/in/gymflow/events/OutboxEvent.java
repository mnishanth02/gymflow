package in.gymflow.events;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import in.gymflow.tenancy.OrganizationScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "outbox_events")
public class OutboxEvent extends OrganizationScopedEntity {

	@Column(nullable = false)
	private String aggregateType;

	@Column
	private UUID aggregateId;

	@Column(nullable = false)
	private String eventType;

	@Convert(converter = JsonMapConverter.class)
	@Column(nullable = false, columnDefinition = "jsonb")
	private Map<String, Object> payload = new HashMap<>();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OutboxEventStatus status = OutboxEventStatus.PENDING;

	@Column(nullable = false)
	private Integer retryCount = 0;

	@Column
	private Instant nextRetryAt;

	@Column
	private Instant publishedAt;

}

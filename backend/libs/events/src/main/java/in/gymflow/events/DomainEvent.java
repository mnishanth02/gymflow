package in.gymflow.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DomainEvent(
		String aggregateType,
		UUID aggregateId,
		String eventType,
		Map<String, Object> payload,
		Instant occurredAt) {

	public DomainEvent {
		payload = payload == null ? Map.of() : Map.copyOf(payload);
		occurredAt = occurredAt == null ? Instant.now() : occurredAt;
	}

}

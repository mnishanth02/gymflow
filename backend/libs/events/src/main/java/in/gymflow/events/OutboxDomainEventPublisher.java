package in.gymflow.events;

import java.util.HashMap;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxDomainEventPublisher implements DomainEventPublisher {

	private final OutboxEventRepository outboxEventRepository;

	public OutboxDomainEventPublisher(OutboxEventRepository outboxEventRepository) {
		this.outboxEventRepository = outboxEventRepository;
	}

	@Override
	@Transactional
	public OutboxEvent publish(DomainEvent event) {
		OutboxEvent outboxEvent = new OutboxEvent();
		outboxEvent.setAggregateType(event.aggregateType());
		outboxEvent.setAggregateId(event.aggregateId());
		outboxEvent.setEventType(event.eventType());
		outboxEvent.setPayload(new HashMap<>(event.payload()));
		return this.outboxEventRepository.save(outboxEvent);
	}

}

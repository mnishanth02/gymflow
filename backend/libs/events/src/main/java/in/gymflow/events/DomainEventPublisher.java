package in.gymflow.events;

public interface DomainEventPublisher {

	OutboxEvent publish(DomainEvent event);

}

package in.gymflow.modules.gym.application;

import java.util.UUID;

public record GymSummary(
		UUID id,
		UUID organizationId,
		String slug,
		String name,
		String city,
		String timezone) {

}

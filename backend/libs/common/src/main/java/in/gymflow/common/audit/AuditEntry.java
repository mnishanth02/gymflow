package in.gymflow.common.audit;

import java.util.Map;
import java.util.UUID;

public record AuditEntry(
		UUID organizationId,
		UUID gymId,
		UUID actorUserAccountId,
		String action,
		String entityType,
		UUID entityId,
		Map<String, Object> details) {

	public AuditEntry {
		details = details == null ? Map.of() : Map.copyOf(details);
	}

}

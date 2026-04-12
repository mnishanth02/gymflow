package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.UUID;

public record ImportSessionSummaryResponse(
		UUID importId,
		String status,
		String fileName,
		int totalRows,
		int succeededRows,
		int failedRows,
		int skippedRows,
		Instant createdAt,
		Instant completedAt) {
}

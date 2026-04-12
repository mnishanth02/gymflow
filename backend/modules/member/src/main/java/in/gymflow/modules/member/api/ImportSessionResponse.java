package in.gymflow.modules.member.api;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ImportSessionResponse(
		UUID importId,
		String status,
		String fileName,
		int totalRows,
		Instant createdAt,
		Instant completedAt,
		ImportOptionsResponse options,
		ImportProgressResponse progress,
		List<ImportFailureItemResponse> recentFailures,
		boolean failuresTruncated,
		Map<String, String> links) {

	public record ImportOptionsResponse(String duplicateHandling, boolean validateOnly) {
	}

	public record ImportProgressResponse(int processedRows, int succeededRows, int failedRows, int skippedRows) {
	}

	public record ImportFailureItemResponse(int row, String field, String errorCode, String detail) {
	}

}

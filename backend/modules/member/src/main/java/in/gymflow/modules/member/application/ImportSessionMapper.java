package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import in.gymflow.modules.member.api.ImportFailureResponse;
import in.gymflow.modules.member.api.ImportSessionResponse;
import in.gymflow.modules.member.api.ImportSessionSummaryResponse;
import in.gymflow.modules.member.domain.MemberImportFailure;
import in.gymflow.modules.member.domain.MemberImportSession;

final class ImportSessionMapper {

	private static final int MAX_RECENT_FAILURES = 10;

	private ImportSessionMapper() {
	}

	static ImportSessionResponse toDetailResponse(MemberImportSession session, List<MemberImportFailure> recentFailures,
			long totalFailureCount) {
		List<ImportSessionResponse.ImportFailureItemResponse> failureItems = recentFailures.stream()
			.limit(MAX_RECENT_FAILURES)
			.map(failure -> new ImportSessionResponse.ImportFailureItemResponse(
					failure.getRowNumber(),
					failure.getFieldName(),
					failure.getErrorCode(),
					failure.getErrorDetail()))
			.toList();

		Map<String, String> links = new LinkedHashMap<>();
		if (totalFailureCount > 0) {
			links.put("failures", "/api/v1/members/import/" + session.getId() + "/failures");
		}

		return new ImportSessionResponse(
				session.getId(),
				session.getStatus().name(),
				session.getFileName(),
				session.getTotalRows(),
				session.getCreatedAt(),
				session.getCompletedAt(),
				new ImportSessionResponse.ImportOptionsResponse(
						session.getDuplicateHandling().name(),
						session.isValidateOnly()),
				new ImportSessionResponse.ImportProgressResponse(
						session.getProcessedRows(),
						session.getSucceededRows(),
						session.getFailedRows(),
						session.getSkippedRows()),
				failureItems,
				totalFailureCount > MAX_RECENT_FAILURES,
				links);
	}

	static ImportSessionSummaryResponse toSummaryResponse(MemberImportSession session) {
		return new ImportSessionSummaryResponse(
				session.getId(),
				session.getStatus().name(),
				session.getFileName(),
				session.getTotalRows(),
				session.getSucceededRows(),
				session.getFailedRows(),
				session.getSkippedRows(),
				session.getCreatedAt(),
				session.getCompletedAt());
	}

	static ImportFailureResponse.FailureRowResponse toFailureRow(int rowNumber, Map<String, String> maskedData,
			List<MemberImportFailure> rowFailures) {
		List<ImportFailureResponse.FailureErrorResponse> errors = rowFailures.stream()
			.map(failure -> new ImportFailureResponse.FailureErrorResponse(
					failure.getFieldName(),
					failure.getErrorCode(),
					failure.getErrorDetail()))
			.toList();
		return new ImportFailureResponse.FailureRowResponse(rowNumber, maskedData, errors);
	}

}

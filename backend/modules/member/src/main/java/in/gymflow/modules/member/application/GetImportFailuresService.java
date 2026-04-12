package in.gymflow.modules.member.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.api.ImportFailureResponse;
import in.gymflow.modules.member.domain.MemberImportFailure;
import in.gymflow.modules.member.domain.MemberImportSession;
import in.gymflow.modules.member.infra.MemberImportFailureRepository;
import in.gymflow.modules.member.infra.MemberImportSessionRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
@Transactional(readOnly = true)
public class GetImportFailuresService {

	private final MemberImportSessionRepository importSessionRepository;

	private final MemberImportFailureRepository importFailureRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public GetImportFailuresService(
			MemberImportSessionRepository importSessionRepository,
			MemberImportFailureRepository importFailureRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.importSessionRepository = importSessionRepository;
		this.importFailureRepository = importFailureRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	public ImportFailureResponse handle(UUID importId) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		MemberImportSession session = this.importSessionRepository
			.findByIdAndOrganizationId(importId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Import session not found"));

		List<MemberImportFailure> allFailures = this.importFailureRepository
			.findByImportSessionIdOrderByRowNumberAscIdAsc(importId);

		// Group failures by row number, preserving order
		Map<Integer, List<MemberImportFailure>> groupedByRow = new LinkedHashMap<>();
		for (MemberImportFailure failure : allFailures) {
			groupedByRow.computeIfAbsent(failure.getRowNumber(), key -> new ArrayList<>()).add(failure);
		}

		List<ImportFailureResponse.FailureRowResponse> failureRows = groupedByRow.entrySet().stream()
			.map(entry -> {
				Map<String, String> maskedData = maskRawData(entry.getValue().getFirst().getRawData());
				return ImportSessionMapper.toFailureRow(entry.getKey(), maskedData, entry.getValue());
			})
			.toList();

		return new ImportFailureResponse(
				importId,
				failureRows,
				new ImportFailureResponse.PageInfoResponse(false, null));
	}

	private Map<String, String> maskRawData(Map<String, String> rawData) {
		if (rawData == null) {
			return Map.of();
		}
		Map<String, String> masked = new LinkedHashMap<>();
		for (Map.Entry<String, String> entry : rawData.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			masked.put(key, switch (key) {
				case "email" -> MemberAuditSupport.maskEmail(value);
				case "phone_number" -> MemberAuditSupport.maskPhoneNumber(value);
				default -> value;
			});
		}
		return masked;
	}

}

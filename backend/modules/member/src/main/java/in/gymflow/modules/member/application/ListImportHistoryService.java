package in.gymflow.modules.member.application;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.api.ImportPageResponse;
import in.gymflow.modules.member.api.ImportSessionSummaryResponse;
import in.gymflow.modules.member.domain.ImportStatus;
import in.gymflow.modules.member.domain.MemberImportSession;
import in.gymflow.modules.member.infra.MemberImportSessionRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
@Transactional(readOnly = true)
public class ListImportHistoryService {

	private static final int DEFAULT_LIMIT = 20;

	private static final int MAX_LIMIT = 100;

	private final MemberImportSessionRepository importSessionRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public ListImportHistoryService(
			MemberImportSessionRepository importSessionRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.importSessionRepository = importSessionRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	public ImportPageResponse handle(Integer limit, String status) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		int effectiveLimit = limit != null ? Math.min(Math.max(limit, 1), MAX_LIMIT) : DEFAULT_LIMIT;

		List<MemberImportSession> sessions;
		if (status != null && !status.isBlank()) {
			ImportStatus importStatus;
			try {
				importStatus = ImportStatus.valueOf(status.toUpperCase());
			}
			catch (IllegalArgumentException exception) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
			}
			sessions = this.importSessionRepository
				.findByOrganizationIdAndStatusOrderByCreatedAtDescIdDesc(organizationId, importStatus,
						org.springframework.data.domain.PageRequest.of(0, effectiveLimit + 1));
		}
		else {
			sessions = this.importSessionRepository
				.findByOrganizationIdOrderByCreatedAtDescIdDesc(organizationId,
						org.springframework.data.domain.PageRequest.of(0, effectiveLimit + 1));
		}

		boolean hasNextPage = sessions.size() > effectiveLimit;
		List<MemberImportSession> page = hasNextPage ? sessions.subList(0, effectiveLimit) : sessions;

		List<ImportSessionSummaryResponse> items = page.stream()
			.map(ImportSessionMapper::toSummaryResponse)
			.toList();

		String endCursor = null;
		if (hasNextPage && !page.isEmpty()) {
			MemberImportSession last = page.getLast();
			endCursor = java.util.Base64.getUrlEncoder().withoutPadding()
				.encodeToString((last.getCreatedAt().toString() + "|" + last.getId().toString()).getBytes());
		}

		return new ImportPageResponse(items, new ImportPageResponse.PageInfoResponse(hasNextPage, endCursor));
	}

}

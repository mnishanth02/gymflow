package in.gymflow.modules.member.application;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.api.ImportSessionResponse;
import in.gymflow.modules.member.domain.MemberImportFailure;
import in.gymflow.modules.member.domain.MemberImportSession;
import in.gymflow.modules.member.infra.MemberImportFailureRepository;
import in.gymflow.modules.member.infra.MemberImportSessionRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
@Transactional(readOnly = true)
public class GetImportStatusService {

	private final MemberImportSessionRepository importSessionRepository;

	private final MemberImportFailureRepository importFailureRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	public GetImportStatusService(
			MemberImportSessionRepository importSessionRepository,
			MemberImportFailureRepository importFailureRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver) {
		this.importSessionRepository = importSessionRepository;
		this.importFailureRepository = importFailureRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
	}

	public ImportSessionResponse handle(UUID importId) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		MemberImportSession session = this.importSessionRepository
			.findByIdAndOrganizationId(importId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Import session not found"));

		List<MemberImportFailure> recentFailures = this.importFailureRepository
			.findByImportSessionIdOrderByRowNumberAscIdAsc(importId, PageRequest.of(0, 10));
		long totalFailureCount = this.importFailureRepository.countByImportSessionId(importId);

		return ImportSessionMapper.toDetailResponse(session, recentFailures, totalFailureCount);
	}

}

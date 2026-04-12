package in.gymflow.modules.member.api;

import java.net.URI;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import in.gymflow.modules.member.application.GetImportFailuresService;
import in.gymflow.modules.member.application.GetImportStatusService;
import in.gymflow.modules.member.application.InitiateMemberImportService;
import in.gymflow.modules.member.application.ListImportHistoryService;
import in.gymflow.modules.member.application.command.InitiateImportCommand;

@RestController
@RequestMapping("/api/v1/members/import")
@Tag(name = "Member Import", description = "Bulk member import operations")
public class MemberImportController {

	private final InitiateMemberImportService initiateMemberImportService;

	private final GetImportStatusService getImportStatusService;

	private final ListImportHistoryService listImportHistoryService;

	private final GetImportFailuresService getImportFailuresService;

	public MemberImportController(
			InitiateMemberImportService initiateMemberImportService,
			GetImportStatusService getImportStatusService,
			ListImportHistoryService listImportHistoryService,
			GetImportFailuresService getImportFailuresService) {
		this.initiateMemberImportService = initiateMemberImportService;
		this.getImportStatusService = getImportStatusService;
		this.listImportHistoryService = listImportHistoryService;
		this.getImportFailuresService = getImportFailuresService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("@memberAuthorization.canImportMembers()")
	@Operation(summary = "Initiate bulk member import from CSV file")
	public ResponseEntity<ImportSessionResponse> initiateImport(
			@RequestPart("file") MultipartFile file,
			@RequestPart(value = "options", required = false) ImportMembersRequest options,
			@RequestHeader("Idempotency-Key") UUID idempotencyKey) {
		ImportMembersRequest effectiveOptions = options != null ? options : new ImportMembersRequest(null, null);
		InitiateImportCommand command = new InitiateImportCommand(
				effectiveOptions.effectiveDuplicateHandling(),
				effectiveOptions.effectiveValidateOnly());

		ImportSessionResponse response = this.initiateMemberImportService.handle(file, command, idempotencyKey);

		return ResponseEntity.accepted()
			.location(URI.create("/api/v1/members/import/" + response.importId()))
			.body(response);
	}

	@GetMapping("/{importId}")
	@PreAuthorize("@memberAuthorization.canImportMembers()")
	@Operation(summary = "Get import session status and progress")
	public ImportSessionResponse getImportStatus(@PathVariable UUID importId) {
		return this.getImportStatusService.handle(importId);
	}

	@GetMapping
	@PreAuthorize("@memberAuthorization.canImportMembers()")
	@Operation(summary = "List import history for the organization")
	public ImportPageResponse listImportHistory(
			@RequestParam(required = false) Integer limit,
			@RequestParam(required = false) String status) {
		return this.listImportHistoryService.handle(limit, status);
	}

	@GetMapping("/{importId}/failures")
	@PreAuthorize("@memberAuthorization.canImportMembers()")
	@Operation(summary = "Get detailed failure report for an import session")
	public ImportFailureResponse getImportFailures(@PathVariable UUID importId) {
		return this.getImportFailuresService.handle(importId);
	}

}

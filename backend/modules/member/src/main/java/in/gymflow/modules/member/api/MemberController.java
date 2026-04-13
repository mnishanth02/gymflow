package in.gymflow.modules.member.api;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import in.gymflow.modules.member.application.CreateMemberCommand;
import in.gymflow.modules.member.application.CreateMemberService;
import in.gymflow.modules.member.application.BulkMemberActionCommand;
import in.gymflow.modules.member.application.BulkMemberActionService;
import in.gymflow.modules.member.application.GetMemberProfileService;
import in.gymflow.modules.member.application.GetMemberQrCodeService;
import in.gymflow.modules.member.application.MemberSearchCriteria;
import in.gymflow.modules.member.application.ListMembersService;
import in.gymflow.modules.member.application.MemberPhotoUpload;
import in.gymflow.modules.member.application.ReplaceMemberPhotoService;
import in.gymflow.modules.member.application.UpdateMemberCommand;
import in.gymflow.modules.member.application.UpdateMemberService;
import in.gymflow.modules.member.domain.MemberStatus;

@RestController
@RequestMapping("/api/v1/members")
@Tag(name = "Member", description = "Member registration and profile management")
public class MemberController {

	private final CreateMemberService createMemberService;

	private final ListMembersService listMembersService;

	private final GetMemberProfileService getMemberProfileService;

	private final UpdateMemberService updateMemberService;

	private final ReplaceMemberPhotoService replaceMemberPhotoService;

	private final GetMemberQrCodeService getMemberQrCodeService;

	private final BulkMemberActionService bulkMemberActionService;

	public MemberController(
			CreateMemberService createMemberService,
			ListMembersService listMembersService,
			GetMemberProfileService getMemberProfileService,
			UpdateMemberService updateMemberService,
			ReplaceMemberPhotoService replaceMemberPhotoService,
			GetMemberQrCodeService getMemberQrCodeService,
			BulkMemberActionService bulkMemberActionService) {
		this.createMemberService = createMemberService;
		this.listMembersService = listMembersService;
		this.getMemberProfileService = getMemberProfileService;
		this.updateMemberService = updateMemberService;
		this.replaceMemberPhotoService = replaceMemberPhotoService;
		this.getMemberQrCodeService = getMemberQrCodeService;
		this.bulkMemberActionService = bulkMemberActionService;
	}

	@PostMapping
	@PreAuthorize("@memberAuthorization.canCreateMembers()")
	@Operation(summary = "Create member", operationId = "createMember",
			responses = {
				@ApiResponse(responseCode = "201", description = "Member created",
						headers = @Header(name = "Location", description = "URL of created member")),
				@ApiResponse(responseCode = "400", description = "Invalid request or missing tenant scope"),
				@ApiResponse(responseCode = "409", description = "Duplicate member email, phone, or identifier")
			})
	public ResponseEntity<MemberProfileResponse> createMember(
			@Valid @RequestPart("profile") CreateMemberProfileRequest request,
			@RequestPart("photo") MultipartFile photo) {
		var profile = this.createMemberService.handle(new CreateMemberCommand(
				request.fullName(),
				request.email(),
				request.phoneNumber(),
				this.toPhotoUpload(photo)));

		var location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{memberId}")
			.buildAndExpand(profile.id())
			.toUri();

		return ResponseEntity.created(location)
			.body(MemberProfileResponse.from(profile));
	}

	@GetMapping
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "List members", operationId = "listMembers",
			responses = {
				@ApiResponse(responseCode = "200", description = "Member list"),
				@ApiResponse(responseCode = "400", description = "Missing or invalid organization tenant scope")
			})
	public MemberSearchPageResponse listMembers(
			@Parameter(description = "Search across member code, name, email, and phone number")
			@RequestParam(name = "q", required = false) String query,
			@RequestParam(name = "status", required = false) List<MemberStatus> status,
			@RequestParam(name = "createdFrom", required = false) Instant createdFrom,
			@RequestParam(name = "createdTo", required = false) Instant createdTo,
			@RequestParam(name = "tagId", required = false) List<UUID> tagId,
			@RequestParam(name = "limit", required = false) Integer limit,
			@RequestParam(name = "after", required = false) String after) {
		return MemberSearchPageResponse.from(this.listMembersService.handle(
				MemberSearchCriteria.create(query, status, createdFrom, createdTo, tagId, limit, after)));
	}

	@GetMapping("/{memberId}")
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "Get member profile", operationId = "getMemberProfile",
			responses = {
				@ApiResponse(responseCode = "200", description = "Member profile"),
				@ApiResponse(responseCode = "404", description = "Member not found")
			})
	public MemberProfileResponse getMember(@PathVariable UUID memberId) {
		return MemberProfileResponse.from(this.getMemberProfileService.handle(memberId));
	}

	@PatchMapping("/{memberId}")
	@PreAuthorize("@memberAuthorization.canUpdateMembers()")
	@Operation(summary = "Update member profile", operationId = "updateMemberProfile",
			description = "Omitted fields remain unchanged. Nullable fields may be cleared explicitly by sending null.",
			responses = {
				@ApiResponse(responseCode = "200", description = "Member profile updated"),
				@ApiResponse(responseCode = "404", description = "Member not found"),
				@ApiResponse(responseCode = "409", description = "Duplicate member email or phone number within the organization")
			})
	public MemberProfileResponse updateMember(@PathVariable UUID memberId, @Valid @RequestBody UpdateMemberRequest request) {
		return MemberProfileResponse.from(this.updateMemberService.handle(memberId, new UpdateMemberCommand(
				request.getFullName(),
				request.isFullNameSet(),
				request.getEmail(),
				request.isEmailSet(),
				request.getPhoneNumber(),
				request.isPhoneNumberSet())));
	}

	@PutMapping("/{memberId}/photo")
	@PreAuthorize("@memberAuthorization.canUpdateMembers()")
	@Operation(summary = "Replace member profile photo", operationId = "replaceMemberPhoto",
			responses = {
				@ApiResponse(responseCode = "204", description = "Member profile photo replaced"),
				@ApiResponse(responseCode = "404", description = "Member not found")
			})
	public ResponseEntity<Void> replaceMemberPhoto(@PathVariable UUID memberId, @RequestPart("photo") MultipartFile photo) {
		this.replaceMemberPhotoService.handle(memberId, this.toPhotoUpload(photo));
		return ResponseEntity.noContent().build();
	}

	@GetMapping(value = "/{memberId}/qr", produces = MediaType.IMAGE_PNG_VALUE)
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "Get member QR code", operationId = "getMemberQrCode",
			description = "Returns a renderable QR artifact backed by a short-lived signed payload.",
			responses = {
				@ApiResponse(responseCode = "200", description = "Member QR code image"),
				@ApiResponse(responseCode = "404", description = "Member not found")
			})
	public ResponseEntity<byte[]> getMemberQrCode(@PathVariable UUID memberId) {
		return ResponseEntity.ok()
			.cacheControl(CacheControl.noStore())
			.contentType(MediaType.IMAGE_PNG)
			.body(this.getMemberQrCodeService.handle(memberId));
	}

	@PostMapping("/bulk-actions")
	@PreAuthorize("@memberAuthorization.canManageMemberTags()")
	@Operation(summary = "Execute a bulk member action", operationId = "bulkMemberAction")
	public BulkMemberActionResponse bulkMemberAction(
			@Valid @RequestBody BulkMemberActionRequest request,
			@RequestHeader("Idempotency-Key") UUID idempotencyKey) {
		return this.bulkMemberActionService.handle(
				BulkMemberActionCommand.create(request.memberIds(), request.action(), request.tagId()),
				idempotencyKey);
	}

	private MemberPhotoUpload toPhotoUpload(MultipartFile photo) {
		if (photo == null || photo.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo is required");
		}
		try {
			return new MemberPhotoUpload(photo.getOriginalFilename(), photo.getContentType(), photo.getBytes());
		}
		catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to read uploaded profile photo", exception);
		}
	}

}

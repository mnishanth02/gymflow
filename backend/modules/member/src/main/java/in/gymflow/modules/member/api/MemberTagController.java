package in.gymflow.modules.member.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.gymflow.modules.member.application.AssignMemberTagService;
import in.gymflow.modules.member.application.CreateMemberTagService;
import in.gymflow.modules.member.application.ListMemberTagsService;
import in.gymflow.modules.member.application.RemoveMemberTagService;
import in.gymflow.modules.member.application.UpdateMemberTagService;

@RestController
@Tag(name = "Member Tag", description = "Member tag catalog and assignment management")
public class MemberTagController {

	private final ListMemberTagsService listMemberTagsService;

	private final CreateMemberTagService createMemberTagService;

	private final UpdateMemberTagService updateMemberTagService;

	private final AssignMemberTagService assignMemberTagService;

	private final RemoveMemberTagService removeMemberTagService;

	public MemberTagController(
			ListMemberTagsService listMemberTagsService,
			CreateMemberTagService createMemberTagService,
			UpdateMemberTagService updateMemberTagService,
			AssignMemberTagService assignMemberTagService,
			RemoveMemberTagService removeMemberTagService) {
		this.listMemberTagsService = listMemberTagsService;
		this.createMemberTagService = createMemberTagService;
		this.updateMemberTagService = updateMemberTagService;
		this.assignMemberTagService = assignMemberTagService;
		this.removeMemberTagService = removeMemberTagService;
	}

	@GetMapping("/api/v1/member-tags")
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "List member tags for the organization")
	public List<MemberTagResponse> listMemberTags(@RequestParam(name = "includeArchived", defaultValue = "false") boolean includeArchived) {
		return this.listMemberTagsService.handle(includeArchived)
			.stream()
			.map(MemberTagResponse::from)
			.toList();
	}

	@PostMapping("/api/v1/member-tags")
	@PreAuthorize("@memberAuthorization.canManageMemberTags()")
	@Operation(summary = "Create a member tag")
	public ResponseEntity<MemberTagResponse> createMemberTag(@Valid @RequestBody CreateMemberTagRequest request) {
		var tag = this.createMemberTagService.handle(request.name());
		return ResponseEntity.created(URI.create("/api/v1/member-tags/" + tag.getId()))
			.body(MemberTagResponse.from(tag));
	}

	@PatchMapping("/api/v1/member-tags/{tagId}")
	@PreAuthorize("@memberAuthorization.canManageMemberTags()")
	@Operation(summary = "Rename or archive a member tag")
	public MemberTagResponse updateMemberTag(@PathVariable UUID tagId, @Valid @RequestBody UpdateMemberTagRequest request) {
		return MemberTagResponse.from(this.updateMemberTagService.handle(tagId, request.name(), request.archived()));
	}

	@PostMapping("/api/v1/members/{memberId}/tags")
	@PreAuthorize("@memberAuthorization.canManageMemberTags()")
	@Operation(summary = "Assign a tag to one member")
	public ResponseEntity<Void> assignMemberTag(@PathVariable UUID memberId, @Valid @RequestBody AssignMemberTagRequest request) {
		this.assignMemberTagService.handle(memberId, request.tagId());
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/api/v1/members/{memberId}/tags/{tagId}")
	@PreAuthorize("@memberAuthorization.canManageMemberTags()")
	@Operation(summary = "Remove a tag from one member")
	public ResponseEntity<Void> removeMemberTag(@PathVariable UUID memberId, @PathVariable UUID tagId) {
		this.removeMemberTagService.handle(memberId, tagId);
		return ResponseEntity.noContent().build();
	}

}

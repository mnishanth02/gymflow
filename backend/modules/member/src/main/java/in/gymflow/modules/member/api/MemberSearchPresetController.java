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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.gymflow.modules.member.application.CreateMemberSearchPresetService;
import in.gymflow.modules.member.application.DeleteMemberSearchPresetService;
import in.gymflow.modules.member.application.ListMemberSearchPresetsService;
import in.gymflow.modules.member.application.UpdateMemberSearchPresetService;

@RestController
@RequestMapping("/api/v1/member-search-presets")
@Tag(name = "Member Search Preset", description = "Saved member search presets")
public class MemberSearchPresetController {

	private final ListMemberSearchPresetsService listMemberSearchPresetsService;

	private final CreateMemberSearchPresetService createMemberSearchPresetService;

	private final UpdateMemberSearchPresetService updateMemberSearchPresetService;

	private final DeleteMemberSearchPresetService deleteMemberSearchPresetService;

	public MemberSearchPresetController(
			ListMemberSearchPresetsService listMemberSearchPresetsService,
			CreateMemberSearchPresetService createMemberSearchPresetService,
			UpdateMemberSearchPresetService updateMemberSearchPresetService,
			DeleteMemberSearchPresetService deleteMemberSearchPresetService) {
		this.listMemberSearchPresetsService = listMemberSearchPresetsService;
		this.createMemberSearchPresetService = createMemberSearchPresetService;
		this.updateMemberSearchPresetService = updateMemberSearchPresetService;
		this.deleteMemberSearchPresetService = deleteMemberSearchPresetService;
	}

	@GetMapping
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "List member search presets for the current user")
	public List<MemberSearchPresetResponse> listPresets() {
		return this.listMemberSearchPresetsService.handle()
			.stream()
			.map(MemberSearchPresetResponse::from)
			.toList();
	}

	@PostMapping
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "Create a member search preset")
	public ResponseEntity<MemberSearchPresetResponse> createPreset(@Valid @RequestBody CreateMemberSearchPresetRequest request) {
		var preset = this.createMemberSearchPresetService.handle(request.name(), request.filters());
		return ResponseEntity.created(URI.create("/api/v1/member-search-presets/" + preset.getId()))
			.body(MemberSearchPresetResponse.from(preset));
	}

	@PutMapping("/{presetId}")
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "Replace a member search preset")
	public MemberSearchPresetResponse updatePreset(
			@PathVariable UUID presetId,
			@Valid @RequestBody UpdateMemberSearchPresetRequest request) {
		return MemberSearchPresetResponse.from(
				this.updateMemberSearchPresetService.handle(presetId, request.name(), request.filters()));
	}

	@DeleteMapping("/{presetId}")
	@PreAuthorize("@memberAuthorization.canReadMembers()")
	@Operation(summary = "Delete a member search preset")
	public ResponseEntity<Void> deletePreset(@PathVariable UUID presetId) {
		this.deleteMemberSearchPresetService.handle(presetId);
		return ResponseEntity.noContent().build();
	}

}

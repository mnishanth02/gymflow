package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.modules.member.application.CreateMemberSearchPresetService;
import in.gymflow.modules.member.application.DeleteMemberSearchPresetService;
import in.gymflow.modules.member.application.ListMemberSearchPresetsService;
import in.gymflow.modules.member.application.UpdateMemberSearchPresetService;
import in.gymflow.modules.member.domain.MemberSearchPreset;

@ExtendWith(MockitoExtension.class)
class MemberSearchPresetControllerTests {

	@Mock
	private ListMemberSearchPresetsService listMemberSearchPresetsService;

	@Mock
	private CreateMemberSearchPresetService createMemberSearchPresetService;

	@Mock
	private UpdateMemberSearchPresetService updateMemberSearchPresetService;

	@Mock
	private DeleteMemberSearchPresetService deleteMemberSearchPresetService;

	private MemberSearchPresetController memberSearchPresetController;

	private Validator validator;

	@BeforeEach
	void setUp() {
		this.memberSearchPresetController = new MemberSearchPresetController(
				this.listMemberSearchPresetsService,
				this.createMemberSearchPresetService,
				this.updateMemberSearchPresetService,
				this.deleteMemberSearchPresetService);
		this.validator = Validation.buildDefaultValidatorFactory().getValidator();
	}

	@Test
	void listsMemberSearchPresets() {
		MemberSearchPreset preset = createPreset();
		when(this.listMemberSearchPresetsService.handle()).thenReturn(List.of(preset));

		List<MemberSearchPresetResponse> response = this.memberSearchPresetController.listPresets();

		assertThat(response).containsExactly(MemberSearchPresetResponse.from(preset));
	}

	@Test
	void createsAndDeletesMemberSearchPreset() {
		MemberSearchPreset preset = createPreset();
		CreateMemberSearchPresetRequest request = new CreateMemberSearchPresetRequest(
				"Paused members",
				new MemberSearchPresetFiltersRequest(
						1,
						null,
						List.of(),
						null,
						null,
						List.of()));
		when(this.createMemberSearchPresetService.handle(request.name(), request.filters())).thenReturn(preset);

		var createResponse = this.memberSearchPresetController.createPreset(request);
		var deleteResponse = this.memberSearchPresetController.deletePreset(preset.getId());

		assertThat(createResponse.getStatusCode().value()).isEqualTo(201);
		assertThat(createResponse.getBody()).isEqualTo(MemberSearchPresetResponse.from(preset));
		assertThat(deleteResponse.getStatusCode().value()).isEqualTo(204);
		verify(this.deleteMemberSearchPresetService).handle(preset.getId());
	}

	@Test
	void validatesPresetSchemaVersion() {
		CreateMemberSearchPresetRequest request = new CreateMemberSearchPresetRequest(
				"Paused members",
				new MemberSearchPresetFiltersRequest(
						2,
						null,
						List.of(),
						null,
						null,
						List.of()));

		Set<String> invalidFields = this.validator.validate(request)
			.stream()
			.map(violation -> violation.getPropertyPath().toString())
			.collect(java.util.stream.Collectors.toSet());

		assertThat(invalidFields).contains("filters.schemaVersion");
	}

	private static MemberSearchPreset createPreset() {
		MemberSearchPreset preset = new MemberSearchPreset();
		preset.setId(UUID.randomUUID());
		preset.setOrganizationId(UUID.randomUUID());
		preset.setUserAccountId(UUID.randomUUID());
		preset.setName("Paused members");
		preset.setSchemaVersion(1);
		Map<String, Object> filters = new LinkedHashMap<>();
		filters.put("q", null);
		filters.put("status", List.of("PAUSED"));
		filters.put("createdFrom", "2026-04-01T00:00:00Z");
		filters.put("createdTo", "2026-05-01T00:00:00Z");
		filters.put("tagId", List.of());
		preset.setFilters(filters);
		preset.setCreatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		preset.setUpdatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		return preset;
	}

}

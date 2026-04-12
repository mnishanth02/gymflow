package in.gymflow.modules.gym.api;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.gymflow.modules.gym.application.GymSummary;
import in.gymflow.modules.gym.application.ListGymsService;

@RestController
@RequestMapping("/api/v1/gyms")
@Tag(name = "Gym", description = "Gym management endpoints")
public class GymController {

	private final ListGymsService listGymsService;

	public GymController(ListGymsService listGymsService) {
		this.listGymsService = listGymsService;
	}

	@GetMapping
	@Operation(summary = "List gyms", operationId = "listGyms",
			responses = @ApiResponse(responseCode = "200", description = "Gym list"))
	public List<GymSummary> listGyms() {
		return this.listGymsService.handle();
	}

}

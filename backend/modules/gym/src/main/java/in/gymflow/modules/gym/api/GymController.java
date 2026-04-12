package in.gymflow.modules.gym.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.gymflow.modules.gym.application.GymSummary;
import in.gymflow.modules.gym.application.ListGymsService;

@RestController
@RequestMapping("/api/v1/gyms")
public class GymController {

	private final ListGymsService listGymsService;

	public GymController(ListGymsService listGymsService) {
		this.listGymsService = listGymsService;
	}

	@GetMapping
	public List<GymSummary> listGyms() {
		return this.listGymsService.handle();
	}

}

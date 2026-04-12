package in.gymflow.modules.member.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import in.gymflow.modules.member.application.CreateMemberCommand;
import in.gymflow.modules.member.application.CreateMemberService;
import in.gymflow.modules.member.application.GetMemberProfileService;
import in.gymflow.modules.member.application.ListMembersService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

	private final CreateMemberService createMemberService;

	private final ListMembersService listMembersService;

	private final GetMemberProfileService getMemberProfileService;

	public MemberController(
			CreateMemberService createMemberService,
			ListMembersService listMembersService,
			GetMemberProfileService getMemberProfileService) {
		this.createMemberService = createMemberService;
		this.listMembersService = listMembersService;
		this.getMemberProfileService = getMemberProfileService;
	}

	@PostMapping
	public ResponseEntity<MemberProfileResponse> createMember(@Valid @RequestBody CreateMemberRequest request) {
		var profile = this.createMemberService.handle(new CreateMemberCommand(
				request.fullName(),
				request.email(),
				request.phoneNumber()));

		var location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{memberId}")
			.buildAndExpand(profile.id())
			.toUri();

		return ResponseEntity.created(location)
			.body(MemberProfileResponse.from(profile));
	}

	@GetMapping
	public List<MemberSummaryResponse> listMembers(@RequestParam(name = "q", required = false) String query) {
		return this.listMembersService.handle(query)
			.stream()
			.map(MemberSummaryResponse::from)
			.toList();
	}

	@GetMapping("/{memberId}")
	public MemberProfileResponse getMember(@PathVariable UUID memberId) {
		return MemberProfileResponse.from(this.getMemberProfileService.handle(memberId));
	}

}

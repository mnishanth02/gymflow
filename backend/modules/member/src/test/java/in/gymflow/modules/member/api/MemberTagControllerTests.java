package in.gymflow.modules.member.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.modules.member.application.AssignMemberTagService;
import in.gymflow.modules.member.application.CreateMemberTagService;
import in.gymflow.modules.member.application.ListMemberTagsService;
import in.gymflow.modules.member.application.RemoveMemberTagService;
import in.gymflow.modules.member.application.UpdateMemberTagService;
import in.gymflow.modules.member.domain.MemberTag;

@ExtendWith(MockitoExtension.class)
class MemberTagControllerTests {

	@Mock
	private ListMemberTagsService listMemberTagsService;

	@Mock
	private CreateMemberTagService createMemberTagService;

	@Mock
	private UpdateMemberTagService updateMemberTagService;

	@Mock
	private AssignMemberTagService assignMemberTagService;

	@Mock
	private RemoveMemberTagService removeMemberTagService;

	private MemberTagController memberTagController;

	@BeforeEach
	void setUp() {
		this.memberTagController = new MemberTagController(
				this.listMemberTagsService,
				this.createMemberTagService,
				this.updateMemberTagService,
				this.assignMemberTagService,
				this.removeMemberTagService);
	}

	@Test
	void listsMemberTags() {
		MemberTag tag = new MemberTag();
		tag.setId(UUID.randomUUID());
		tag.setOrganizationId(UUID.randomUUID());
		tag.setName("vip");
		tag.setCreatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		tag.setUpdatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		when(this.listMemberTagsService.handle(false)).thenReturn(List.of(tag));

		List<MemberTagResponse> response = this.memberTagController.listMemberTags(false);

		assertThat(response).containsExactly(MemberTagResponse.from(tag));
	}

	@Test
	void createsMemberTag() {
		MemberTag tag = new MemberTag();
		tag.setId(UUID.randomUUID());
		tag.setOrganizationId(UUID.randomUUID());
		tag.setName("vip");
		tag.setCreatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		tag.setUpdatedAt(Instant.parse("2026-04-12T09:30:00Z"));
		when(this.createMemberTagService.handle("vip")).thenReturn(tag);

		var response = this.memberTagController.createMemberTag(new CreateMemberTagRequest("vip"));

		assertThat(response.getStatusCode().value()).isEqualTo(201);
		assertThat(response.getBody()).isEqualTo(MemberTagResponse.from(tag));
	}

	@Test
	void assignsAndRemovesMemberTag() {
		UUID memberId = UUID.randomUUID();
		UUID tagId = UUID.randomUUID();

		var assignResponse = this.memberTagController.assignMemberTag(memberId, new AssignMemberTagRequest(tagId));
		var removeResponse = this.memberTagController.removeMemberTag(memberId, tagId);

		assertThat(assignResponse.getStatusCode().value()).isEqualTo(204);
		assertThat(removeResponse.getStatusCode().value()).isEqualTo(204);
		verify(this.assignMemberTagService).handle(memberId, tagId);
		verify(this.removeMemberTagService).handle(memberId, tagId);
	}

}

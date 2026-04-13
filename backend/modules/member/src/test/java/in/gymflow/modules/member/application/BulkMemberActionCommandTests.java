package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.domain.BulkMemberActionType;

class BulkMemberActionCommandTests {

	@Test
	void deduplicatesMemberIdsAndBuildsStableRequestHash() {
		UUID memberId = UUID.randomUUID();
		UUID anotherMemberId = UUID.randomUUID();
		UUID tagId = UUID.randomUUID();

		BulkMemberActionCommand command = BulkMemberActionCommand.create(
				List.of(memberId, anotherMemberId, memberId),
				BulkMemberActionType.ASSIGN_TAG,
				tagId);

		assertThat(command.memberIds()).containsExactly(memberId, anotherMemberId);
		assertThat(command.requestHash()).isEqualTo(BulkMemberActionCommand.create(
				List.of(anotherMemberId, memberId),
				BulkMemberActionType.ASSIGN_TAG,
				tagId).requestHash());
	}

	@Test
	void rejectsMissingTagId() {
		assertThatThrownBy(() -> BulkMemberActionCommand.create(
				List.of(UUID.randomUUID()),
				BulkMemberActionType.ASSIGN_TAG,
				null))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getReason())
				.isEqualTo("tagId is required for member bulk tag actions"));
	}

}

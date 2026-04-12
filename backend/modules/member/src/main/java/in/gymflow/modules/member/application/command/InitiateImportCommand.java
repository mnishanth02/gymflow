package in.gymflow.modules.member.application.command;

import in.gymflow.modules.member.domain.DuplicateHandling;

public record InitiateImportCommand(
		DuplicateHandling duplicateHandling,
		boolean validateOnly) {

	public InitiateImportCommand {
		if (duplicateHandling == null) {
			duplicateHandling = DuplicateHandling.REJECT;
		}
	}

}

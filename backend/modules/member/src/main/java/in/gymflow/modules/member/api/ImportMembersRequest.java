package in.gymflow.modules.member.api;

import in.gymflow.modules.member.domain.DuplicateHandling;

public record ImportMembersRequest(
		DuplicateHandling duplicateHandling,
		Boolean validateOnly) {

	public DuplicateHandling effectiveDuplicateHandling() {
		return this.duplicateHandling != null ? this.duplicateHandling : DuplicateHandling.REJECT;
	}

	public boolean effectiveValidateOnly() {
		return this.validateOnly != null && this.validateOnly;
	}

}

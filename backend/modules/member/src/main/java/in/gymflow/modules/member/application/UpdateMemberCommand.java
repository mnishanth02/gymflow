package in.gymflow.modules.member.application;

public record UpdateMemberCommand(
		String fullName,
		boolean fullNameSet,
		String email,
		boolean emailSet,
		String phoneNumber,
		boolean phoneNumberSet) {

	public boolean isEmpty() {
		return !this.fullNameSet && !this.emailSet && !this.phoneNumberSet;
	}

}

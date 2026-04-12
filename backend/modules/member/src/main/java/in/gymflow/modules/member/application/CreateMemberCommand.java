package in.gymflow.modules.member.application;

public record CreateMemberCommand(String fullName, String email, String phoneNumber, MemberPhotoUpload photo) {
}

package in.gymflow.modules.member.application;

import java.util.Objects;

public record MemberPhotoUpload(String originalFilename, String contentType, byte[] content) {

	public MemberPhotoUpload {
		content = content == null ? null : content.clone();
		Objects.requireNonNull(content, "content must not be null");
	}

	@Override
	public byte[] content() {
		return this.content.clone();
	}

	public int size() {
		return this.content.length;
	}

}

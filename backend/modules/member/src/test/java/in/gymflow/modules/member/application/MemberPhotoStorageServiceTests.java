package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.storage.ObjectStorage;
import in.gymflow.storage.ObjectUploadRequest;

@ExtendWith(MockitoExtension.class)
class MemberPhotoStorageServiceTests {

	@Mock
	private ObjectStorage objectStorage;

	private MemberPhotoStorageService memberPhotoStorageService;

	@BeforeEach
	void setUp() {
		MemberProperties memberProperties = new MemberProperties();
		memberProperties.getPhoto().setMaxSizeBytes(1024);
		this.memberPhotoStorageService = new MemberPhotoStorageService(this.objectStorage, memberProperties);
	}

	@Test
	void storesValidatedPngUnderOrganizationScopedObjectKey() throws Exception {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		byte[] pngBytes = pngBytes();

		this.memberPhotoStorageService.storeProfilePhoto(
				organizationId,
				memberId,
				new MemberPhotoUpload("member.png", "image/png", pngBytes));

		verify(this.objectStorage).putObject(argThat((ObjectUploadRequest request) -> request.objectKey()
				.startsWith("organizations/" + organizationId + "/members/" + memberId + "/profile-photo/")
				&& request.objectKey().endsWith(".png")
				&& "image/png".equals(request.contentType())
				&& request.contentLength() == pngBytes.length));
	}

	@Test
	void rejectsFilesWhoseDeclaredContentTypeDoesNotMatchDetectedImageType() throws Exception {
		assertThatThrownBy(() -> this.memberPhotoStorageService.storeProfilePhoto(
				UUID.randomUUID(),
				UUID.randomUUID(),
				new MemberPhotoUpload("member.png", "image/jpeg", pngBytes())))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void rejectsNonImageContent() {
		assertThatThrownBy(() -> this.memberPhotoStorageService.storeProfilePhoto(
				UUID.randomUUID(),
				UUID.randomUUID(),
				new MemberPhotoUpload("member.txt", "text/plain", new byte[] {1, 2, 3, 4})))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void rejectsOversizedPhoto() {
		byte[] oversizedContent = new byte[2048];
		assertThatThrownBy(() -> this.memberPhotoStorageService.storeProfilePhoto(
				UUID.randomUUID(),
				UUID.randomUUID(),
				new MemberPhotoUpload("member.png", "image/png", oversizedContent)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void rejectsPhotosWhosePixelCountExceedsConfiguredLimit() throws Exception {
		MemberProperties memberProperties = new MemberProperties();
		memberProperties.getPhoto().setMaxSizeBytes(10_000);
		memberProperties.getPhoto().setMaxPixelCount(1_000);
		this.memberPhotoStorageService = new MemberPhotoStorageService(this.objectStorage, memberProperties);

		assertThatThrownBy(() -> this.memberPhotoStorageService.storeProfilePhoto(
				UUID.randomUUID(),
				UUID.randomUUID(),
				new MemberPhotoUpload("member.png", "image/png", pngBytes(50, 50))))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	private static byte[] pngBytes() throws IOException {
		return pngBytes(1, 1);
	}

	private static byte[] pngBytes(int width, int height) throws IOException {
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		ImageIO.write(image, "png", outputStream);
		return outputStream.toByteArray();
	}

}

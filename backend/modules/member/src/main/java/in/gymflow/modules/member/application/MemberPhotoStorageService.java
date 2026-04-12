package in.gymflow.modules.member.application;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.storage.ObjectStorage;
import in.gymflow.storage.ObjectStorageException;
import in.gymflow.storage.ObjectUploadRequest;

@Service
public class MemberPhotoStorageService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MemberPhotoStorageService.class);

	private final ObjectStorage objectStorage;

	private final MemberProperties memberProperties;

	public MemberPhotoStorageService(ObjectStorage objectStorage, MemberProperties memberProperties) {
		this.objectStorage = objectStorage;
		this.memberProperties = memberProperties;
	}

	public String storeProfilePhoto(UUID organizationId, UUID memberId, MemberPhotoUpload photoUpload) {
		if (photoUpload == null || photoUpload.size() == 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo is required");
		}

		byte[] content = photoUpload.content();
		if (content.length > this.memberProperties.getPhoto().getMaxSizeBytes()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo exceeds the configured size limit");
		}

		DetectedPhoto detectedPhoto = this.detectPhoto(photoUpload.contentType(), content);
		String objectKey = "organizations/%s/members/%s/profile-photo/%s.%s".formatted(
				organizationId,
				memberId,
				UUID.randomUUID(),
				detectedPhoto.fileExtension());

		try {
			this.objectStorage.putObject(new ObjectUploadRequest(
					objectKey,
					new ByteArrayInputStream(content),
					content.length,
					detectedPhoto.contentType()));
		}
		catch (ObjectStorageException exception) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Failed to store member profile photo", exception);
		}

		return objectKey;
	}

	public void cleanupObjectQuietly(String objectKey, String reason) {
		if (!StringUtils.hasText(objectKey)) {
			return;
		}
		try {
			this.objectStorage.deleteObject(objectKey);
		}
		catch (RuntimeException exception) {
			LOGGER.warn("Best-effort cleanup failed for member photo object '{}' after {}", objectKey, reason, exception);
		}
	}

	private DetectedPhoto detectPhoto(String declaredContentType, byte[] content) {
		DetectedPhoto detectedPhoto = this.detectByMagicBytes(content);
		if (detectedPhoto == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo must be a valid PNG or JPEG image");
		}

		this.validateImageDimensions(content);

		if (StringUtils.hasText(declaredContentType)) {
			String normalizedDeclaredType = declaredContentType.trim().toLowerCase(Locale.ROOT);
			if (!normalizedDeclaredType.equals(detectedPhoto.contentType())
					&& !("image/jpg".equals(normalizedDeclaredType) && "image/jpeg".equals(detectedPhoto.contentType()))) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo content type does not match the uploaded file");
			}
		}

		return detectedPhoto;
	}

	private void validateImageDimensions(byte[] content) {
		try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
			if (imageInputStream == null) {
				throw invalidPhoto();
			}

			Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInputStream);
			if (!readers.hasNext()) {
				throw invalidPhoto();
			}

			ImageReader reader = readers.next();
			try {
				reader.setInput(imageInputStream, true, true);
				int width = reader.getWidth(0);
				int height = reader.getHeight(0);
				long pixelCount = (long) width * height;
				if (width <= 0 || height <= 0 || pixelCount > this.memberProperties.getPhoto().getMaxPixelCount()) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"Profile photo dimensions exceed the configured limit");
				}
			}
			finally {
				reader.dispose();
			}
		}
		catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo must be a valid PNG or JPEG image", exception);
		}
	}

	private ResponseStatusException invalidPhoto() {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile photo must be a valid PNG or JPEG image");
	}

	private DetectedPhoto detectByMagicBytes(byte[] content) {
		if (content.length >= 8
				&& HexFormat.of().formatHex(content, 0, 8).equalsIgnoreCase("89504e470d0a1a0a")) {
			return new DetectedPhoto("image/png", "png");
		}
		if (content.length >= 3
				&& (content[0] & 0xFF) == 0xFF
				&& (content[1] & 0xFF) == 0xD8
				&& (content[2] & 0xFF) == 0xFF) {
			return new DetectedPhoto("image/jpeg", "jpg");
		}
		return null;
	}

	private record DetectedPhoto(String contentType, String fileExtension) {
	}

}

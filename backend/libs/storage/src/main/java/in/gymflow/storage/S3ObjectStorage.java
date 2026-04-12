package in.gymflow.storage;

import org.springframework.util.StringUtils;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

class S3ObjectStorage implements ObjectStorage {

	private final S3Client s3Client;

	private final StorageProperties properties;

	S3ObjectStorage(S3Client s3Client, StorageProperties properties) {
		this.s3Client = s3Client;
		this.properties = properties;
	}

	@Override
	public void putObject(ObjectUploadRequest request) {
		PutObjectRequest.Builder putObjectRequest = PutObjectRequest.builder()
			.bucket(this.properties.getBucket())
			.key(request.objectKey());

		if (StringUtils.hasText(request.contentType())) {
			putObjectRequest.contentType(request.contentType());
		}

		try {
			this.s3Client.putObject(
				putObjectRequest.build(),
				RequestBody.fromInputStream(request.inputStream(), request.contentLength()));
		}
		catch (SdkException exception) {
			throw new ObjectStorageException("Failed to store object '%s'".formatted(request.objectKey()), exception);
		}
	}

	@Override
	public void deleteObject(String objectKey) {
		try {
			this.s3Client.deleteObject(DeleteObjectRequest.builder()
				.bucket(this.properties.getBucket())
				.key(objectKey)
				.build());
		}
		catch (SdkException exception) {
			throw new ObjectStorageException("Failed to delete object '%s'".formatted(objectKey), exception);
		}
	}

}

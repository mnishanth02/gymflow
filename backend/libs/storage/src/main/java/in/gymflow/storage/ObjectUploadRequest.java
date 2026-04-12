package in.gymflow.storage;

import java.io.InputStream;
import java.util.Objects;

public record ObjectUploadRequest(
		String objectKey,
		InputStream inputStream,
		long contentLength,
		String contentType) {

	public ObjectUploadRequest {
		Objects.requireNonNull(objectKey, "objectKey must not be null");
		Objects.requireNonNull(inputStream, "inputStream must not be null");
		if (contentLength < 0) {
			throw new IllegalArgumentException("contentLength must be greater than or equal to zero");
		}
	}

}

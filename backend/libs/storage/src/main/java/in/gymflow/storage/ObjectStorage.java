package in.gymflow.storage;

public interface ObjectStorage {

	void putObject(ObjectUploadRequest request);

	void deleteObject(String objectKey);

}

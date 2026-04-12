package in.gymflow.storage;

import java.net.URI;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(StorageProperties.class)
public class StorageConfiguration {

	@Bean
	@ConditionalOnMissingBean
	S3Client s3Client(StorageProperties properties) {
		return S3Client.builder()
			.endpointOverride(URI.create(properties.getEndpoint()))
			.credentialsProvider(StaticCredentialsProvider.create(
				AwsBasicCredentials.create(properties.getAccessKey(), properties.getSecretKey())))
			.region(Region.of(properties.getRegion()))
			.serviceConfiguration(S3Configuration.builder()
				.pathStyleAccessEnabled(properties.isPathStyleAccessEnabled())
				.build())
			.build();
	}

	@Bean
	@ConditionalOnMissingBean(ObjectStorage.class)
	ObjectStorage objectStorage(S3Client s3Client, StorageProperties properties) {
		return new S3ObjectStorage(s3Client, properties);
	}

}

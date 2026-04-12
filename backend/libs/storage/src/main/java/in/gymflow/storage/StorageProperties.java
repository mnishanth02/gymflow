package in.gymflow.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Validated
@ConfigurationProperties(prefix = "gymflow.storage")
public class StorageProperties {

	@NotBlank
	private String endpoint = "http://localhost:9000";

	@NotBlank
	private String accessKey = "gymflow";

	@NotBlank
	private String secretKey = "gymflow123";

	@NotBlank
	private String bucket = "gymflow-local";

	@NotBlank
	private String region = "us-east-1";

	private boolean pathStyleAccessEnabled = true;

}

package in.gymflow.modules.member.application;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Validated
@ConfigurationProperties(prefix = "gymflow.member")
public class MemberProperties {

	@Valid
	private Photo photo = new Photo();

	@Valid
	private Qr qr = new Qr();

	@Setter
	@Getter
	public static class Photo {

		@Min(1)
		private long maxSizeBytes = 5L * 1024 * 1024;

		@Min(1)
		private long maxPixelCount = 16_000_000L;

	}

	@Setter
	@Getter
	public static class Qr {

		@NotBlank
		@Size(min = 32)
		private String signingSecret;

		private Duration ttl = Duration.ofMinutes(5);

		@Min(128)
		private int size = 256;

	}

}

package in.gymflow.tenancy;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gymflow.tenancy")
public class TenancyProperties {

	private final Headers headers = new Headers();

	public Headers getHeaders() {
		return this.headers;
	}

	public static class Headers {

		private String organizationId = "X-Organization-Id";

		private String gymId = "X-Gym-Id";

		public String getOrganizationId() {
			return this.organizationId;
		}

		public void setOrganizationId(String organizationId) {
			this.organizationId = organizationId;
		}

		public String getGymId() {
			return this.gymId;
		}

		public void setGymId(String gymId) {
			this.gymId = gymId;
		}

	}

}

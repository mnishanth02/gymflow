package in.gymflow.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Setter
@Getter
@ConfigurationProperties(prefix = "gymflow.security")
public class GymflowSecurityProperties {

	private boolean authenticationEnabled;

}

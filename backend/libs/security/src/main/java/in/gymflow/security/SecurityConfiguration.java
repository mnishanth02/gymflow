package in.gymflow.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
@EnableConfigurationProperties(GymflowSecurityProperties.class)
public class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, GymflowSecurityProperties properties) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(authorize -> {
				authorize
					.requestMatchers(
						"/actuator/health",
						"/actuator/info",
						"/actuator/prometheus",
						"/swagger-ui.html",
						"/swagger-ui/**",
						"/v3/api-docs/**")
					.permitAll();

				if (properties.isAuthenticationEnabled()) {
					authorize.anyRequest().authenticated();
				}
				else {
					authorize.anyRequest().permitAll();
				}
			});

		if (properties.isAuthenticationEnabled()) {
			http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
		}

		return http.build();
	}

	@Bean
	CurrentUserProvider currentUserProvider() {
		return new CurrentUserProvider();
	}

}

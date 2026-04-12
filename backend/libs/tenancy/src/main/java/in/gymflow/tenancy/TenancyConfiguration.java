package in.gymflow.tenancy;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(TenancyProperties.class)
public class TenancyConfiguration {

	@Bean
	TenantContextHolder tenantContextHolder() {
		TenantContextHolder tenantContextHolder = new TenantContextHolder();
		TenancyRuntime.setTenantContextHolder(tenantContextHolder);
		return tenantContextHolder;
	}

	@Bean
	TenantContextFilter tenantContextFilter(TenantContextHolder tenantContextHolder, TenancyProperties tenancyProperties) {
		return new TenantContextFilter(tenantContextHolder, tenancyProperties);
	}

	@Bean
	FilterRegistrationBean<TenantContextFilter> tenantContextFilterRegistration(TenantContextFilter tenantContextFilter) {
		FilterRegistrationBean<TenantContextFilter> registration = new FilterRegistrationBean<>(tenantContextFilter);
		registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
		return registration;
	}

}

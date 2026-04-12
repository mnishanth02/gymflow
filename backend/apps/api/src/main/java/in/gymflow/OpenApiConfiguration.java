package in.gymflow;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

	@Bean
	OpenAPI gymflowOpenApi() {
		return new OpenAPI()
			.info(new Info()
				.title("GymFlow API")
				.version("0.1.0")
				.description("Multi-tenant gym management platform API")
				.contact(new Contact().name("GymFlow Team")))
			.addServersItem(new Server().url("http://localhost:8080").description("Local development"));
	}

	@Bean
	OperationCustomizer tenantHeaderCustomizer() {
		return (operation, handlerMethod) -> {
			String controllerPackage = handlerMethod.getBeanType().getPackageName();
			if (controllerPackage.startsWith("in.gymflow.modules.member")) {
				Parameter orgHeader = new Parameter()
					.in("header")
					.name("X-Organization-Id")
					.description("Organization tenant scope (UUID)")
					.required(true)
					.schema(new Schema<String>().type("string").format("uuid"));
				operation.addParametersItem(orgHeader);
			}
			return operation;
		};
	}

}

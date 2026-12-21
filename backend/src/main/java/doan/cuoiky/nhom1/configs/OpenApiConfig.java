package doan.cuoiky.nhom1.configs;

import doan.cuoiky.nhom1.configs.swagger.ApiOrderCustomizer;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
  @Bean
  public OpenAPI bookstoreOpenAPI() {
    return new OpenAPI()
        .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
        .components(
            new Components().addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()))
        .info(
            new Info()
                .title("VeXeViet Backend API")
                .description("API documentation for VeXeViet Backend")
                .version("v1.0.0")
                .contact(new Contact().name("VeXeViet").email("VeXeViet@example.com"))
                .license(new License().name("Apache 2.0").url("http://springdoc.org")))
        .externalDocs(
            new ExternalDocumentation()
                .description("Project Wiki Documentation")
                .url("https://github.com/ducvu268/vexeviet"))
        .servers(
            List.of(
                new Server().url("http://localhost:8888").description("Local dev server"),
                new Server()
                    .url("https://vexeviet-product-api.onrender.com")
                    .description("Prod environment")));
  }

  private SecurityScheme createAPIKeyScheme() {
    return new SecurityScheme().type(SecurityScheme.Type.HTTP).bearerFormat("JWT").scheme("bearer");
  }

  @Bean
  public GroupedOpenApi groupedOpenApi(ApiOrderCustomizer apiOrderCustomizer) {
    return GroupedOpenApi.builder()
        .group("api-service")
        .packagesToScan("doan.cuoiky.nhom1.controllers")
        .addOpenApiCustomizer(apiOrderCustomizer)
        .build();
  }
}

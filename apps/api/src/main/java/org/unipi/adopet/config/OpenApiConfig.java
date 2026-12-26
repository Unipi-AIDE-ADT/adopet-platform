package org.unipi.adopet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.unipi.adopet.util.ApiPaths;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI adopetOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Adopet API")
                .version(ApiPaths.VERSION)
                .description("The API uses cookies. Sign in first: POST " + ApiPaths.PUBLIC
                        + "/auth/login (adopters) or /auth/console/login (staff and admins)."));
    }

    @Bean
    public GroupedOpenApi adopterApi() {
        return GroupedOpenApi.builder().group("adopter").pathsToMatch(ApiPaths.PUBLIC + "/**")
                .pathsToExclude(ApiPaths.STAFF + "/**", ApiPaths.ADMIN + "/**").build();
    }

    @Bean
    public GroupedOpenApi staffApi() {
        return GroupedOpenApi.builder().group("staff").pathsToMatch(ApiPaths.STAFF + "/**").build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder().group("admin").pathsToMatch(ApiPaths.ADMIN + "/**").build();
    }
}

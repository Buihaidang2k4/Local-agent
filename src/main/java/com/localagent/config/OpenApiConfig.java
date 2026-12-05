package com.localagent.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI localCodingAgentOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Local Coding Agent API")
                        .description("API documentation for Local Coding Agent (Chat, Embeddings, Health, and OpenAI-compatible Gateway)")
                        .version("0.0.1-SNAPSHOT"))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                                .name(BEARER_AUTH_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .description("API key used by the OpenAI-compatible gateway endpoints (AGENT_API_KEY)")));
    }
}

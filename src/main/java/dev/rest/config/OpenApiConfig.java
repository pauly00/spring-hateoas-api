package dev.rest.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("중고 전자기기 마켓 API")
                        .description("Spring HATEOAS 기반 중고 전자기기 거래 플랫폼")
                        .version("v1.0.0"));
    }
}

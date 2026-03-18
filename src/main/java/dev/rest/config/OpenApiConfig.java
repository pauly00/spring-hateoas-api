package dev.rest.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .name("bearerAuth")
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description(
                        "POST /api/auth/login 으로 로그인하면 응답의 token 값을 받습니다.\n\n" +
                        "아래 입력창에 발급받은 token 값을 붙여넣고 Authorize를 누르면,\n" +
                        "이후 모든 API 요청에 자동으로 인증 헤더(Authorization: Bearer <token>)가 추가됩니다.\n\n" +
                        "※ 토큰을 입력하지 않으면 기본값(kim_dev, userId=1)으로 동작합니다."
                );

        return new OpenAPI()
                .info(new Info()
                        .title("중고 전자기기 마켓 API")
                        .description("Spring HATEOAS 기반 중고 전자기기 거래 플랫폼")
                        .version("v1.0.0"))
                .components(new Components().addSecuritySchemes("bearerAuth", bearerScheme));
    }
}

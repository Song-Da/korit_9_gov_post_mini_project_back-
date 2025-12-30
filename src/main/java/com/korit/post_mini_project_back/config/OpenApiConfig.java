package com.korit.post_mini_project_back.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPIConfig() {

        OpenAPI openAPI = new OpenAPI();

        Info info = new Info();
        info.title("스프링 부트 수업");
        info.version("1.0");
        info.description("JWT 인증 적용을 위한 설정중.");
        // 여기까지는 개발자, API 상세 설명

        SecurityRequirement securityRequirement = new SecurityRequirement();
        securityRequirement.addList("Bearer Authentication");
        // Bearer 가 앞에 붙으면 공통이자 약속인데 얘는 JWT 코튼이라는 의미를 가짐.
        // 개발자 모두에게 공통으로 쓰이는 JWT Token.

        SecurityScheme securityScheme = new SecurityScheme();
        securityScheme.name("Bearer Authentication");
        securityScheme.type(SecurityScheme.Type.HTTP);
        securityScheme.scheme("bearer");
        securityScheme.bearerFormat("JWT");

        Components components = new Components();
        components.addSecuritySchemes("Bearer Authentication", securityScheme);

        return openAPI
                .info(info)
                .addSecurityItem(securityRequirement) // 이걸 주석하면 자물쇠가 풀림
                .components(components);


    }
}

// 3가지 정보를 추가해서 openAPI 를 반환하는...

package com.example.restaurant.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI baseOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🍽️ Restaurant Recommend API")
                        .version("1.0")
                        .description("음식 추천 · 맛집 검색 · 사용자 관리 API 문서"));
    }
}

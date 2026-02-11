package com.investor.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI 量化投资平台")
                        .description("模拟炒股 + AI 智能交易")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("开发者yjx")
                                .email("your@email.com")));
    }
}

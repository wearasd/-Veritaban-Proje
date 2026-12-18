package com.riskora.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Statik ön yüz dosyalarının {@code /assets/**} altından sunulmasını ve
 * Swagger / OpenAPI başlık bilgilerini yapılandırır.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/");
    }

    @Bean
    OpenAPI riskoraOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Kredi Risk ve Temerrüt Tahmin API")
                .description("Spring Boot, PostgreSQL ve Tribuo Random Forest tabanlı karar destek sistemi")
                .version("3.0.0"));
    }
}

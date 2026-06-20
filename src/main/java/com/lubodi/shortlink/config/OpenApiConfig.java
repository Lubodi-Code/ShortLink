package com.lubodi.shortlink.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shortLinkOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ShortLink API")
                        .version("0.1.0")
                        .description("A Bitly-style URL shortener. Create short links, "
                                + "redirect to the original URL, and read per-link statistics."));
    }
}

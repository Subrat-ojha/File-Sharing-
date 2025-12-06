package com.fileshare.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI fileSharingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("File Sharing API")
                        .description("API for uploading and downloading files")
                        .version("1.0")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@fileshare.com")));
    }
}

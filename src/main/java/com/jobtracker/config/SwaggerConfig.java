package com.jobtracker.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Job Application Tracker API")
                        .description("""
                                A comprehensive REST API to track job applications.
                                
                                **Features:**
                                - User registration & JWT authentication
                                - Add/update/delete job applications
                                - Track application status (Applied → Interview → Offer/Rejected)
                                - Manage interview rounds per application
                                - Set follow-up reminders
                                - Analytics: success rate by domain, status breakdown, monthly stats
                                - Full pagination & filtering support
                                
                                **Auth:** Use `/api/auth/login` to get a Bearer token, then click 'Authorize' above.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Job Tracker Team")
                                .email("dev@jobtracker.com"))
                        .license(new License().name("MIT")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token obtained from /api/auth/login")));
    }
}

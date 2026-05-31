package ru.alexey.otpguard.setup;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiDocsConfiguration {

    @Bean
    public OpenAPI otpOpenApi(@Value("${server.port:8081}") int serverPort) {
        final String bearerScheme = "BearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("OtpGuard API")
                        .version("1.0.0")
                        .description(
                                """
                                        REST API сервиса OtpGuard — одноразовые коды для подтверждения операций.
                                        
                                        ## Swagger UI
                                        1. **POST /api/v1/auth/register** — регистрация (`USER` / `ADMIN`).
                                        2. **POST /api/v1/auth/login** — получить `accessToken`.
                                        3. **Authorize** → `Bearer <token>`.
                                        4. USER → `/api/v1/otp/*`, ADMIN → `/api/v1/admin/*`.
                                        
                                        ## Каналы
                                        `EMAIL`, `SMS`, `TELEGRAM`, `FILE`.
                                        
                                        ## Docker
                                        `docker compose up -d` — сервисы `db`, `schema-migrate`, `sms-emulator`.
                                        Настройки — `application.yml` (`auth.token`, `mail-channel`, `smpp-gateway`, `bot-api`, `code-file`).
                                        """)
                        .contact(new Contact().name("OtpGuard").email("dev@example.com"))
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .addServersItem(new Server().url("http://localhost:" + serverPort).description("Local"))
                .components(new Components()
                        .addSecuritySchemes(
                                bearerScheme,
                                new SecurityScheme()
                                        .name(bearerScheme)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "JWT из ответа POST /api/v1/auth/login. В Swagger UI: Authorize → " +
                                                        "`Bearer eyJhbG...`")));
    }
}

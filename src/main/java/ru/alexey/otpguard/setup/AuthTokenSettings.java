package ru.alexey.otpguard.setup;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.token")
public record AuthTokenSettings(String signingKey, long lifetimeMs) {
}

package ru.alexey.otpguard.setup;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bot-api")
public record BotApiSettings(String botToken) {
}

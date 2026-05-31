package ru.alexey.otpguard.setup;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "code-file")
public record CodeFileSettings(String path) {
}

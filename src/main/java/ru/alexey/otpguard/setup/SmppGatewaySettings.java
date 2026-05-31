package ru.alexey.otpguard.setup;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "smpp-gateway")
public record SmppGatewaySettings(
        String host,
        int port,
        String systemId,
        String password,
        String systemType,
        String sourceAddr) {
}

package ru.alexey.otpguard.setup;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        AuthTokenSettings.class,
        CodeFileSettings.class,
        SmppGatewaySettings.class,
        MailChannelSettings.class,
        BotApiSettings.class
})
public class SettingsBindingConfiguration {
}

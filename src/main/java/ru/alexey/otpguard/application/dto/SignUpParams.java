package ru.alexey.otpguard.application.dto;

import ru.alexey.otpguard.core.UserRole;

public record SignUpParams(
        String login, String password, UserRole role, String email, String phone, String telegramChatId) {
}

package ru.alexey.otpguard.application.dto;

import ru.alexey.otpguard.core.UserRole;

public record UserProfileSnapshot(long id, String login, UserRole role, String email, String phone, String telegramChatId) {
}

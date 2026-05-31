package ru.alexey.otpguard.api.request;

import ru.alexey.otpguard.core.UserRole;

public record UserProfileBody(long id, String login, UserRole role, String email, String phone, String telegramChatId) {
}

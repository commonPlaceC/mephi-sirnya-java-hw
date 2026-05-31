package ru.alexey.otpguard.core;

public record UserAccount(
        long id,
        String login,
        String secretHash,
        UserRole role,
        String email,
        String phone,
        String telegramChatId
) {
}

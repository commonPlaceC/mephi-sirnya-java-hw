package ru.alexey.otpguard.auth;

import ru.alexey.otpguard.core.UserRole;

public record AuthenticatedIdentity(long userId, String login, UserRole role) {
}

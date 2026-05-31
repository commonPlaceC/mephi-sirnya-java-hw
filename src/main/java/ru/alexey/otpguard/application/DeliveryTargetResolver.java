package ru.alexey.otpguard.application;

import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.application.dto.CodeIssueParams;

final class DeliveryTargetResolver {

    private DeliveryTargetResolver() {
    }

    static String pickTarget(CodeIssueParams command, UserAccount user) {
        if (command.destination() != null && !command.destination().isBlank()) {
            return command.destination().trim();
        }
        return switch (command.channel()) {
            case EMAIL -> requireContact(user.email(), "email");
            case SMS -> requireContact(user.phone(), "phone");
            case TELEGRAM -> requireContact(user.telegramChatId(), "telegram_chat_id");
            case FILE -> "-";
        };
    }

    private static String requireContact(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing " + field + "; update profile or pass destination");
        }
        return value.trim();
    }
}

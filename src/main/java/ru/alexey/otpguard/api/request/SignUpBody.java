package ru.alexey.otpguard.api.request;

import ru.alexey.otpguard.core.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Регистрация нового пользователя")
public record SignUpBody(
        @Schema(description = "Уникальный логин", example = "alice") @NotBlank String login,
        @Schema(description = "Пароль (хранится как BCrypt-хеш)", example = "secret") @NotBlank String password,
        @Schema(description = "Роль: только один ADMIN в системе", example = "USER") @NotNull UserRole role,
        @Schema(description = "Email для канала EMAIL", example = "alice@example.com") String email,
        @Schema(description = "Телефон для канала SMS", example = "79001234567") String phone,
        @Schema(description = "Chat ID Telegram для канала TELEGRAM", example = "123456789") String telegramChatId) {
}

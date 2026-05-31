package ru.alexey.otpguard.api.request;

import ru.alexey.otpguard.core.TransportMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Генерация OTP и доставка по выбранному каналу")
public record CodeIssueBody(
        @Schema(description = "Идентификатор защищаемой операции", example = "payment-42") @NotBlank String operationId,
        @Schema(description = "Канал доставки", example = "FILE") @NotNull TransportMode channel,
        @Schema(
                description =
                        "Адрес доставки (email / phone / chat_id). Необязателен, если задан в профиле при регистрации" +
                                ". Для FILE игнорируется.",
                example = "79001234567")
        String destination) {
}

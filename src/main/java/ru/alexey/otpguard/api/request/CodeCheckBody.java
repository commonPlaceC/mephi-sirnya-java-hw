package ru.alexey.otpguard.api.request;

import jakarta.validation.constraints.NotBlank;

public record CodeCheckBody(@NotBlank String operationId, @NotBlank String code) {
}

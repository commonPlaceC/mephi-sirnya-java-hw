package ru.alexey.otpguard.api.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PolicyPatchBody(
        @NotNull @Min(30) @Max(86400) Integer ttlSeconds,
        @NotNull @Min(4) @Max(12) Integer codeLength) {
}

package ru.alexey.otpguard.api.request;

import jakarta.validation.constraints.NotBlank;

public record SignInBody(@NotBlank String login, @NotBlank String password) {
}

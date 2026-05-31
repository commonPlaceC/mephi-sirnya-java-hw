package ru.alexey.otpguard.api.request;

public record CodeCheckResultBody(boolean valid, String message) {
}

package ru.alexey.otpguard.application.dto;

public record PolicyUpdateParams(int ttlSeconds, int codeLength) {
}

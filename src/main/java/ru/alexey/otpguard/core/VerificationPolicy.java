package ru.alexey.otpguard.core;

public record VerificationPolicy(int ttlSeconds, int codeLength) {
}

package ru.alexey.otpguard.core;

import java.time.Instant;

public record StoredVerificationCode(
        long id,
        long userId,
        String operationId,
        String codeHash,
        VerificationState status,
        Instant expiresAt,
        Instant createdAt
) {
}

package ru.alexey.otpguard.persistence;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import ru.alexey.otpguard.core.StoredVerificationCode;
import ru.alexey.otpguard.core.VerificationState;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VerificationCodeRepository {

    private final JdbcTemplate jdbcTemplate;

    public VerificationCodeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insert(long userId, String operationId, String codeHash, VerificationState status, Instant expiresAt) {
        Long id = jdbcTemplate.queryForObject(
                """
                        INSERT INTO otp_codes (user_id, operation_id, code_hash, status, expires_at)
                        VALUES (?, ?, ?, ?, ?)
                        RETURNING id
                        """,
                Long.class,
                userId,
                operationId,
                codeHash,
                status.name(),
                Timestamp.from(expiresAt));
        return id != null ? id : 0L;
    }

    public Optional<StoredVerificationCode> loadActiveForOperation(long userId, String operationId) {
        List<StoredVerificationCode> rows = jdbcTemplate.query(
                """
                        SELECT id, user_id, operation_id, code_hash, status, expires_at, created_at
                        FROM otp_codes
                        WHERE user_id = ? AND operation_id = ? AND status = 'ACTIVE'
                        """,
                (rs, rowNum) -> new StoredVerificationCode(
                        rs.getLong("id"),
                        rs.getLong("user_id"),
                        rs.getString("operation_id"),
                        rs.getString("code_hash"),
                        VerificationState.valueOf(rs.getString("status")),
                        rs.getTimestamp("expires_at").toInstant(),
                        rs.getTimestamp("created_at").toInstant()),
                userId,
                operationId);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.getFirst());
    }

    public int changeState(long id, VerificationState status) {
        return jdbcTemplate.update("UPDATE otp_codes SET status = ? WHERE id = ?", status.name(), id);
    }

    public int expireOlderThan(Instant now) {
        return jdbcTemplate.update(
                """
                        UPDATE otp_codes SET status = 'EXPIRED'
                        WHERE status = 'ACTIVE' AND expires_at < ?
                        """,
                Timestamp.from(now));
    }

    public int deleteByUserId(long userId) {
        return jdbcTemplate.update("DELETE FROM otp_codes WHERE user_id = ?", userId);
    }

    public int invalidateActiveForOperation(long userId, String operationId) {
        return jdbcTemplate.update(
                """
                        UPDATE otp_codes SET status = 'EXPIRED'
                        WHERE user_id = ? AND operation_id = ? AND status = 'ACTIVE'
                        """,
                userId,
                operationId);
    }

    public int removeById(long id) {
        return jdbcTemplate.update("DELETE FROM otp_codes WHERE id = ?", id);
    }
}

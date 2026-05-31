package ru.alexey.otpguard.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import ru.alexey.otpguard.core.UserRole;
import ru.alexey.otpguard.core.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserAccountRepository {

    private static final RowMapper<UserAccount> ROW_MAPPER = (rs, rowNum) -> mapUser(rs);

    private final JdbcTemplate jdbcTemplate;

    public UserAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static UserAccount mapUser(ResultSet rs) throws SQLException {
        return new UserAccount(
                rs.getLong("id"),
                rs.getString("login"),
                rs.getString("password_hash"),
                UserRole.valueOf(rs.getString("role")),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("telegram_chat_id"));
    }

    public boolean loginTaken(String login) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE login = ?", Integer.class, login);
        return count != null && count > 0;
    }

    public boolean adminPresent() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'", Integer.class);
        return count != null && count > 0;
    }

    public long insert(String login, String secretHash, UserRole role, String email, String phone,
                       String telegramChatId) {
        Long id = jdbcTemplate.queryForObject(
                """
                        INSERT INTO users (login, password_hash, role, email, phone, telegram_chat_id)
                        VALUES (?, ?, ?, ?, ?, ?)
                        RETURNING id
                        """,
                Long.class,
                login,
                secretHash,
                role.name(),
                email,
                phone,
                telegramChatId);
        return id != null ? id : 0L;
    }

    public Optional<UserAccount> loadByLogin(String login) {
        List<UserAccount> list = jdbcTemplate.query(
                "SELECT id, login, password_hash, role, email, phone, telegram_chat_id FROM users WHERE login = ?",
                ROW_MAPPER,
                login);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.getFirst());
    }

    public Optional<UserAccount> loadById(long id) {
        List<UserAccount> list = jdbcTemplate.query(
                "SELECT id, login, password_hash, role, email, phone, telegram_chat_id FROM users WHERE id = ?",
                ROW_MAPPER,
                id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.getFirst());
    }

    public List<UserAccount> loadAllRegularUsers() {
        return jdbcTemplate.query(
                """
                        SELECT id, login, password_hash, role, email, phone, telegram_chat_id
                        FROM users WHERE role = 'USER' ORDER BY id
                        """,
                ROW_MAPPER);
    }

    public int removeById(long id) {
        return jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }

    public boolean hasAdminRole(long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE id = ? AND role = 'ADMIN'", Integer.class, userId);
        return count != null && count > 0;
    }
}

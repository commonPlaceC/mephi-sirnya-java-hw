package ru.alexey.otpguard.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ru.alexey.otpguard.setup.AuthTokenSettings;
import ru.alexey.otpguard.persistence.UserAccountRepository;
import ru.alexey.otpguard.core.UserRole;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.auth.AccessTokenProvider;
import ru.alexey.otpguard.application.dto.AccessTokenBundle;
import ru.alexey.otpguard.application.dto.SignInParams;
import ru.alexey.otpguard.application.dto.SignUpParams;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AccountOperationsTest {

    @Mock
    private UserAccountRepository userDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccessTokenProvider jwtService;

    @Mock
    private AuthTokenSettings tokenSettings;

    @InjectMocks
    private AccountOperations authService;

    @Test
    void registerInsertsUserWhenLoginIsFree() {
        SignUpParams command =
                new SignUpParams("alice", "secret", UserRole.USER, "a@example.com", null, null);
        when(userDao.loginTaken("alice")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("hash");

        authService.signUp(command);

        verify(userDao).insert("alice", "hash", UserRole.USER, "a@example.com", null, null);
    }

    @Test
    void registerRejectsDuplicateLogin() {
        SignUpParams command = new SignUpParams("alice", "secret", UserRole.USER, null, null, null);
        when(userDao.loginTaken("alice")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.signUp(command));
        verify(userDao, never()).insert(any(), any(), any(), any(), any(), any());
    }

    @Test
    void registerRejectsSecondAdmin() {
        SignUpParams command = new SignUpParams("admin2", "secret", UserRole.ADMIN, null, null, null);
        when(userDao.loginTaken("admin2")).thenReturn(false);
        when(userDao.adminPresent()).thenReturn(true);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> authService.signUp(command));
        assertEquals("Administrator already exists", ex.getMessage());
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        UserAccount user = new UserAccount(1L, "alice", "hash", UserRole.USER, null, null, null);
        when(userDao.loadByLogin("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtService.mint(1L, "alice", UserRole.USER)).thenReturn("jwt-token");
        when(tokenSettings.lifetimeMs()).thenReturn(86_400_000L);

        AccessTokenBundle token = authService.authenticate(new SignInParams("alice", "secret"));

        assertEquals("jwt-token", token.tokenValue());
        assertEquals(86_400L, token.ttlSeconds());
    }

    @Test
    void loginRejectsUnknownUser() {
        when(userDao.loadByLogin("alice")).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.authenticate(new SignInParams("alice", "secret")));
    }

    @Test
    void loginRejectsWrongPassword() {
        UserAccount user = new UserAccount(1L, "alice", "hash", UserRole.USER, null, null, null);
        when(userDao.loadByLogin("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.authenticate(new SignInParams("alice", "wrong")));
    }
}

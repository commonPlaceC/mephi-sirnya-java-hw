package ru.alexey.otpguard.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ru.alexey.otpguard.setup.AuthTokenSettings;
import ru.alexey.otpguard.core.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccessTokenProviderTest {

    private AccessTokenProvider jwtService;

    @BeforeEach
    void setUp() {
        AuthTokenSettings properties =
                new AuthTokenSettings("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef", 3_600_000L);
        jwtService = new AccessTokenProvider(properties);
    }

    @Test
    void createTokenCanBeParsedBack() {
        String token = jwtService.mint(42L, "alice", UserRole.USER);

        AuthenticatedIdentity principal = jwtService.decode(token);

        assertEquals(42L, principal.userId());
        assertEquals("alice", principal.login());
        assertEquals(UserRole.USER, principal.role());
    }
}

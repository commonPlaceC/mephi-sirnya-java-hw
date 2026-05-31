package ru.alexey.otpguard.auth;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import ru.alexey.otpguard.setup.AuthTokenSettings;
import ru.alexey.otpguard.core.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

@Service
public class AccessTokenProvider {

    private static final String CLAIM_ROLE = "role";

    private final AuthTokenSettings properties;
    private final SecretKey key;

    public AccessTokenProvider(AuthTokenSettings properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.signingKey().getBytes(StandardCharsets.UTF_8));
    }

    public String mint(long userId, String login, UserRole role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("login", login)
                .claim(CLAIM_ROLE, role.name())
                .issuedAt(new Date(now))
                .expiration(new Date(now + properties.lifetimeMs()))
                .signWith(key)
                .compact();
    }

    public AuthenticatedIdentity decode(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        long userId = Long.parseLong(claims.getSubject());
        String login = claims.get("login", String.class);
        UserRole role = UserRole.valueOf(claims.get(CLAIM_ROLE, String.class));
        return new AuthenticatedIdentity(userId, login, role);
    }
}

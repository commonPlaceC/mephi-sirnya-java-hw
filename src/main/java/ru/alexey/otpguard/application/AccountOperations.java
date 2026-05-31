package ru.alexey.otpguard.application;

import ru.alexey.otpguard.setup.AuthTokenSettings;
import ru.alexey.otpguard.persistence.UserAccountRepository;
import ru.alexey.otpguard.core.UserRole;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.auth.AccessTokenProvider;
import ru.alexey.otpguard.application.dto.AccessTokenBundle;
import ru.alexey.otpguard.application.dto.SignInParams;
import ru.alexey.otpguard.application.dto.SignUpParams;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountOperations {

    private final UserAccountRepository userDao;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenProvider jwtService;
    private final AuthTokenSettings tokenSettings;

    public AccountOperations(
            UserAccountRepository userDao, PasswordEncoder passwordEncoder, AccessTokenProvider jwtService, AuthTokenSettings tokenSettings) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenSettings = tokenSettings;
    }

    @Transactional
    public void signUp(SignUpParams command) {
        if (userDao.loginTaken(command.login())) {
            throw new IllegalArgumentException("Login already taken");
        }
        if (command.role() == UserRole.ADMIN && userDao.adminPresent()) {
            throw new IllegalArgumentException("Administrator already exists");
        }
        String hash = passwordEncoder.encode(command.password());
        userDao.insert(
                command.login(),
                hash,
                command.role(),
                command.email(),
                command.phone(),
                command.telegramChatId());
    }

    public AccessTokenBundle authenticate(SignInParams credentials) {
        UserAccount user = userDao
                .loadByLogin(credentials.login())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(credentials.password(), user.secretHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = jwtService.mint(user.id(), user.login(), user.role());
        return new AccessTokenBundle(token, tokenSettings.lifetimeMs() / 1000);
    }
}

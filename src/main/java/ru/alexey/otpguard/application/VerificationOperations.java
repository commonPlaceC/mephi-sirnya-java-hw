package ru.alexey.otpguard.application;

import java.security.SecureRandom;
import java.time.Instant;

import ru.alexey.otpguard.outbound.OutboundMessageHub;
import ru.alexey.otpguard.persistence.VerificationCodeRepository;
import ru.alexey.otpguard.persistence.PolicyRepository;
import ru.alexey.otpguard.persistence.UserAccountRepository;
import ru.alexey.otpguard.core.StoredVerificationCode;
import ru.alexey.otpguard.core.VerificationPolicy;
import ru.alexey.otpguard.core.VerificationState;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.application.dto.CodeIssueParams;
import ru.alexey.otpguard.application.dto.CodeIssueOutcome;
import ru.alexey.otpguard.application.dto.CodeCheckParams;
import ru.alexey.otpguard.application.dto.CodeCheckOutcome;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerificationOperations {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserAccountRepository userDao;
    private final PolicyRepository otpConfigDao;
    private final VerificationCodeRepository otpCodeDao;
    private final PasswordEncoder passwordEncoder;
    private final OutboundMessageHub deliveryCoordinator;

    public VerificationOperations(
            UserAccountRepository userDao,
            PolicyRepository otpConfigDao,
            VerificationCodeRepository otpCodeDao,
            PasswordEncoder passwordEncoder,
            OutboundMessageHub deliveryCoordinator) {
        this.userDao = userDao;
        this.otpConfigDao = otpConfigDao;
        this.otpCodeDao = otpCodeDao;
        this.passwordEncoder = passwordEncoder;
        this.deliveryCoordinator = deliveryCoordinator;
    }

    private static String randomDigits(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    @Transactional
    public CodeIssueOutcome issueCode(long userId, CodeIssueParams command) {
        UserAccount user = userDao.loadById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        VerificationPolicy config =
                otpConfigDao.loadPolicy().orElseThrow(() -> new IllegalArgumentException("OTP config missing"));

        String destination = DeliveryTargetResolver.pickTarget(command, user);
        otpCodeDao.invalidateActiveForOperation(userId, command.operationId());

        String plainCode = randomDigits(config.codeLength());
        String hash = passwordEncoder.encode(plainCode);
        Instant expiresAt = Instant.now().plusSeconds(config.ttlSeconds());
        long otpId = otpCodeDao.insert(userId, command.operationId(), hash, VerificationState.ACTIVE, expiresAt);

        try {
            deliveryCoordinator.routeMessage(
                    command.channel(), destination, plainCode, command.operationId(), user.login());
        } catch (RuntimeException e) {
            otpCodeDao.removeById(otpId);
            throw e;
        }

        return new CodeIssueOutcome(
                command.operationId(), command.channel(), "OTP generated and delivered successfully");
    }

    @Transactional
    public CodeCheckOutcome verifyCode(long userId, CodeCheckParams command) {
        StoredVerificationCode row = otpCodeDao
                .loadActiveForOperation(userId, command.operationId())
                .orElse(null);
        if (row == null) {
            return new CodeCheckOutcome(false, "No active OTP for this operation");
        }
        Instant now = Instant.now();
        if (row.expiresAt().isBefore(now)) {
            otpCodeDao.changeState(row.id(), VerificationState.EXPIRED);
            return new CodeCheckOutcome(false, "OTP expired");
        }
        if (!passwordEncoder.matches(command.code(), row.codeHash())) {
            return new CodeCheckOutcome(false, "Invalid code");
        }
        otpCodeDao.changeState(row.id(), VerificationState.USED);
        return new CodeCheckOutcome(true, "OTP validated");
    }
}

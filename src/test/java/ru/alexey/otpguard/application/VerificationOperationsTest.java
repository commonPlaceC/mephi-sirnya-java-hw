package ru.alexey.otpguard.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ru.alexey.otpguard.outbound.OutboundMessageHub;
import ru.alexey.otpguard.persistence.VerificationCodeRepository;
import ru.alexey.otpguard.persistence.PolicyRepository;
import ru.alexey.otpguard.persistence.UserAccountRepository;
import ru.alexey.otpguard.core.TransportMode;
import ru.alexey.otpguard.core.StoredVerificationCode;
import ru.alexey.otpguard.core.VerificationPolicy;
import ru.alexey.otpguard.core.VerificationState;
import ru.alexey.otpguard.core.UserRole;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.application.dto.CodeIssueParams;
import ru.alexey.otpguard.application.dto.CodeIssueOutcome;
import ru.alexey.otpguard.application.dto.CodeCheckParams;
import ru.alexey.otpguard.application.dto.CodeCheckOutcome;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class VerificationOperationsTest {

    private static final UserAccount USER =
            new UserAccount(1L, "alice", "hash", UserRole.USER, null, null, null);

    @Mock
    private UserAccountRepository userDao;

    @Mock
    private PolicyRepository otpConfigDao;

    @Mock
    private VerificationCodeRepository otpCodeDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private OutboundMessageHub deliveryCoordinator;

    @InjectMocks
    private VerificationOperations otpService;

    @Test
    void generateDeliversOtpViaFileChannel() {
        CodeIssueParams command = new CodeIssueParams("op-1", TransportMode.FILE, null);
        when(userDao.loadById(1L)).thenReturn(Optional.of(USER));
        when(otpConfigDao.loadPolicy()).thenReturn(Optional.of(new VerificationPolicy(300, 6)));
        when(passwordEncoder.encode(anyString())).thenReturn("otp-hash");
        when(otpCodeDao.insert(eq(1L), eq("op-1"), eq("otp-hash"), eq(VerificationState.ACTIVE), any(Instant.class)))
                .thenReturn(10L);

        CodeIssueOutcome result = otpService.issueCode(1L, command);

        assertEquals("op-1", result.operationId());
        assertEquals(TransportMode.FILE, result.channel());
        verify(otpCodeDao).invalidateActiveForOperation(1L, "op-1");
        verify(deliveryCoordinator).routeMessage(eq(TransportMode.FILE), eq("-"), anyString(), eq("op-1"), eq("alice"));
    }

    @Test
    void generateRollsBackWhenDeliveryFails() {
        CodeIssueParams command = new CodeIssueParams("op-1", TransportMode.FILE, null);
        when(userDao.loadById(1L)).thenReturn(Optional.of(USER));
        when(otpConfigDao.loadPolicy()).thenReturn(Optional.of(new VerificationPolicy(300, 6)));
        when(passwordEncoder.encode(anyString())).thenReturn("otp-hash");
        when(otpCodeDao.insert(anyLong(), anyString(), anyString(), any(), any())).thenReturn(10L);
        doThrow(new IllegalStateException("smtp down"))
                .when(deliveryCoordinator)
                .routeMessage(any(), anyString(), anyString(), anyString(), anyString());

        assertThrows(IllegalStateException.class, () -> otpService.issueCode(1L, command));

        verify(otpCodeDao).removeById(10L);
    }

    @Test
    void validateMarksOtpAsUsedWhenCodeMatches() {
        Instant expiresAt = Instant.now().plusSeconds(300);
        StoredVerificationCode row = new StoredVerificationCode(5L, 1L, "op-1", "hash", VerificationState.ACTIVE, expiresAt, Instant.now());
        when(otpCodeDao.loadActiveForOperation(1L, "op-1")).thenReturn(Optional.of(row));
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);

        CodeCheckOutcome result = otpService.verifyCode(1L, new CodeCheckParams("op-1", "123456"));

        assertTrue(result.valid());
        verify(otpCodeDao).changeState(5L, VerificationState.USED);
    }

    @Test
    void validateRejectsWrongCode() {
        Instant expiresAt = Instant.now().plusSeconds(300);
        StoredVerificationCode row = new StoredVerificationCode(5L, 1L, "op-1", "hash", VerificationState.ACTIVE, expiresAt, Instant.now());
        when(otpCodeDao.loadActiveForOperation(1L, "op-1")).thenReturn(Optional.of(row));
        when(passwordEncoder.matches("000000", "hash")).thenReturn(false);

        CodeCheckOutcome result = otpService.verifyCode(1L, new CodeCheckParams("op-1", "000000"));

        assertFalse(result.valid());
        assertEquals("Invalid code", result.message());
        verify(otpCodeDao, never()).changeState(anyLong(), eq(VerificationState.USED));
    }

    @Test
    void validateMarksExpiredOtp() {
        Instant expiresAt = Instant.now().minusSeconds(1);
        StoredVerificationCode row = new StoredVerificationCode(5L, 1L, "op-1", "hash", VerificationState.ACTIVE, expiresAt, Instant.now());
        when(otpCodeDao.loadActiveForOperation(1L, "op-1")).thenReturn(Optional.of(row));

        CodeCheckOutcome result = otpService.verifyCode(1L, new CodeCheckParams("op-1", "123456"));

        assertFalse(result.valid());
        assertEquals("OTP expired", result.message());
        verify(otpCodeDao).changeState(5L, VerificationState.EXPIRED);
    }

    @Test
    void validateReturnsFalseWhenNoActiveOtp() {
        when(otpCodeDao.loadActiveForOperation(1L, "op-1")).thenReturn(Optional.empty());

        CodeCheckOutcome result = otpService.verifyCode(1L, new CodeCheckParams("op-1", "123456"));

        assertFalse(result.valid());
        assertEquals("No active OTP for this operation", result.message());
    }
}

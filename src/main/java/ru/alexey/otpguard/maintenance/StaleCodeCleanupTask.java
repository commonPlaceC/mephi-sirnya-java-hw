package ru.alexey.otpguard.maintenance;

import java.time.Instant;

import ru.alexey.otpguard.persistence.VerificationCodeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StaleCodeCleanupTask {

    private static final Logger log = LoggerFactory.getLogger(StaleCodeCleanupTask.class);

    private final VerificationCodeRepository otpCodeDao;

    public StaleCodeCleanupTask(VerificationCodeRepository otpCodeDao) {
        this.otpCodeDao = otpCodeDao;
    }

    @Scheduled(fixedDelayString = "${verification.maintenance.stale-scan-ms:60000}")
    public void sweepStale() {
        int updated = otpCodeDao.expireOlderThan(Instant.now());
        if (updated > 0) {
            log.info("Marked {} OTP row(s) as EXPIRED", updated);
        }
    }
}

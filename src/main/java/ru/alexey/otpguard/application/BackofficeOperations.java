package ru.alexey.otpguard.application;

import java.util.List;

import ru.alexey.otpguard.persistence.PolicyRepository;
import ru.alexey.otpguard.persistence.UserAccountRepository;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.application.dto.PolicyUpdateParams;
import ru.alexey.otpguard.application.dto.UserProfileSnapshot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BackofficeOperations {

    private final UserAccountRepository userDao;
    private final PolicyRepository otpConfigDao;

    public BackofficeOperations(UserAccountRepository userDao, PolicyRepository otpConfigDao) {
        this.userDao = userDao;
        this.otpConfigDao = otpConfigDao;
    }

    private static UserProfileSnapshot toSummary(UserAccount user) {
        return new UserProfileSnapshot(
                user.id(), user.login(), user.role(), user.email(), user.phone(), user.telegramChatId());
    }

    public void applyPolicy(PolicyUpdateParams command) {
        otpConfigDao.upsert(command.ttlSeconds(), command.codeLength());
    }

    public List<UserProfileSnapshot> fetchRegularUsers() {
        return userDao.loadAllRegularUsers().stream().map(BackofficeOperations::toSummary).toList();
    }

    @Transactional
    public void removeAccount(long id) {
        if (userDao.hasAdminRole(id)) {
            throw new IllegalArgumentException("Cannot delete administrator via this API");
        }
        int deleted = userDao.removeById(id);
        if (deleted == 0) {
            throw new IllegalArgumentException("User not found");
        }
    }
}

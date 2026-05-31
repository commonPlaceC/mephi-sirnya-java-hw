package ru.alexey.otpguard.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ru.alexey.otpguard.persistence.PolicyRepository;
import ru.alexey.otpguard.persistence.UserAccountRepository;
import ru.alexey.otpguard.core.UserRole;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.application.dto.PolicyUpdateParams;
import ru.alexey.otpguard.application.dto.UserProfileSnapshot;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BackofficeOperationsTest {

    @Mock
    private UserAccountRepository userDao;

    @Mock
    private PolicyRepository otpConfigDao;

    @InjectMocks
    private BackofficeOperations adminService;

    @Test
    void updateOtpConfigDelegatesToDao() {
        adminService.applyPolicy(new PolicyUpdateParams(120, 6));

        verify(otpConfigDao).upsert(120, 6);
    }

    @Test
    void fetchRegularUsersMapsRecords() {
        UserAccount user = new UserAccount(2L, "u1", "hash", UserRole.USER, "u1@example.com", null, null);
        when(userDao.loadAllRegularUsers()).thenReturn(List.of(user));

        List<UserProfileSnapshot> result = adminService.fetchRegularUsers();

        assertEquals(1, result.size());
        assertEquals("u1", result.get(0).login());
        assertEquals(UserRole.USER, result.get(0).role());
    }

    @Test
    void deleteUserRemovesNonAdmin() {
        when(userDao.hasAdminRole(2L)).thenReturn(false);
        when(userDao.removeById(2L)).thenReturn(1);

        adminService.removeAccount(2L);

        verify(userDao).removeById(2L);
    }

    @Test
    void deleteUserRejectsAdmin() {
        when(userDao.hasAdminRole(1L)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> adminService.removeAccount(1L));
        assertEquals("Cannot delete administrator via this API", ex.getMessage());
    }

    @Test
    void deleteUserRejectsMissingUser() {
        when(userDao.hasAdminRole(99L)).thenReturn(false);
        when(userDao.removeById(99L)).thenReturn(0);

        assertThrows(IllegalArgumentException.class, () -> adminService.removeAccount(99L));
    }
}

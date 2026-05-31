package ru.alexey.otpguard.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ru.alexey.otpguard.core.TransportMode;
import ru.alexey.otpguard.core.UserRole;
import ru.alexey.otpguard.core.UserAccount;
import ru.alexey.otpguard.application.dto.CodeIssueParams;
import org.junit.jupiter.api.Test;

class DeliveryTargetResolverTest {

    private static final UserAccount USER =
            new UserAccount(1L, "alice", "hash", UserRole.USER, "a@example.com", "79001234567", "12345");

    @Test
    void usesExplicitDestinationWhenProvided() {
        CodeIssueParams command =
                new CodeIssueParams("op-1", TransportMode.SMS, " 79990001122 ");

        String destination = DeliveryTargetResolver.pickTarget(command, USER);

        assertEquals("79990001122", destination);
    }

    @Test
    void resolvesEmailFromUserProfile() {
        CodeIssueParams command = new CodeIssueParams("op-1", TransportMode.EMAIL, null);

        assertEquals("a@example.com", DeliveryTargetResolver.pickTarget(command, USER));
    }

    @Test
    void resolvesPhoneFromUserProfile() {
        CodeIssueParams command = new CodeIssueParams("op-1", TransportMode.SMS, null);

        assertEquals("79001234567", DeliveryTargetResolver.pickTarget(command, USER));
    }

    @Test
    void fileChannelUsesPlaceholder() {
        CodeIssueParams command = new CodeIssueParams("op-1", TransportMode.FILE, null);

        assertEquals("-", DeliveryTargetResolver.pickTarget(command, USER));
    }

    @Test
    void rejectsMissingContactForChannel() {
        UserAccount withoutEmail = new UserAccount(1L, "alice", "hash", UserRole.USER, null, null, null);
        CodeIssueParams command = new CodeIssueParams("op-1", TransportMode.EMAIL, null);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> DeliveryTargetResolver.pickTarget(command, withoutEmail));
        assertEquals("Missing email; update profile or pass destination", ex.getMessage());
    }
}

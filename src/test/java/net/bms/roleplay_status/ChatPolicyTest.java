package net.bms.roleplay_status;

import net.bms.roleplay_status.chat.ChatPolicy;
import org.junit.jupiter.api.Test;

import static net.bms.roleplay_status.chat.ChatPolicy.Delivery.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatPolicyTest {
    @Test void includesBoundaryAndExcludesOtherDimensions() {
        for (int radius : new int[]{5, 15, 25, 30, 512}) {
            double boundary = radius * radius;
            assertEquals(LOCAL, ChatPolicy.delivery(radius, boundary, true, false, true));
            assertEquals(HIDDEN, ChatPolicy.delivery(radius, Math.nextUp(boundary), true, false, true));
            assertEquals(HIDDEN, ChatPolicy.delivery(radius, 0, false, false, true));
        }
    }

    @Test void monitorsOnlyWhenOutsideNormalAudience() {
        assertEquals(LOCAL, ChatPolicy.delivery(15, 16, true, true, true));
        assertEquals(MONITOR, ChatPolicy.delivery(15, 256, true, true, false));
        assertEquals(MONITOR, ChatPolicy.delivery(15, 0, false, true, true));
        assertEquals(HIDDEN, ChatPolicy.delivery(15, 0, false, true, false));
        assertEquals(LOCAL, ChatPolicy.delivery(0, 1e8, false, false, false));
    }

    @Test void respectsDisabledModesAndSavedChoices() {
        assertEquals(0, ChatPolicy.mode(1, 2, false, false));
        assertEquals(2, ChatPolicy.mode(0, 0, true, false));
        assertEquals(3, ChatPolicy.mode(null, 3, true, true));
        assertEquals(4, ChatPolicy.mode(4, 2, true, true));
        assertEquals(2, ChatPolicy.mode(-1, 9, true, true));
    }
}

package net.bms.roleplay_status;

import java.util.List;
import net.bms.roleplay_status.dice.DiceExpression;
import net.bms.roleplay_status.state.Presence;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionFeaturesTest {
    @Test void idleMasksTimerWithoutExtendingIt() {
        var state = new Presence();
        state.select(StatusCatalog.EVENT, 5, 0);
        assertEquals(StatusCatalog.EVENT, state.resolve(StatusCatalog.IC, 59999, 0, 1, id -> true));
        assertEquals(StatusCatalog.BUSY_AFK, state.resolve(StatusCatalog.IC, 60000, 0, 1, id -> true));
        assertEquals(StatusCatalog.EVENT, state.resolve(StatusCatalog.IC, 65000, 65000, 1, id -> true));
        assertEquals(StatusCatalog.IC, state.resolve(StatusCatalog.IC, 300000, 299999, 1, id -> true));
    }

    @Test void permanentSelectionCancelsOverrideAndDisabledSlotsFallBack() {
        var state = new Presence();
        state.select(StatusCatalog.EVENT, 60, 0);
        state.select(StatusCatalog.NEW, 0, 500);
        assertEquals(StatusCatalog.NEW, state.resolve(StatusCatalog.NEW, 600, 0, 0, id -> true));
        assertEquals(StatusCatalog.OOC, state.resolve("roleplay_status:custom_1", 600, 0, 0, id -> false));
        assertFalse(StatusCatalog.isAllowed("roleplay_status:custom_5"));
        assertTrue(StatusCatalog.isAllowed("roleplay_status:custom_4"));
    }

    @Test void advantageKeepsOneDieThenAppliesModifierOnce() {
        var results = List.of(4, 17);
        assertEquals(20, DiceExpression.parse("adv+3").total(results));
        assertEquals(2, DiceExpression.parse("dis-2").total(results));
        assertEquals(21, DiceExpression.parse("2d20").total(results));
        assertEquals(7, DiceExpression.parse("adv").total(List.of(7, 7)));
        assertNull(DiceExpression.parse("adv+1001"));
        assertNull(DiceExpression.parse("disd6"));
        for (String text : List.of("adv", "dis-3", "adv+1000")) {
            var expr = DiceExpression.parse(text);
            assertEquals(expr, DiceExpression.parse(expr.getNotation()));
            assertEquals(2, expr.getCount());
            assertEquals(20, expr.getSides());
        }
    }
}

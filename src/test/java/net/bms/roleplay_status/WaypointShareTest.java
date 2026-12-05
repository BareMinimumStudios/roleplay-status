package net.bms.roleplay_status;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.bms.roleplay_status.waypoint.WaypointCommands;
import net.bms.roleplay_status.waypoint.WaypointShare;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointShareTest {
    @Test
    void parsesEverySupportedCommandForm() {
        var dispatcher = new CommandDispatcher<CommandSourceStack>();
        WaypointCommands.INSTANCE.register(dispatcher);
        for (String command : new String[] {
            "rpwaypoint share Alex Lantern Gate",
            "rpwaypoint share \"Alex Sam\" Lantern Gate",
            "rpwaypoint shareat \"Alex Sam\" 120 64 -30 Lantern Gate",
            "rpwaypoint nearby Lantern Gate",
            "rpwaypoint shareat Alex 120 64 -30 Lantern Gate",
            "rpwaypoint nearbyat 120 64 -30 Lantern Gate",
            "rpwaypoint shareat Alex in minecraft:the_nether 120 64 -30 Lantern Gate",
            "rpwaypoint nearbyat in minecraft:the_end 120 64 -30 Lantern Gate",
            "rpwaypoint saved Alex \"Lantern Gate\""
        }) {
            var parsed = dispatcher.parse(command, null);
            assertFalse(parsed.getReader().canRead(), command);
            assertNotNull(parsed.getContext().getCommand(), command);
        }
    }

    @Test
    void completesOnlyTheActiveNameInsideAQuotedGroup() {
        String command = "rpwaypoint share \"Alex S";
        var suggestions = WaypointShare.suggestPlayers(
            List.of("Alex", "Sam", "Pat"), new SuggestionsBuilder(command, "rpwaypoint share ".length())
        ).join().getList();

        assertEquals(1, suggestions.size());
        assertEquals("rpwaypoint share \"Alex Sam", suggestions.getFirst().apply(command));

        String next = "rpwaypoint share \"alex ";
        var nextSuggestions = WaypointShare.suggestPlayers(
            List.of("Alex", "Sam", "Pat"), new SuggestionsBuilder(next, "rpwaypoint share ".length())
        ).join().getList();
        assertEquals(List.of("Pat", "Sam"), nextSuggestions.stream().map(suggestion -> suggestion.getText()).toList());
    }

    @Test
    void validatesAndDeduplicatesNamedRecipients() {
        assertEquals(List.of("Alex", "Sam"), WaypointShare.playerNames("Alex  Sam alex"));
        assertNull(WaypointShare.playerNames("@a"));
        assertNull(WaypointShare.playerNames("Alex Sam,Pat"));
        assertNull(WaypointShare.playerNames("a b c d e f g h i j k l m n o p q"));
    }

    @Test
    void includesBoundaryAndUsesConfiguredRadius() {
        assertTrue(WaypointShare.isNearby(25.0, 5));
        assertFalse(WaypointShare.isNearby(25.01, 5));
        assertTrue(WaypointShare.isNearby(25.01, 6));
    }


    @Test
    void rejectsLabelsThatCanBreakTheChatFormat() {
        assertEquals("Lantern Gate", WaypointShare.label(" Lantern Gate "));
        assertNull(WaypointShare.label("Gate:12"));
        assertNull(WaypointShare.label("Gate\nMarket"));
        assertNull(WaypointShare.label("Gate\u00a7a"));
        assertNull(WaypointShare.label("x".repeat(49)));
    }

    @Test
    void encodesSignedCoordinatesAndVanillaDimension() {
        var position = new BlockPos(-120, 64, 30);
        assertEquals(
            "xaero-waypoint:Lantern Gate:L:-120:64:30:7:false:0:Internal-the_nether-waypoints",
            WaypointShare.importText("Lantern Gate", position, ResourceLocation.parse("minecraft:the_nether"))
        );
        assertNull(WaypointShare.importText("Lantern Gate", position, ResourceLocation.parse("example:the_nether")));
    }
}

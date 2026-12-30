package net.bms.roleplay_status;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.bms.roleplay_status.waypoint.WaypointCommands;
import net.bms.roleplay_status.waypoint.WaypointShare;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import net.bms.roleplay_status.client.SavedWaypointCommands;
import net.bms.roleplay_status.client.SavedWaypointCommands.Waypoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointShareTest {
    @Test
    void parsesEverySupportedCommandForm() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var dispatcher = new CommandDispatcher<CommandSourceStack>();
        WaypointCommands.INSTANCE.register(dispatcher);
        assertEquals(1, dispatcher.getRoot().getChildren().size());
        for (String command : new String[] {
            "rpwaypoint share \"Lantern Gate\" \"minecraft:overworld\" Alex Sam",
            "rpwaypoint shareat \"Lantern Gate\" \"minecraft:the_nether\" 12 64 -8 Alex Sam",
            "rpwaypoint shareat Home \"minecraft:overworld\" ~ ~ ~ Alex",
            "rpwaypoint nearby \"Lantern Gate\" \"minecraft:overworld\"",
            "rpwaypoint nearbyat \"Lantern Gate\" \"minecraft:the_end\" 12 64 -8",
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
    void duplicateRecipientsDoNotExhaustCompletionSlots() {
        String input = "\"" + "Alex alex ".repeat(8) + "S";
        var suggestions = WaypointShare.suggestPlayers(
            List.of("Alex", "Sam"), new SuggestionsBuilder(input, 0)
        ).join().getList();
        assertEquals(1, suggestions.size());
        assertEquals("Sam", suggestions.getFirst().getText());
    }

    private static List<String> completions(String input) {
        var gate = new Waypoint("Lantern Gate", ResourceLocation.parse("minecraft:overworld"), new BlockPos(1, 2, 3));
        var future = SavedWaypointCommands.suggestFrom(input, () -> Map.of("Lantern Gate", gate), () -> List.of("Alex", "Sam"));
        return future == null ? null : future.join().getList().stream().map(s -> s.apply(input)).toList();
    }

    @Test void waypointFirstAndNearbyCompleteWithoutMarkers() {
        for (var mode : List.of("share", "nearby", "shareat", "nearbyat")) {
            String start = "/rpwaypoint " + mode + " ";
            assertTrue(completions(start + "gate").contains(start + "\"Lantern Gate\""));
        }
        for (var mode : List.of("share", "nearby")) {
            String input = "/rpwaypoint " + mode + " \"Lantern Gate\" ";
            assertEquals(List.of(input + "\"minecraft:overworld\""), completions(input + "over"));
        }
        String prefix = "/rpwaypoint share \"Lantern Gate\" \"minecraft:overworld\" Alex ";
        assertEquals(List.of(prefix + "Sam"), completions(prefix + "S"));
        assertTrue(completions(prefix.replace("share", "nearby")).isEmpty());
        assertNull(completions("/rpwaypoint shareat \"Gate\" \"minecraft:overworld\" 1 2 3 A"));
        assertNull(completions("/rpwaypoint nearbyat \"Lantern Gate\" \"minecraft:overworld\" 1 "));
        assertEquals(List.of("/rpwaypoint share Alex \"Lantern Gate\""), completions("/rpwaypoint share Alex gate"));
        assertEquals(List.of("/rpwaypoint nearbyat 1 2 3 Lantern Gate"), completions("/rpwaypoint nearbyat 1 2 3 gate"));
    }

    @Test
    void recipientCompletionPreservesEarlierPlayers() {
        var input = "Alex S";
        var options = WaypointShare.suggestRecipients(List.of("Alex", "Sam", "Pat"),
            new SuggestionsBuilder(input, 0)).join().getList();
        assertEquals(1, options.size());
        assertEquals("Alex Sam", options.getFirst().apply(input));
        assertTrue(WaypointShare.suggestRecipients(List.of("Alex"),
            new SuggestionsBuilder("aLeX ", 0)).join().isEmpty());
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
        assertNull(WaypointShare.label("Gate" + Character.toString(0xE0061)));
        var flag = Character.toString(0x1F6A9);
        assertEquals(flag.repeat(48), WaypointShare.label(flag.repeat(48)));
        assertNull(WaypointShare.label(flag.repeat(49)));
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

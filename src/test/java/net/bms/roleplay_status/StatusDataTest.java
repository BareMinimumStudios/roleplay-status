package net.bms.roleplay_status;

import java.nio.file.Path;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.junit.jupiter.api.io.TempDir;
import net.bms.roleplay_status.state.PlayerStatus;
import net.bms.roleplay_status.state.StatusData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class StatusDataTest {
    @Test void restoresBeforeTheFirstWorldSave(@TempDir Path folder) throws Exception {
        var first = UUID.randomUUID();
        var viewer = UUID.randomUUID();
        var original = new StatusData().attach(folder);
        assertTrue(original.rename(first, "Vaelith", "Captain", "of Dawn"));
        original.rememberAccount(first, "TrailScout");
        original.introduce(first, viewer);
        var loaded = new StatusData().attach(folder);
        assertEquals(original.identity(first), loaded.identity(first));
        assertEquals(first, loaded.find("trailscout").getKey());
        assertEquals("Captain Vaelith of Dawn", loaded.identity(first).getDisplay().getString());
        assertTrue(loaded.identity(first).getKnown().contains(viewer));
        assertEquals(1, loaded.identity(first).getHistory().size());
    }

    @Test void preservesIdentityAndRejectsRecoloredDuplicates() {
        var id = UUID.randomUUID();
        var data = new StatusData();
        var code = data.identity(id).getCode();
        assertTrue(data.rename(id, "&#112233Alex"));
        assertFalse(data.rename(UUID.randomUUID(), "&aALEX"));
        var saved = data.save(new CompoundTag(), RegistryAccess.EMPTY);
        var loaded = StatusData.Companion.getFACTORY().deserializer().apply(saved, RegistryAccess.EMPTY);
        assertEquals("&#112233Alex", loaded.identity(id).getRaw());
        assertEquals(code, loaded.identity(id).getCode());
        assertTrue(loaded.rename(id, ""));
        assertEquals(code, loaded.identity(id).getCode());
    }

    @Test void savesAndRestoresEachPlayersStatusAndSleepSetting() {
        var first = UUID.randomUUID();
        var second = UUID.randomUUID();
        var data = new StatusData();
        var busy = new PlayerStatus(StatusCatalog.BUSY_AFK, true);
        var event = new PlayerStatus(StatusCatalog.EVENT, false);
        data.set(first, busy);
        data.set(second, event);
        assertTrue(data.isDirty());
        var saved = data.save(new CompoundTag(), RegistryAccess.EMPTY);
        var loaded = StatusData.Companion.getFACTORY().deserializer().apply(saved, RegistryAccess.EMPTY);
        assertEquals(busy, loaded.get(first));
        assertEquals(event, loaded.get(second));
        assertEquals(new PlayerStatus(StatusCatalog.OOC, false), loaded.get(UUID.randomUUID()));
    }

    @Test void ignoresMalformedIdsAndNormalizesLegacyAndUnknownSavedStates() {
        var first = UUID.randomUUID();
        var second = UUID.randomUUID();
        var entries = new CompoundTag();
        var legacy = new CompoundTag();
        legacy.putString("status", "andromeda:ic");
        legacy.putBoolean("noSleep", true);
        entries.put(first.toString(), legacy);
        var unknown = new CompoundTag();
        unknown.putString("status", "removed:state");
        entries.put(second.toString(), unknown);
        entries.put("not-a-uuid", legacy);
        var tag = new CompoundTag();
        tag.put("players", entries);
        var loaded = StatusData.Companion.getFACTORY().deserializer().apply(tag, RegistryAccess.EMPTY);
        assertEquals(new PlayerStatus(StatusCatalog.IC, true), loaded.get(first));
        assertEquals(new PlayerStatus(StatusCatalog.OOC, false), loaded.get(second));
        assertEquals(2, loaded.save(new CompoundTag(), RegistryAccess.EMPTY).getCompound("players").size());
    }

    @Test void rejectsUnknownClientRequestsInsteadOfChangingThemToFallbacks() {
        assertNull(PlayerStatus.Companion.validated("arbitrary", true));
        assertNull(PlayerStatus.Companion.validated("andromeda:ic", false));
        for (var definition : StatusCatalog.defaults()) {
            assertNotNull(PlayerStatus.Companion.validated(definition.id(), true));
        }
    }

    @Test void reloadsCompressedWorldDataFromDisk(@TempDir Path dir) throws Exception {
        net.minecraft.SharedConstants.tryDetectVersion();
        var id = UUID.randomUUID();
        var expected = new PlayerStatus(StatusCatalog.EVENT, true);
        var data = new StatusData();
        data.set(id, expected);
        var wrapper = new CompoundTag();
        wrapper.put("data", data.save(new CompoundTag(), RegistryAccess.EMPTY));
        NbtUtils.addCurrentDataVersion(wrapper);
        NbtIo.writeCompressed(wrapper, dir.resolve("roleplay_status.dat"));
        var storage = new DimensionDataStorage(dir.toFile(),
                DataFixers.getDataFixer(), RegistryAccess.EMPTY);
        var loaded = storage.computeIfAbsent(StatusData.Companion.getFACTORY(), "roleplay_status");
        assertEquals(expected, loaded.get(id));
    }
}

package net.bms.roleplay_status.state

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.StatusCatalog
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.util.datafix.DataFixTypes
import java.util.UUID
import java.io.DataOutputStream
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Instant
import net.minecraft.nbt.NbtIo
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import kotlin.random.Random
import net.bms.roleplay_status.identity.NameFormat

class StatusData : SavedData() {
    data class Identity(
        val code: String, val raw: String = "", val prefix: String = "", val suffix: String = "",
        val known: Set<UUID> = emptySet(), val history: List<String> = emptyList(),
        val account: String = ""
    ) {
        val display = NameFormat.full(raw, prefix, suffix)
        val key = NameFormat.parse(raw)?.let { NameFormat.key(it.string) }
        fun write() = CompoundTag().apply {
            putString("account", account)
            putString("code", code)
            putString("raw", raw)
            putString("prefix", prefix)
            putString("suffix", suffix)
            put("known", ListTag().apply { known.forEach { add(StringTag.valueOf(it.toString())) } })
            put("history", ListTag().apply { history.forEach { add(StringTag.valueOf(it)) } })
        }
    }

    private val identities = mutableMapOf<UUID, Identity>()
    private var folder: Path? = null

    // Per-player records also cover the interval between a successful edit and a vanilla autosave.
    fun attach(directory: Path): StatusData {
        if (folder != null) return this
        Files.createDirectories(directory)
        Files.newDirectoryStream(directory, "*.dat").use { files ->
            for (file in files) runCatching {
                val id = UUID.fromString(file.fileName.toString().removeSuffix(".dat"))
                readIdentity(requireNotNull(NbtIo.read(file)))?.let { identities[id] = it }
            }.onFailure { RoleplayStatus.LOGGER.warn("Could not restore identity {}", file, it) }
        }
        folder = directory
        return this
    }

    private fun commit(id: UUID, value: Identity) {
        folder?.let { dir ->
            val temp = dir.resolve("$id.tmp")
            FileOutputStream(temp.toFile()).use { stream ->
                NbtIo.write(value.write(), DataOutputStream(stream))
                stream.fd.sync()
            }
            Files.move(temp, dir.resolve("$id.dat"), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        }
        identities[id] = value
        setDirty()
    }

    fun identity(id: UUID): Identity {
        identities[id]?.let { return it }
        var code: String
        do {
            code = Random.nextInt(0x1000000).toString(16).uppercase().padStart(6, '0')
        } while (identities.values.any { it.code == code })
        return Identity(code).also { commit(id, it) }
    }

    fun introduce(id: UUID, target: UUID) {
        val old = identity(id)
        if (target !in old.known) commit(id, old.copy(known = old.known + target))
    }

    fun rememberAccount(id: UUID, name: String) {
        val old = identity(id)
        if (old.account != name) commit(id, old.copy(account = name))
    }

    fun find(query: String): Map.Entry<UUID, Identity>? {
        val key = NameFormat.key(query)
        return identities.entries.firstOrNull { it.value.account.equals(query, true) }
            ?: identities.entries.firstOrNull { it.value.key == key || query.equals("#" + it.value.code, true) }
    }

    @JvmOverloads fun rename(id: UUID, raw: String, prefix: String = "", suffix: String = ""): Boolean {
        val old = identity(id)
        val next = old.copy(raw = raw, prefix = prefix, suffix = suffix)
        if (raw.isNotEmpty() && (next.key == null || identities.any { it.key != id && (it.value.key == next.key || it.value.account.equals(next.key, true)) })) return false
        if (next == old) return true
        val change = "${Instant.now()}  ${old.display?.string ?: "(account)"} → ${next.display?.string ?: "(account)"}"
        commit(id, next.copy(history = (old.history + change).takeLast(20)))
        return true
    }

    private val channels = mutableMapOf<UUID, Int>()
    fun channel(id: UUID) = channels[id]
    fun setChannel(id: UUID, mode: Int) {
        if (channels.put(id, mode) != mode) setDirty()
    }
    private val players = mutableMapOf<UUID, PlayerStatus>()
    fun get(id: UUID): PlayerStatus = players[id] ?: PlayerStatus()
    fun set(id: UUID, value: PlayerStatus) {
        if (get(id) == value) return
        players[id] = value
        setDirty()
    }
    override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
        val entries = CompoundTag()
        players.forEach { (id, state) ->
            entries.put(id.toString(), CompoundTag().apply {
                putString("status", state.status)
                putBoolean("noSleep", state.noSleep)
            })
        }
        val modes = CompoundTag()
        channels.forEach { (id, value) -> modes.putInt(id.toString(), value) }
        tag.put("channels", modes)
        val names = CompoundTag()
        identities.forEach { (id, identity) ->
            names.put(id.toString(), identity.write())
        }
        tag.put("identities", names)
        tag.putInt("schema", 4)
        tag.put("players", entries)
        return tag
    }
    companion object {
        private fun readIdentity(record: CompoundTag): Identity? {
            val code = record.getString("code")
            if (!code.matches(Regex("[0-9A-F]{6}"))) return null
            return Identity(code, record.getString("raw"), record.getString("prefix"), record.getString("suffix"),
                record.getList("known", 8).mapNotNull { runCatching { UUID.fromString(it.asString) }.getOrNull() }.toSet(),
                record.getList("history", 8).map { it.asString }.takeLast(20), record.getString("account"))
        }

        val FACTORY = Factory(::StatusData, { tag, _ -> load(tag) }, DataFixTypes.LEVEL)
        private fun load(tag: CompoundTag): StatusData = StatusData().apply {
            val names = tag.getCompound("identities")
            for (key in names.allKeys) {
                val id = runCatching { UUID.fromString(key) }.getOrNull() ?: continue
                readIdentity(names.getCompound(key))?.let { identities[id] = it }
            }
            val modes = tag.getCompound("channels")
            for (key in modes.allKeys) {
                val id = runCatching { UUID.fromString(key) }.getOrNull() ?: continue
                modes.getInt(key).takeIf { it in 0..4 }?.let { channels[id] = it }
            }
            val entries = tag.getCompound("players")
            for (id in entries.allKeys) {
                try {
                    val entry = entries.getCompound(id)
                    players[UUID.fromString(id)] = PlayerStatus(
                        StatusCatalog.sanitize(entry.getString("status")), entry.getBoolean("noSleep"))
                } catch (e: IllegalArgumentException) {
                    RoleplayStatus.LOGGER.warn("Ignoring invalid saved player id {}", id)
                }
            }
        }
    }
}

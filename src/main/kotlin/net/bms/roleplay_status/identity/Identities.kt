package net.bms.roleplay_status.identity

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.serialization.Codec
import net.bms.remnant.api.PlayerLedger
import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.network.StatusPayloads
import net.bms.roleplay_status.state.ServerStatuses
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.server.MinecraftServer
import java.io.IOException
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object Identities {
    @JvmRecord data class Snapshot(val value: String)
    private val active = ConcurrentHashMap<UUID, Component>()
    private val changes = mutableMapOf<UUID, Int>()
    private fun store(p: ServerPlayer) = ServerStatuses.data(p.server)
    private fun entry(p: ServerPlayer) = store(p).identity(p.uuid)

    fun initialize() {
        PlayerLedger.register(ResourceLocation.fromNamespaceAndPath(RoleplayStatus.MOD_ID, "identity"),
            Codec.STRING.xmap(::Snapshot, Snapshot::value)) { player ->
            val record = entry(player as ServerPlayer)
            Snapshot("#" + record.code + " " + listOf(record.prefix, record.raw, record.suffix).filter { it.isNotEmpty() }.joinToString(" "))
        }
    }

    private val config get() = RoleplayStatus.CHAT.characters
    private val masked get() = config.anonymous.get() || config.introductions.get()
    @JvmStatic fun isMasked() = masked
    private val access = mutableMapOf<UUID, Int>()
    private val viewers = mutableMapOf<UUID, Boolean>()
    private var lastSettings = emptyList<Boolean>()
    private fun mask(p: ServerPlayer) = "Stranger #" + entry(p).code
    private fun reveal(p: ServerPlayer, viewer: ServerPlayer) = !masked || viewer === p || viewer.hasPermissions(2) ||
        (!config.anonymous.get() && viewer.uuid in entry(p).known)

    private fun filtered(p: ServerPlayer, rights: Int): StatusPayloads.Name {
        val record = entry(p)
        return StatusPayloads.Name(p.uuid, NameFormat.filter(record.raw, rights, NameAccess.COLOR),
            prefix = if (config.prefixes.get()) NameFormat.filter(record.prefix, rights, NameAccess.PREFIX) else "",
            suffix = if (config.suffixes.get()) NameFormat.filter(record.suffix, rights, NameAccess.SUFFIX) else "")
    }

    private val labels = mutableMapOf<UUID, StatusPayloads.Name>()
    private fun visible(p: ServerPlayer) = labels[p.uuid]?.let { NameFormat.full(it.raw, it.prefix, it.suffix) }

    fun join(p: ServerPlayer) {
        store(p).rememberAccount(p.uuid, p.gameProfile.name)
        val rights = NameAccess.resolve(p)
        access[p.uuid] = rights
        labels[p.uuid] = filtered(p, rights)
        val display = if (masked) Component.literal(mask(p)) else visible(p)
        if (display == null) active.remove(p.uuid) else active[p.uuid] = display
    }

    fun leave(id: UUID) { labels.remove(id); access.remove(id); active.remove(id); changes.remove(id); viewers.remove(id) }
    fun clear() { labels.clear(); access.clear(); active.clear(); changes.clear(); viewers.clear(); lastSettings = emptyList() }

    fun packet(p: ServerPlayer, viewer: ServerPlayer): StatusPayloads.Name {
        if (!reveal(p, viewer)) return StatusPayloads.Name(p.uuid, mask(p))
        return labels[p.uuid] ?: filtered(p, NameAccess.resolve(p))
    }

    fun refresh(p: ServerPlayer) {
        join(p)
        for (viewer in p.server.playerList.players) if (ServerStatuses.subscribed(viewer.uuid))
            ServerStatuses.send(viewer, packet(p, viewer))
    }

    fun checkSettings(server: MinecraftServer) {
        val flags = listOf(config.anonymous.get(), config.introductions.get(), config.prefixes.get(), config.suffixes.get())
        val all = server.playerList.players
        if (lastSettings != flags) {
            lastSettings = flags
            all.forEach(::refresh)
        }
        for (p in all) {
            if (access[p.uuid] != NameAccess.resolve(p)) refresh(p)
            val staff = p.hasPermissions(2)
            if (viewers.put(p.uuid, staff)?.let { it != staff } == true && ServerStatuses.subscribed(p.uuid))
                all.forEach { ServerStatuses.send(p, packet(it, p)) }
        }
    }

    @JvmStatic fun decorate(p: ServerPlayer, original: Component): Component {
        val display = active[p.uuid] ?: return original
        return if (masked) display.copy() else NameFormat.replace(original, p.gameProfile.name, display)
    }

    fun forViewer(p: ServerPlayer, viewer: ServerPlayer): Component =
        if (!masked) p.displayName ?: p.name
        else if (reveal(p, viewer)) visible(p) ?: p.name else Component.literal(mask(p))

    @JvmStatic fun chatName(p: ServerPlayer, viewer: ServerPlayer, original: Component): Component {
        if (!masked) return original
        val replacement = forViewer(p, viewer)
        return NameFormat.replace(NameFormat.replace(original, mask(p), replacement), p.gameProfile.name, replacement)
    }

    fun update(p: ServerPlayer, raw: String, prefix: String = "", suffix: String = "", gui: Boolean = false): Int {
        if (p.server.playerList.getPlayer(p.uuid) !== p) return 0
        fun error(text: String): Int {
            p.sendSystemMessage(Component.literal(text))
            return 0
        }
        val tick = p.server.tickCount
        if (tick - (changes[p.uuid] ?: -40) < 40) return error("Wait two seconds between name changes.")
        changes[p.uuid] = tick
        fun titleOk(value: String, enabled: Boolean) = value.isEmpty() || enabled &&
            NameFormat.parse(value)?.string?.let { it.codePointCount(0, it.length) <= config.titleLength.get() } == true
        if (!titleOk(prefix, config.prefixes.get()) || !titleOk(suffix, config.suffixes.get()) ||
            (raw.isEmpty() && (prefix.isNotEmpty() || suffix.isNotEmpty()))) return error("Invalid or disabled title.")
        val rights = NameAccess.resolve(p)
        if (raw.isNotEmpty() && rights == 0) return error("Custom character names are disabled for you.")
        if (NameFormat.filter(raw, rights, NameAccess.COLOR) != raw ||
            NameFormat.filter(prefix, rights, NameAccess.PREFIX) != prefix ||
            NameFormat.filter(suffix, rights, NameAccess.SUFFIX) != suffix)
            return error("Check your name and titles. Use only permitted colors and formatting.")
        val name = NameFormat.parse(raw)
        val conflict = name != null && p.server.playerList.players.any {
            it.uuid != p.uuid && NameFormat.key(it.gameProfile.name) == NameFormat.key(name.string)
        }
        try {
            // Editing a different field must not discard temporarily hidden styles.
            val record = entry(p)
            val shown = filtered(p, rights)
            fun keep(input: String, previous: String, saved: String) =
                if (raw.isNotEmpty() && input == previous) saved else input
            if (conflict || !store(p).rename(p.uuid, keep(raw, shown.raw, record.raw),
                    keep(prefix, shown.prefix, record.prefix), keep(suffix, shown.suffix, record.suffix)))
                return error("Name unavailable. Use a unique name with 1–32 visible characters.")
        } catch (e: IOException) {
            RoleplayStatus.LOGGER.error("Identity save failed", e)
            return error("Could not save your changes. Your previous name is unchanged.")
        }
        refresh(p)
        val display = visible(p)
        p.sendSystemMessage(Component.literal("Identity #" + entry(p).code + " · ").append(display ?: p.name))
        if (gui) GuardianAudit.edited(p, display?.string)
        RoleplayStatus.LOGGER.info("Roleplay name for {} ({}) changed to {}", p.gameProfile.name, p.uuid, display?.string ?: "(reset)")
        return 1
    }

    private fun open(p: ServerPlayer): Int {
        val rights = NameAccess.resolve(p)
        if (rights == 0) {
            p.sendSystemMessage(Component.literal("Custom character names are disabled for you."))
            return 0
        }
        ServerStatuses.send(p, filtered(p, rights).copy(open = true, access = rights))
        return 1
    }

    fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        val root = Commands.literal("rpname").executes { open(it.source.playerOrException) }
        for (part in listOf("set", "prefix", "suffix")) {
            root.then(Commands.literal(part).then(Commands.argument("value", StringArgumentType.greedyString()).executes {
                val p = it.source.playerOrException
                val old = filtered(p, NameAccess.resolve(p))
                val value = StringArgumentType.getString(it, "value")
                when (part) {
                    "prefix" -> update(p, old.raw, if (value == "-") "" else value, old.suffix)
                    "suffix" -> update(p, old.raw, old.prefix, if (value == "-") "" else value)
                    else -> update(p, value, old.prefix, old.suffix)
                }
            }))
        }
        root.then(Commands.literal("reset").executes { update(it.source.playerOrException, "") })
        root.then(Commands.literal("introduce").then(Commands.argument("player", EntityArgument.player()).executes {
            val p = it.source.playerOrException
            val viewer = EntityArgument.getPlayer(it, "player")
            if (viewer.uuid in entry(p).known && config.introductions.get() && !config.anonymous.get()) {
                it.source.sendFailure(Component.literal("You have already introduced yourself."))
                return@executes 0
            }
            if (!config.introductions.get() || config.anonymous.get() || viewer === p ||
                viewer.level() !== p.level() || p.distanceToSqr(viewer) > 25.0 || visible(p) == null) {
                it.source.sendFailure(Component.literal("Set a name and stand within 5m. Introductions must be enabled and anonymous mode off."))
                return@executes 0
            }
            try { store(p).introduce(p.uuid, viewer.uuid) } catch (e: IOException) {
                it.source.sendFailure(Component.literal("Introduction could not be saved."))
                return@executes 0
            }
            if (ServerStatuses.subscribed(viewer.uuid)) ServerStatuses.send(viewer, packet(p, viewer))
            viewer.sendSystemMessage(Component.literal(mask(p) + " introduced themselves as ").append(forViewer(p, viewer)))
            p.sendSystemMessage(Component.literal("Introduction saved."))
            1
        }))
        for (command in listOf("whois", "history")) {
            root.then(Commands.literal(command).requires { it.hasPermission(2) }
                .then(Commands.argument("name", StringArgumentType.greedyString()).executes { ctx ->
                    val query = StringArgumentType.getString(ctx, "name")
                    val server = ctx.source.server
                    val data = ServerStatuses.data(server)
                    val id = server.playerList.getPlayerByName(query)?.uuid ?: data.find(query)?.key
                    if (id == null) {
                        ctx.source.sendFailure(Component.literal("Unknown identity. Try a character name or #ID."))
                        return@executes 0
                    }
                    val record = data.identity(id)
                    val account = server.playerList.getPlayer(id)?.gameProfile?.name ?: record.account.ifBlank { id.toString() }
                    ctx.source.sendSuccess({ Component.literal("$account · #${record.code} · ")
                        .append(record.display ?: Component.literal("(account)")) }, false)
                    if (command == "history") record.history.asReversed().forEach { row ->
                        ctx.source.sendSuccess({ Component.literal(row) }, false)
                    }
                    1
                }))
        }
        val node = dispatcher.register(root)
        dispatcher.register(Commands.literal("rp").executes { open(it.source.playerOrException) }.redirect(node))
    }
}

package net.bms.roleplay_status.config

import me.fzzyhmstrs.fzzy_config.annotations.RootConfig
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigSection
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import net.bms.roleplay_status.RoleplayStatus
import net.minecraft.resources.ResourceLocation

@RootConfig
@Translatable.Name("Proximity chat")
class ChatConfig : Config(ResourceLocation.fromNamespaceAndPath(RoleplayStatus.MOD_ID, "chat")) {
    @Translatable.Name("Character names")
    var characters = Characters()
    enum class Access { EVERYONE, OPERATORS, PERMISSION, DISABLED }

    class Characters : ConfigSection() {
        @Translatable.Name("Custom character names")
        @Translatable.Desc("Permission mode uses roleplay_status.name. Without LuckPerms, only level 2 operators qualify.")
        var names = ValidatedEnum(Access.EVERYONE)
        @Translatable.Name("Name colors")
        @Translatable.Desc("Permission node: roleplay_status.name.color")
        var colors = ValidatedEnum(Access.OPERATORS)
        @Translatable.Name("Gradients and multiple colors")
        @Translatable.Desc("Also requires color access for the field. Permission node: roleplay_status.name.gradient")
        var gradients = ValidatedEnum(Access.OPERATORS)
        @Translatable.Name("Prefix colors")
        @Translatable.Desc("Permission node: roleplay_status.prefix.color")
        var prefixColors = ValidatedEnum(Access.OPERATORS)
        @Translatable.Name("Suffix colors")
        @Translatable.Desc("Permission node: roleplay_status.suffix.color")
        var suffixColors = ValidatedEnum(Access.OPERATORS)
        @Translatable.Name("Text formatting")
        @Translatable.Desc("Bold, italic, underline and strikethrough. Permission node: roleplay_status.name.formatting")
        var formatting = ValidatedEnum(Access.OPERATORS)

        @Translatable.Name("Allow prefixes")
        var prefixes = ValidatedBoolean(true)
        @Translatable.Name("Allow suffixes")
        var suffixes = ValidatedBoolean(true)
        @Translatable.Name("Maximum characters per title")
        var titleLength = ValidatedInt(16, 16, 1)
        @Translatable.Name("Require introductions")
        @Translatable.Desc("Show a stranger ID until the character introduces themselves. Operators can see names.")
        var introductions = ValidatedBoolean(false)
        @Translatable.Name("Anonymous mode")
        @Translatable.Desc("Always show a stranger ID to other non-operators, even after introductions.")
        var anonymous = ValidatedBoolean(false)
        @Translatable.Name("Guardian audit for editor saves")
        var guardian = ValidatedBoolean(true)
    }

    @Translatable.Name("Enable proximity chat")
    var enabled = ValidatedBoolean(true)
    @Translatable.Name("Allow global chat")
    var global = ValidatedBoolean(true)
    @Translatable.Name("Default channel")
    @Translatable.Desc("0 Global, 1 Whisper, 2 Speak, 3 Project, 4 Shout")
    var defaultMode = ValidatedInt(2, 4, 0)
    @Translatable.Name("Remember channel per world")
    var remember = ValidatedBoolean(true)
    @Translatable.Name("Operators receive all ranges")
    var monitor = ValidatedBoolean(true)
    @Translatable.Name("Minimum operator level")
    var operatorLevel = ValidatedInt(1, 4, 1)
    @Translatable.Name("Monitor across dimensions")
    var crossDimension = ValidatedBoolean(true)
    @Translatable.Name("Show range prefixes")
    var prefixes = ValidatedBoolean(true)
    enum class Indicator { DISTANCE, CHANNEL, ICON, HIDDEN }
    @Translatable.Name("Chat indicator style")
    var indicator = ValidatedEnum(Indicator.DISTANCE)
    @Translatable.Name("Show global indicator")
    var showGlobal = ValidatedBoolean(true)
    @Translatable.Name("Global color")
    var globalColor = ValidatedColor(132, 217, 238).withDyeColorPresets()
    @Translatable.Name("Apply proximity to /me")
    var actions = ValidatedBoolean(true)
    @Translatable.Name("Whisper")
    var whisper = Range("Whisper", 5, 0xB9B6DC)
    @Translatable.Name("Speak")
    var speak = Range("Speak", 15, 0xB1E5BF)
    @Translatable.Name("Project")
    var project = Range("Project", 25, 0xFFD389)
    @Translatable.Name("Shout")
    var shout = Range("Shout", 30, 0xFF998A)

    class Range(name: String, radius: Int, rgb: Int) : ConfigSection() {
        @Translatable.Name("Indicator color")
        var color = ValidatedColor(rgb shr 16, (rgb shr 8) and 255, rgb and 255).withDyeColorPresets()
        @Translatable.Name("Name")
        var label = ValidatedString(name, "[^\\p{Cc}\\p{Cf}§]{1,20}")
        @Translatable.Name("Radius in meters")
        var meters = ValidatedInt(radius, 512, 1)
    }

    fun range(mode: Int) = when (mode) {
        1 -> whisper
        2 -> speak
        3 -> project
        4 -> shout
        else -> null
    }

    override fun defaultPermLevel() = 2
    override fun fileType() = FileType.JSON
    companion object { fun register(): ChatConfig = ConfigApiJava.registerAndLoadConfig(::ChatConfig) }
}

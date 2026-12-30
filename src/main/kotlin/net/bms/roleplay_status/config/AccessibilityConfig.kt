package net.bms.roleplay_status.config

import me.fzzyhmstrs.fzzy_config.annotations.RootConfig
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.dice.DieSprite
import net.minecraft.resources.ResourceLocation

@RootConfig
@Translatable.Name("Accessibility")
@Translatable.Desc("Your display preferences. These never change server settings or other players' displays.")
class AccessibilityConfig : Config(ResourceLocation.fromNamespaceAndPath(RoleplayStatus.MOD_ID, "accessibility")) {
    enum class WheelScale(val radius: Int) { SMALL(80), MEDIUM(96), LARGE(120) }
    @Translatable.Name("Chat wheel size")
    var wheelScale = ValidatedEnum(WheelScale.MEDIUM)
    @Translatable.Name("Click to select a chat channel")
    @Translatable.Desc("Open the wheel with a tap and click a channel instead of holding the key.")
    var clickWheel = ValidatedBoolean(false)
    @Translatable.Name("Chat range while typing")
    var chatIndicator = ValidatedBoolean(true)

    @Translatable.Name("Colorblind mode")
    @Translatable.Desc("Use a different shape for every status. Text labels are controlled separately below. Applies immediately on your client only.")
    var colorblindMode = ValidatedBoolean(false)
    @Translatable.Name("Show status labels")
    @Translatable.Desc("Add a status suffix beside player names in Tab. Optional, off by default, and independent of colorblind mode.")
    var showStatusLabels = ValidatedBoolean(false)

    @Translatable.Name("Dice color")
    @Translatable.Desc("Classic gives each shape its own color. Pick a gemstone color to use it for the entire set.")
    var diceFinish = ValidatedEnum(DieSprite.Finish.CLASSIC)

    @Translatable.Name("Dice animations")
    @Translatable.Desc("Show a short dice animation for nearby rolls. Chat results always appear, even with animations disabled.")
    var diceAnimations = ValidatedBoolean(true)

    @Translatable.Name("Dice display duration (seconds)")
    var diceSeconds = ValidatedInt(4, 10, 2)
    @Translatable.Name("Reduced motion")
    @Translatable.Desc("Show the result immediately without spinning the dice.")
    var reducedMotion = ValidatedBoolean(false)

    @Translatable.Name("Tab badge size")
    @Translatable.Desc("1 for small, 2 for standard or 3 for large.")
    var badgeSize = ValidatedInt(2, 3, 1)
    @Translatable.Name("Outlined badges")
    @Translatable.Desc("Use hollow badges instead of solid squares. Colorblind shapes take priority.")
    var outlined = ValidatedBoolean(false)

    @Translatable.Name("Dice panel horizontal position")
    @Translatable.Desc("0 is the left edge, 100 is the right edge. You can also drag the panel using Dice HUD on the U screen.")
    var dicePanelX = ValidatedInt(0, 100, 0)
    @Translatable.Name("Dice panel vertical position")
    @Translatable.Desc("0 is the top edge, 100 is the bottom edge. Saved relative to your screen size.")
    var dicePanelY = ValidatedInt(0, 100, 0)
    @Translatable.Name("Dice panel size (%)")
    @Translatable.Desc("Scale the dice panel from 50% to 150%. Automatically fits within the screen at small resolutions.")
    var dicePanelScale = ValidatedInt(100, 150, 50)

    override fun fileType() = FileType.JSON

    companion object {
        fun register(): AccessibilityConfig = ConfigApiJava.registerAndLoadConfig(::AccessibilityConfig, RegisterType.CLIENT)
    }
}

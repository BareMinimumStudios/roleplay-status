package net.bms.roleplay_status.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.bms.roleplay_status.client.ClientStatusRuntime;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    // Wrap the completed call, not its RETURN instructions: Figura and other
    // name mods may replace that return value after an ordinary RETURN injector.
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/components/PlayerTabOverlay;getNameForDisplay(Lnet/minecraft/client/multiplayer/PlayerInfo;)Lnet/minecraft/network/chat/Component;"))
    private Component roleplay$finalName(PlayerTabOverlay overlay, PlayerInfo info, Operation<Component> original) {
        return ClientStatusRuntime.decorate(info, original.call(overlay, info));
    }
}

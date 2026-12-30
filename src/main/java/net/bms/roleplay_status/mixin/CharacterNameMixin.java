package net.bms.roleplay_status.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.bms.roleplay_status.identity.Identities;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

// Wrap the completed display name, including cancellable returns from chat formatters.
@Mixin(Player.class)
public abstract class CharacterNameMixin {
    @WrapMethod(method = "getDisplayName")
    private Component roleplay$display(Operation<Component> call) {
        Component original = call.call();
        return (Object) this instanceof ServerPlayer player ? Identities.decorate(player, original) : original;
    }
}

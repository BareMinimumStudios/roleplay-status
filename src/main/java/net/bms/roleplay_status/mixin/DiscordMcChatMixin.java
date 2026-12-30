package net.bms.roleplay_status.mixin;

import java.util.Optional;
import net.bms.roleplay_status.chat.ProximityChat;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Discord-MC-Chat 2.7.1 listens before Minecraft chooses any recipients.
@Pseudo
@Mixin(targets = "com.xujiayao.discord_mc_chat.minecraft.MinecraftEventListener", remap = false)
public abstract class DiscordMcChatMixin {
    @Inject(method = "lambda$init$1", at = @At("HEAD"), cancellable = true, require = 0)
    private static void roleplay$globalOnly(ServerPlayer player, String text, CallbackInfoReturnable<Optional<?>> cir) {
        if (!ProximityChat.isGlobal(player)) cir.setReturnValue(Optional.empty());
    }
}

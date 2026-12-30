package net.bms.roleplay_status.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Predicate;
import net.bms.roleplay_status.identity.Identities;
import net.bms.roleplay_status.chat.ChatDecoration;
import net.bms.roleplay_status.chat.ProximityChat;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerList.class)
public abstract class ProximityChatMixin {
    // Preserve the signed message, vanilla filtering, and broadcast-level audit hooks.
    @WrapOperation(method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;sendChatMessage(Lnet/minecraft/network/chat/OutgoingChatMessage;ZLnet/minecraft/network/chat/ChatType$Bound;)V"))
    private void roleplay$route(ServerPlayer recipient, OutgoingChatMessage outgoing, boolean filtered,
            ChatType.Bound type, Operation<Void> original, PlayerChatMessage message,
            Predicate<ServerPlayer> predicate, ServerPlayer sender, ChatType.Bound broadcastType) {
        ChatType.Bound routed = ProximityChat.route(sender, recipient, type);
        if (routed == null) return;
        if (sender == null || (routed == type && !Identities.isMasked())) {
            original.call(recipient, outgoing, filtered, type);
            return;
        }
        // Styled Chat replaces the bound name with its complete formatted line.
        // Add the tag only after that formatter runs, keeping its signed payload.
        var previous = ChatDecoration.ACTIVE.get();
        ChatDecoration.ACTIVE.set(new ChatDecoration(recipient, sender, routed == type ? null : routed.name()));
        try {
            original.call(recipient, outgoing, filtered, type);
        } finally {
            if (previous == null) ChatDecoration.ACTIVE.remove();
            else ChatDecoration.ACTIVE.set(previous);
        }
    }
}

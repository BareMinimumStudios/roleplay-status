package net.bms.roleplay_status.mixin;

import net.bms.roleplay_status.identity.Identities;
import net.bms.roleplay_status.chat.ChatDecoration;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ChatDecorationMixin {
    @Shadow public ServerPlayer player;

    @ModifyVariable(method = "sendPlayerChatMessage", at = @At("HEAD"), argsOnly = true)
    private ChatType.Bound roleplay$decorate(ChatType.Bound type, PlayerChatMessage message, ChatType.Bound original) {
        var decoration = ChatDecoration.ACTIVE.get();
        if (decoration == null || decoration.recipient() != player || !decoration.sender().getUUID().equals(message.sender())) return type;
        var name = Identities.chatName(decoration.sender(), player, type.name());
        if (decoration.tag() != null) name = Component.empty().append(decoration.tag()).append(name);
        return new ChatType.Bound(type.chatType(), name, type.targetName());
    }
}

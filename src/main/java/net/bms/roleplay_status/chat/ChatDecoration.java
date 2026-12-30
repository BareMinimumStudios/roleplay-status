package net.bms.roleplay_status.chat;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public record ChatDecoration(ServerPlayer recipient, ServerPlayer sender, Component tag) {
    public static final ThreadLocal<ChatDecoration> ACTIVE = new ThreadLocal<>();
}

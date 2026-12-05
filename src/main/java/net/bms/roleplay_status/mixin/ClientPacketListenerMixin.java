package net.bms.roleplay_status.mixin;

import net.bms.roleplay_status.client.SavedWaypointCommands;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void roleplay$sendSavedWaypoint(String command, CallbackInfo callback) {
        if (SavedWaypointCommands.send((ClientPacketListener) (Object) this, command)) callback.cancel();
    }
}

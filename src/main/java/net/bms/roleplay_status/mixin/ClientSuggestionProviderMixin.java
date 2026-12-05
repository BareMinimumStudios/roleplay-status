package net.bms.roleplay_status.mixin;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import net.bms.roleplay_status.client.SavedWaypointCommands;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientSuggestionProvider.class)
public abstract class ClientSuggestionProviderMixin {
    @Inject(method = "customSuggestion", at = @At("HEAD"), cancellable = true)
    private void roleplay$suggestSavedWaypoints(CommandContext<?> context, CallbackInfoReturnable<CompletableFuture<Suggestions>> callback) {
        CompletableFuture<Suggestions> suggestions = SavedWaypointCommands.suggest(context.getInput());
        if (suggestions != null) callback.setReturnValue(suggestions);
    }
}

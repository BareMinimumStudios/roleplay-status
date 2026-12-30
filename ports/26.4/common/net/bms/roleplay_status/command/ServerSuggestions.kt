package net.bms.roleplay_status.command

import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.suggestions.SuggestionProviders
import java.util.concurrent.CompletableFuture

// The 26.4 command tree serializes a server request instead of the provider lambda.
fun <T> RequiredArgumentBuilder<CommandSourceStack, T>.serverSuggestions(
    generate: (CommandSourceStack, SuggestionsBuilder) -> CompletableFuture<Suggestions>
): RequiredArgumentBuilder<CommandSourceStack, T> = suggests(
    SuggestionProviders.serverOnly { _, context, builder ->
        val source = context.source as? CommandSourceStack ?: return@serverOnly builder.buildFuture()
        generate(source, builder)
    }
)

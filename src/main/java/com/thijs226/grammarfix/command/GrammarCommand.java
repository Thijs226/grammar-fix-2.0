
package com.thijs226.grammarfix.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.thijs226.grammarfix.GrammarfixMod;
import com.thijs226.grammarfix.compat.ScreenCompat;
import com.thijs226.grammarfix.network.GrammarApi;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

public final class GrammarCommand {

    private GrammarCommand() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal("gram")
                .then(ClientCommandManager.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> executeCorrection(ctx.getSource(), StringArgumentType.getString(ctx, "message")))));

        dispatcher.register(ClientCommandManager.literal("grammar")
                .then(ClientCommandManager.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> executeCorrection(ctx.getSource(), StringArgumentType.getString(ctx, "message")))));

        dispatcher.register(ClientCommandManager.literal("gramenu")
                .executes(ctx -> {
                    var client = ctx.getSource().getClient();
                    client.execute(() -> GrammarfixMod.requestConfigScreen(client.currentScreen));
                    ctx.getSource().sendFeedback(Text.literal("§aOpening GrammarFix settings"));
                    return 1;
                }));
    }

    private static int executeCorrection(FabricClientCommandSource source, String original) {
        GrammarApi.correctGrammar(original).thenAccept(result -> {
            if (result != null) {
                var client = source.getClient();
                client.execute(() -> {
                    client.keyboard.setClipboard(result);
                    ScreenCompat.openChat(client, "");
                });
                source.sendFeedback(Text.literal("§a✔ Corrected text copied to clipboard. Press Ctrl+V in chat."));
            } else {
                source.sendError(Text.literal("§c✖ Failed to correct grammar. Check your API key."));
            }
        });

        return 1;
    }
}

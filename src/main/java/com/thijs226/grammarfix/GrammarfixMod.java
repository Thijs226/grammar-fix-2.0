package com.thijs226.grammarfix;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.thijs226.grammarfix.command.GrammarCommand;
import com.thijs226.grammarfix.config.ConfigScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

public final class GrammarfixMod implements ClientModInitializer {

    public static final String MOD_ID = "grammarfix";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    private static final Object CONFIG_REQUEST_LOCK = new Object();
    private static Screen pendingParent;
    private static boolean configOpenQueued;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> GrammarCommand.register(dispatcher));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Screen parent = null;
            boolean shouldOpen;
            synchronized (CONFIG_REQUEST_LOCK) {
                shouldOpen = configOpenQueued;
                if (shouldOpen) {
                    configOpenQueued = false;
                    parent = pendingParent;
                    pendingParent = null;
                }
            }

            if (shouldOpen) {
                openConfigScreen(client, parent);
            }
        });
    }

    public static void requestConfigScreen(Screen parent) {
        synchronized (CONFIG_REQUEST_LOCK) {
            pendingParent = parent;
            configOpenQueued = true;
        }
    }

    private static void openConfigScreen(MinecraftClient client, Screen parent) {
        if (client.currentScreen instanceof ConfigScreen) {
            return;
        }
        client.setScreen(new ConfigScreen(parent));
    }
}

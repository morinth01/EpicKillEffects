package com.enderdev.epickilleffects;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Opens the config screen in game with the K key.
 * Registered in {@link EpicKillEffectsClient} via init.
 */
public final class ConfigKeybind {
    private static KeyMapping openConfig;

    private ConfigKeybind() {}

    public static void register() {
        openConfig = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.epickilleffects.open_config",
                GLFW.GLFW_KEY_K,
                new KeyMapping.Category(EpicKillEffectsClient.id("main"))));

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfig.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.setScreen(new com.enderdev.epickilleffects.config.KillEffectsConfig.Screen(null));
                }
            }
        });
    }
}

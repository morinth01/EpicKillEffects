package com.enderdev.epickilleffects.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Mod Menu integration: opens the config screen from the Mods menu. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return (net.minecraft.client.gui.screens.Screen parent) -> new KillEffectsConfig.Screen(parent);
    }
}

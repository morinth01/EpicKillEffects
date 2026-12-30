package com.enderdev.epickilleffects;

import net.fabricmc.api.ClientModInitializer;
import com.enderdev.epickilleffects.config.KillEffectsConfig;
import com.enderdev.epickilleffects.detector.DeathWatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EpicKillEffectsClient implements ClientModInitializer {
    public static final String MOD_ID = "epickilleffects";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        KillEffectsConfig.load();
        DeathWatcher.register();
        ConfigKeybind.register();
        LOGGER.info("Epic Kill Effects loaded (client-side)");
    }
}

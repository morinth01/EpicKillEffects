package com.enderdev.epickilleffects.config;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Config with persistence and a Mod Menu settings screen. */
public class KillEffectsConfig {
    public enum Effect { NONE, VERTICAL_SPLIT, FALLING_PIANO, UFO_ABDUCTION }

    public static Effect effect = Effect.VERTICAL_SPLIT;
    public static boolean soundsEnabled = true;
    public static boolean particlesEnabled = true;
    public static double triggerRadius = 16.0;

    private static final Path FILE = Path.of("config", "epickilleffects.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Properties p = new Properties();
            p.load(Files.newInputStream(FILE));
            try { effect = Effect.valueOf(p.getProperty("effect", effect.name()).toUpperCase()); }
            catch (IllegalArgumentException ignored) { effect = Effect.VERTICAL_SPLIT; }
            soundsEnabled = Boolean.parseBoolean(p.getProperty("sounds", "true"));
            particlesEnabled = Boolean.parseBoolean(p.getProperty("particles", "true"));
            try { triggerRadius = Double.parseDouble(p.getProperty("radius", "16.0")); }
            catch (NumberFormatException ignored) { triggerRadius = 16.0; }
            triggerRadius = Math.clamp(triggerRadius, 4.0, 64.0);
        } catch (IOException e) {
            // keep defaults
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Properties p = new Properties();
            p.setProperty("effect", effect.name());
            p.setProperty("sounds", String.valueOf(soundsEnabled));
            p.setProperty("particles", String.valueOf(particlesEnabled));
            p.setProperty("radius", String.valueOf(triggerRadius));
            p.store(Files.newOutputStream(FILE), "Epic Kill Effects config");
        } catch (IOException ignored) {
        }
    }

    /** Screen shown by Mod Menu via fabric.mod.json entrypoint "modmenu". */
    public static class Screen extends net.minecraft.client.gui.screens.Screen {
        private final Screen parent;

        public Screen(Screen parent) {
            super(Component.translatable("epickilleffects.config.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int w = 200, cx = this.width / 2 - w / 2, y = 40;

            addRenderableWidget(CycleButton.<Effect>builder(e -> Component.translatable("epickilleffects.effect." + e.name().toLowerCase()), Effect.values())
                    .displayOnlyValue()
                    .withInitialValue(effect)
                    .create(cx, y, w, 20, Component.translatable("epickilleffects.config.effect"),
                            (btn, val) -> { effect = val; save(); }));

            addRenderableWidget(new AbstractSliderButton(cx, y + 25, w, 20,
                    Component.translatable("epickilleffects.config.radius", (int) triggerRadius),
                    (triggerRadius - 4.0) / 60.0) {
                @Override
                protected void updateMessage() {
                    setMessage(Component.translatable("epickilleffects.config.radius", (int) triggerRadius));
                }
                @Override
                protected void applyValue() {
                    triggerRadius = 4.0 + Math.round(this.value * 60.0);
                }
            });

            addRenderableWidget(CycleButton.onOffBuilder(soundsEnabled)
                    .create(cx, y + 50, w, 20, Component.translatable("epickilleffects.config.sounds"),
                            (btn, val) -> { soundsEnabled = val; save(); }));

            addRenderableWidget(CycleButton.onOffBuilder(particlesEnabled)
                    .create(cx, y + 75, w, 20, Component.translatable("epickilleffects.config.particles"),
                            (btn, val) -> { particlesEnabled = val; save(); }));

            addRenderableWidget(Button.builder(Component.translatable("gui.done"), b ->
                            onClose()).bounds(cx, y + 110, w, 20).build());
        }

        @Override
        public void onClose() {
            save();
            Minecraft.getInstance().setScreen(parent);
        }
    }
}

package com.enderdev.epickilleffects.effect;

import com.enderdev.epickilleffects.config.KillEffectsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Plays the configured effect at the death location. Client-side only. */
public final class EffectRunner {
    private EffectRunner() {}

    public static void trigger(LivingEntity dead) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || dead == null) return;
        Vec3 pos = dead.position();

        switch (KillEffectsConfig.effect) {
            case VERTICAL_SPLIT -> verticalSplit(level, pos);
            case FALLING_PIANO -> fallingPiano(level, pos);
            case UFO_ABDUCTION -> ufoAbduction(level, pos);
            case NONE -> { }
        }
    }

    /** Beam slice: smoke rises in two mirrored halves, rays shoot upward. */
    private static void verticalSplit(ClientLevel level, Vec3 pos) {
        if (KillEffectsConfig.particlesEnabled) {
            for (int i = 0; i < 40; i++) {
                double t = (double) i / 40.0;
                double dx = (t < 0.5 ? -1 : 1) * (0.15 + t * 0.25);
                level.addParticle(ParticleTypes.LARGE_SMOKE,
                        pos.x + (t < 0.5 ? -dx : dx), pos.y + t * 2.5, pos.z,
                        0.0, 0.05, 0.0);
            }
            for (int i = 0; i < 24; i++) {
                double t = (double) i / 24.0;
                level.addParticle(ParticleTypes.END_ROD,
                        pos.x, pos.y + t * 3.0, pos.z,
                        (t < 0.5 ? -0.01 : 0.01) * i, 0.25, (t % 0.25 - 0.125) * 0.1);
            }
            for (int i = 0; i < 16; i++) {
                level.addParticle(ParticleTypes.CRIT,
                        pos.x + (level.getRandom().nextDouble() - 0.5) * 0.6,
                        pos.y + level.getRandom().nextDouble() * 2.0,
                        pos.z + (level.getRandom().nextDouble() - 0.5) * 0.6,
                        0.0, 0.1, 0.0);
            }
        }
        if (KillEffectsConfig.soundsEnabled) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 0.6F, false);
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.6F, false);
        }
    }

    /** Grand piano drop: anvil bang, dust puff, heavy thud. */
    private static void fallingPiano(ClientLevel level, Vec3 pos) {
        if (KillEffectsConfig.particlesEnabled) {
            for (int i = 0; i < 30; i++) {
                double a = Math.PI * 2.0 * i / 30.0;
                level.addParticle(ParticleTypes.CLOUD,
                        pos.x + Math.cos(a) * 0.3, pos.y + 2.2 - (i % 5) * 0.35, pos.z + Math.sin(a) * 0.3,
                        Math.cos(a) * 0.08, -0.02, Math.sin(a) * 0.08);
            }
            for (int i = 0; i < 24; i++) {
                level.addParticle(ParticleTypes.CRIT,
                        pos.x + (level.getRandom().nextDouble() - 0.5) * 1.2,
                        pos.y + 0.2 + level.getRandom().nextDouble() * 0.4,
                        pos.z + (level.getRandom().nextDouble() - 0.5) * 1.2,
                        (level.getRandom().nextDouble() - 0.5) * 0.3, 0.15, (level.getRandom().nextDouble() - 0.5) * 0.3);
            }
        }
        if (KillEffectsConfig.soundsEnabled) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.7F, false);
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.GOAT_HORN_BREAK, SoundSource.PLAYERS, 0.5F, 1.8F, false);
        }
    }

    /** UFO abduction: spiral beam pulls upward, tractor hum, chime at the top. */
    private static void ufoAbduction(ClientLevel level, Vec3 pos) {
        if (KillEffectsConfig.particlesEnabled) {
            for (int i = 0; i < 60; i++) {
                double t = (double) i / 60.0;
                double angle = t * Math.PI * 6.0;
                double r = 1.1 * (1.0 - t);
                level.addParticle(ParticleTypes.END_ROD,
                        pos.x + Math.cos(angle) * r, pos.y + t * 4.0, pos.z + Math.sin(angle) * r,
                        -Math.sin(angle) * 0.02, 0.12, Math.cos(angle) * 0.02);
            }
            for (int i = 0; i < 20; i++) {
                level.addParticle(ParticleTypes.REVERSE_PORTAL,
                        pos.x + (level.getRandom().nextDouble() - 0.5) * 1.4,
                        pos.y + level.getRandom().nextDouble() * 3.5,
                        pos.z + (level.getRandom().nextDouble() - 0.5) * 1.4,
                        0.0, 0.2, 0.0);
            }
        }
        if (KillEffectsConfig.soundsEnabled) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 1.8F, false);
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.25F, 2.0F, false);
        }
    }
}

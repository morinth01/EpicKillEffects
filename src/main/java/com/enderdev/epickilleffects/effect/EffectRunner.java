package com.enderdev.epickilleffects.effect;

import com.enderdev.epickilleffects.config.KillEffectsConfig;
import com.mojang.math.Transformation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class EffectRunner {
private static final List<ActiveAnim> ACTIVE = new ArrayList<>();
private static boolean registered = false;
private static int nextEntityId = -900000;
    private EffectRunner() {}

private static void ensureRegistered() {
    if (!registered) {
        registered = true;
        ClientTickEvents.END_CLIENT_TICK.register(EffectRunner::tick);
    }
}

public static void trigger(LivingEntity dead) {
    if (dead != null) triggerAt(dead.position());
}

public static void triggerAt(Vec3 pos) {
    ensureRegistered();
    ClientLevel level = Minecraft.getInstance().level;
    if (level == null || pos == null) return;

    switch (KillEffectsConfig.effect) {
        case VERTICAL_SPLIT -> ACTIVE.add(new SplitAnim(level, pos));
        case FALLING_PIANO -> ACTIVE.add(new PianoAnim(level, pos));
        case UFO_ABDUCTION -> ACTIVE.add(new UfoAnim(level, pos));
        case NONE -> {}
    }
}

private static void tick(Minecraft client) {
    if (client.level == null) {
        ACTIVE.clear();
        return;
    }
    Iterator<ActiveAnim> it = ACTIVE.iterator();
    while (it.hasNext()) {
        ActiveAnim anim = it.next();
        if (!anim.tick()) {
            anim.cleanup();
            it.remove();
        }
    }
}

private static Display.BlockDisplay spawnBlock(ClientLevel level, Vec3 pos, BlockState state, Vector3f offset, Vector3f scale) {
    Display.BlockDisplay bd = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
    bd.setId(nextEntityId--);
    bd.setPos(pos.x, pos.y, pos.z);
    bd.setBlockState(state);
    bd.setTransformation(new Transformation(offset, new Quaternionf(), scale, new Quaternionf()));
    bd.setTransformationInterpolationDuration(1);
    level.addEntity(bd);
    return bd;
}

private static void movePart(Display.BlockDisplay bd, Vector3f offset, Quaternionf rot, Vector3f scale) {
    bd.setTransformationInterpolationStartDeltaTicks(0);
    bd.setTransformationInterpolationDuration(2);
    bd.setTransformation(new Transformation(offset, rot, scale, new Quaternionf()));
}

private interface ActiveAnim {
    boolean tick();
    void cleanup();
}

private static class SplitAnim implements ActiveAnim {
    final ClientLevel level;
    final Vec3 pos;
    final List<Display.BlockDisplay> parts = new ArrayList<>();
    int age = 0;

    SplitAnim(ClientLevel level, Vec3 pos) {
        this.level = level;
        this.pos = pos;
        parts.add(spawnBlock(level, pos, Blocks.REDSTONE_BLOCK.defaultBlockState(), new Vector3f(-0.42f, 0.0f, -0.2f), new Vector3f(0.38f, 1.4f, 0.4f)));
        parts.add(spawnBlock(level, pos, Blocks.BONE_BLOCK.defaultBlockState(), new Vector3f(-0.35f, 1.4f, -0.18f), new Vector3f(0.32f, 0.45f, 0.36f)));
        parts.add(spawnBlock(level, pos, Blocks.NETHER_WART_BLOCK.defaultBlockState(), new Vector3f(0.04f, 0.0f, -0.2f), new Vector3f(0.38f, 1.4f, 0.4f)));
        parts.add(spawnBlock(level, pos, Blocks.BONE_BLOCK.defaultBlockState(), new Vector3f(0.03f, 1.4f, -0.18f), new Vector3f(0.32f, 0.45f, 0.36f)));

        if (KillEffectsConfig.soundsEnabled) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.8F, false);
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.SKELETON_DEATH, SoundSource.PLAYERS, 1.0F, 0.7F, false);
        }
    }

    @Override
    public boolean tick() {
        age++;
        float t = age / 50.0f;
        float spread = 0.35f + t * 1.45f;
        float angle = Math.min(1.5f, t * 2.4f);
        float drop = -0.35f * t * t;

        movePart(parts.get(0), new Vector3f(-spread - 0.3f, drop, -0.2f), new Quaternionf().rotateZ(angle), new Vector3f(0.38f, 1.4f, 0.4f));
        movePart(parts.get(1), new Vector3f(-spread - 0.8f, 1.1f * (1 - t) + drop, -0.18f), new Quaternionf().rotateZ(angle * 1.3f), new Vector3f(0.32f, 0.45f, 0.36f));
        movePart(parts.get(2), new Vector3f(spread, drop, -0.2f), new Quaternionf().rotateZ(-angle), new Vector3f(0.38f, 1.4f, 0.4f));
        movePart(parts.get(3), new Vector3f(spread + 0.5f, 1.1f * (1 - t) + drop, -0.18f), new Quaternionf().rotateZ(-angle * 1.3f), new Vector3f(0.32f, 0.45f, 0.36f));

        if (KillEffectsConfig.particlesEnabled && age <= 20) {
            for (int i = 0; i < 6; i++) {
                level.addParticle(ParticleTypes.DAMAGE_INDICATOR,
                        pos.x + (level.random.nextDouble() - 0.5) * 0.8,
                        pos.y + level.random.nextDouble() * 1.8,
                        pos.z + (level.random.nextDouble() - 0.5) * 0.8,
                        (level.random.nextDouble() - 0.5) * 0.3, 0.15, (level.random.nextDouble() - 0.5) * 0.3);
            }
        }
        return age < 50;
    }

    @Override
    public void cleanup() {
        parts.forEach(Display.BlockDisplay::discard);
    }
}

private static class PianoAnim implements ActiveAnim {
    final ClientLevel level;
    final Vec3 pos;
    final List<Display.BlockDisplay> parts = new ArrayList<>();
    int age = 0;
    boolean impacted = false;

    PianoAnim(ClientLevel level, Vec3 pos) {
        this.level = level;
        this.pos = pos;
        parts.add(spawnBlock(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.9f, 8.5f, -0.7f), new Vector3f(1.8f, 0.85f, 1.4f)));
        parts.add(spawnBlock(level, pos, Blocks.QUARTZ_BLOCK.defaultBlockState(), new Vector3f(-0.85f, 8.65f, 0.65f), new Vector3f(1.7f, 0.25f, 0.35f)));
        parts.add(spawnBlock(level, pos, Blocks.GOLD_BLOCK.defaultBlockState(), new Vector3f(-0.75f, 9.35f, -0.55f), new Vector3f(1.5f, 0.15f, 1.1f)));
    }

    @Override
    public boolean tick() {
        age++;
        if (age <= 14) {
            float p = age / 14.0f;
            float y = 8.5f * (1.0f - p * p);
            movePart(parts.get(0), new Vector3f(-0.9f, y, -0.7f), new Quaternionf(), new Vector3f(1.8f, 0.85f, 1.4f));
            movePart(parts.get(1), new Vector3f(-0.85f, y + 0.15f, 0.65f), new Quaternionf(), new Vector3f(1.7f, 0.25f, 0.35f));
            movePart(parts.get(2), new Vector3f(-0.75f, y + 0.85f, -0.55f), new Quaternionf(), new Vector3f(1.5f, 0.15f, 1.1f));
        } else {
            if (!impacted) {
                impacted = true;
                if (KillEffectsConfig.soundsEnabled) {
                    level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.65F, false);
                    level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0F, 0.5F, false);
                }
                if (KillEffectsConfig.particlesEnabled) {
                    for (int i = 0; i < 25; i++) {
                        level.addParticle(ParticleTypes.NOTE,
                                pos.x + (level.random.nextDouble() - 0.5) * 2.2,
                                pos.y + 0.5 + level.random.nextDouble() * 1.5,
                                pos.z + (level.random.nextDouble() - 0.5) * 2.2,
                                level.random.nextDouble(), 0.2, 0.0);
                        level.addParticle(ParticleTypes.CLOUD,
                                pos.x + (level.random.nextDouble() - 0.5) * 2.0,
                                pos.y + 0.2,
                                pos.z + (level.random.
nextDouble() - 0.5) * 2.0,
                                (level.random.nextDouble() - 0.5) * 0.25, 0.08, (level.random.nextDouble() - 0.5) * 0.25);
                    }
                }
            }
            movePart(parts.get(0), new Vector3f(-1.15f, 0.0f, -0.9f), new Quaternionf().rotateX(0.12f), new Vector3f(2.3f, 0.28f, 1.8f));
            movePart(parts.get(1), new Vector3f(-1.05f, 0.05f, 0.85f), new Quaternionf().rotateX(-0.25f), new Vector3f(2.1f, 0.15f, 0.45f));
            movePart(parts.get(2), new Vector3f(-0.95f, 0.28f, -0.75f), new Quaternionf().rotateZ(0.18f), new Vector3f(1.9f, 0.1f, 1.4f));
        }
        return age < 55;
    }

    @Override
    public void cleanup() {
        parts.forEach(Display.BlockDisplay::discard);
    }
}

private static class UfoAnim implements ActiveAnim {
    final ClientLevel level;
    final Vec3 pos;
    final List<Display.BlockDisplay> parts = new ArrayList<>();
    int age = 0;

    UfoAnim(ClientLevel level, Vec3 pos) {
        this.level = level;
        this.pos = pos;
parts.add(spawnBlock(level, pos, Blocks.IRON_BLOCK.defaultBlockState(), new Vector3f(-1.4f, 6.5f, -1.4f), new Vector3f(2.8f, 0.35f, 2.8f)));
parts.add(spawnBlock(level, pos, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), new Vector3f(-0.75f, 6.85f, -0.75f), new Vector3f(1.5f, 0.65f, 1.5f)));
parts.add(spawnBlock(level, pos, Blocks.SEA_LANTERN.defaultBlockState(), new Vector3f(-0.45f, 6.3f, -0.45f), new Vector3f(0.9f, 0.25f, 0.9f)));
parts.add(spawnBlock(level, pos, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), new Vector3f(-0.55f, 0.0f, -0.55f), new Vector3f(1.1f, 6.4f, 1.1f)));
if (KillEffectsConfig.soundsEnabled) {
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.4F, false);
}
}
@Override
public boolean tick() {
age++;
float spin = age * 0.22f;
float ufoY = age < 40 ? 6.5f : 6.5f + (age - 40) * 1.4f;
movePart(parts.get(0), new Vector3f(-1.4f, ufoY, -1.4f), new Quaternionf().rotateY(spin), new Vector3f(2.8f, 0.35f, 2.8f));
movePart(parts.get(1), new Vector3f(-0.75f, ufoY + 0.35f, -0.75f), new Quaternionf().rotateY(-spin), new Vector3f(1.5f, 0.65f, 1.5f));
movePart(parts.get(2), new Vector3f(-0.45f, ufoY - 0.2f, -0.45f), new Quaternionf(), new Vector3f(0.9f, 0.25f, 0.9f));
if (age < 40) {
float pulse = 0.95f + (float) Math.sin(age * 0.5f) * 0.2f;
movePart(parts.get(3), new Vector3f(-0.55f * pulse, 0.0f, -0.55f * pulse), new Quaternionf().rotateY(-spin * 0.5f), new Vector3f(1.1f * pulse, 6.4f, 1.1f * pulse));
if (KillEffectsConfig.particlesEnabled) {
double a = age * 0.6;
level.addParticle(ParticleTypes.END_ROD, pos.x + Math.cos(a) * 0.8, pos.y + (age / 40.0) * 6.0, pos.z + Math.sin(a) * 0.8, 0, 0.15, 0);
}
} else {
movePart(parts.get(3), new Vector3f(0, ufoY, 0), new Quaternionf(), new Vector3f(0.01f, 0.01f, 0.01f));
if (age == 40 && KillEffectsConfig.soundsEnabled) {
level.playLocalSound(pos.x, pos.y + 6.0, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 1.6F, false);
}
}
return age < 58;
}
@Override
public void cleanup() {
parts.forEach(Display.BlockDisplay::discard);
}
}
}

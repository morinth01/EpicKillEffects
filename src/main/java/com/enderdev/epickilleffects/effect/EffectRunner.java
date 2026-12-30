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
        case SHADOW_PHANTOM -> ACTIVE.add(new ShadowPhantomAnim(level, pos));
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

private static Display.BlockDisplay spawnPart(ClientLevel level, Vec3 pos, BlockState state, Vector3f offset, Vector3f scale) {
    Display.BlockDisplay bd = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
    bd.setId(nextEntityId--);
    bd.setPos(pos.x, pos.y, pos.z);
    bd.setBlockState(state);
    bd.setTransformation(new Transformation(offset, new Quaternionf(), scale, new Quaternionf()));
    bd.setTransformationInterpolationDuration(2);
    level.addEntity(bd);
    return bd;
}

private static void updatePart(Display.BlockDisplay bd, Vector3f offset, Quaternionf rot, Vector3f scale, int interpTicks) {
    bd.setTransformationInterpolationDelay(0);
    bd.setTransformationInterpolationDuration(interpTicks);
    bd.setTransformation(new Transformation(offset, rot, scale, new Quaternionf()));
}

private static List<Display.BlockDisplay> spawnDetailedHumanoid(ClientLevel level, Vec3 pos, BlockState boots, BlockState pants, BlockState jacket, BlockState skin, BlockState hair, float s) {
    List<Display.BlockDisplay> list = new ArrayList<>();
    list.add(spawnPart(level, pos, boots, new Vector3f(-0.24f * s, 0.0f, -0.13f * s), new Vector3f(0.23f * s, 0.16f * s, 0.26f * s)));
    list.add(spawnPart(level, pos, boots, new Vector3f(0.01f * s, 0.0f, -0.13f * s), new Vector3f(0.23f * s, 0.16f * s, 0.26f * s)));
    list.add(spawnPart(level, pos, pants, new Vector3f(-0.24f * s, 0.16f * s, -0.12f * s), new Vector3f(0.23f * s, 0.56f * s, 0.24f * s)));
    list.add(spawnPart(level, pos, pants, new Vector3f(0.01f * s, 0.16f * s, -0.12f * s), new Vector3f(0.23f * s, 0.56f * s, 0.24f * s)));
    list.add(spawnPart(level, pos, jacket, new Vector3f(-0.25f * s, 0.72f * s, -0.13f * s), new Vector3f(0.50f * s, 0.72f * s, 0.26f * s)));
    list.add(spawnPart(level, pos, jacket, new Vector3f(-0.48f * s, 0.92f * s, -0.12f * s), new Vector3f(0.22f * s, 0.
52f * s, 0.24f * s)));
    list.add(spawnPart(level, pos, jacket, new Vector3f(0.26f * s, 0.92f * s, -0.12f * s), new Vector3f(0.22f * s, 0.52f * s, 0.24f * s)));
    list.add(spawnPart(level, pos, skin, new Vector3f(-0.48f * s, 0.72f * s, -0.12f * s), new Vector3f(0.22f * s, 0.20f * s, 0.24f * s)));
    list.add(spawnPart(level, pos, skin, new Vector3f(0.26f * s, 0.72f * s, -0.12f * s), new Vector3f(0.22f * s, 0.20f * s, 0.24f * s)));
    list.add(spawnPart(level, pos, skin, new Vector3f(-0.24f * s, 1.44f * s, -0.24f * s), new Vector3f(0.48f * s, 0.48f * s, 0.48f * s)));
    list.add(spawnPart(level, pos, hair, new Vector3f(-0.25f * s, 1.78f * s, -0.25f * s), new Vector3f(0.50f * s, 0.16f * s, 0.50f * s)));
    return list;
}

private interface ActiveAnim {
    boolean tick();
    void cleanup();
}
// 1. ДЕТАЛИЗИРОВАННОЕ ВЕРТИКАЛЬНОЕ РАЗДЕЛЕНИЕ 3D-МАНЕКЕНА НА 2 ПОЛОВИНКИ
private static class SplitAnim implements ActiveAnim {
    final ClientLevel level;
    final Vec3 pos;
    final List<Display.BlockDisplay> left = new ArrayList<>();
    final List<Display.BlockDisplay> right = new ArrayList<>();
    final Display.BlockDisplay slash;
    int age = 0;

    SplitAnim(ClientLevel level, Vec3 pos) {
        this.level = level;
        this.pos = pos;
        left.add(spawnPart(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.25f, 0.0f, -0.13f), new Vector3f(0.24f, 0.16f, 0.26f)));
        left.add(spawnPart(level, pos, Blocks.BLUE_CONCRETE.defaultBlockState(), new Vector3f(-0.25f, 0.16f, -0.12f), new Vector3f(0.24f, 0.56f, 0.24f)));
        left.add(spawnPart(level, pos, Blocks.CYAN_CONCRETE.defaultBlockState(), new Vector3f(-0.26f, 0.72f, -0.13f), new Vector3f(0.25f, 0.72f, 0.26f)));
        left.add(spawnPart(level, pos, Blocks.CYAN_CONCRETE.defaultBlockState(), new Vector3f(-0.48f, 0.92f, -0.12f), new Vector3f(0.22f, 0.52f, 0.24f)));
        left.add(spawnPart(level, pos, Blocks.TERRACOTTA.defaultBlockState(), new Vector3f(-0.48f, 0.72f, -0.12f), new Vector3f(0.22f, 0.20f, 0.24f)));
        left.add(spawnPart(level, pos, Blocks.TERRACOTTA.defaultBlockState(), new Vector3f(-0.24f, 1.44f, -0.24f), new Vector3f(0.23f, 0.48f, 0.48f)));
        left.add(spawnPart(level, pos, Blocks.BROWN_CONCRETE.defaultBlockState(), new Vector3f(-0.25f, 1.78f, -0.25f), new Vector3f(0.24f, 0.16f, 0.50f)));
        left.add(spawnPart(level, pos, Blocks.REDSTONE_BLOCK.defaultBlockState(), new Vector3f(-0.035f, 0.05f, -0.115f), new Vector3f(0.035f, 1.82f, 0.23f)));

        right.add(spawnPart(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(0.01f, 0.0f, -0.13f), new Vector3f(0.24f, 0.16f, 0.26f)));
        right.add(spawnPart(level, pos, Blocks.BLUE_CONCRETE.defaultBlockState(), new Vector3f(0.01f, 0.16f, -0.12f), new Vector3f(0.24f, 0.56f, 0.24f)));
        right.add(spawnPart(level, pos, Blocks.CYAN_CONCRETE.defaultBlockState(), new Vector3f(0.01f, 0.72f, -0.13f), new Vector3f(0.25f, 0.72f, 0.26f)));
        right.add(spawnPart(level, pos, Blocks.CYAN_CONCRETE.defaultBlockState(), new Vector3f(0.26f, 0.92f, -0.12f), new Vector3f(0.22f, 0.52f, 0.24f)));
        right.add(spawnPart(level, pos, Blocks.TERRACOTTA.defaultBlockState(), new Vector3f(0.26f, 0.72f, -0.12f), new Vector3f(0.22f, 0.20f, 0.24f)));
        right.add(spawnPart(level, pos, Blocks.TERRACOTTA.defaultBlockState(), new Vector3f(0.01f, 1.44f, -0.24f), new Vector3f(0.23f, 0.48f, 0.48f)));
        right.add(spawnPart(level, pos, Blocks.BROWN_CONCRETE.defaultBlockState(), new Vector3f(0.01f, 1.78f, -0.25f), new Vector3f(0.24f, 0.16f, 0.50f)));
        right.add(spawnPart(level, pos, Blocks.NETHER_WART_BLOCK.defaultBlockState(), new Vector3f(0.00f, 0.05f, -0.115f), new Vector3f(0.035f, 1.82f, 0.23f)));

        slash = spawnPart(level, pos, Blocks.SEA_LANTERN.defaultBlockState(), new Vector3f(-0.015f, -0.1f, -0.45f), new Vector3f(0.03f, 2.3f, 0.9f));

        if (KillEffectsConfig.soundsEnabled) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.7F, false);
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.PLAYERS, 0.9F, 0.55F, false);
        }
    }

    private void transformHalf(List<Display.BlockDisplay> parts, boolean isLeft, float spread, float tilt, float groundY, float s) {
        Quaternionf q = new Quaternionf().rotateZ(isLeft ? tilt : -tilt);
        float baseX = (isLeft ? -1.0f : 1.0f) * spread;
        Vector3f[] offsets = isLeft ? new Vector3f[]{
            new Vector3f(baseX - 0.25f * s, groundY, -0.13f * s),
            new Vector3f(baseX - 0.25f * s, groundY, -0.12f * s),
            new Vector3f(baseX - 0.26f * s, groundY, -0.13f * s),
            new Vector3f(baseX - 0.26f * s, groundY, -0.12f * s),
            new Vector3f(baseX - 0.26f * s, groundY, -0.12f * s),
new Vector3f(baseX - 0.24f * s, groundY, -0.24f * s),
            new Vector3f(baseX - 0.25f * s, groundY, -0.25f * s),
            new Vector3f(baseX - 0.035f * s, groundY + 0.02f * s, -0.115f * s)
        } : new Vector3f[]{
            new Vector3f(baseX + 0.01f * s, groundY, -0.13f * s),
            new Vector3f(baseX + 0.01f * s, groundY, -0.12f * s),
            new Vector3f(baseX + 0.01f * s, groundY, -0.13f * s),
            new Vector3f(baseX + 0.01f * s, groundY, -0.12f * s),
            new Vector3f(baseX + 0.01f * s, groundY, -0.12f * s),
            new Vector3f(baseX + 0.01f * s, groundY, -0.24f * s),
            new Vector3f(baseX + 0.01f * s, groundY, -0.25f * s),
            new Vector3f(baseX, groundY + 0.02f * s, -0.115f * s)
        };
        Vector3f[] scales = new Vector3f[]{
            new Vector3f(0.24f * s, 0.16f * s, 0.26f * s),
            new Vector3f(0.24f * s, 0.56f * s, 0.24f * s),
            new Vector3f(0.25f * s, 0.72f * s, 0.26f * s),
            new Vector3f(0.22f * s, 0.52f * s, 0.24f * s),
            new Vector3f(0.22f * s, 0.20f * s, 0.24f * s),
            new Vector3f(0.23f * s, 0.48f * s, 0.48f * s),
            new Vector3f(0.24f * s, 0.16f * s, 0.50f * s),
            new Vector3f(0.035f * s, 1.82f * s, 0.23f * s)
        };
        for (int i = 0; i < parts.size(); i++) {
            updatePart(parts.get(i), offsets[i], q, scales[i], 3);
        }
    }

    @Override
    public boolean tick() {
        age++;
        if (age == 8) {
            updatePart(slash, new Vector3f(0, 0, 0), new Quaternionf(), new Vector3f(0.001f, 0.001f, 0.001f), 2);
        }
        float fall = age < 10 ? 0.0f : Math.min(1.0f, (age - 10) / 40.0f);
        float ease = fall * fall;
        float spread = 0.06f + ease * 0.72f;
        float tilt = ease * 1.54f;
        float groundY = ease * 0.22f;
        float shrink = age > 90 ? Math.max(0.01f, 1.0f - (age - 90) / 15.0f) : 1.0f;

        transformHalf(left, true, spread, tilt, groundY, shrink);
        transformHalf(right, false, spread, tilt, groundY, shrink);

        if (KillEffectsConfig.particlesEnabled && age >= 8 && age <= 55 && age % 2 == 0) {
            for (int i = 0; i < 6; i++) {
                level.addParticle(ParticleTypes.CRIT,
                        pos.x + (level.random.nextDouble() - 0.5) * (0.4 + ease * 1.6),
                        pos.y + 0.15 + (1.0 - ease) * 1.5,
                        pos.z + (level.random.nextDouble() - 0.5) * 0.6,
                        (level.random.nextDouble() - 0.5) * 0.12, 0.06, (level.random.nextDouble() - 0.5) * 0.12);
            }
        }
        return age < 105;
    }

    @Override
    public void cleanup() {
        left.forEach(Display.BlockDisplay::discard);
        right.forEach(Display.BlockDisplay::discard);
        slash.discard();
    }
}

// 2. ДЕТАЛЬНЫЙ РОЯЛЬ + ЧЕЛОВЕЧЕК ПОД НИМ
private static class PianoAnim implements ActiveAnim {
    final ClientLevel level;
    final Vec3 pos;
    final List<Display.BlockDisplay> piano = new ArrayList<>();
    final List<Display.BlockDisplay> victim;
    int age = 0;
    boolean impacted = false;

    PianoAnim(ClientLevel level, Vec3 pos) {
        this.level = level;
        this.pos = pos;
        this.victim = spawnDetailedHumanoid(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(), Blocks.BROWN_CONCRETE.defaultBlockState(), 1.0f);

        float h = 9.0f;
        piano.add(spawnPart(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.95f, h + 0.65f, -0.45f), new Vector3f(1.9f, 0.55f, 1.15f)));
        piano.add(spawnPart(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.75f, h + 0.65f, -1.15f), new Vector3f(1.25f, 0.55f, 0.75f)));
        piano.add(spawnPart(level, pos, Blocks.QUARTZ_BLOCK.defaultBlockState(), new Vector3f(-0.88f, h + 0.62f, 0.68f), new Vector3f(1.76f, 0.14f, 0.34f)));
        piano.add(spawnPart(level, pos, Blocks.OBSIDIAN.
defaultBlockState(), new Vector3f(-0.82f, h + 0.74f, 0.68f), new Vector3f(1.64f, 0.08f, 0.18f)));
        piano.add(spawnPart(level, pos, Blocks.GOLD_BLOCK.defaultBlockState(), new Vector3f(-0.85f, h, 0.45f), new Vector3f(0.16f, 0.65f, 0.16f)));
        piano.add(spawnPart(level, pos, Blocks.GOLD_BLOCK.defaultBlockState(), new Vector3f(0.69f, h, 0.45f), new Vector3f(0.16f, 0.65f, 0.16f)));
        piano.add(spawnPart(level, pos, Blocks.GOLD_BLOCK.defaultBlockState(), new Vector3f(-0.20f, h, -0.95f), new Vector3f(0.16f, 0.65f, 0.16f)));
        piano.add(spawnPart(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.95f, h + 1.25f, -0.55f), new Vector3f(1.9f, 0.10f, 1.25f)));
        piano.add(spawnPart(level, pos, Blocks.GOLD_BLOCK.defaultBlockState(), new Vector3f(0.75f, h + 1.18f, 0.25f), new Vector3f(0.08f, 0.55f, 0.08f)));
    }

    private void placePiano(float y, float scale) {
        updatePart(piano.get(0), new Vector3f(-0.95f * scale, y + 0.65f * scale, -0.45f * scale), new Quaternionf(), new Vector3f(1.9f * scale, 0.55f * scale, 1.15f * scale), 2);
        updatePart(piano.get(1), new Vector3f(-0.75f * scale, y + 0.65f * scale, -1.15f * scale), new Quaternionf(), new Vector3f(1.25f * scale, 0.55f * scale, 0.75f * scale), 2);
updatePart(piano.get(2), new Vector3f(-0.88f * scale, y + 0.62f * scale, 0.68f * scale), new Quaternionf(), new Vector3f(1.76f * scale, 0.14f * scale, 0.34f * scale), 2);
updatePart(piano.get(3), new Vector3f(-0.82f * scale, y + 0.74f * scale, 0.68f * scale), new Quaternionf(), new Vector3f(1.64f * scale, 0.08f * scale, 0.18f * scale), 2);
updatePart(piano.get(4), new Vector3f(-0.85f * scale, y, 0.45f * scale), new Quaternionf(), new Vector3f(0.16f * scale, 0.65f * scale, 0.16f * scale), 2);
updatePart(piano.get(5), new Vector3f(0.69f * scale, y, 0.45f * scale), new Quaternionf(), new Vector3f(0.16f * scale, 0.65f * scale, 0.16f * scale), 2);
updatePart(piano.get(6), new Vector3f(-0.20f * scale, y, -0.95f * scale), new Quaternionf(), new Vector3f(0.16f * scale, 0.65f * scale, 0.16f * scale), 2);
updatePart(piano.get(7), new Vector3f(-0.95f * scale, y + 1.22f * scale, -0.55f * scale), new Quaternionf().rotateZ(-0.28f), new Vector3f(1.9f * scale, 0.10f * scale, 1.25f * scale), 2);
updatePart(piano.get(8), new Vector3f(0.75f * scale, y + 1.18f * scale, 0.25f * scale), new Quaternionf(), new Vector3f(0.08f * scale, 0.55f * scale, 0.08f * scale), 2);
}
@Override
public boolean tick() {
age++;
float shrink = age > 80 ? Math.max(0.01f, 1.0f - (age - 80) / 15.0f) : 1.0f;
if (age <= 24) {
float p = age / 24.0f;
placePiano(9.0f * (1.0f - p * p), 1.0f);
} else {
if (!impacted) {
impacted = true;
for (Display.BlockDisplay part : victim) {
updatePart(part, new Vector3f(-0.5f, 0.01f, -0.5f), new Quaternionf(), new Vector3f(1.0f, 0.04f, 1.0f), 2);
}
if (KillEffectsConfig.soundsEnabled) {
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.6F, false);
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.PLAYERS, 1.0F, 0.5F, false);
}
if (KillEffectsConfig.particlesEnabled) {
for (int i = 0; i < 30; i++) {
level.addParticle(ParticleTypes.NOTE,
pos.x + (level.random.nextDouble() - 0.5) * 2.5,
pos.y + 0.6 + level.random.nextDouble() * 1.8,
pos.z + (level.random.nextDouble() - 0.5) * 2.5,
level.random.nextDouble(), 0.25, 0.0);
}
}
}
placePiano(0.0f, shrink);
if (age > 80) {
victim.forEach(v -> updatePart(v, new Vector3f(0, 0, 0), new Quaternionf(), new Vector3f(0.01f, 0.01f, 0.01f), 2));
}
}
return age < 95;
}
@Override
public void cleanup() {
piano.forEach(Display.BlockDisplay::discard);
victim.forEach(Display.BlockDisplay::discard);
}
}
// 3. НЛО С ПОХИЩЕНИЕМ ЧЕЛОВЕЧКА В ЛУЧЕ
private static class UfoAnim implements ActiveAnim {
final ClientLevel level;
final Vec3 pos;
final List<Display.BlockDisplay> ufo = new ArrayList<>();
final List<Display.BlockDisplay> victim;
final Display.BlockDisplay beam;
int age = 0;
UfoAnim(ClientLevel level, Vec3 pos) {
this.level = level;
this.pos = pos;
this.victim = spawnDetailedHumanoid(level, pos, Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.LIME_CONCRETE.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(), Blocks.BROWN_CONCRETE.defaultBlockState(), 1.0f);
ufo.add(spawnPart(level, pos, Blocks.IRON_BLOCK.defaultBlockState(), new Vector3f(-1.6f, 6.8f, -1.6f), new Vector3f(3.2f, 0.25f, 3.2f)));
ufo.add(spawnPart(level, pos, Blocks.NETHERITE_BLOCK.defaultBlockState(), new Vector3f(-1.1f, 7.05f, -1.1f), new Vector3f(2.2f, 0.35f, 2.2f)));
ufo.add(spawnPart(level, pos, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), new Vector3f(-0.65f, 7.4f, -0.65f), new Vector3f(1.3f, 0.55f, 1.3f)));
for (int i = 0; i < 4; i++) {
ufo.add(spawnPart(level, pos, Blocks.SEA_LANTERN.defaultBlockState(), new Vector3f(-0.2f, 6.7f, -0.2f), new Vector3f(0.4f, 0.2f, 0.4f)));
}
beam = spawnPart(level, pos, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), new Vector3f(-0.65f, 0.0f, -0.65f), new Vector3f(1.3f, 6.8f, 1.3f));
if (KillEffectsConfig.soundsEnabled) {
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.3F, false);
}
}
private void moveVictim(float vy, float s, Quaternionf rot) {
updatePart(victim.get(0), new Vector3f(-0.24f * s, vy, -0.
                                       13f * s), rot, new Vector3f(0.23f * s, 0.16f * s, 0.26f * s), 2);
updatePart(victim.get(1), new Vector3f(0.01f * s, vy, -0.13f * s), rot, new Vector3f(0.23f * s, 0.16f * s, 0.26f * s), 2);
updatePart(victim.get(2), new Vector3f(-0.24f * s, vy + 0.16f * s, -0.12f * s), rot, new Vector3f(0.23f * s, 0.56f * s, 0.24f * s), 2);
updatePart(victim.get(3), new Vector3f(0.01f * s, vy + 0.16f * s, -0.12f * s), rot, new Vector3f(0.23f * s, 0.56f * s, 0.24f * s), 2);
updatePart(victim.get(4), new Vector3f(-0.25f * s, vy + 0.72f * s, -0.13f * s), rot, new Vector3f(0.50f * s, 0.72f * s, 0.26f * s), 2);
updatePart(victim.get(5), new Vector3f(-0.48f * s, vy + 0.92f * s, -0.12f * s), rot, new Vector3f(0.22f * s, 0.52f * s, 0.24f * s), 2);
updatePart(victim.get(6), new Vector3f(0.26f * s, vy + 0.92f * s, -0.12f * s), rot, new Vector3f(0.22f * s, 0.52f * s, 0.24f * s), 2);
updatePart(victim.get(7), new Vector3f(-0.48f * s, vy + 0.72f * s, -0.12f * s), rot, new Vector3f(0.22f * s, 0.20f * s, 0.24f * s), 2);
updatePart(victim.get(8), new Vector3f(0.26f * s, vy + 0.72f * s, -0.12f * s), rot, new Vector3f(0.22f * s, 0.20f * s, 0.24f * s), 2);
updatePart(victim.get(9), new Vector3f(-0.24f * s, vy + 1.44f * s, -0.24f * s), rot, new Vector3f(0.48f * s, 0.48f * s, 0.48f * s), 2);
updatePart(victim.get(10), new Vector3f(-0.25f * s, vy + 1.78f * s, -0.25f * s), rot, new Vector3f(0.50f * s, 0.16f * s, 0.50f * s), 2);
}
@Override
public boolean tick() {
age++;
float spin = age * 0.14f;
float ufoY = age < 68 ? 6.8f : 6.8f + (age - 68) * 1.1f;
updatePart(ufo.get(0), new Vector3f(-1.6f, ufoY, -1.6f), new Quaternionf().rotateY(spin), new Vector3f(3.2f, 0.25f, 3.2f), 2);
updatePart(ufo.get(1), new Vector3f(-1.1f, ufoY + 0.25f, -1.1f), new Quaternionf().rotateY(-spin), new Vector3f(2.2f, 0.35f, 2.2f), 2);
updatePart(ufo.get(2), new Vector3f(-0.65f, ufoY + 0.6f, -0.65f), new Quaternionf(), new Vector3f(1.3f, 0.55f, 1.3f), 2);
for (int i = 0; i < 4; i++) {
double a = spin * 1.5 + i * (Math.PI / 2.0);
updatePart(ufo.get(3 + i), new Vector3f((float) Math.cos(a) * 1.35f - 0.2f, ufoY - 0.1f, (float) Math.sin(a) * 1.35f - 0.2f), new Quaternionf(), new Vector3f(0.4f, 0.2f, 0.4f), 2);
}
if (age < 68) {
float lift = Math.min(1.0f, age / 60.0f);
float vy = lift * 6.2f;
float vScale = Math.max(0.04f, 1.0f - Math.max(0.0f, (lift - 0.72f) * 3.4f));
moveVictim(vy, vScale, new Quaternionf().rotateY(age * 0.18f).rotateX(lift * 0.45f));
float pulse = 0.95f + (float) Math.sin(age * 0.35f) * 0.15f;
updatePart(beam, new Vector3f(-0.65f * pulse, 0.0f, -0.65f * pulse), new Quaternionf().rotateY(-spin * 0.4f), new Vector3f(1.3f * pulse, 6.8f, 1.3f * pulse), 2);
if (KillEffectsConfig.particlesEnabled) {
double pa = age * 0.5;
level.addParticle(ParticleTypes.END_ROD, pos.x + Math.cos(pa) * 0.85, pos.y + vy + 0.5, pos.z + Math.sin(pa) * 0.85, 0, 0.12, 0);
}
} else {
updatePart(beam, new Vector3f(0, ufoY, 0), new Quaternionf(), new Vector3f(0.01f, 0.01f, 0.01f), 2);
moveVictim(ufoY, 0.01f, new Quaternionf());
if (age == 68 && KillEffectsConfig.soundsEnabled) {
level.playLocalSound(pos.x, pos.y + 6.8, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 1.7F, false);
}
}
return age < 88;
}
@Override
public void cleanup() {
ufo.forEach(Display.BlockDisplay::discard);
victim.forEach(Display.BlockDisplay::discard);
beam.discard();
}
}
// 4. ТЁМНЫЙ ФАНТОМ СМИРНО С ФИОЛЕТОВЫМИ КОЛЬЦАМИ И ОГНЕННЫМ ЯДРОМ (КАК НА ФОТО ИЗ TIKTOK)
private static class ShadowPhantomAnim implements ActiveAnim {
final ClientLevel level;
final Vec3 pos;
final List<Display.BlockDisplay> phantom;
final Display.BlockDisplay flameCore;
final List<Display.BlockDisplay> purpleOrbs = new ArrayList<>();
int age = 0;
ShadowPhantomAnim(ClientLevel level, Vec3 pos) {
this.level = level;
this.pos = pos;
this.phantom = spawnDetailedHumanoid(level, pos,
Blocks.BLACK_CONCRETE.defaultBlockState(),
Blocks.GRAY_CONCRETE.defaultBlockState(),
Blocks.BLACKSTONE.defaultBlockState(),
Blocks.COAL_BLOCK.defaultBlockState(),
Blocks.OBSIDIAN.defaultBlockState(), 0.01f);
this.flameCore = spawnPart(level, pos, Blocks.
                           SHROOMLIGHT.defaultBlockState(), new Vector3f(-0.12f, 0.95f, -0.14f), new Vector3f(0.24f, 0.28f, 0.28f));
for (int i = 0; i < 6; i++) {
purpleOrbs.add(spawnPart(level, pos, Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), new Vector3f(0, 0.85f, 0), new Vector3f(0.26f, 0.26f, 0.26f)));
}
if (KillEffectsConfig.soundsEnabled) {
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.7F, false);
level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.0F, 0.8F, false);
}
}
@Override
public boolean tick() {
age++;
float s;
if (age <= 18) {
s = age / 18.0f;
} else if (age <= 72) {
s = 1.0f;
} else {
s = Math.max(0.01f, 1.0f - (age - 72) / 18.0f);
}
updatePart(phantom.get(0), new Vector3f(-0.24f * s, 0.0f, -0.13f * s), new Quaternionf(), new Vector3f(0.23f * s, 0.16f * s, 0.26f * s), 3);
updatePart(phantom.get(1), new Vector3f(0.01f * s, 0.0f, -0.13f * s), new Quaternionf(), new Vector3f(0.23f * s, 0.16f * s, 0.26f * s), 3);
updatePart(phantom.get(2), new Vector3f(-0.24f * s, 0.16f * s, -0.12f * s), new Quaternionf(), new Vector3f(0.23f * s, 0.56f * s, 0.24f * s), 3);
updatePart(phantom.get(3), new Vector3f(0.01f * s, 0.16f * s, -0.12f * s), new Quaternionf(), new Vector3f(0.23f * s, 0.56f * s, 0.24f * s), 3);
updatePart(phantom.get(4), new Vector3f(-0.25f * s, 0.72f * s, -0.13f * s), new Quaternionf(), new Vector3f(0.50f * s, 0.72f * s, 0.26f * s), 3);
updatePart(phantom.get(5), new Vector3f(-0.48f * s, 0.92f * s, -0.12f * s), new Quaternionf(), new Vector3f(0.22f * s, 0.52f * s, 0.24f * s), 3);
updatePart(phantom.get(6), new Vector3f(0.26f * s, 0.92f * s, -0.12f * s), new Quaternionf(), new Vector3f(0.22f * s, 0.52f * s, 0.24f * s), 3);
updatePart(phantom.get(7), new Vector3f(-0.48f * s, 0.72f * s, -0.12f * s), new Quaternionf(), new Vector3f(0.22f * s, 0.20f * s, 0.24f * s), 3);
updatePart(phantom.get(8), new Vector3f(0.26f * s, 0.72f * s, -0.12f * s), new Quaternionf(), new Vector3f(0.22f * s, 0.20f * s, 0.24f * s), 3);
updatePart(phantom.get(9), new Vector3f(-0.24f * s, 1.44f * s, -0.24f * s), new Quaternionf(), new Vector3f(0.48f * s, 0.48f * s, 0.48f * s), 3);
updatePart(phantom.get(10), new Vector3f(-0.25f * s, 1.78f * s, -0.25f * s), new Quaternionf(), new Vector3f(0.50f * s, 0.16f * s, 0.50f * s), 3);
float corePulse = s * (1.0f + (float) Math.sin(age * 0.35f) * 0.15f);
updatePart(flameCore, new Vector3f(-0.13f * corePulse, 0.92f * s, -0.15f * corePulse), new Quaternionf(), new Vector3f(0.26f * corePulse, 0.32f * corePulse, 0.30f * corePulse), 2);
for (int i = 0; i < purpleOrbs.size(); i++) {
double angle = age * 0.16 + i * (Math.PI * 2.0 / purpleOrbs.size());
float rx = (float) Math.cos(angle) * 0.82f * s - 0.13f * s;
float rz = (float) Math.sin(angle) * 0.82f * s - 0.13f * s;
float ry = (0.85f + (float) Math.sin(angle * 2.0 + age * 0.1) * 0.18f) * s;
updatePart(purpleOrbs.get(i), new Vector3f(rx, ry, rz), new Quaternionf().rotateY((float) angle), new Vector3f(0.26f * s, 0.26f * s, 0.26f * s), 2);
}
if (KillEffectsConfig.particlesEnabled && age % 2 == 0) {
for (int i = 0; i < 4; i++) {
double pa = level.random.nextDouble() * Math.PI * 2.0;
double r = 0.45 + level.random.nextDouble() * 0.65;
level.addParticle(ParticleTypes.PORTAL,
pos.x + Math.cos(pa) * r,
pos.y + 0.5 + level.random.nextDouble() * 0.9,
pos.z + Math.sin(pa) * r,
0.0, 0.03, 0.0);
}
level.addParticle(ParticleTypes.FLAME,
pos.x + (level.random.nextDouble() - 0.5) * 0.25,
pos.y + 1.0,
pos.z + (level.random.nextDouble() - 0.5) * 0.25,
0.0, 0.02, 0.0);
}
return age < 90;
}
@Override
public void cleanup() {
phantom.forEach(Display.BlockDisplay::discard);
flameCore.discard();
purpleOrbs.forEach(Display.BlockDisplay::discard);
}
}
}

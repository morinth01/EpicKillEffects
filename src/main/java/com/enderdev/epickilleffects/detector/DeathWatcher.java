package com.enderdev.epickilleffects.detector;

import com.enderdev.epickilleffects.config.KillEffectsConfig;
import com.enderdev.epickilleffects.effect.EffectRunner;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class DeathWatcher {
private static final class Tracked {
float health;
Vec3 lastPos;
int unseenTicks;
int attackedTicks;
 Tracked(float health, Vec3 pos) {
        this.health = health;
        this.lastPos = pos;
    }
}

private static final Map<UUID, Tracked> TRACKED = new HashMap<>();
private static int cooldownTicks = 0;

public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(DeathWatcher::tick);
}

private static void tick(Minecraft client) {
    if (cooldownTicks > 0) cooldownTicks--;

    LocalPlayer player = client.player;
    if (player == null || client.level == null) {
        TRACKED.clear();
        return;
    }

    if (client.options.keyAttack.isDown() && client.crosshairPickEntity instanceof LivingEntity target && target != player) {
        Tracked tr = TRACKED.computeIfAbsent(target.getUUID(), id -> new Tracked(target.getHealth(), target.position()));
        tr.attackedTicks = 80;
    }

    double radiusSq = KillEffectsConfig.triggerRadius * KillEffectsConfig.triggerRadius;
    Vec3 eye = player.getEyePosition();

    Map<UUID, LivingEntity> visible = new HashMap<>();
    for (Entity e : client.level.entitiesForRendering()) {
        if (e instanceof LivingEntity living && living != player) {
            visible.put(living.getUUID(), living);
        }
    }

    for (LivingEntity living : visible.values()) {
        if (living.position().distanceToSqr(eye) > radiusSq) continue;

        UUID id = living.getUUID();
        Tracked t = TRACKED.get(id);
        float health = living.getHealth();
        Vec3 pos = living.position();

        if (t == null) {
            TRACKED.put(id, new Tracked(health, pos));
        } else {
            boolean diedNormal = (health <= 0.0F || living.isDeadOrDying()) && t.health > 0.0F;
            boolean teleportedAway = t.attackedTicks > 0 && pos.distanceToSqr(t.lastPos) > 225.0;

            if ((diedNormal || teleportedAway) && cooldownTicks == 0) {
                cooldownTicks = 4;
                EffectRunner.triggerAt(t.lastPos);
                t.attackedTicks = 0;
            }
            t.health = health;
            t.lastPos = pos;
            t.unseenTicks = 0;
        }
    }

    Iterator<Map.Entry<UUID, Tracked>> it = TRACKED.entrySet().iterator();
    while (it.hasNext()) {
        Map.Entry<UUID, Tracked> entry = it.next();
        UUID id = entry.getKey();
        Tracked t = entry.getValue();

        if (t.attackedTicks > 0) t.attackedTicks--;

        if (!visible.containsKey(id)) {
            t.unseenTicks++;
            if (t.unseenTicks == 1 && t.attackedTicks > 0 && t.lastPos.distanceToSqr(eye) <= radiusSq && cooldownTicks == 0) {
                cooldownTicks = 4;
                EffectRunner.triggerAt(t.lastPos);
                t.attackedTicks = 0;
            }
            if (t.unseenTicks > 30) it.remove();
        }
    }
}
}

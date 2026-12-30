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

/**
 * Detects nearby entity deaths on the client by watching health from
 * one tick to the next. Server-authoritative data only.
 */
public class DeathWatcher {
    private static final int MAX_TRACKED = 256;

    private static final class Tracked {
        private final String name;
        float health;
        int age;
        Tracked(String name, float health) { this.name = name; this.health = health; }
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
            if (client.level == null) TRACKED.clear();
            return;
        }

        double radiusSq = KillEffectsConfig.triggerRadius * KillEffectsConfig.triggerRadius;
        Vec3 eye = player.getEyePosition();

        // Age out stale entries (entity died via remove, left range, etc.)
        Iterator<Map.Entry<UUID, Tracked>> it = TRACKED.entrySet().iterator();
        while (it.hasNext()) {
            if (++it.next().getValue().age > 40) it.remove();
        }

        for (Entity e : client.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity living) || living == player) continue;
            if (living.isRemoved()) continue;
            if (e.position().distanceToSqr(eye) > radiusSq) continue;

            UUID id = living.getUUID();
            Tracked t = TRACKED.get(id);
            float health = living.getHealth();

            if (t == null) {
                if (TRACKED.size() < MAX_TRACKED) {
                    TRACKED.put(id, new Tracked(living.getName().getString(), health));
                }
            } else {
                if (health <= 0.0F && t.health > 0.0F && cooldownTicks == 0) {
                    cooldownTicks = 5; // avoid firing for a whole pack dying in one tick
                    EffectRunner.trigger(living);
                }
                t.health = health;
                t.age = 0;
            }
        }

        // Stop tracking entities that are gone from the world
        TRACKED.keySet().removeIf(id -> {
            Tracked t = TRACKED.get(id);
            return t != null && t.age > 20;
        });
    }
}

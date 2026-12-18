package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.platform.machine.PlatformHazards;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;

/**
 * The harm of vented toxic gases (machines/03 §4.1, I56): a vent of a gas of either tier counts for
 * {@link ToxicGas#INTERVAL} ticks, and while one counts the machine settles every {@link ToxicGas#INTERVAL} ticks on the
 * players (not in creative or spectator mode) and mobs in a sphere around the venting block ({@link
 * MachineBlockEntity#ventPos}), 2 blocks smaller when that block sees the sky. A machine that vents no toxic gas pays a
 * comparison per batch and nothing else. A part of {@link MachineBlockEntity}.
 */
final class ToxicVenting {
    private static final long NEVER = Long.MIN_VALUE / 2;

    private final MachineBlockEntity machine;
    private long highlyToxicAt = NEVER;
    private long toxicAt = NEVER;
    private long nextSettlement = NEVER;

    ToxicVenting(MachineBlockEntity machine) {
        this.machine = machine;
    }

    /** The machine vented {@code fluid} (a gas) at {@code time}; with the consequences off nothing is noted. */
    void vented(Fluid fluid, long time) {
        ToxicGas.Tier tier = ToxicGas.enabled() ? ToxicGas.tier(fluid) : null;
        if (tier == ToxicGas.Tier.HIGHLY_TOXIC) {
            highlyToxicAt = time;
        } else if (tier == ToxicGas.Tier.TOXIC) {
            toxicAt = time;
        }
    }

    /** Whether a vent of a toxic gas counts at {@code time} and the consequences are on (Jade's line). */
    boolean active(long time) {
        return time - Math.max(highlyToxicAt, toxicAt) < ToxicGas.INTERVAL && ToxicGas.enabled();
    }

    /** Settles the harm when a toxic vent counts and the last settlement is {@link ToxicGas#INTERVAL} ticks ago. */
    void settle(long time) {
        if (time - Math.max(highlyToxicAt, toxicAt) >= ToxicGas.INTERVAL || time < nextSettlement || !ToxicGas.enabled()
            || !(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        nextSettlement = time + ToxicGas.INTERVAL;
        BlockPos centre = machine.ventPos();
        int reduction = ToxicGas.openSky(level, centre) ? ToxicGas.OPEN_SKY_REDUCTION : 0;
        if (time - highlyToxicAt < ToxicGas.INTERVAL) {
            harm(level, centre, ToxicGas.Tier.HIGHLY_TOXIC, ToxicGas.Tier.HIGHLY_TOXIC.radius() - reduction);
        }
        if (time - toxicAt < ToxicGas.INTERVAL) {
            harm(level, centre, ToxicGas.Tier.TOXIC, ToxicGas.Tier.TOXIC.radius() - reduction);
        }
    }

    /**
     * Harms every living target whose bounding box comes within {@code radius} blocks of the venting block's centre (a
     * mob standing next to the block is 0.7 blocks away).
     */
    private static void harm(ServerLevel level, BlockPos centre, ToxicGas.Tier tier, int radius) {
        if (radius <= 0) {
            return;
        }
        double cx = centre.getX() + 0.5;
        double cy = centre.getY() + 0.5;
        double cz = centre.getZ() + 0.5;
        AABB area = new AABB(cx - radius, cy - radius, cz - radius, cx + radius, cy + radius, cz + radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!targeted(entity) || distanceSqr(entity.getBoundingBox(), cx, cy, cz) > (double) radius * radius) {
                continue;
            }
            if (tier == ToxicGas.Tier.HIGHLY_TOXIC) {
                PlatformHazards.hurt(entity, ToxicGas.DAMAGE_TYPE, ToxicGas.DAMAGE);
                PlatformHazards.nausea(entity, ToxicGas.NAUSEA_TICKS);
            } else {
                PlatformHazards.poison(entity, ToxicGas.POISON_TICKS);
            }
        }
    }

    /** Players but not in creative or spectator mode, and mobs; alive and not immune (undead, golems). */
    private static boolean targeted(LivingEntity entity) {
        if (!entity.isAlive()) {
            return false;
        }
        if (entity instanceof Player player) {
            if (player.isCreative() || player.isSpectator()) {
                return false;
            }
        } else if (!(entity instanceof Mob)) {
            return false;
        }
        return !PlatformHazards.immune(entity, ToxicGas.IMMUNE);
    }

    private static double distanceSqr(AABB box, double x, double y, double z) {
        double dx = Math.max(0, Math.max(box.minX - x, x - box.maxX));
        double dy = Math.max(0, Math.max(box.minY - y, y - box.maxY));
        double dz = Math.max(0, Math.max(box.minZ - z, z - box.maxZ));
        return dx * dx + dy * dy + dz * dz;
    }
}

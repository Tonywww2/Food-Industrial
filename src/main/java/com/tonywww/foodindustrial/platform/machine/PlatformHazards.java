package com.tonywww.foodindustrial.platform.machine;

import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if <1.21 {
import net.minecraft.world.entity.MobType;
//?}

/**
 * What a vented toxic gas does to a living entity (machines/03 §4.1, I56): damage of a data-pack damage type, nausea,
 * poison, and whether the entity is immune. The undead are immune by their mob type up to 1.20.1 (no entity tag for them
 * yet) and by the vanilla tag {@code minecraft:undead} from 1.21, which the mod's tag {@code foodindustrial:gas_immune}
 * takes in.
 */
public final class PlatformHazards {
    private PlatformHazards() {
    }

    /** Damages {@code entity} with the damage type {@code damageType} ({@code namespace:path}) of the data packs. */
    public static void hurt(LivingEntity entity, String damageType, float amount) {
        int colon = damageType.indexOf(':');
        var key = PlatformIdentifier.key(Registries.DAMAGE_TYPE, damageType.substring(0, colon), damageType.substring(colon + 1));
        ServerLevel level = (ServerLevel) entity.level();
        //? if >=26.1 {
        /*entity.hurtServer(level, new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key)), amount);
        *///?} else {
        entity.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key)), amount);
        //?}
    }

    /** Nausea for {@code ticks}. */
    public static void nausea(LivingEntity entity, int ticks) {
        //? if >=26.1 {
        /*entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, ticks, 0));
        *///?} else {
        entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, ticks, 0));
        //?}
    }

    /** Vanilla poison I for {@code ticks} (it never kills). */
    public static void poison(LivingEntity entity, int ticks) {
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, ticks, 0));
    }

    /** Whether the gases spare {@code entity}: its type is in {@code immune}, or (1.20.1) it is undead. */
    public static boolean immune(LivingEntity entity, TagKey<EntityType<?>> immune) {
        if (entity.getType().builtInRegistryHolder().is(immune)) {
            return true;
        }
        //? if <1.21 {
        return entity.getMobType() == MobType.UNDEAD;
        //?} else {
        /*return false;
        *///?}
    }
}

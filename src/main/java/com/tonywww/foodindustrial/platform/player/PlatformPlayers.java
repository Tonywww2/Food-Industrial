package com.tonywww.foodindustrial.platform.player;

import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
//? if >=26.1 {
/*import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
*///?}
//? if >=26.4 {
/*import net.minecraft.util.Prediction;
*///?}

/** Player helpers whose vanilla signatures differ between versions. */
public final class PlatformPlayers {
    private PlatformPlayers() {
    }

    /** Vanilla 1.20.1 Foods.PUFFERFISH, applied when eating a product made with that fish (foods/18 §6). */
    public static void applyPufferfishEffects(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 1200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 2));
        //? if >=26.1 {
        /*player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 300, 0));
        *///?} else {
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0));
        //?}
    }

    /** Shows {@code message} above the hotbar (the action bar). */
    public static void actionBar(Player player, Component message) {
        //? if >=26.1 {
        /*player.sendOverlayMessage(message);
        *///?} else {
        player.displayClientMessage(message, true);
        //?}
    }

    /** Drops {@code stack} at the player's feet, not thrown; server only. */
    public static void drop(Player player, ItemStack stack) {
        //? if >=26.4 {
        /*player.drop(stack, false, Prediction.SERVER_ONLY);
        *///?} else {
        player.drop(stack, false);
        //?}
    }

    /** Puts {@code stack} into the player's inventory, and at their feet what does not fit; server only. */
    public static void give(Player player, ItemStack stack) {
        //? if >=26.4 {
        /*player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
        *///?} else {
        player.getInventory().placeItemBackInInventory(stack);
        //?}
    }

    /** How far the player reaches blocks. */
    public static double blockReach(Player player) {
        //? if >=1.21 {
        /*return player.blockInteractionRange();
        *///?} else {
        return player.getBlockReach();
        //?}
    }

    /** How far the player reaches entities. */
    public static double entityReach(Player player) {
        //? if >=1.21 {
        /*return player.entityInteractionRange();
        *///?} else {
        return player.getEntityReach();
        //?}
    }

    /**
     * Whether the player aims at nothing within reach: no block, no fluid and no entity (using an item
     * "in the air"). Works on both sides.
     */
    public static boolean aimsAtNothing(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 blockEnd = eye.add(look.scale(blockReach(player)));
        HitResult block = player.level().clip(new ClipContext(eye, blockEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, player));
        if (block.getType() != HitResult.Type.MISS) {
            return false;
        }
        double reach = entityReach(player);
        Vec3 entityEnd = eye.add(look.scale(reach));
        AABB area = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0);
        return ProjectileUtil.getEntityHitResult(player, eye, entityEnd, area, entity -> !entity.isSpectator() && entity.isPickable(), reach * reach) == null;
    }

    /**
     * The overworld's time of day in ticks, counting on across days (advanced by sleeping, stopped by
     * {@code doDaylightCycle false}); the 26.1 overworld clock.
     */
    public static long overworldDayTime(ServerPlayer player) {
        ServerLevel overworld = ((ServerLevel) player.level()).getServer().overworld();
        //? if >=26.1 {
        /*// what getOverworldClockTime returns, with the clock looked up once per registry access: that method looks it
        // up on every call and allocates (an optional, a lambda, a boxed long), and this is read on every metabolism
        // settlement (I35, 2026-12-16)
        RegistryAccess access = overworld.registryAccess();
        OverworldClock clock = overworldClock;
        if (clock == null || clock.access() != access) {
            clock = new OverworldClock(access, access.get(WorldClocks.OVERWORLD).orElse(null));
            overworldClock = clock;
        }
        return clock.clock() == null ? 0L : totalTicks(overworld, clock.clock());
        *///?} else {
        return overworld.getDayTime();
        //?}
    }

    //? if >=26.1 && <26.4 {
    /*private static long totalTicks(ServerLevel overworld, Holder<WorldClock> clock) {
        return overworld.clockManager().getTotalTicks(clock);
    }
    *///?}
    //? if >=26.4 {
    /*private static long totalTicks(ServerLevel overworld, Holder<WorldClock> clock) {
        return overworld.clockManager().getInstance(clock).totalTicks();
    }
    *///?}

    //? if >=26.1 {
    /*/^* The overworld clock of one registry access (26.1, {@link #overworldDayTime}). ^/
    private record OverworldClock(RegistryAccess access, @org.jetbrains.annotations.Nullable Holder<WorldClock> clock) {
    }

    private static volatile OverworldClock overworldClock;
    *///?}

    /** Ticks the world has run (the game time), which no command or sleeping changes. */
    public static long gameTime(ServerPlayer player) {
        return ((ServerLevel) player.level()).getServer().overworld().getGameTime();
    }

    /** The head position of {@link #inDirectSunlight}, one per thread. */
    private static final ThreadLocal<BlockPos.MutableBlockPos> HEAD = ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    /**
     * Whether the player stands in direct sunlight: daytime in a dimension with a sky, nothing above the block
     * of the player's head, full sky light there.
     */
    public static boolean inDirectSunlight(Player player) {
        Level level = player.level();
        // a position per thread, set again on each call: checked on every metabolism settlement, without allocating (I35)
        BlockPos head = HEAD.get().set(player.getX(), player.getEyeY(), player.getZ());
        //? if >=26.1 {
        /*boolean day = level.isBrightOutside();
        *///?} else {
        boolean day = level.isDay();
        //?}
        return day && level.canSeeSky(head) && level.getBrightness(LightLayer.SKY, head) >= 15;
    }

    /** Takes {@code food} hunger points and all saturation (vomiting). */
    public static void loseFood(Player player, int food) {
        FoodData data = player.getFoodData();
        data.setFoodLevel(Math.max(0, data.getFoodLevel() - food));
        data.setSaturation(0.0F);
    }

    /** Damages the player with a damage type of a data pack ({@code namespace:path}). */
    public static void hurt(ServerPlayer player, String damageType, float amount) {
        var key = PlatformIdentifier.key(Registries.DAMAGE_TYPE, damageType.substring(0, damageType.indexOf(':')),
            damageType.substring(damageType.indexOf(':') + 1));
        ServerLevel level = (ServerLevel) player.level();
        //? if >=26.1 {
        /*DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
        player.hurtServer(level, source, amount);
        *///?} else {
        DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
        player.hurt(source, amount);
        //?}
    }
}

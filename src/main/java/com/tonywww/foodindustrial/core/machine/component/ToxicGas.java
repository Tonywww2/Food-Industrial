package com.tonywww.foodindustrial.core.machine.component;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.PlatformConfig;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;

/**
 * Toxic gases vented into the world (machines/03 §4.1, I56, 2026-12-16): the two tiers by the fluid tags
 * {@code foodindustrial:highly_toxic_gases} and {@code foodindustrial:toxic_gases}, their radius and the word shown after
 * the gas's name (text standard §3.1), the entity tag of the immune, the damage type, and the config switch
 * {@code [hazards] toxic_gas_venting}. The machine that vents settles the harm ({@code core.machine.entity.ToxicVenting}).
 * The lists of gases are content's data; the framework knows only the tags.
 */
public final class ToxicGas {
    /** A tier of toxicity (by NIOSH IDLH, machines/03 §4.1). */
    public enum Tier {
        /** IDLH at most 50 ppm: 5 blocks, 2 damage a second through armour, and nausea. */
        HIGHLY_TOXIC(5, "highly_toxic"),
        /** IDLH 50–1,500 ppm: 3 blocks, vanilla poison I, not deadly. */
        TOXIC(3, "toxic");

        private final int radius;
        private final String key;

        Tier(int radius, String key) {
            this.radius = radius;
            this.key = key;
        }

        /** Radius of the sphere around the venting block, in blocks, under a roof. */
        public int radius() {
            return radius;
        }

        /** The word after the gas's name, red (text standard §3.1). */
        public MutableComponent word() {
            return Component.translatable(Lang.gui("gas", key)).withStyle(ChatFormatting.RED);
        }
    }

    public static final String HIGHLY_TOXIC_TAG = ModInfo.MOD_ID + ":highly_toxic_gases";
    public static final String TOXIC_TAG = ModInfo.MOD_ID + ":toxic_gases";
    /** Entity types the gases do not harm: the undead (1.21 on by the vanilla tag in this one) and the golems. */
    public static final String IMMUNE_TAG = ModInfo.MOD_ID + ":gas_immune";
    /** Damage type of the highly toxic tier (bypasses armour). */
    public static final String DAMAGE_TYPE = ModInfo.MOD_ID + ":toxic_gas";
    /** A vent counts for this many ticks, and the harm is settled this often. */
    public static final int INTERVAL = 20;
    /** Blocks taken off the radius when the venting block sees the sky. */
    public static final int OPEN_SKY_REDUCTION = 2;
    /** Damage of the highly toxic tier per settlement. */
    public static final float DAMAGE = 2F;
    /** Ticks of nausea (highly toxic) and of poison (toxic) given at each settlement. */
    public static final int NAUSEA_TICKS = 200;
    public static final int POISON_TICKS = 100;

    private static final TagKey<Fluid> HIGHLY_TOXIC = PlatformTags.fluidTag(HIGHLY_TOXIC_TAG);
    private static final TagKey<Fluid> TOXIC = PlatformTags.fluidTag(TOXIC_TAG);
    public static final TagKey<EntityType<?>> IMMUNE = PlatformTags.entityTag(IMMUNE_TAG);

    private static BooleanSupplier enabled = () -> true;
    /** Whether the venting block sees the sky: the environment's "open sky" (the sky is visible from the space above it). */
    private static BiPredicate<Level, BlockPos> openSky = (level, pos) -> level.canSeeSky(pos.above());

    private ToxicGas() {
    }

    /** Declares the config option and the texts. Called during mod construction. */
    public static void bootstrap() {
        enabled = PlatformConfig.commonBoolean("hazards", "toxic_gas_venting",
            "Venting toxic gases harms living things nearby (the toxicity words in tooltips stay)", true);
        Lang.add(Lang.gui("gas", "highly_toxic"), "剧毒", "Highly toxic");
        Lang.add(Lang.gui("gas", "toxic"), "有毒", "Toxic");
        Lang.add(Lang.gui("vent", "harmful"), "排放会伤及周围生物", "Venting harms nearby creatures");
        Lang.add("death.attack." + ModInfo.MOD_ID + ".toxic_gas", "%1$s 死于有毒气体", "%1$s died of toxic gas");
    }

    /** Whether venting toxic gases has consequences ({@code [hazards] toxic_gas_venting}; the server's file decides). */
    public static boolean enabled() {
        return enabled.getAsBoolean();
    }

    /**
     * Replaces the switch's source and returns the one it replaces; GameTests turn the consequences off for one batch
     * this way and put the config back right after.
     */
    public static BooleanSupplier swapSwitch(BooleanSupplier source) {
        BooleanSupplier old = enabled;
        enabled = source;
        return old;
    }

    /** Whether the venting block at {@code pos} sees the sky, which takes {@link #OPEN_SKY_REDUCTION} off the radius. */
    public static boolean openSky(Level level, BlockPos pos) {
        return openSky.test(level, pos);
    }

    /**
     * Replaces the sky check and returns the one it replaces. The GameTests stand underground (the test server's world
     * puts the test areas in a cave), so the open-sky test swaps it for one batch run at once and puts it back.
     */
    public static BiPredicate<Level, BlockPos> swapSkyCheck(BiPredicate<Level, BlockPos> check) {
        BiPredicate<Level, BlockPos> old = openSky;
        openSky = check;
        return old;
    }

    /** The tier of {@code fluid}, or {@code null} when it is not a toxic gas. */
    @Nullable
    public static Tier tier(Fluid fluid) {
        if (!PlatformFluids.isGas(fluid)) {
            return null;
        }
        var state = fluid.defaultFluidState();
        return state.is(HIGHLY_TOXIC) ? Tier.HIGHLY_TOXIC : state.is(TOXIC) ? Tier.TOXIC : null;
    }

    /** The fluid's name, followed by its tier's word when it is a toxic gas (tank and JEI tooltips, text standard §3.1). */
    public static Component name(FluidAmount fluid) {
        Component name = PlatformFluids.displayName(fluid);
        Tier tier = fluid.isEmpty() ? null : tier(fluid.fluid());
        return tier == null ? name : name.copy().append(" ").append(tier.word());
    }

    /**
     * Whether venting the tank's contents would harm (the venting switch turns red, machines/03 §4.1): a toxic gas, the
     * switch not off, the consequences on ({@code enabled}, the server's value on the client).
     */
    public static boolean harmful(FluidAmount fluid, VentMode mode, boolean enabled) {
        return enabled && mode != VentMode.OFF && !fluid.isEmpty() && tier(fluid.fluid()) != null;
    }
}

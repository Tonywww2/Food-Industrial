package com.tonywww.foodindustrial.platform.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

/**
 * Rotational power from Create (I25, 2026-11-11): the transmission interface on top of a hand-cranked
 * machine (M01, M02) takes a shaft from above and drives the machine instead of the hand crank. The
 * block exists only when Create is installed (1.20.1 and 1.21.1); elsewhere every query answers 0. The bridge to
 * Create ({@code platform.compat.create.CreateTransmission}) is set by the mod entrypoint when Create is installed
 * ({@link #setTransmission}), so the machine framework does not depend on the compatibility layer.
 */
public final class PlatformKinetics {
    /** Block id of the transmission interface. */
    public static final String INTERFACE_ID = "transmission_interface";
    /** Stress units the interface takes per RPM. */
    public static final double STRESS_PER_RPM = 4.0;

    private static BiConsumer<Level, BlockPos> speedListener = (level, pos) -> {
    };

    private PlatformKinetics() {
    }

    private static IEventBus bus;
    /** Registers the transmission interface (Create's bridge), or {@code null} without Create. */
    @Nullable
    private static Consumer<IEventBus> transmission;
    /** RPM at a position from Create's bridge; 0 without Create. */
    private static SpeedSource speedSource = (level, pos) -> 0;

    /** The rotation speed another mod's block gives at a position. */
    @FunctionalInterface
    public interface SpeedSource {
        float speedAt(Level level, BlockPos pos);
    }

    /**
     * Whether a Create version exists for this node (1.20.1, 1.21.1; not 26.1), installed or not: there the transmission
     * interface's assets name Create's textures.
     */
    public static boolean createOnNode() {
        //? if <26.1 {
        return true;
        //?} else {
        /*return false;
        *///?}
    }

    /** Called by the mod entrypoint during construction, before the content registers. */
    public static void bind(IEventBus modBus) {
        bus = modBus;
    }

    /**
     * Sets the bridge to Create's transmission interface: {@code register} registers the block, {@code speed} reads it.
     * Called by the mod entrypoint during construction, when Create is installed (not on 26.1, which has no Create).
     */
    public static void setTransmission(Consumer<IEventBus> register, SpeedSource speed) {
        transmission = register;
        speedSource = speed;
    }

    /**
     * Registers the transmission interface when Create is installed (its item goes to the machines tab
     * where this is called). Call during mod construction.
     */
    public static void registerInterface() {
        Consumer<IEventBus> register = transmission;
        if (register != null) {
            register.accept(bus);
        }
    }

    /** RPM (absolute) of the transmission interface at {@code pos}; 0 without one, when stopped or overstressed. */
    public static float speedAt(Level level, BlockPos pos) {
        return speedSource.speedAt(level, pos);
    }

    /** Sets what runs when the speed of the interface at a position changes (the machine below wakes). */
    public static void onSpeedChanged(BiConsumer<Level, BlockPos> listener) {
        speedListener = listener;
    }

    /** Called by the interface when its speed changes. */
    public static void speedChanged(Level level, BlockPos pos) {
        speedListener.accept(level, pos);
    }
}

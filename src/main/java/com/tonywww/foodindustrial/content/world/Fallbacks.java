package com.tonywww.foodindustrial.content.world;

import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.PlatformConfig;
import com.tonywww.foodindustrial.platform.world.PlatformWorldgen;

import java.util.function.BooleanSupplier;

/**
 * Fallback sources for materials normally provided by other mods (additives/11 question 14,
 * 2026-11-04; silver added 2026-12-16, nickel, tin and oil shale 2026-12-17): they are registered on every node and only generate or drop while
 * the providing mod is absent, unless forced in {@code [fallbacks]} of the common config.
 */
public enum Fallbacks {
    SULFUR("sulfur", "thermal_foundation", "Thermal Foundation"),
    APATITE("apatite", "thermal_foundation", "Thermal Foundation"),
    /** The silver ore (2026-12-16, user: silver obtainable with only this mod, for the silver catalyst). */
    SILVER("silver", "thermal_foundation", "Thermal Foundation"),
    /** The nickel and tin ores and the oil shale (2026-12-17, user: like the silver ore; see {@link OreMetal}). */
    NICKEL("nickel", "thermal_foundation", "Thermal Foundation"),
    TIN("tin", "thermal_foundation", "Thermal Foundation"),
    OIL_SHALE("oil_shale", "thermal_foundation", "Thermal Foundation"),
    TREE_BARK("tree_bark", "farmersdelight", "Farmer's Delight");

    /** Prefix of the world generation switch names ({@code fallback/<id>}). */
    public static final String SWITCH_PREFIX = "fallback/";

    private final String id;
    private final String provider;
    private final String providerName;
    private BooleanSupplier force = () -> false;

    Fallbacks(String id, String provider, String providerName) {
        this.id = id;
        this.provider = provider;
        this.providerName = providerName;
    }

    public String id() {
        return id;
    }

    /** The providing mod's name, as players know it. */
    public String providerName() {
        return providerName;
    }

    /** World generation switch name for {@code PlatformWorldgen.ENABLED_FILTER}. */
    public String switchName() {
        return SWITCH_PREFIX + id;
    }

    /** Whether the fallback is active: forced in the config, or the providing mod is absent. */
    public boolean enabled() {
        return force.getAsBoolean() || !Platform.isModLoaded(provider);
    }

    /** Declares the config options and the world generation switches. Call during mod construction. */
    static void bootstrap() {
        for (Fallbacks fallback : values()) {
            fallback.force = PlatformConfig.commonBoolean("fallbacks", "force_" + fallback.id,
                "Keep this mod's own " + fallback.id.replace('_', ' ') + " source even when " + fallback.providerName + " is installed", false);
        }
        PlatformWorldgen.setSwitches(name -> {
            for (Fallbacks fallback : values()) {
                if (fallback.switchName().equals(name)) {
                    return fallback.enabled();
                }
            }
            return true;
        });
    }
}

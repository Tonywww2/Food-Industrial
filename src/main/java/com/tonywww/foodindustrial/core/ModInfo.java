package com.tonywww.foodindustrial.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The mod's id and logger, at the bottom layer so that every class may use them. The wiring that starts the mod is
 * {@code FoodIndustrial} in the outer layer, which nothing below that layer may use (ARCHITECTURE.md section 2).
 */
public final class ModInfo {
    public static final String MOD_ID = "foodindustrial";
    public static final Logger LOGGER = LoggerFactory.getLogger("FoodIndustrial");

    private ModInfo() {
    }
}

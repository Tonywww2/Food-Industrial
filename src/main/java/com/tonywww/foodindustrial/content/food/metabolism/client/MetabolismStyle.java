package com.tonywww.foodindustrial.content.food.metabolism.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Text style shared by the metabolism's client parts: the language key prefix, the tooltip text colours, coloured text and numbers. */
final class MetabolismStyle {
    static final String KEY = "metabolism.foodindustrial.";
    /** Text colours of tooltips (vanilla §9, §c, §7, §8, §f; tier states §7, §a, §6, §c). */
    static final int POSITIVE = 0x5555FF;
    static final int NEGATIVE = 0xFF5555;
    static final int GRAY = 0xAAAAAA;
    static final int DARK = 0x555555;
    static final int WHITE = 0xFFFFFF;
    static final int[] TIER_TEXT = {0xAAAAAA, 0x55FF55, 0xFFAA00, 0xFF5555};

    private MetabolismStyle() {
    }

    static MutableComponent colored(Component text, int rgb) {
        return text.copy().withStyle(style -> style.withColor(rgb));
    }

    static String number(double value, int decimals) {
        return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toPlainString();
    }
}

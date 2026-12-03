package com.tonywww.foodindustrial.content.food.metabolism.client;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView;
import com.tonywww.foodindustrial.content.food.metabolism.Substance;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.client.GuiBar;
import com.tonywww.foodindustrial.platform.client.PlatformHud;
import com.tonywww.foodindustrial.platform.client.TooltipRows;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.tonywww.foodindustrial.content.food.metabolism.MetabolismRules.*;
import static com.tonywww.foodindustrial.content.food.metabolism.client.MetabolismStyle.KEY;

/**
 * The body panel beside the survival inventory (foods/02 §8, I35 UI chosen on 2026-11-13; mock-up F): a row with an
 * icon and a thin bar per shown substance; hovering a row shows its card ({@link BodyCard}). Countdowns run on from
 * the time the last view arrived, at the player's metabolic rate.
 */
final class BodyPanel {
    /** Bar colours on the dark panel (ARGB), by state: normal, good, mild, severe. */
    private static final int[] BAR_FILL = {0xFF9AA0A6, 0xFF5BD16E, 0xFFF0A030, 0xFFFF5A4F};
    private static final int[] BAR_ZONE = {0, 0x475BD16E, 0x47F0A030, 0x47FF5A4F};
    private static final int TRACK = 0xFF24262C;
    private static final int EDGE = 0x1AFFFFFF;
    private static final int TICK = 0x59FFFFFF;
    private static final int STRIPE = 0x40FF5A4F;
    /** The panel's thin bars (mock-up F): fill by state, a faint track, tier bounds as notches in the pill's colour. */
    private static final int[] SLIM_FILL = {0xFFA3A9B0, 0xFF62D67A, 0xFFF2A63A, 0xFFFF5D52};
    private static final int SLIM_TRACK = 0x1CFFFFFF;
    private static final int SLIM_NOTCH = 0xFF121318;
    private static final float[] NO_ZONES = new float[0];
    private static final int[] NO_ZONE_COLORS = new int[0];
    private static final int NORMAL = 0;
    private static final int GOOD = 1;
    private static final int MILD = 2;
    private static final int SEVERE = 3;
    /** Bar scales of the acute substances (the right end of the bar). */
    private static final double[] SCALE = {500, 0.45, 60, 100, 100};

    private static final float[][] ZONES = new float[Substance.all().length][];
    private static final int[][] ZONE_COLORS = new int[Substance.all().length][];
    private static final float[][] TICKS = new float[Substance.all().length][];

    /** The view last seen and the client game time it arrived at, for the countdowns. */
    private static MetabolismView seen;
    private static long seenAt;
    /** Substances of the panel's rows, in order. */
    private static final List<Substance> SHOWN = new ArrayList<>();

    static {
        for (Substance substance : Substance.all()) {
            if (substance.nutrient()) {
                continue;
            }
            double scale = SCALE[substance.ordinal()];
            int tiers = substance.tiers();
            TICKS[substance.ordinal()] = new float[tiers];
            List<float[]> zones = new ArrayList<>();
            List<Integer> colors = new ArrayList<>();
            for (int tier = 1; tier <= tiers; tier++) {
                float from = (float) Math.min(1, bound(substance, tier) / scale);
                float to = tier < tiers ? (float) Math.min(1, bound(substance, tier + 1) / scale) : 1.0F;
                TICKS[substance.ordinal()][tier - 1] = from;
                int state = state(substance, tier);
                // neighbouring tiers of the same state share one zone
                if (!colors.isEmpty() && colors.get(colors.size() - 1) == BAR_ZONE[state]) {
                    zones.get(zones.size() - 1)[1] = to;
                } else {
                    zones.add(new float[] {from, to});
                    colors.add(BAR_ZONE[state]);
                }
            }
            ZONES[substance.ordinal()] = new float[zones.size() * 2];
            ZONE_COLORS[substance.ordinal()] = new int[zones.size()];
            for (int i = 0; i < zones.size(); i++) {
                ZONES[substance.ordinal()][2 * i] = zones.get(i)[0];
                ZONES[substance.ordinal()][2 * i + 1] = zones.get(i)[1];
                ZONE_COLORS[substance.ordinal()][i] = colors.get(i);
            }
        }
    }

    private BodyPanel() {
    }

    /** Registers the panel beside the survival inventory. */
    static void register() {
        PlatformHud.registerInventoryPanel(new PlatformHud.InventoryPanel() {
            @Override
            public boolean available() {
                return Minecraft.getInstance().player != null;
            }

            @Override
            public List<PlatformHud.Row> rows() {
                return BodyPanel.rows(Metabolism.client());
            }

            @Override
            @Nullable
            public TooltipRows tooltip(int index) {
                return index < SHOWN.size() ? BodyCard.card(SHOWN.get(index), Metabolism.client(), Platform.isShiftDown()) : null;
            }

            @Override
            public String buttonIcon() {
                return ModInfo.MOD_ID + ":textures/gui/metabolism/button.png";
            }

            @Override
            public Component buttonTooltip() {
                return Component.translatable(KEY + "panel");
            }
        });
    }

    /** A view arrived from the server: the countdowns run on from now. */
    static void viewArrived(MetabolismView view) {
        seen = view;
        seenAt = now();
    }

    private static long now() {
        var level = Minecraft.getInstance().level;
        return level == null ? 0 : level.getGameTime();
    }

    /** Client ticks since {@code view} arrived. */
    private static long elapsed(MetabolismView view) {
        return view == seen ? Math.max(0, now() - seenAt) : 0;
    }

    /** Ticks of the body's time since {@code view} arrived (world time × metabolic rate). */
    static long bodyElapsed(MetabolismView view) {
        return Math.round(elapsed(view) * view.rate());
    }

    /** World ticks a stretch of the body's time takes at the view's metabolic rate, or −1 when it never passes (rate 0). */
    static long worldTicks(long bodyTicks, MetabolismView view) {
        if (bodyTicks < 0 || view.rate() <= 0) {
            return -1;
        }
        return (long) Math.ceil(bodyTicks / view.rate());
    }

    /** Seconds between the hourly alcohol effects at the view's metabolic rate. */
    static long hourlySeconds(MetabolismView view) {
        return intervalSeconds(HOUR, view);
    }

    /** Seconds of world time a stretch of the body's time takes at the view's metabolic rate (at least 1). */
    static long intervalSeconds(long bodyTicks, MetabolismView view) {
        return view.rate() > 0 ? Math.max(1, Math.round(bodyTicks / 20.0 / view.rate())) : bodyTicks / 20;
    }

    // ---------------------------------------------------------------- panel

    /** The state a tier is drawn in: 0 normal, 1 good, 2 mild, 3 severe. */
    static int state(Substance substance, int tier) {
        if (tier == 0) {
            return NORMAL;
        }
        if (substance == Substance.FAST_SUGAR || substance == Substance.CAFFEINE && tier <= 3) {
            return GOOD;
        }
        if (substance.excessTier(tier)) {
            return tier == Substance.DEFICIENCY_TIERS + 1 ? MILD : SEVERE;
        }
        return tier == 1 ? MILD : SEVERE;
    }

    private static List<PlatformHud.Row> rows(MetabolismView view) {
        SHOWN.clear();
        List<PlatformHud.Row> rows = new ArrayList<>(Substance.all().length);
        for (Substance substance : Substance.all()) {
            if (view.shown(substance)) {
                SHOWN.add(substance);
                rows.add(new PlatformHud.Row(substance.icon(), slimBar(substance, view)));
            }
        }
        return rows;
    }

    /** The panel's thin bar: the amount against its scale with notches at the tier bounds, or a nutrient's reserve or deficiency. */
    private static GuiBar slimBar(Substance substance, MetabolismView view) {
        int tier = view.tier(substance);
        int state = state(substance, tier);
        if (substance.nutrient()) {
            double cap = RESERVE_CAP[substance.nutrientIndex()];
            double reserve = view.amount(substance);
            if (reserve > 0) {
                return GuiBar.plain((float) Math.min(1, reserve / cap), SLIM_FILL[state], SLIM_TRACK, 0, 0);
            }
            float progress = tier >= 2 ? 1.0F : (float) Math.max(0, view.deficient(substance) + bodyElapsed(view)) / (float) (cap * DAY);
            return GuiBar.plain(progress, SLIM_FILL[state], SLIM_TRACK, 0, 0);
        }
        int index = substance.ordinal();
        float fill = (float) Math.min(1, view.amount(substance) / SCALE[index]);
        return new GuiBar(fill, SLIM_FILL[state], NO_ZONES, NO_ZONE_COLORS, TICKS[index], SLIM_TRACK, 0, SLIM_NOTCH, 0);
    }

    /** The hover card's bar: amount against its scale with tier zones, or a nutrient's reserve or deficiency. */
    static GuiBar bar(Substance substance, MetabolismView view) {
        int tier = view.tier(substance);
        int state = state(substance, tier);
        if (substance.nutrient()) {
            double cap = RESERVE_CAP[substance.nutrientIndex()];
            double reserve = view.amount(substance);
            if (reserve > 0) {
                return GuiBar.plain((float) Math.min(1, reserve / cap), BAR_FILL[state], TRACK, EDGE, 0);
            }
            long deficient = view.deficient(substance);
            float progress = tier >= 2 ? 1.0F : (float) Math.max(0, deficient + bodyElapsed(view)) / (float) (cap * DAY);
            return GuiBar.plain(progress, BAR_FILL[state], TRACK, EDGE, STRIPE);
        }
        int index = substance.ordinal();
        float fill = (float) Math.min(1, view.amount(substance) / SCALE[index]);
        return new GuiBar(fill, BAR_FILL[state], ZONES[index], ZONE_COLORS[index], TICKS[index], TRACK, EDGE, TICK, 0);
    }
}

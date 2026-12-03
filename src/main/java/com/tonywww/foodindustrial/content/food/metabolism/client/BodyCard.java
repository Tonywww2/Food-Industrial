package com.tonywww.foodindustrial.content.food.metabolism.client;

import com.tonywww.foodindustrial.content.food.metabolism.MetabolismText;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView.Unconscious;
import com.tonywww.foodindustrial.content.food.metabolism.Substance;
import com.tonywww.foodindustrial.platform.client.TooltipRows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static com.tonywww.foodindustrial.content.food.metabolism.MetabolismRules.*;
import static com.tonywww.foodindustrial.content.food.metabolism.client.BodyPanel.bar;
import static com.tonywww.foodindustrial.content.food.metabolism.client.BodyPanel.bodyElapsed;
import static com.tonywww.foodindustrial.content.food.metabolism.client.BodyPanel.hourlySeconds;
import static com.tonywww.foodindustrial.content.food.metabolism.client.BodyPanel.intervalSeconds;
import static com.tonywww.foodindustrial.content.food.metabolism.client.BodyPanel.state;
import static com.tonywww.foodindustrial.content.food.metabolism.client.BodyPanel.worldTicks;
import static com.tonywww.foodindustrial.content.food.metabolism.client.MetabolismStyle.*;

/**
 * The hover card of a row of the body panel ({@link BodyPanel}): the substance, its tier and amount, the effects in
 * force (or with Shift the bar and every tier with what it adds), today's intake against the daily limit, and when the
 * tier next changes.
 */
final class BodyCard {
    /** Hover card bar size. */
    private static final int CARD_BAR = 120;

    private BodyCard() {
    }

    /** The hover card of a panel row: compact by default, every tier with Shift. */
    static TooltipRows card(Substance substance, MetabolismView view, boolean full) {
        int tier = view.tier(substance);
        TooltipRows.Builder card = TooltipRows.builder();
        MutableComponent title = MetabolismText.name(substance).copy().withStyle(style -> style.withColor(WHITE))
            .append(" ").append(MetabolismText.tier(substance, tier).withStyle(style -> style.withColor(TIER_TEXT[state(substance, tier)])));
        // a nutrient's reserve is shown in days of world time at the player's rate
        double amount = substance.nutrient() && view.rate() > 0 ? view.amount(substance) / view.rate() : view.amount(substance);
        card.row().icon(substance.icon(), 16).gap(4)
            .lines(List.of(title, colored(MetabolismText.amount(substance, amount), GRAY)), 0);
        if (full) {
            fullCard(card, substance, view, tier);
        } else {
            List<Component> effects = effects(substance, tier, view);
            if (effects.isEmpty()) {
                card.row(2).text(colored(Component.translatable(KEY + "no_effect"), DARK));
            }
            for (int i = 0; i < effects.size(); i++) {
                card.row(i == 0 ? 2 : 0).text(effects.get(i));
            }
        }
        if (substance == Substance.NITRITE && view.nitriteToday() > 0) {
            double share = view.nitriteToday() / NITRITE_ADI_MG * 100;
            card.row(2).text(colored(Component.translatable(KEY + "nitrite_today", MetabolismText.serving(view.nitriteToday()),
                share < 1 ? "<1" : Long.toString(Math.round(share))), GRAY));
        }
        if (substance.hasExcess() && view.today(substance) > 0) {
            double upper = UPPER_LEVEL[substance.nutrientIndex()];
            double share = view.today(substance) / upper * 100;
            card.row(2).text(colored(Component.translatable(KEY + (substance == Substance.VITAMIN_A ? "upper_today_preformed" : "upper_today"),
                MetabolismText.serving(view.today(substance)) + " " + substance.component().unit(),
                share < 1 ? "<1" : Long.toString(Math.round(share))), GRAY));
        }
        Component next = countdown(substance, view, tier);
        if (next != null) {
            card.row(2).text(colored(next, GRAY));
        }
        if (view.rate() != 1.0) {
            card.row(next != null ? 0 : 2).text(colored(Component.translatable(KEY + "rate", rate(view.rate())), DARK));
        }
        return card.build();
    }

    private static void fullCard(TooltipRows.Builder card, Substance substance, MetabolismView view, int tier) {
        Font font = Minecraft.getInstance().font;
        card.row(2).bar(bar(substance, view), CARD_BAR, 4);
        Component marker = Component.literal("▶").withStyle(style -> style.withColor(WHITE));
        int markerWidth = font.width(marker);
        int atWidth = 0;
        int nameWidth = 0;
        for (int i = 1; i <= substance.tiers(); i++) {
            atWidth = Math.max(atWidth, font.width(threshold(substance, i)));
            nameWidth = Math.max(nameWidth, font.width(MetabolismText.tier(substance, i)));
        }
        for (int i = 1; i <= substance.tiers(); i++) {
            // a nutrient's deficiency (1–2) and excess (3–4) tiers are two ladders
            boolean reached = i <= tier && substance.excessTier(i) == substance.excessTier(tier);
            List<Component> deltas = deltas(substance, i, view);
            if (deltas.isEmpty()) {
                deltas = List.of(Component.empty());
            }
            for (int k = 0; k < deltas.size(); k++) {
                TooltipRows.Builder row = k == 0 && i == 1 ? card.row(3) : card.row();
                if (k == 0) {
                    row.text(i == tier ? marker : Component.empty(), markerWidth)
                        .text(colored(threshold(substance, i), reached ? GRAY : DARK), atWidth)
                        .text(colored(MetabolismText.tier(substance, i), reached ? TIER_TEXT[state(substance, i)] : DARK), nameWidth);
                } else {
                    row.text(Component.empty(), markerWidth + 2 + atWidth + 2 + nameWidth);
                }
                row.text(reached ? deltas.get(k) : colored(deltas.get(k).copy(), DARK));
            }
        }
        if (substance.nutrient()) {
            int index = substance.nutrientIndex();
            String need = MetabolismText.serving(DAILY_NEED[index]) + " " + substance.component().unit();
            card.row(2).text(colored(Component.translatable(KEY + "need", need, number(RESERVE_CAP[index], 0)), DARK));
            if (UPPER_LEVEL[index] > 0) {
                String upper = MetabolismText.serving(UPPER_LEVEL[index]) + " " + substance.component().unit();
                card.row().text(colored(Component.translatable(KEY + (substance == Substance.VITAMIN_A ? "upper_preformed" : "upper"), upper), DARK));
            }
            if (substance.hasExcess() && OVERFLOW[index]) {
                card.row().text(colored(Component.translatable(KEY + "overflow", number(RESERVE_CAP[index] * EXCESS_MULTIPLE, 0)), DARK));
            }
        }
    }

    /** The amount a tier starts at: “75 mg”, “>0.20%”, “30 g”, “10”, “储备耗尽”, “缺乏 30 天”. */
    private static Component threshold(Substance substance, int tier) {
        double bound = bound(substance, tier);
        boolean strict = substance == Substance.CAFFEINE && tier == 4 || substance == Substance.ALCOHOL && (tier == 3 || tier == 4)
            || substance == Substance.NITRITE && tier == 3;
        String prefix = strict ? ">" : "";
        return switch (substance) {
            case CAFFEINE -> Component.literal(prefix + number(bound, 0) + " mg");
            case ALCOHOL -> Component.literal(prefix + number(bound, 2) + "%");
            case FAST_SUGAR -> Component.literal(number(bound, 0) + " g");
            case NITRITE -> Component.literal(prefix + number(bound, 0) + "%");
            case IMPURITY -> Component.literal(number(bound, 0));
            default -> {
                int index = substance.nutrientIndex();
                if (substance.excessTier(tier)) {
                    double times = tier > Substance.DEFICIENCY_TIERS + 1 ? EXCESS_MULTIPLE : 1;
                    yield Component.translatable(KEY + "per_day", MetabolismText.serving(UPPER_LEVEL[index] * times) + " " + substance.component().unit());
                }
                yield tier == 1 ? Component.translatable(KEY + "empty") : Component.translatable(KEY + "deficient_days", number(RESERVE_CAP[index], 0));
            }
        };
    }

    /** The effects in force at {@code tier}. */
    private static List<Component> effects(Substance substance, int tier, MetabolismView view) {
        List<Component> out = new ArrayList<>();
        switch (substance) {
            case CAFFEINE -> {
                if (tier >= 1 && tier <= 3) {
                    out.add(percent("mining_speed", CAFFEINE_MINING, true));
                    out.add(percent("attack_speed", CAFFEINE_ATTACK_SPEED, true));
                    if (tier == 3) {
                        out.add(percent("exhaustion", -CAFFEINE_EXHAUSTION, false));
                    }
                } else if (tier == 4) {
                    out.add(percent("attack_damage", CAFFEINE_EXCESS_ATTACK_DAMAGE, true));
                }
                if (tier >= 2) {
                    out.add(bad(Component.translatable(KEY + "effect.sleepless")));
                }
            }
            case ALCOHOL -> {
                if (tier == 1) {
                    out.add(percent("attack_speed", ALCOHOL_TIPSY_ATTACK_SPEED, true));
                }
                for (int i = 2; i <= tier; i++) {
                    out.addAll(deltas(substance, i, view));
                }
            }
            case FAST_SUGAR -> {
                if (tier >= 1) {
                    out.add(percent("exhaustion", -SUGAR_EXHAUSTION, false));
                }
            }
            case VITAMIN_B1 -> {
                if (tier >= 1) {
                    out.add(percent("movement_speed", tier >= 2 ? VITAMIN_B1_MOVEMENT_SEVERE : VITAMIN_B1_MOVEMENT, true));
                    out.add(percent("jump", VITAMIN_B1_JUMP, true));
                }
            }
            case NITRITE -> {
                if (tier >= 1) {
                    out.add(percent("attack_damage", NITRITE_MILD_ATTACK_DAMAGE, true));
                    out.add(percent("movement_speed", tier >= 2 ? NITRITE_MODERATE_MOVEMENT : NITRITE_MILD_MOVEMENT, true));
                }
                if (tier >= 2) {
                    out.add(percent("attack_speed", NITRITE_MODERATE_ATTACK_SPEED, true));
                    out.add(bad(Component.translatable(KEY + "effect.darken")));
                }
                for (int i = 3; i <= tier; i++) {
                    out.addAll(deltas(substance, i, view));
                }
            }
            default -> {
                for (int i = substance.excessTier(tier) ? Substance.DEFICIENCY_TIERS + 1 : 1; i <= tier; i++) {
                    out.addAll(deltas(substance, i, view));
                }
            }
        }
        return out;
    }

    /** What reaching {@code tier} adds or changes (the Shift card's ladder). */
    private static List<Component> deltas(Substance substance, int tier, MetabolismView view) {
        List<Component> out = new ArrayList<>(2);
        switch (substance) {
            case CAFFEINE -> {
                switch (tier) {
                    case 1 -> {
                        out.add(percent("mining_speed", CAFFEINE_MINING, true));
                        out.add(percent("attack_speed", CAFFEINE_ATTACK_SPEED, true));
                    }
                    case 2 -> out.add(bad(Component.translatable(KEY + "effect.sleepless")));
                    case 3 -> out.add(percent("exhaustion", -CAFFEINE_EXHAUSTION, false));
                    default -> {
                        out.add(percent("attack_damage", CAFFEINE_EXCESS_ATTACK_DAMAGE, true));
                        out.add(colored(Component.translatable(KEY + "effect.cancelled"), GRAY));
                    }
                }
            }
            case ALCOHOL -> {
                switch (tier) {
                    case 1 -> out.add(percent("attack_speed", ALCOHOL_TIPSY_ATTACK_SPEED, true));
                    case 2 -> {
                        out.add(percent("attack_speed", ALCOHOL_DRUNK_ATTACK_SPEED, true));
                        out.add(percent("movement_speed", ALCOHOL_DRUNK_MOVEMENT, true));
                        out.add(bad(Component.translatable(KEY + "effect.sway")));
                    }
                    case 3 -> out.add(bad(Component.translatable(KEY + "effect.vomit", hourlySeconds(view))));
                    case 4 -> {
                        Component line = unconsciousLine(view);
                        if (line != null) {
                            out.add(line);
                        }
                    }
                    default -> out.add(bad(Component.translatable(KEY + "effect.poison", hourlySeconds(view), MetabolismText.serving(POISON_DAMAGE))));
                }
            }
            case FAST_SUGAR -> {
                out.add(percent("exhaustion", -SUGAR_EXHAUSTION, false));
                out.add(colored(Component.translatable(KEY + "effect.cap", MetabolismText.signed(-EXHAUSTION_CAP * 100)), GRAY));
            }
            case NITRITE -> {
                switch (tier) {
                    case 1 -> {
                        out.add(percent("attack_damage", NITRITE_MILD_ATTACK_DAMAGE, true));
                        out.add(percent("movement_speed", NITRITE_MILD_MOVEMENT, true));
                    }
                    case 2 -> {
                        out.add(percent("movement_speed", NITRITE_MODERATE_MOVEMENT, true));
                        out.add(percent("attack_speed", NITRITE_MODERATE_ATTACK_SPEED, true));
                        out.add(bad(Component.translatable(KEY + "effect.darken")));
                    }
                    case 3 -> {
                        Component line = unconsciousLine(view);
                        if (line != null) {
                            out.add(line);
                        }
                    }
                    default -> out.add(bad(Component.translatable(KEY + "effect.poison", intervalSeconds(NITRITE_POISON_INTERVAL, view),
                        MetabolismText.serving(NITRITE_POISON_DAMAGE))));
                }
            }
            case IMPURITY -> {
                switch (tier) {
                    case 1 -> {
                        out.add(percent("attack_damage", IMPURITY_ATTACK_DAMAGE, true));
                        out.add(percent("mining_speed", IMPURITY_MINING, true));
                    }
                    case 2 -> out.add(percent("movement_speed", IMPURITY_MOVEMENT, true));
                    default -> out.add(add("max_health", IMPURITY_MAX_HEALTH));
                }
            }
            case VITAMIN_C -> {
                if (tier == 1) {
                    out.add(percent("attack_damage", VITAMIN_C_ATTACK_DAMAGE, true));
                    out.add(percent("healing", VITAMIN_C_HEALING, true));
                } else {
                    out.add(add("max_health", VITAMIN_C_MAX_HEALTH));
                }
            }
            case VITAMIN_B1 -> {
                if (tier == 1) {
                    out.add(percent("movement_speed", VITAMIN_B1_MOVEMENT, true));
                    out.add(percent("jump", VITAMIN_B1_JUMP, true));
                } else {
                    out.add(percent("movement_speed", VITAMIN_B1_MOVEMENT_SEVERE, true));
                }
            }
            case VITAMIN_D -> out.add(tier == 1 ? percent("fall_damage", VITAMIN_D_FALL_DAMAGE, false)
                : percent("attack_damage", VITAMIN_D_ATTACK_DAMAGE, true));
            case VITAMIN_A -> {
                switch (tier) {
                    case 1 -> out.add(bad(Component.translatable(KEY + "effect.darken")));
                    case 2 -> out.add(add("max_health", VITAMIN_A_MAX_HEALTH));
                    case 3 -> out.add(percent("mining_speed", VITAMIN_A_EXCESS_MINING, true));
                    default -> out.add(add("max_health", VITAMIN_A_EXCESS_MAX_HEALTH));
                }
            }
            case CALCIUM -> {
                switch (tier) {
                    case 1 -> out.add(percent("fall_damage", CALCIUM_FALL_DAMAGE, false));
                    case 2 -> out.add(add("max_health", CALCIUM_MAX_HEALTH));
                    default -> out.add(percent("movement_speed", CALCIUM_EXCESS_MOVEMENT, true));
                }
            }
            case IRON -> {
                switch (tier) {
                    case 1 -> {
                        out.add(add("max_health", IRON_MAX_HEALTH));
                        out.add(percent("attack_damage", IRON_ATTACK_DAMAGE, true));
                    }
                    case 2 -> out.add(percent("movement_speed", IRON_MOVEMENT, true));
                    case 3 -> out.add(percent("damage_taken", IRON_EXCESS_DAMAGE_TAKEN, false));
                    default -> out.add(add("max_health", IRON_EXCESS_MAX_HEALTH));
                }
            }
            case ZINC -> {
                switch (tier) {
                    case 1 -> out.add(percent("healing", ZINC_HEALING, true));
                    case 2 -> out.add(percent("attack_damage", ZINC_ATTACK_DAMAGE, true));
                    default -> out.add(add("max_health", ZINC_EXCESS_MAX_HEALTH));
                }
            }
        }
        return out;
    }

    /** What unconsciousness does under the server's configuration, or {@code null} for nothing shown. */
    @Nullable
    private static Component unconsciousLine(MetabolismView view) {
        boolean screen = view.rule(Unconscious.SCREEN);
        boolean helpless = view.rule(Unconscious.MOVEMENT) || view.rule(Unconscious.ATTACK) || view.rule(Unconscious.BLOCKS)
            || view.rule(Unconscious.USE_ITEMS) || view.rule(Unconscious.CONTAINERS);
        if (screen && helpless) {
            return bad(Component.translatable(KEY + "effect.unconscious"));
        }
        if (screen || helpless) {
            return bad(Component.translatable(KEY + (screen ? "effect.blackout" : "effect.helpless")));
        }
        return null;
    }

    /**
     * When the tier next changes: real time for caffeine, alcohol and fast sugar, game days for the rest; all in
     * world time at the player's metabolic rate (nothing when the rate is 0).
     */
    @Nullable
    private static Component countdown(Substance substance, MetabolismView view, int tier) {
        if (view.rate() <= 0) {
            return null;
        }
        long next = view.next(substance);
        long left = next < 0 ? -1 : worldTicks(Math.max(0, next - bodyElapsed(view)), view);
        if (substance.excessTier(tier)) {
            if (left < 0) {
                return null;
            }
            // the day's intake ends with the day (real time); a reserve over three caps drains by days
            boolean days = left >= DAY;
            String span = days ? Long.toString(Math.max(1, Math.round((double) left / DAY))) : MetabolismText.clock(left);
            int index = substance.nutrientIndex();
            boolean reserveExcess = OVERFLOW[index] && view.amount(substance) >= RESERVE_CAP[index] * EXCESS_MULTIPLE;
            if (tier == Substance.DEFICIENCY_TIERS + 1 || !reserveExcess) {
                return Component.translatable(KEY + (days ? "normal_in_days" : "normal_in"), span);
            }
            return Component.translatable(KEY + (days ? "drops_in_days" : "drops_in"), span, MetabolismText.tier(substance, tier - 1));
        }
        if (substance.nutrient()) {
            long deficient = view.deficient(substance) < 0 ? -1 : worldTicks(view.deficient(substance) + bodyElapsed(view), view);
            if (tier == 0) {
                return left < 0 ? null : Component.translatable(KEY + "runs_out", MetabolismText.reserveDays(view.amount(substance) / view.rate()));
            }
            if (tier == 1) {
                long day = Math.max(1, ceilDiv(Math.max(0, deficient), DAY));
                long rest = Math.max(1, ceilDiv(Math.max(0, left), DAY));
                return Component.translatable(KEY + "deficient_day", day, rest, MetabolismText.tier(substance, 2));
            }
            return Component.translatable(KEY + "deficient_for", Math.max(0, deficient) / DAY);
        }
        if (tier == 0 || left < 0) {
            return null;
        }
        boolean days = substance == Substance.IMPURITY;
        String span = days ? Long.toString(Math.max(1, Math.round((double) left / DAY))) : MetabolismText.clock(left);
        if (tier == 1) {
            return Component.translatable(KEY + (days ? "normal_in_days" : "normal_in"), span);
        }
        return Component.translatable(KEY + (days ? "drops_in_days" : "drops_in"), span, MetabolismText.tier(substance, tier - 1));
    }

    private static long ceilDiv(long value, long divisor) {
        return (value + divisor - 1) / divisor;
    }

    /** An effect line like vanilla attribute lines: “+10% 挖掘速度”, blue when it helps and red when it hurts. */
    /** An effect line like vanilla attribute lines: “+10% 挖掘速度”, blue when it helps and red when it hurts. */
    private static Component percent(String stat, double fraction, boolean higherIsBetter) {
        Component line = Component.translatable(KEY + "stat_percent", MetabolismText.signed(fraction * 100), Component.translatable(KEY + "stat." + stat));
        return colored(line, fraction > 0 == higherIsBetter ? POSITIVE : NEGATIVE);
    }

    /** An effect line with a plain amount: “-4 最大生命值”. */
    private static Component add(String stat, double amount) {
        Component line = Component.translatable(KEY + "stat_add", MetabolismText.signed(amount), Component.translatable(KEY + "stat." + stat));
        return colored(line, amount > 0 ? POSITIVE : NEGATIVE);
    }

    private static Component bad(Component line) {
        return colored(line, NEGATIVE);
    }

    /** A metabolic rate as written after “×”: up to two decimals, no trailing zeros (0.5, 2, 1.25). */
    private static String rate(double value) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.scale() < 0 ? rounded.setScale(0).toPlainString() : rounded.toPlainString();
    }
}

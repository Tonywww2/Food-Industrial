package com.tonywww.foodindustrial.content.food.metabolism.client;

import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismRules;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismText;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView;
import com.tonywww.foodindustrial.content.food.metabolism.Substance;
import com.tonywww.foodindustrial.content.food.nutrition.Nutrition;
import com.tonywww.foodindustrial.content.food.nutrition.NutritionData;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.client.TooltipRows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.tonywww.foodindustrial.content.food.metabolism.MetabolismRules.*;
import static com.tonywww.foodindustrial.content.food.metabolism.client.MetabolismStyle.*;

/**
 * The nutrition part of food tooltips (text standard §3.3): a row of icons and amounts per serving, or with Shift a
 * table of names, amounts and notes (share of the daily need, blood alcohol, methaemoglobin).
 */
final class FoodTooltip {
    /** Food tooltip: the compact row wraps at this width. */
    private static final int CHIPS_WIDTH = 120;
    /** Text colours of the nutrition components (text standard §3.3), by component order. */
    private static final int[] COMPONENT_COLOR = {0xC9A27E, 0x7FD3E6, 0xF5B3D0, 0x8C9CFF, 0xFF7A33, 0xA8D26E, 0xFFF07A,
        0xF0A860, 0xF0A860, 0xE6E0D2, 0xD9625B, 0x8FB8D6};
    /** Text colour of impurity in food tooltips (purple grey, like its icon). */
    private static final int IMPURITY_COLOR = 0xB4A7C6;

    private FoodTooltip() {
    }

    /**
     * The nutrition part of a food's tooltip (text standard §3.3): a row of icons and amounts, or with Shift a table
     * of names, amounts and notes; {@code null} without data or with every shown component at 0.
     */
    @Nullable
    static TooltipRows rows(ItemStack stack) {
        NutritionData data = Nutrition.client(stack);
        if (data == null) {
            return null;
        }
        int quality = FoodStacks.quality(stack);
        // parts the server's configuration switched off are not shown (foods/03 §3.1)
        MetabolismView view = Metabolism.client();
        List<Substance> parts = new ArrayList<>(Substance.all().length);
        for (Substance substance : Substance.all()) {
            if (view.shown(substance) && value(data, substance, quality) > 0) {
                parts.add(substance);
            }
        }
        if (parts.isEmpty()) {
            return null;
        }
        TooltipRows.Builder rows = TooltipRows.builder();
        if (!Platform.isShiftDown()) {
            rows.row().wrap(CHIPS_WIDTH);
            for (Substance substance : parts) {
                rows.group().icon(substance.icon(), 8).text(colored(Component.literal(amount(data, substance, quality)), color(substance))).gap(6);
            }
            return rows.build();
        }
        Font font = Minecraft.getInstance().font;
        int nameWidth = 0;
        int valueWidth = 0;
        for (Substance substance : parts) {
            nameWidth = Math.max(nameWidth, font.width(MetabolismText.name(substance)));
            valueWidth = Math.max(valueWidth, font.width(amount(data, substance, quality)));
        }
        for (Substance substance : parts) {
            rows.row().icon(substance.icon(), 8).gap(3)
                .text(colored(MetabolismText.name(substance), color(substance)), nameWidth).gap(3)
                .text(colored(Component.literal(amount(data, substance, quality)), WHITE), valueWidth).gap(3);
            Component note = note(data, substance, quality);
            if (note != null) {
                rows.text(colored(note, GRAY));
            }
        }
        return rows.build();
    }

    private static int color(Substance substance) {
        return substance == Substance.IMPURITY ? IMPURITY_COLOR : COMPONENT_COLOR[substance.component().ordinal()];
    }

    /** One serving's amount of a substance; nitrite counts the stack's colour-retention agent and misuse. */
    private static double value(NutritionData data, Substance substance, int quality) {
        if (substance == Substance.IMPURITY) {
            return data.impurity();
        }
        if (substance == Substance.VITAMIN_A) {
            // the reserve takes preformed vitamin A and provitamin A alike
            return data.amount(substance.component()) + data.amount(com.tonywww.foodindustrial.content.food.nutrition.Component.PROVITAMIN_A);
        }
        return substance == Substance.NITRITE ? data.nitrite(quality) : data.amount(substance.component());
    }

    /** “95 mg” per serving; impurity has no unit (“5”). */
    private static String amount(NutritionData data, Substance substance, int quality) {
        if (substance == Substance.IMPURITY) {
            return MetabolismText.serving(data.impurity());
        }
        return MetabolismText.serving(value(data, substance, quality)) + " " + substance.component().unit();
    }

    /**
     * “日需 75%” for nutrients, “≈ 0.033%” (blood alcohol of one serving) for alcohol, “高铁血红蛋白 +15%” for
     * nitrite.
     */
    @Nullable
    private static Component note(NutritionData data, Substance substance, int quality) {
        if (substance == Substance.IMPURITY) {
            return null;
        }
        double value = value(data, substance, quality);
        if (substance == Substance.NITRITE) {
            double rise = Math.min(METHEMOGLOBIN_CAP, MetabolismRules.methemoglobin(value));
            return Component.translatable(KEY + "methemoglobin", rise < 0.1 ? "<0.1" : number(rise, 1));
        }
        if (substance.nutrient()) {
            double share = value / DAILY_NEED[substance.nutrientIndex()] * 100;
            return Component.translatable(KEY + "daily_share", share < 1 ? "<1" : Long.toString(Math.round(share)));
        }
        if (substance == Substance.ALCOHOL) {
            double percent = MetabolismRules.bloodAlcohol(value);
            return Component.translatable(KEY + "blood_alcohol", percent < 0.001 ? "<0.001" : number(percent, 3));
        }
        return null;
    }
}

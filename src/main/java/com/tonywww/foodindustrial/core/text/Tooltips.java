package com.tonywww.foodindustrial.core.text;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Tooltip lines in the formats of the text standard §3. No line ever hints at holding Shift.
 * Other categories (finished food, tools, decoration, §3.3) add no lines until their rules exist. The purity lines and
 * the material tooltip that carries them are the purity mechanism's ({@code core.purity.PurityText}).
 */
public final class Tooltips {
    private Tooltips() {
    }

    /** Machine, multiblock part or hand tool (§3.2): nothing by default, the description while Shift is held. */
    public static void machine(String descriptionKey, List<Component> lines, boolean shiftDown) {
        description(descriptionKey, lines, shiftDown);
    }

    /** A tank can also hold foreign fluids and finished foods, which have no material description. */
    public static void fluidDescription(FluidAmount fluid, List<Component> lines, boolean shiftDown) {
        if (!shiftDown || fluid.isEmpty()) {
            return;
        }
        String id = PlatformTags.fluidId(fluid.fluid());
        String prefix = ModInfo.MOD_ID + ":";
        if (id.startsWith(prefix)) {
            String path = id.substring(prefix.length());
            String key = Lang.description(path.startsWith("flowing_") ? path.substring("flowing_".length()) : path);
            if (Language.getInstance().has(key)) {
                description(key, lines, true);
            }
        }
    }

    /** The formula line (§3.1): the formula with element colours, when there is one. */
    public static void formula(@Nullable String formula, List<Component> lines) {
        if (formula != null && !formula.isEmpty()) {
            lines.add(coloredFormula(formula));
        }
    }

    /** A formula with each element symbol in its group colour and the rest light grey (§3.1). */
    public static MutableComponent coloredFormula(String formula) {
        MutableComponent line = Component.empty();
        for (ChemicalFormula.Run run : ChemicalFormula.runs(formula)) {
            TextColor color = TextColor.fromRgb(run.color());
            line.append(Component.literal(run.display()).withStyle(style -> style.withColor(color)));
        }
        return line;
    }

    /** The one-line description (§3.1, §3.2): grey, only while Shift is held; a tier named in it takes its colour. */
    public static void description(String descriptionKey, List<Component> lines, boolean shiftDown) {
        if (shiftDown) {
            // a tier named in the sentence takes its colour (§3.4)
            String text = Language.getInstance().getOrDefault(descriptionKey);
            lines.add(TierText.namesTier(text) ? TierText.colored(text, ChatFormatting.GRAY)
                : Component.translatable(descriptionKey).withStyle(ChatFormatting.GRAY));
        }
    }
}

package com.tonywww.foodindustrial.core.purity;

import com.tonywww.foodindustrial.api.purity.PurityGrade;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.text.Tooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * The purity lines of tooltips in the formats of the text standard §3.1: a material's purity coloured by its grade, or
 * the content of K0 materials, and the tooltip of a material item or fluid with them. The other formats of the text
 * standard are {@link Tooltips}.
 */
public final class PurityText {
    /** Language key of the purity line: {@code %s（%s%%）}, grade then percentage. */
    public static final String PURITY_KEY = "tooltip.foodindustrial.purity";
    /** Language key of the content line of K0 materials: {@code 含量 %s%%}. */
    public static final String CONTENT_KEY = "tooltip.foodindustrial.content";

    private PurityText() {
    }

    /**
     * Material / additive item (§3.1): formula (element colours) when known, purity line (grade colour) when
     * the item carries purity, and the one-line description (grey) while Shift is held.
     *
     * @param formula        ASCII formula from the material table, or {@code null}
     * @param descriptionKey language key of the Shift description
     */
    public static void material(ItemStack stack, @Nullable String formula, String descriptionKey, List<Component> lines, boolean shiftDown) {
        Tooltips.formula(formula, lines);
        if (!stack.isEmpty() && Purity.bears(stack.getItem())) {
            purityLine(Purity.materialOf(stack.getItem()), Purity.get(stack), lines);
        }
        Tooltips.description(descriptionKey, lines, shiftDown);
    }

    /** Material in fluid form (tanks, JEI): same lines as {@link #material(ItemStack, String, String, List, boolean)}. */
    public static void material(FluidAmount fluid, @Nullable String formula, String descriptionKey, List<Component> lines, boolean shiftDown) {
        Tooltips.formula(formula, lines);
        if (!fluid.isEmpty() && Purity.bears(fluid.fluid())) {
            purityLine(Purity.materialOf(fluid.fluid()), Purity.get(fluid), lines);
        }
        Tooltips.description(descriptionKey, lines, shiftDown);
    }

    /**
     * {@code 精制（96.3%）} coloured by the grade of {@code material}, or {@code 含量 7.3%} (grey) for
     * K0 materials; nothing for {@link Purity#NONE}.
     */
    public static void purityLine(@Nullable String material, int b, List<Component> lines) {
        if (b == Purity.NONE) {
            return;
        }
        Optional<PurityGrade> grade = Purity.grade(material, b);
        if (grade.isPresent()) {
            lines.add(Component.translatable(PURITY_KEY, Component.translatable(grade.get().translationKey()), PurityScale.format(b))
                .withStyle(grade.get().color()));
        } else {
            lines.add(Component.translatable(CONTENT_KEY, PurityScale.format(b)).withStyle(ChatFormatting.GRAY));
        }
    }
}

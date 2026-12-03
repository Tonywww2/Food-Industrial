package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import java.util.ArrayList;
import java.util.List;

/**
 * The machines' own slot checks (I47.5, machines/03 rule 4), run with the recipe checks of every data run: the
 * ingredient-step devices (the ones with additive slots) have nine item inputs like the crafting table, and every
 * machine window holds its slots. The slots against the recipes are {@code core.recipe.gen.SlotFit}.
 */
public final class MachineSlotChecks {
    /** Item inputs of the ingredient-step devices: the crafting table's grid (machines/03 rule 4). */
    public static final int INGREDIENT_STEP_INPUTS = 9;

    private MachineSlotChecks() {
    }

    /** Registers the checks. Called during mod construction, with the recipe checks (content.recipes.Recipes). */
    public static void bootstrap() {
        RecipeGen.addSetCheck(recipes -> problems());
    }

    /** Problems of the machines themselves. */
    static List<String> problems() {
        List<String> problems = new ArrayList<>();
        for (MachineDefinition definition : MachineDefinition.all()) {
            if (definition.development()) {
                continue;
            }
            IoLayout io = definition.layout();
            if (io.additives() > 0 && io.itemIn() < INGREDIENT_STEP_INPUTS) {
                problems.add(definition.id() + " takes additives, so it is an ingredient-step device, but has " + io.itemIn()
                    + " item inputs, fewer than the crafting table's " + INGREDIENT_STEP_INPUTS + " (machines/03 rule 4)");
            }
            if (!GuiLayout.fits(GuiLayout.full(definition))) {
                problems.add(definition.id() + ": the slots and tanks do not fit the machine window (machines/04 §1)");
            }
        }
        return problems;
    }
}

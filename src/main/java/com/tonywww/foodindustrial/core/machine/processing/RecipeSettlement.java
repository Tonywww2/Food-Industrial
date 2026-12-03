package com.tonywww.foodindustrial.core.machine.processing;

import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.quality.FoodQuality;
import com.tonywww.foodindustrial.core.quality.QualityRules;
import com.tonywww.foodindustrial.core.quality.QualitySettlement;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.OutcomeResolver;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Settlement of a recipe-driven machine's runs (machines/02 §5 steps 4 and 6): the products of the next completion with
 * their purity and quality, planned at their largest amount for the space check, the parallel copies the inputs allow,
 * and the completion itself — inputs consumed, purity and amounts settled, products stored, additives taken, catalysts
 * worn. The quality of the products goes by {@link QualitySettlement} (I38). A part of {@link RecipeProcessor}.
 */
final class RecipeSettlement {
    private final RecipeProcessor processor;
    ItemStack[] plannedItems = new ItemStack[0];
    FluidAmount[] plannedFluids = new FluidAmount[0];
    /** Index of the main product in {@link #plannedItems}, or -1 when it is a fluid or not produced. */
    int plannedMain = -1;
    /** Copies the inputs allow at most (parallel upgrades, machines/01 §1 rule 4). */
    int maxRuns = 1;
    /** Setup ticks of the machine in front of every run (M29 sterilization), taken at planning. */
    int setup;
    /** Food quality of the planned products (I38), {@code 0} for none. */
    private int plannedQuality;
    /** Items one run takes from each additive slot (the ingredient step, foods/05 §3). */
    private int[] additiveTake = new int[0];

    RecipeSettlement(RecipeProcessor processor) {
        this.processor = processor;
    }

    /** No recipe: nothing planned. */
    void clear() {
        plannedMain = -1;
        plannedItems = new ItemStack[0];
        plannedFluids = new FluidAmount[0];
    }

    /**
     * Quality of the products of the next run (I38, foods/05 §2): an ingredient step fixes it from the additives and
     * the inputs and notes in {@link #additiveTake} what it takes; any other step carries the inputs' quality over.
     */
    private int quality(MachineBlockEntity machine, ProcessRecipe recipe) {
        additiveTake = new int[0];
        if (recipe.quality().isPresent()) {
            List<QualityRules.Input> inputs = new ArrayList<>(recipe.inputs().size());
            for (int i = 0; i < recipe.inputs().size(); i++) {
                ProcessInput input = recipe.inputs().get(i);
                if (input instanceof ProcessInput.ItemInput item) {
                    inputs.add(QualitySettlement.input(machine.inventory().get(SlotRole.INPUT, processor.match.slots()[i]), item.ingredient()));
                } else {
                    inputs.add(QualitySettlement.input(machine.tanks().get(processor.match.tanks()[i])));
                }
            }
            QualityRules.Outcome outcome = QualityRules.ingredient(recipe.quality().get(), recipe.outputs().get(0).id(),
                RecipeMatcher.additives(machine.inventory()), inputs);
            if (outcome.refused()) {
                return 0;
            }
            additiveTake = outcome.take();
            return outcome.code();
        }
        int code = 0;
        for (int i = 0; i < recipe.inputs().size(); i++) {
            int value;
            if (recipe.inputs().get(i) instanceof ProcessInput.ItemInput item) {
                value = QualitySettlement.carried(machine.inventory().get(SlotRole.INPUT, processor.match.slots()[i]), item.ingredient());
            } else {
                value = machine.tanks().get(processor.match.tanks()[i]).quality();
            }
            code = FoodQuality.merge(code, value);
        }
        return code;
    }

    /** Products of the next completion at their largest amount, with their purity, for the space check. */
    void plan(MachineBlockEntity machine) {
        ProcessRecipe recipe = processor.entry.recipe();
        Tier tier = machine.definition().tier();
        int[] values = new int[recipe.inputs().size()];
        long[] amounts = new long[recipe.inputs().size()];
        inputPurities(machine, recipe, values, amounts);
        List<ItemStack> items = new ArrayList<>();
        List<FluidAmount> fluids = new ArrayList<>();
        int main = -1;
        RandomSource fixed = RandomSource.create(0L);
        plannedQuality = quality(machine, recipe);
        for (int index = 0; index < recipe.outputs().size(); index++) {
            ProcessOutput output = recipe.outputs().get(index);
            if (!output.producedAt(tier)) {
                continue;
            }
            int amount = output.amount();
            if (index == 0 && recipe.scalesYield()) {
                amount += OutcomeResolver.extra(amount, machine.definition().profile().yieldPermille(), 0);
            }
            int b = index == 0 && recipe.purityRange().isPresent() ? OutcomeResolver.NONE
                : OutcomeResolver.purity(recipe, index, profile(machine), baseTier(), values, amounts, fixed);
            if (output.isFluid()) {
                FluidAmount fluid = output.fluidAmount(amount);
                fluids.add(QualitySettlement.stamped(b == OutcomeResolver.NONE ? fluid : fluid.withPurity(b), plannedQuality, index == 0));
            } else {
                ItemStack stack = output.stack(amount);
                if (index == 0) {
                    main = items.size();
                }
                items.add(QualitySettlement.stamped(b == OutcomeResolver.NONE ? stack : Purity.with(stack, b), plannedQuality, index == 0));
            }
        }
        plannedMain = main;
        plannedItems = items.toArray(ItemStack[]::new);
        plannedFluids = fluids.toArray(FluidAmount[]::new);
        maxRuns = parallelLimit(machine, recipe);
        setup = machine.setupTicks();
        processor.outputsDirty = true;
    }

    /**
     * Copies one completion can make (machines/01 §1 rule 4, 2026-11-11): up to one plus the parallel
     * upgrades, as many as the matched slots and tanks hold inputs for.
     */
    private int parallelLimit(MachineBlockEntity machine, ProcessRecipe recipe) {
        int limit = machine.upgrades().parallel() * Math.max(1, machine.structureParallel());
        for (int slot = 0; slot < additiveTake.length && limit > 1; slot++) {
            if (additiveTake[slot] > 0) {
                limit = Math.min(limit, machine.inventory().get(SlotRole.ADDITIVE, slot).getCount() / additiveTake[slot]);
            }
        }
        for (int i = 0; i < recipe.inputs().size() && limit > 1; i++) {
            ProcessInput input = recipe.inputs().get(i);
            if (input instanceof ProcessInput.ItemInput item) {
                limit = Math.min(limit, machine.inventory().get(SlotRole.INPUT, processor.match.slots()[i]).getCount() / Math.max(1, item.count()));
            } else {
                int amount = ((ProcessInput.FluidInput) input).amount();
                limit = Math.min(limit, machine.tanks().get(processor.match.tanks()[i]).amount() / Math.max(1, amount));
            }
        }
        return Math.max(1, limit);
    }

    static ItemStack[] scaled(ItemStack[] stacks, int n) {
        if (n == 1) {
            return stacks;
        }
        ItemStack[] result = new ItemStack[stacks.length];
        for (int i = 0; i < stacks.length; i++) {
            result[i] = stacks[i].isEmpty() ? stacks[i] : stacks[i].copyWithCount(stacks[i].getCount() * n);
        }
        return result;
    }

    static FluidAmount[] scaled(FluidAmount[] fluids, int n) {
        if (n == 1) {
            return fluids;
        }
        FluidAmount[] result = new FluidAmount[fluids.length];
        for (int i = 0; i < fluids.length; i++) {
            result[i] = fluids[i].isEmpty() ? fluids[i] : fluids[i].withAmount(fluids[i].amount() * n);
        }
        return result;
    }

    /** Profile of the machine with its standardisation upgrade (machines/01 §1.2). */
    private static DeviceProfile profile(MachineBlockEntity machine) {
        return machine.definition().profile().withNormalizing(machine.upgrades().normalizing());
    }

    private Tier baseTier() {
        Tier base = processor.entry.baseTier();
        return base != null ? base : Tier.T0;
    }

    private void inputPurities(MachineBlockEntity machine, ProcessRecipe recipe, int[] values, long[] amounts) {
        for (int i = 0; i < recipe.inputs().size(); i++) {
            ProcessInput input = recipe.inputs().get(i);
            if (input instanceof ProcessInput.ItemInput item) {
                values[i] = item.purityOf(machine.inventory().get(SlotRole.INPUT, processor.match.slots()[i]));
            } else {
                values[i] = ((ProcessInput.FluidInput) input).purityOf(machine.tanks().get(processor.match.tanks()[i]));
            }
            amounts[i] = input.weight();
        }
    }

    /** One completion; {@code climate}: a fermentation room is warm and humid (upper half of a purity range). */
    void complete(MachineBlockEntity machine, boolean climate) {
        ProcessRecipe recipe = processor.entry.recipe();
        DeviceProfile profile = profile(machine);
        RandomSource random = machine.getLevel().getRandom();
        int[] values = new int[recipe.inputs().size()];
        long[] amounts = new long[recipe.inputs().size()];
        inputPurities(machine, recipe, values, amounts);
        Tier base = baseTier();
        ProcessRecipe.Match used = processor.match;
        int[] usedCatalysts = processor.catalystSlots;
        int copies = Math.max(1, processor.runs);
        int code = quality(machine, recipe);
        int[] take = additiveTake;
        machine.completing(recipe);
        for (int i = 0; i < recipe.inputs().size(); i++) {
            ProcessInput input = recipe.inputs().get(i);
            if (input instanceof ProcessInput.ItemInput item) {
                machine.inventory().shrink(machine.inventory().slot(SlotRole.INPUT, used.slots()[i]), item.count() * copies);
            } else {
                machine.tanks().drain(used.tanks()[i], ((ProcessInput.FluidInput) input).amount() * copies);
            }
        }
        for (int index = 0; index < recipe.outputs().size(); index++) {
            int amount = 0;
            for (int copy = 0; copy < copies; copy++) {
                amount += OutcomeResolver.amount(recipe, index, profile, random);
            }
            int permille = machine.outputPermille(recipe, index);
            if (permille != 1000) {
                long scaled = (long) amount * permille;
                amount = (int) (scaled / 1000) + (random.nextInt(1000) < scaled % 1000 ? 1 : 0);
            }
            if (amount <= 0) {
                continue;
            }
            ProcessOutput output = recipe.outputs().get(index);
            int b = OutcomeResolver.purity(recipe, index, profile, base, values, amounts, random, climate);
            if (output.isFluid()) {
                FluidAmount fluid = output.fluidAmount(amount);
                machine.tanks().fillOutput(QualitySettlement.stamped(b == OutcomeResolver.NONE ? fluid : fluid.withPurity(b), code, index == 0), false);
            } else {
                ItemStack stack = output.stack(amount);
                machine.inventory().insertOutput(QualitySettlement.stamped(b == OutcomeResolver.NONE ? stack : Purity.with(stack, b), code, index == 0),
                    index == 0, false);
            }
        }
        for (int slot = 0; slot < take.length; slot++) {
            if (take[slot] > 0) {
                machine.inventory().shrink(machine.inventory().slot(SlotRole.ADDITIVE, slot), take[slot] * copies);
            }
        }
        for (int i = 0; i < recipe.catalysts().size(); i++) {
            int slot = usedCatalysts[i];
            for (int copy = 0; copy < copies && !machine.inventory().get(SlotRole.CATALYST, slot).isEmpty(); copy++) {
                machine.wearCatalyst(slot, recipe.catalysts().get(i).runs());
            }
        }
        machine.completed(recipe, usedCatalysts);
        processor.inputsDirty = true;
        processor.outputsDirty = true;
    }
}

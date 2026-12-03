package com.tonywww.foodindustrial.core.machine.processing;

import com.tonywww.foodindustrial.core.machine.component.MachineInventory;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.TankSet;
import com.tonywww.foodindustrial.core.machine.definition.GasSupply;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.quality.QualityRules;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Matching of a recipe-driven machine (machines/02 §5 step 3): after the inputs changed, which recipe the machine runs
 * on its contents (the index is looked up by each input), whether the current one only pauses, and what keeps a recipe
 * from running, for the status line. The recipe taken is kept in the {@link RecipeProcessor} with its match and
 * catalyst slots. A part of {@link RecipeProcessor}.
 */
final class RecipeMatcher {
    private final RecipeProcessor processor;

    RecipeMatcher(RecipeProcessor processor) {
        this.processor = processor;
    }

    /**
     * Looks for the recipe to run after the inputs changed (machines/02 §5 step 3): the best runnable one (progress
     * carries on only for the same recipe); else the current recipe pauses with its progress when it only lacks a
     * condition for now; else no recipe, with the condition a recipe for the contents lacks.
     */
    void rematch(MachineBlockEntity machine) {
        processor.missing = null;
        processor.paused = false;
        List<ItemStack> items = inputs(machine.inventory());
        List<FluidAmount> fluids = inputs(machine.tanks());
        RecipeIndex index = RecipeIndex.get(machine.getLevel());
        if (processor.entry == null && processor.savedRecipe != null) {
            processor.entry = index.byId(processor.savedRecipe);
            processor.savedRecipe = null;
        }
        RecipeIndex.Entry previous = processor.entry;
        // find() keeps the entry, match and catalyst slots of the recipe it takes; the progress carries
        // on only when it is the same recipe
        RecipeIndex.Entry found = find(machine, index, items, fluids, machine.capabilities(), true);
        if (found != null) {
            if (found != previous) {
                processor.progress = 0;
            }
            processor.settlement.plan(machine);
            return;
        }
        Capabilities possible = machine.definition().spec().capabilities();
        if (previous != null && accept(machine, previous, items, fluids, possible, false)) {
            processor.missing = missing(machine, previous.recipe());
            processor.paused = true;
            processor.settlement.plan(machine);
            return;
        }
        RecipeIndex.Entry blocked = find(machine, index, items, fluids, possible, false);
        if (blocked != null) {
            processor.missing = missing(machine, blocked.recipe());
        }
        processor.entry = null;
        processor.match = null;
        processor.progress = 0;
        processor.settlement.clear();
    }

    /**
     * What keeps the machine from running {@code recipe}: the missing capabilities (vocabulary keys), or
     * {@code @} and the translation key of what the machine lacks for it (M22 trays).
     */
    private static String missing(MachineBlockEntity machine, ProcessRecipe recipe) {
        String keys = String.join(",", machine.capabilities().missing(recipe.required()));
        String lacking = lacking(machine, recipe);
        if (lacking == null) {
            return keys;
        }
        return keys.isEmpty() ? "@" + lacking : keys + ",@" + lacking;
    }

    /**
     * The recipe the machine runs on these contents: of the recipes it can run, the one with the most
     * conditions (catalysts count), ties by id — the rule of the T0 devices (additives/07, applied to
     * machines in I14 so that a heated recrystallization wins over plain brine on the boiling stove).
     * The winner is accepted (its match and catalyst slots kept); {@code null} when none can run.
     *
     * @param strict also require what the machine itself checks ({@link MachineBlockEntity#recipeLacking});
     *               off to find the recipe a message is about
     */
    @Nullable
    RecipeIndex.Entry find(MachineBlockEntity machine, RecipeIndex index, List<ItemStack> items, List<FluidAmount> fluids, Capabilities capabilities,
                                   boolean strict) {
        DeviceSpec spec = machine.definition().spec();
        RecipeIndex.Entry best = null;
        for (ProcessType type : ProcessTypes.recipeTypes()) {
            if (!spec.types().contains(type) || !machine.allows(type)) {
                continue;
            }
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) {
                    best = better(best, machine, index.candidates(type, stack.getItem()), items, fluids, capabilities, strict);
                }
            }
            for (FluidAmount fluid : fluids) {
                if (!fluid.isEmpty()) {
                    best = better(best, machine, index.candidates(type, fluid.fluid()), items, fluids, capabilities, strict);
                }
            }
        }
        if (best != null) {
            accept(machine, best, items, fluids, capabilities, strict);
        }
        return best;
    }

    /** {@code best} or a runnable entry of {@code entries} that beats it. */
    @Nullable
    private RecipeIndex.Entry better(@Nullable RecipeIndex.Entry best, MachineBlockEntity machine, List<RecipeIndex.Entry> entries,
                                     List<ItemStack> items, List<FluidAmount> fluids, Capabilities capabilities, boolean strict) {
        for (RecipeIndex.Entry candidate : entries) {
            if (best != null) {
                int order = Integer.compare(candidate.recipe().specificity(), best.recipe().specificity());
                if (order < 0 || (order == 0 && candidate.id().compareTo(best.id()) >= 0)) {
                    continue;
                }
            }
            if (runnable(machine, candidate, items, fluids, capabilities, strict)) {
                best = candidate;
            }
        }
        return best;
    }

    /** Whether the machine can run {@code candidate} now, without keeping anything. */
    private boolean runnable(MachineBlockEntity machine, RecipeIndex.Entry candidate, List<ItemStack> items, List<FluidAmount> fluids, Capabilities capabilities,
                             boolean strict) {
        ProcessRecipe recipe = candidate.recipe();
        return takes(machine, candidate, capabilities, strict) && recipe.match(items, fluids, spare(machine)) != null
            && catalystSlots(machine.inventory(), recipe.catalysts()) != null;
    }

    private static boolean takes(MachineBlockEntity machine, RecipeIndex.Entry candidate, Capabilities capabilities, boolean strict) {
        ProcessRecipe recipe = candidate.recipe();
        return candidate.runsOn(machine.definition().spec()) && machine.allows(recipe.type()) && capabilities.covers(recipe.required())
            && machine.offers(recipe) && (!strict || lacking(machine, recipe) == null);
    }

    /** What the machine lacks for {@code recipe}: its own checks, then the additives of an ingredient step. */
    @Nullable
    private static String lacking(MachineBlockEntity machine, ProcessRecipe recipe) {
        String own = machine.recipeLacking(recipe);
        if (own != null || recipe.quality().isEmpty()) {
            return own;
        }
        List<ItemStack> additives = additives(machine.inventory());
        if (additives.stream().allMatch(ItemStack::isEmpty)) {
            return null;
        }
        QualityRules.Outcome outcome = QualityRules.ingredient(recipe.quality().get(), recipe.outputs().get(0).id(), additives, List.of());
        return outcome.refused() ? "gui.foodindustrial.need." + outcome.refusal() : null;
    }

    static List<ItemStack> additives(MachineInventory inventory) {
        int count = inventory.count(SlotRole.ADDITIVE);
        List<ItemStack> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(inventory.get(SlotRole.ADDITIVE, i));
        }
        return list;
    }

    /** Tanks a recipe need not take: the machine's own gas supply (the nitrogen of the inert stirred reactor). */
    private static Predicate<FluidAmount> spare(MachineBlockEntity machine) {
        GasSupply gas = machine.definition().gas();
        return gas == null ? fluid -> false
            : fluid -> PlatformTags.fluidId(fluid.fluid()).equals(gas.fluid());
    }

    /** Whether the machine can run {@code candidate} now; on success the match and catalyst slots are kept. */
    boolean accept(MachineBlockEntity machine, RecipeIndex.Entry candidate, List<ItemStack> items, List<FluidAmount> fluids, Capabilities capabilities,
                           boolean strict) {
        ProcessRecipe recipe = candidate.recipe();
        if (!takes(machine, candidate, capabilities, strict)) {
            return false;
        }
        ProcessRecipe.Match found = recipe.match(items, fluids, spare(machine));
        if (found == null) {
            return false;
        }
        int[] slots = catalystSlots(machine.inventory(), recipe.catalysts());
        if (slots == null) {
            return false;
        }
        processor.entry = candidate;
        processor.match = found;
        processor.catalystSlots = slots;
        return true;
    }

    /** A distinct catalyst slot for each catalyst of the recipe, or {@code null}. */
    @Nullable
    private static int[] catalystSlots(MachineInventory inventory, List<Catalyst> needed) {
        int[] slots = new int[needed.size()];
        boolean[] used = new boolean[inventory.count(SlotRole.CATALYST)];
        for (int i = 0; i < needed.size(); i++) {
            slots[i] = -1;
            for (int c = 0; c < used.length && slots[i] < 0; c++) {
                if (!used[c] && needed.get(i).test(inventory.get(SlotRole.CATALYST, c))) {
                    used[c] = true;
                    slots[i] = c;
                }
            }
            if (slots[i] < 0) {
                return null;
            }
        }
        return slots;
    }

    static List<ItemStack> inputs(MachineInventory inventory) {
        List<ItemStack> list = new ArrayList<>(inventory.count(SlotRole.INPUT));
        for (int i = 0; i < inventory.count(SlotRole.INPUT); i++) {
            list.add(inventory.get(SlotRole.INPUT, i));
        }
        return list;
    }

    static List<FluidAmount> inputs(TankSet tanks) {
        List<FluidAmount> list = new ArrayList<>(tanks.inputs());
        for (int i = 0; i < tanks.inputs(); i++) {
            list.add(tanks.get(i));
        }
        return list;
    }
}

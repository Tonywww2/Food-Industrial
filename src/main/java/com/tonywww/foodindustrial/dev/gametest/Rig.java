package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.dev.GameTestContext;
import com.tonywww.foodindustrial.platform.purity.PlatformIngredients;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * What the GameTests do with machines: place them, load a recipe's inputs as its recipe page shows them, give them power
 * (energy, fuel, the hand crank) and run batches, and look for the recipe's products.
 */
final class Rig {
    static final String NS = ModInfo.MOD_ID;

    private Rig() {
    }

    /** Places {@code definition}'s block at {@code pos} with its front to {@code facing}. */
    static MachineBlockEntity place(GameTestContext context, MachineDefinition definition, BlockPos pos, Direction facing) {
        set(context, pos, definition.block().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
        if (!(context.level().getBlockEntity(pos) instanceof MachineBlockEntity machine)) {
            throw context.fail("no machine entity of " + definition.id() + " at " + pos.toShortString());
        }
        return machine;
    }

    static void set(GameTestContext context, BlockPos pos, BlockState state) {
        context.level().setBlock(pos, state, Block.UPDATE_ALL);
    }

    /** A block of this mod by id. */
    static Block block(GameTestContext context, String id) {
        return PlatformTags.block(NS + ":" + id).orElseThrow(() -> context.fail("no block " + id));
    }

    /** A loaded recipe of this mod by path ({@code food/cereals/egg_noodles_dough}). */
    static ProcessRecipe recipe(GameTestContext context, String path) {
        RecipeIndex.Entry entry = RecipeIndex.get(context.level()).byId(NS + ":" + path);
        if (entry == null) {
            throw context.fail("recipe " + path + " is not loaded");
        }
        return entry.recipe();
    }

    /** Sets the machine to the recipe's mode. */
    static void mode(GameTestContext context, MachineBlockEntity machine, ProcessRecipe recipe) {
        if (recipe.mode().isEmpty()) {
            return;
        }
        List<MachineMode> modes = machine.definition().modes();
        for (int i = 0; i < modes.size(); i++) {
            if (modes.get(i).id().equals(recipe.mode().get())) {
                machine.setMode(i);
                return;
            }
        }
        throw context.fail(machine.definition().id() + " has no mode " + recipe.mode().get());
    }

    /** The item inputs as the recipe page shows them: the first stack of each input, in its count. */
    static List<ItemStack> items(GameTestContext context, ProcessRecipe recipe) {
        List<ItemStack> stacks = new ArrayList<>();
        for (ProcessInput input : recipe.inputs()) {
            if (input instanceof ProcessInput.ItemInput item) {
                List<ItemStack> shown = item.displayStacks();
                if (shown.isEmpty()) {
                    throw context.fail("an input of the recipe shows no item");
                }
                stacks.add(shown.get(0).copyWithCount(item.count()));
            }
        }
        return stacks;
    }

    /** The fluid inputs as the recipe page shows them. */
    static List<FluidAmount> fluids(GameTestContext context, ProcessRecipe recipe) {
        List<FluidAmount> fluids = new ArrayList<>();
        for (ProcessInput input : recipe.inputs()) {
            if (input instanceof ProcessInput.FluidInput fluid) {
                List<FluidAmount> shown = fluid.fluid().displayFluids();
                if (shown.isEmpty()) {
                    throw context.fail("a fluid input of the recipe shows no fluid");
                }
                fluids.add(shown.get(0));
            }
        }
        return fluids;
    }

    /**
     * Puts the recipe's catalysts and fluids into the machine and, with {@code items}, its item inputs too (otherwise
     * automation brings them).
     */
    static void load(GameTestContext context, MachineBlockEntity machine, ProcessRecipe recipe, boolean items) {
        if (items) {
            List<ItemStack> stacks = items(context, recipe);
            context.check(stacks.size() <= machine.inventory().count(SlotRole.INPUT), "more inputs than input slots");
            for (int i = 0; i < stacks.size(); i++) {
                machine.inventory().set(machine.inventory().slot(SlotRole.INPUT, i), stacks.get(i));
            }
        }
        List<FluidAmount> fluids = fluids(context, recipe);
        context.check(fluids.size() <= machine.tanks().inputs(), "more fluid inputs than input tanks");
        for (int i = 0; i < fluids.size(); i++) {
            machine.tanks().set(i, fluids.get(i));
        }
        List<Catalyst> catalysts = recipe.catalysts();
        context.check(catalysts.size() <= machine.inventory().count(SlotRole.CATALYST), "more catalysts than catalyst slots");
        for (int i = 0; i < catalysts.size(); i++) {
            List<ItemStack> shown = PlatformIngredients.displayStacks(catalysts.get(i).ingredient());
            context.check(!shown.isEmpty(), "a catalyst of the recipe shows no item");
            machine.inventory().set(machine.inventory().slot(SlotRole.CATALYST, i), shown.get(0).copyWithCount(1));
        }
    }

    /** Power for the next batch: a full energy buffer, a turn of the hand crank, coal in an empty fuel slot. */
    static void power(MachineBlockEntity machine) {
        PowerKind power = machine.definition().power();
        if (power == PowerKind.ENERGY && machine.energy() != null) {
            machine.energy().setEnergy(machine.energy().getCapacity());
        } else if (power == PowerKind.MANUAL) {
            machine.crank();
        } else if (power == PowerKind.FUEL) {
            int slot = machine.inventory().slot(SlotRole.FUEL, 0);
            if (machine.inventory().get(slot).isEmpty()) {
                machine.inventory().set(slot, new ItemStack(Items.COAL, 16));
            }
        }
    }

    /** Runs {@code count} batches (4 ticks each) at once, powering the machine before each. */
    static void runBatches(MachineBlockEntity machine, int count) {
        for (int i = 0; i < count; i++) {
            power(machine);
            machine.runBatches(1);
        }
    }

    /** Batches a run of {@code recipe} takes on the machine: its tier's speed over the recipe's time (machines/01 §1). */
    static int batches(MachineBlockEntity machine, ProcessRecipe recipe) {
        return machine.definition().profile().ticks(recipe) / 4;
    }

    /** Whether {@code stack} is the product {@code output} (the semi-finished key too). */
    static boolean isProduct(ItemStack stack, ProcessOutput output) {
        ItemStack expected = output.stack(1);
        return !stack.isEmpty() && stack.getItem() == expected.getItem()
            && FoodStacks.semiFinishedKey(stack).equals(FoodStacks.semiFinishedKey(expected));
    }

    /** Amount of the product {@code output} in the machine's output slots or tanks. */
    static int amountIn(MachineBlockEntity machine, ProcessOutput output) {
        int amount = 0;
        if (output.isFluid()) {
            for (int tank = machine.tanks().inputs(); tank < machine.tanks().size(); tank++) {
                FluidAmount fluid = machine.tanks().get(tank);
                if (!fluid.isEmpty() && fluid.fluid() == output.fluid()) {
                    amount += fluid.amount();
                }
            }
            return amount;
        }
        for (int i = 0; i < machine.inventory().count(SlotRole.OUTPUT); i++) {
            ItemStack stack = machine.inventory().get(SlotRole.OUTPUT, i);
            if (isProduct(stack, output)) {
                amount += stack.getCount();
            }
        }
        return amount;
    }

    /** Items of the product {@code output} in a container (a barrel the automation fills). */
    static int amountIn(Container container, ProcessOutput output) {
        int amount = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (isProduct(stack, output)) {
                amount += stack.getCount();
            }
        }
        return amount;
    }

    /** The recipe's products that always come (no chance), main product first. */
    static List<ProcessOutput> sureOutputs(ProcessRecipe recipe) {
        List<ProcessOutput> outputs = new ArrayList<>();
        for (ProcessOutput output : recipe.outputs()) {
            if (!output.isChanced()) {
                outputs.add(output);
            }
        }
        return outputs;
    }

    /**
     * Checks that the machine holds exactly {@code runs} completions of the recipe's sure products: finished-food types
     * keep their amounts on every tier (foods/05 §4.2: ×1.0).
     */
    static void checkProducts(GameTestContext context, MachineBlockEntity machine, ProcessRecipe recipe, int runs) {
        for (ProcessOutput output : sureOutputs(recipe)) {
            int found = amountIn(machine, output);
            context.check(found == output.amount() * runs, machine.definition().id() + ": " + found + " of " + output.id()
                + (output.isSemi() ? " (semi-finished)" : "") + ", expected " + output.amount() * runs + "; " + describe(machine));
        }
    }

    /** Status, recipe and contents for failure messages. */
    static String describe(MachineBlockEntity machine) {
        StringBuilder text = new StringBuilder("status=" + machine.status().id());
        if (machine.lacking() != null) {
            text.append(" lacking=").append(machine.lacking());
        }
        if (machine instanceof com.tonywww.foodindustrial.core.machine.entity.ProcessingMachineBlockEntity processing) {
            var current = processing.processor().current();
            text.append(" recipe=").append(current == null ? "none" : current.id()).append(" progress=").append(processing.processor().progressTicks());
            if (processing.processor().missing() != null) {
                text.append(" missing=").append(processing.processor().missing());
            }
        }
        text.append(" slots=[");
        for (int slot = 0; slot < machine.inventory().size(); slot++) {
            ItemStack stack = machine.inventory().get(slot);
            if (!stack.isEmpty()) {
                String semi = FoodStacks.semiFinishedKey(stack);
                text.append(' ').append(machine.inventory().role(slot)).append(':').append(stack.getCount()).append(' ')
                    .append(PlatformTags.itemId(stack.getItem())).append(semi.isEmpty() ? "" : "|" + semi);
            }
        }
        text.append(" ] tanks=[");
        for (int tank = 0; tank < machine.tanks().size(); tank++) {
            FluidAmount fluid = machine.tanks().get(tank);
            if (!fluid.isEmpty()) {
                text.append(' ').append(fluid.amount()).append(' ').append(PlatformTags.fluidId(fluid.fluid()));
            }
        }
        return text.append(" ]").toString();
    }
}

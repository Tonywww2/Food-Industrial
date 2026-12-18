package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.content.machine.kitchen.KitchenMachines;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.dev.GameTestContext;
import com.tonywww.foodindustrial.platform.dev.PlatformGameTests;
import com.tonywww.foodindustrial.platform.machine.PlatformKinetics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

/**
 * GameTests of the seven T1 food machines' automation (I41, D9): a hopper fills the input face set on the machine's side,
 * fuel goes to the fuel slot, a hopper under the machine (the candy table: its own automatic output into a barrel behind
 * it, since it stands on stone) takes the products out; the "additive" face feeds only the additive slots and the input
 * face never does; the hand-cranked machines also run from Create's transmission interface where Create is installed.
 */
final class KitchenMachineTests {
    /** One sample recipe per machine, item inputs only so that the hopper brings all of them. */
    private static final Map<String, String> SAMPLES = Map.of(
        "noodle_press", "food/aquatic/crab_sticks",
        "mixing_churn", "food/aquatic/salted_fish_salted",
        "brick_oven", "food/intermediate/roasted_peanut",
        "meat_grinder", "food/intermediate/minced_pork",
        "candy_table", "food/cocoa_confectionery/liqueur_chocolate_tempering",
        "ice_salt_freezer", "food/condiments/curry_roux",
        "filling_sealer", "food/cereals/egg_noodles_packaging");

    private static final Direction FACING = Direction.NORTH;

    private KitchenMachineTests() {
    }

    static void register() {
        boolean create = Platform.isModLoaded("create");
        for (MachineDefinition machine : KitchenMachines.machines()) {
            PlatformGameTests.register("i41/" + machine.id() + "/automation", 1600, context -> automation(context, machine));
            if (machine.layout().additives() > 0) {
                PlatformGameTests.register("i41/" + machine.id() + "/additive_face", 200, context -> additiveFace(context, machine));
            }
            if (create && machine.power() == PowerKind.MANUAL) {
                PlatformGameTests.register("i41/" + machine.id() + "/transmission", 1200, context -> transmission(context, machine));
            }
        }
    }

    /** Where the machine stands: on the area's second layer, so that a hopper fits under it. */
    private static BlockPos machinePos(GameTestContext context) {
        return context.pos(4, 2, 4);
    }

    /** Sets the machine up for its sample recipe: the stone under the candy table, mode, catalysts, M50's ice. */
    private static MachineBlockEntity prepare(GameTestContext context, MachineDefinition definition, ProcessRecipe recipe) {
        BlockPos pos = machinePos(context);
        MachineBlockEntity machine = Rig.place(context, definition, pos, FACING);
        Rig.mode(context, machine, recipe);
        Rig.load(context, machine, recipe, false);
        if (definition.coolant()) {
            machine.inventory().set(machine.inventory().slot(SlotRole.FUEL, 0), new ItemStack(Items.ICE, 16));
        }
        return machine;
    }

    /**
     * A hopper on the machine's left face (set to item input) brings the recipe's items, and fuel for the fuel-fired
     * machines; the hand-cranked ones are cranked every tick; the products leave through the bottom face into a hopper and a
     * barrel under the machine, or, for the candy table on its stone, through its back face by its own automatic output.
     */
    private static void automation(GameTestContext context, MachineDefinition definition) {
        ProcessRecipe recipe = Rig.recipe(context, SAMPLES.get(definition.id()));
        BlockPos pos = machinePos(context);
        boolean onStone = definition == KitchenMachines.CANDY_TABLE;
        Container out;
        if (onStone) {
            Rig.set(context, pos.below(), Blocks.STONE.defaultBlockState());
            out = barrel(context, pos.relative(FACING.getOpposite()));
        } else {
            out = barrel(context, pos.below(2));
            Rig.set(context, pos.below(), hopper(Direction.DOWN));
        }
        MachineBlockEntity machine = prepare(context, definition, recipe);
        SideConfig.Face inFace = SideConfig.Face.LEFT;
        machine.sides().setItems(inFace, SideConfig.Mode.INPUT);
        if (onStone) {
            machine.sides().setItems(SideConfig.Face.BACK, SideConfig.Mode.OUTPUT);
            machine.sides().setAuto(false, false, true);
        }
        machine.sidesChanged();
        BlockPos feed = pos.relative(inFace.toDirection(FACING));
        Rig.set(context, feed, hopper(inFace.toDirection(FACING).getOpposite()));
        Container in = barrel(context, feed.above());
        List<ItemStack> items = Rig.items(context, recipe);
        for (int i = 0; i < items.size(); i++) {
            in.setItem(i, items.get(i));
        }
        if (definition.power() == PowerKind.FUEL) {
            in.setItem(items.size(), new ItemStack(Items.COAL, 4));
        }
        List<ProcessOutput> products = Rig.sureOutputs(recipe);
        new Steps(context)
            .waitUntil("the hopper to fill " + definition.id() + " through its left face", 400, () -> {
                crank(machine);
                return isEmpty(in) && hopperEmpty(context, feed);
            }, () -> Rig.describe(machine))
            .run(() -> {
                if (definition.power() == PowerKind.FUEL) {
                    ItemStack fuel = machine.inventory().get(SlotRole.FUEL, 0);
                    context.check(fuel.is(Items.COAL) || (machine.heat() != null && machine.heat().lit()),
                        definition.id() + ": the coal did not reach the fuel slot; " + Rig.describe(machine));
                }
                for (int i = 0; i < machine.inventory().count(SlotRole.ADDITIVE); i++) {
                    context.check(machine.inventory().get(SlotRole.ADDITIVE, i).isEmpty(), definition.id() + ": the input face filled an additive slot");
                }
            })
            .waitUntil("the products of " + definition.id() + " in the barrel", 1000, () -> {
                crank(machine);
                for (ProcessOutput product : products) {
                    if (Rig.amountIn(out, product) < product.amount()) {
                        return false;
                    }
                }
                return true;
            }, () -> Rig.describe(machine))
            .run(() -> {
                for (ProcessOutput product : products) {
                    context.check(Rig.amountIn(out, product) == product.amount(), definition.id() + ": " + Rig.amountIn(out, product)
                        + " of " + product.id() + " taken out, expected " + product.amount());
                    context.check(Rig.amountIn(machine, product) == 0, definition.id() + ": products left in the machine");
                }
            })
            .start();
    }

    /**
     * Two hoppers: one on the left face set to input brings wheat, one on the right face set to "additive" brings sugar. The
     * wheat lands in the input slots only, the sugar in the additive slots only (foods/05 §3, I41).
     */
    private static void additiveFace(GameTestContext context, MachineDefinition definition) {
        BlockPos pos = machinePos(context);
        MachineBlockEntity machine = Rig.place(context, definition, pos, FACING);
        machine.sides().setItems(SideConfig.Face.LEFT, SideConfig.Mode.INPUT);
        machine.sides().setItems(SideConfig.Face.RIGHT, SideConfig.Mode.ADDITIVE);
        machine.sidesChanged();
        feeder(context, pos, SideConfig.Face.LEFT, new ItemStack(Items.WHEAT, 2));
        feeder(context, pos, SideConfig.Face.RIGHT, new ItemStack(Items.SUGAR, 2));
        new Steps(context)
            .waitUntil("both hoppers to empty into " + definition.id(), 120,
                () -> count(machine, SlotRole.INPUT, Items.WHEAT) + count(machine, SlotRole.ADDITIVE, Items.SUGAR) == 4, () -> Rig.describe(machine))
            .run(() -> {
                context.check(count(machine, SlotRole.ADDITIVE, Items.WHEAT) == 0, definition.id() + ": wheat from the input face in an additive slot");
                context.check(count(machine, SlotRole.INPUT, Items.SUGAR) == 0, definition.id() + ": sugar from the additive face in an input slot");
                context.check(count(machine, SlotRole.ADDITIVE, Items.SUGAR) == 2 && count(machine, SlotRole.INPUT, Items.WHEAT) == 2,
                    definition.id() + ": " + Rig.describe(machine));
            })
            .start();
    }

    /**
     * Create's transmission interface on top, a creative motor above it at 32 RPM (the crank's speed): the machine runs its
     * sample recipe without the crank (I25, I41).
     */
    private static void transmission(GameTestContext context, MachineDefinition definition) {
        ProcessRecipe recipe = Rig.recipe(context, SAMPLES.get(definition.id()));
        MachineBlockEntity machine = prepare(context, definition, recipe);
        Rig.load(context, machine, recipe, true);
        BlockPos top = machinePos(context).above();
        Rig.set(context, top, Rig.block(context, PlatformKinetics.INTERFACE_ID).defaultBlockState());
        context.check(PlatformGameTests.placeCreativeMotor(context.level(), top.above(), 32), "Create is not installed");
        ProcessOutput main = Rig.sureOutputs(recipe).get(0);
        new Steps(context)
            .waitUntil("the transmission interface to turn", 100, () -> machine.drivePermille() > 0, () -> Rig.describe(machine))
            .waitUntil(definition.id() + " to finish its recipe on the interface", 1000, () -> Rig.amountIn(machine, main) >= main.amount(),
                () -> Rig.describe(machine))
            .run(() -> {
                context.check(machine.manualPower() == 0, definition.id() + " was cranked");
                Rig.checkProducts(context, machine, recipe, 1);
            })
            .start();
    }

    /** A hopper on {@code face} of the machine at {@code pos}, pointing into it, under a barrel holding {@code stack}. */
    private static void feeder(GameTestContext context, BlockPos pos, SideConfig.Face face, ItemStack stack) {
        BlockPos feed = pos.relative(face.toDirection(FACING));
        Rig.set(context, feed, hopper(face.toDirection(FACING).getOpposite()));
        barrel(context, feed.above()).setItem(0, stack);
    }

    private static BlockState hopper(Direction to) {
        return Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, to);
    }

    private static Container barrel(GameTestContext context, BlockPos pos) {
        Rig.set(context, pos, Blocks.BARREL.defaultBlockState());
        if (!(context.level().getBlockEntity(pos) instanceof Container container)) {
            throw context.fail("no barrel at " + pos.toShortString());
        }
        return container;
    }

    private static boolean hopperEmpty(GameTestContext context, BlockPos pos) {
        return context.level().getBlockEntity(pos) instanceof Container hopper && isEmpty(hopper);
    }

    private static boolean isEmpty(Container container) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (!container.getItem(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static int count(MachineBlockEntity machine, SlotRole role, net.minecraft.world.item.Item item) {
        int count = 0;
        for (int i = 0; i < machine.inventory().count(role); i++) {
            ItemStack stack = machine.inventory().get(role, i);
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /** One turn of the hand crank each tick (manual machines). */
    private static void crank(MachineBlockEntity machine) {
        if (machine.definition().power() == PowerKind.MANUAL) {
            machine.crank();
        }
    }
}

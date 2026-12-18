package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.content.machine.kitchen.KitchenLines;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.gui.MachineMenu;
import com.tonywww.foodindustrial.core.machine.ModMachines;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.StructurePattern;
import com.tonywww.foodindustrial.core.machine.entity.MultiblockControllerBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.PortBlockEntity;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.dev.GameTestContext;
import com.tonywww.foodindustrial.platform.dev.PlatformGameTests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * GameTests of the nine T2 food lines (I42, D9): each line forms from casing and ports, stops with the missing part
 * reported when a casing block is broken and forms again when it is put back; its module slots take only its own module;
 * a sample recipe runs at the T2 speed (×2, machines/01 §1) with the amounts of the recipe (×1.0, foods/05 §4.2) and the
 * line holds 16,000 mB per tank (foods/05 §4.3).
 */
final class KitchenLineTests {
    /** One sample recipe per line: short inputs, no conditions the line cannot give. */
    private static final Map<String, String> SAMPLES = Map.of(
        "forming_line", "food/cereals/egg_noodles_dough",
        "homogenizing_sterilizer", "food/fats_oils/non_dairy_creamer_homogenized",
        "baking_line", "food/bakery/baguette",
        "cooker_fryer", "food/aquatic/stockfish",
        "aging_cellar", "food/aquatic/gravlax",
        "cutting_station", "food/aquatic/fish_fillet",
        "confectionery_line", "food/cocoa_confectionery/liqueur_chocolate_tempering",
        "freezing_unit", "food/condiments/curry_roux",
        "filling_retort_line", "food/cereals/egg_noodles_packaging");

    /** Each line's own module, or none. */
    private static final Map<String, String> MODULES = Map.of(
        "forming_line", "extrusion_section",
        "homogenizing_sterilizer", "uht_section");

    private KitchenLineTests() {
    }

    static void register() {
        for (MachineDefinition line : KitchenLines.machines()) {
            PlatformGameTests.register("i42/" + line.id(), 1200, context -> run(context, line));
        }
    }

    /** A built line: the controller and the casing positions in pattern order (ports took some of them). */
    private record Line(MultiblockControllerBlockEntity controller, List<BlockPos> casings) {
    }

    private static void run(GameTestContext context, MachineDefinition definition) {
        ProcessRecipe recipe = Rig.recipe(context, SAMPLES.get(definition.id()));
        Line line = build(context, definition, Direction.NORTH);
        MultiblockControllerBlockEntity controller = line.controller();
        BlockPos broken = line.casings().get(0);
        long[] progress = {0};
        int perRun = Rig.sureOutputs(recipe).get(0).amount();
        new Steps(context)
            .waitUntil("the line to form", 40, controller::formed, () -> "wrong " + controller.wrongBlocks() + " needs " + controller.missingPorts())
            .run(() -> {
                context.check(controller.status() != MachineStatus.UNFORMED, definition.id() + " formed but reports unformed");
                context.check(controller.wrongBlocks().isEmpty() && controller.missingPorts().isEmpty(), definition.id() + " formed with wrong blocks");
                tierParameters(context, controller);
                modules(context, controller);
                sampleRecipe(context, controller, recipe);
                // a second run, started before the line is broken
                Rig.load(context, controller, recipe, true);
                Rig.runBatches(controller, 1);
                context.check(running(controller), definition.id() + " did not start the second run: " + Rig.describe(controller));
                Rig.set(context, broken, Blocks.AIR.defaultBlockState());
            })
            .waitUntil("the line to stop after a casing block was broken", 20,
                () -> !controller.formed() && controller.status() == MachineStatus.UNFORMED, () -> Rig.describe(controller))
            .run(() -> {
                context.check(controller.wrongBlocks().contains(broken), definition.id() + " does not report the broken block "
                    + broken.toShortString() + ": " + controller.wrongBlocks());
                int at = controller.wrongBlocks().indexOf(broken);
                context.check(Lang.block("food_machine_casing").equals(controller.wrongExpected().get(at)),
                    definition.id() + " expects " + controller.wrongExpected().get(at) + " at the broken block");
                progress[0] = progressOf(controller);
            })
            .idle(24)
            .run(() -> {
                context.check(progressOf(controller) == progress[0], definition.id() + " went on while unformed: progress "
                    + progress[0] + " -> " + progressOf(controller));
                Rig.checkProducts(context, controller, recipe, 1);
                Rig.set(context, broken, KitchenLines.CASING.get().defaultBlockState());
            })
            .waitUntil("the line to form again after the block was put back", 20, controller::formed,
                () -> "wrong " + controller.wrongBlocks() + " needs " + controller.missingPorts())
            .waitUntil("the second run to go on", 20,
                () -> progressOf(controller) > progress[0] || Rig.amountIn(controller, Rig.sureOutputs(recipe).get(0)) > perRun,
                () -> Rig.describe(controller))
            .run(() -> {
                Rig.runBatches(controller, Rig.batches(controller, recipe));
                Rig.checkProducts(context, controller, recipe, 2);
            })
            .start();
    }

    /** T2 parameters: speed ×2 and yield ×1.1 of the tier (machines/01 §1), 16,000 mB tanks (foods/05 §4.3). */
    private static void tierParameters(GameTestContext context, MultiblockControllerBlockEntity controller) {
        MachineDefinition definition = controller.definition();
        DeviceProfile profile = definition.profile();
        context.check(definition.tier() == Tier.T2 && profile.equals(DeviceProfile.standard(Tier.T2)),
            definition.id() + " runs as " + profile + ", not as the T2 standard");
        context.check(controller.tanks().size() == 0 || controller.tanks().capacity() == 16_000,
            definition.id() + " tanks hold " + controller.tanks().capacity() + " mB");
        context.check(controller.energy() != null && controller.energy().getEnergy() > 0, definition.id() + " has no energy");
    }

    /**
     * Module slots (X): as many as the layout has, one item each, only the line's own module; installing it adds the module's
     * capabilities, which open the UHT mode of M40.
     */
    private static void modules(GameTestContext context, MultiblockControllerBlockEntity controller) {
        MachineDefinition definition = controller.definition();
        Player player = context.mockPlayer();
        MachineMenu menu = new MachineMenu(0, player.getInventory(), controller);
        List<Slot> moduleSlots = new ArrayList<>();
        int start = definition.layout().start(SlotRole.MODULE);
        for (int i = 0; i < definition.layout().modules(); i++) {
            moduleSlots.add(menu.getSlot(start + i));
        }
        String own = MODULES.get(definition.id());
        context.check(moduleSlots.size() == (own == null ? 0 : 1), definition.id() + " has " + moduleSlots.size() + " module slots");
        if (own == null) {
            return;
        }
        Item module = PlatformTags.item(Rig.NS + ":" + own).orElseThrow();
        for (String other : MODULES.values()) {
            Item item = PlatformTags.item(Rig.NS + ":" + other).orElseThrow();
            boolean takes = moduleSlots.get(0).mayPlace(new ItemStack(item));
            context.check(takes == other.equals(own), definition.id() + (takes ? " takes " : " refuses ") + other);
        }
        context.check(!moduleSlots.get(0).mayPlace(new ItemStack(Items.IRON_INGOT)), definition.id() + " takes an iron ingot as a module");
        context.check(moduleSlots.get(0).getMaxStackSize() == 1, definition.id() + " module slot holds more than one");

        int slot = controller.inventory().slot(SlotRole.MODULE, 0);
        int uht = modeIndex(definition, "uht");
        if (uht >= 0) {
            controller.setMode(uht);
            Rig.runBatches(controller, 1);
            context.check(controller.lacking() != null, "UHT runs without the UHT section");
        }
        controller.inventory().set(slot, new ItemStack(module));
        context.check(controller.capabilities().keys().contains("temperature.high"), definition.id() + " module gives no high temperature");
        if (uht >= 0) {
            Rig.runBatches(controller, 1);
            context.check(controller.lacking() == null, "UHT still lacks " + controller.lacking() + " with the UHT section");
        }
        controller.inventory().set(slot, ItemStack.EMPTY);
        context.check(!controller.capabilities().keys().contains("temperature.high"), definition.id() + " keeps the high temperature without its module");
        if (uht >= 0) {
            Rig.runBatches(controller, 1);
            context.check(controller.lacking() != null, "UHT stays open after the UHT section was taken out");
            controller.setMode(0);
        }
    }

    private static int modeIndex(MachineDefinition definition, String id) {
        List<MachineMode> modes = definition.modes();
        for (int i = 0; i < modes.size(); i++) {
            if (modes.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * The sample recipe: done after exactly its T2 batches (half of the T1 ones, rounded up to whole batches), with the
     * recipe's amounts.
     */
    private static void sampleRecipe(GameTestContext context, MultiblockControllerBlockEntity controller, ProcessRecipe recipe) {
        String id = controller.definition().id();
        Rig.mode(context, controller, recipe);
        Rig.load(context, controller, recipe, true);
        int batches = Rig.batches(controller, recipe);
        int t1 = DeviceProfile.standard(Tier.T1).ticks(recipe) / 4;
        context.check(batches == (t1 + 1) / 2, id + " needs " + batches + " batches, T1 " + t1);
        Rig.runBatches(controller, batches - 1);
        context.check(Rig.amountIn(controller, Rig.sureOutputs(recipe).get(0)) == 0,
            id + " finished before its " + batches + " batches: " + Rig.describe(controller));
        Rig.runBatches(controller, 1);
        Rig.checkProducts(context, controller, recipe, 1);
    }

    private static boolean running(MultiblockControllerBlockEntity controller) {
        return controller.processor().current() != null && controller.processor().progressTicks() > 0;
    }

    private static long progressOf(MultiblockControllerBlockEntity controller) {
        return controller.processor().progressTicks();
    }

    /**
     * Builds the line with its front to {@code facing}, the controller in the middle of the test area's floor row: food
     * casing everywhere, one port per direction the line needs (machines/03 §3) on the top layer's casing.
     */
    static Line build(GameTestContext context, MachineDefinition definition, Direction facing) {
        StructurePattern pattern = definition.structure();
        // the controller on the pattern's layer 1 and front row: the bottom layer stands on the ground (y 0) and the rows
        // behind it go towards +z, inside the area for a facing of north
        BlockPos origin = context.pos(4, 1, 1);
        List<BlockPos> casings = new ArrayList<>();
        for (int y = 0; y < pattern.height(); y++) {
            for (int z = 0; z < pattern.depth(); z++) {
                for (int x = 0; x < pattern.width(); x++) {
                    if (pattern.cell(x, y, z) == '#') {
                        casings.add(pattern.position(origin, facing, x, y, z));
                    }
                }
            }
        }
        for (BlockPos pos : casings) {
            Rig.set(context, pos, KitchenLines.CASING.get().defaultBlockState());
        }
        List<String> needs = MultiblockControllerBlockEntity.portNeeds(definition);
        context.check(needs.size() < casings.size(), definition.id() + " needs more ports than it has casing");
        for (int i = 0; i < needs.size(); i++) {
            String need = needs.get(i);
            BlockPos pos = casings.remove(casings.size() - 1);
            ModMachines.Port port = need.startsWith("item") ? ModMachines.ITEM_PORT : need.startsWith("fluid") ? ModMachines.FLUID_PORT : ModMachines.ENERGY_PORT;
            Rig.set(context, pos, port.block().get().defaultBlockState());
            if (!(context.level().getBlockEntity(pos) instanceof PortBlockEntity entity)) {
                throw context.fail("no port entity at " + pos.toShortString());
            }
            entity.configure(need.endsWith("output") ? SideConfig.Mode.OUTPUT : SideConfig.Mode.INPUT, false);
        }
        if (!(Rig.place(context, definition, origin, facing) instanceof MultiblockControllerBlockEntity controller)) {
            throw context.fail(definition.id() + " is no multiblock controller");
        }
        controller.structureChanged();
        Rig.power(controller);
        return new Line(controller, casings);
    }
}

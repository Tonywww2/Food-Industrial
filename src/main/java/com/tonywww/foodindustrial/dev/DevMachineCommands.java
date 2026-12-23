package com.tonywww.foodindustrial.dev;

import com.tonywww.foodindustrial.core.ModInfo;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tonywww.foodindustrial.content.logistics.TankBlockEntity;
import com.tonywww.foodindustrial.content.machine.bio.ColonyLook;
import com.tonywww.foodindustrial.content.machine.bio.CultureBenchBlockEntity;
import com.tonywww.foodindustrial.core.gui.FIMenu;
import com.tonywww.foodindustrial.core.gui.ModMenus;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.purity.PurityScale;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.machine.MachinePerf;
import com.tonywww.foodindustrial.core.machine.block.MachineBlock;
import com.tonywww.foodindustrial.core.machine.component.RedstoneControl;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.MultiblockControllerBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.PortBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.ProcessingMachineBlockEntity;
import com.tonywww.foodindustrial.core.machine.tool.MachineTool;
import com.tonywww.foodindustrial.platform.PlatformCommands;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Development commands for the machine framework (I09): {@code /fidev machine <pos>} (state),
 * {@code /fidev machine <pos> energy <FE>}, {@code /fidev machine <pos> side <face> <item|fluid> <mode>},
 * {@code /fidev machine <pos> auto <in|out> <item|fluid> <on|off>}, {@code /fidev machine <pos> port <mode> <auto>}
 * and {@code /foodindustrial perf <start|stop|report>} (machines/02 §6.4 rule 15). Screens (I10):
 * {@code set gui <player>} opens the machine's or port's screen, {@code set action <player> <code> <a> <b>}
 * applies a menu action like the client would, {@code set carried <player> <item> <count>} puts a stack on
 * the cursor, {@code set tool <player> <wrench|redprint> <plain|shift>} uses a tool on the machine, {@code set use <player>} and
 * {@code set useair <player> [shift]} right-click with the held item on {@code <pos>} or in the air.
 */
final class DevMachineCommands {
    private DevMachineCommands() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("fidev").then(Commands.literal("machine")
            .then(Commands.argument("pos", BlockPosArgument.blockPos())
                .executes(DevMachineCommands::show)
                .then(Commands.literal("energy").then(Commands.argument("fe", PlatformCommands.integer(0, Integer.MAX_VALUE)).executes(DevMachineCommands::energy)))
                .then(Commands.literal("set").then(Commands.argument("args", PlatformCommands.text()).executes(DevMachineCommands::set))))));
        dispatcher.register(Commands.literal("fidev").then(Commands.literal("bench")
            .then(Commands.argument("running", PlatformCommands.integer(0, 4096))
                .then(Commands.argument("sleeping", PlatformCommands.integer(0, 4096)).executes(DevMachineCommands::bench)))));
        dispatcher.register(Commands.literal("fidev").then(Commands.literal("benchfill").executes(DevMachineCommands::benchFill)));
        dispatcher.register(Commands.literal("foodindustrial").then(Commands.literal("perf")
            .then(Commands.literal("start").executes(context -> {
                MachinePerf.start(context.getSource().getLevel().getGameTime());
                reply(context, "machine perf started");
                return 1;
            }))
            .then(Commands.literal("stop").executes(context -> {
                MachinePerf.stop();
                reply(context, "machine perf stopped");
                return 1;
            }))
            .then(Commands.literal("report").executes(context -> {
                for (String line : MachinePerf.report(context.getSource().getLevel().getGameTime())) {
                    reply(context, line);
                }
                return 1;
            }))));
    }

    private static BlockEntity at(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
        return context.getSource().getLevel().getBlockEntity(pos);
    }

    private static int show(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockEntity blockEntity = at(context);
        if (blockEntity instanceof TankBlockEntity tank) {
            StringBuilder line = new StringBuilder(tank.kind().id() + " own=" + describe(tank.fluid()) + " draining=" + tank.draining() + " column=");
            for (TankBlockEntity member : tank.column()) {
                line.append('[').append(member.getBlockPos().getY()).append(':').append(describe(member.fluid())).append(']');
            }
            reply(context, line.toString());
            return 1;
        }
        if (blockEntity instanceof PortBlockEntity port) {
            reply(context, "port " + port.kind() + " mode=" + port.mode() + " auto=" + port.autoOutput()
                + " controller=" + (port.controller() == null ? "none" : port.controller().getBlockPos().toShortString()));
            return 1;
        }
        if (!(blockEntity instanceof MachineBlockEntity machine)) {
            reply(context, "no machine here");
            return 0;
        }
        StringBuilder line = new StringBuilder(machine.definition().id() + " status=" + machine.status().id() + " facing=" + machine.facing()
            + " active=" + machine.getBlockState().getValue(MachineBlock.ACTIVE));
        if (machine instanceof ProcessingMachineBlockEntity processing) {
            var current = processing.processor().current();
            line.append(" recipe=").append(current == null ? "none" : current.id()).append(" progress=").append(processing.processor().progressTicks());
            if (processing.processor().missing() != null) {
                line.append(" missing=").append(processing.processor().missing());
            }
            if (processing.processor().runs() > 1) {
                line.append(" runs=").append(processing.processor().runs());
            }
            var job = processing.job();
            if (job != null && current == null) {
                line.append(" job=").append(job.item().getCount()).append("x").append(job.item().getItem()).append(" progress=").append(job.progress());
            }
        }
        if (machine.definition().airIntake()) {
            line.append(" air=").append(machine.airOpen());
        }
        line.append(" speed=").append(machine.speedPermille());
        if (machine instanceof CultureBenchBlockEntity bench) {
            line.append(" plate=").append(bench.stage()).append(" inoculable=").append(bench.canInoculate()).append(" colonies=").append(bench.colonies().size());
        }
        if (machine.lastBatchContaminated()) {
            line.append(" contaminated");
        }
        for (int i = 0; i < machine.inventory().count(SlotRole.CATALYST); i++) {
            if (machine.catalysts().used(i) > 0 || machine.catalystSaturated(i)) {
                line.append(" cat").append(i).append("=").append(machine.catalysts().used(i)).append(machine.catalystSaturated(i) ? "(saturated)" : "");
            }
        }
        if (machine instanceof MultiblockControllerBlockEntity controller) {
            line.append(" formed=").append(controller.formed()).append(" layers=").append(controller.layers()).append(" ports=").append(controller.ports().size())
                .append(" wrong=").append(controller.wrongBlocks().size());
            if (!controller.missingPorts().isEmpty()) {
                line.append(" needs=").append(controller.missingPorts());
            }
        }
        if (machine.energy() != null) {
            line.append(" energy=").append(machine.energy().getEnergy());
        }
        if (machine.definition().power() == PowerKind.MANUAL) {
            line.append(" manual=").append(machine.manualPower());
        }
        if (machine.lacking() != null) {
            line.append(" lacking=").append(machine.lacking());
        }
        if (machine.definition().climate() != null) {
            line.append(" warm=").append(machine.warm()).append(" humid=").append(machine.humid());
        }
        line.append(" caps=").append(machine.capabilities().keys());
        if (machine.heat() != null) {
            line.append(" burn=").append(machine.heat().burnLeft()).append('/').append(machine.heat().burnTotal());
        }
        reply(context, line.toString());
        StringBuilder config = new StringBuilder("  config default=" + machine.hasDefaultConfig() + " redstone=" + machine.redstone().id()
            + " mode=" + machine.modeIndex() + " sides=");
        for (SideConfig.Face face : SideConfig.Face.values()) {
            config.append(face.name().charAt(0)).append(':').append(machine.sides().items(face).ordinal()).append(machine.sides().fluids(face).ordinal())
                .append(machine.sides().itemScope(face).ordinal()).append(' ');
        }
        config.append("auto=").append(machine.sides().autoInputItems() ? "i" : "-").append(machine.sides().autoInputFluids() ? "I" : "-")
            .append(machine.sides().autoOutputItems() ? "o" : "-").append(machine.sides().autoOutputFluids() ? "O" : "-");
        reply(context, config.toString());
        for (int slot = 0; slot < machine.inventory().size(); slot++) {
            if (!machine.inventory().lock(slot).isEmpty()) {
                reply(context, "  lock " + slot + ": " + PlatformTags.itemId(machine.inventory().lock(slot).getItem()));
            }
        }
        for (int tank = 0; tank < machine.tanks().size(); tank++) {
            if (!machine.tanks().lock(tank).isEmpty()) {
                reply(context, "  tank lock " + tank + ": " + PlatformTags.fluidId(machine.tanks().lock(tank).fluid()));
            }
        }
        for (int slot = 0; slot < machine.inventory().size(); slot++) {
            ItemStack stack = machine.inventory().get(slot);
            if (!stack.isEmpty()) {
                int b = Purity.get(stack);
                reply(context, "  " + machine.inventory().role(slot) + " " + slot + ": " + stack.getCount() + " " + PlatformTags.itemId(stack.getItem())
                    + (b == Purity.NONE ? "" : " " + PurityScale.format(b) + "%"));
            }
        }
        for (int tank = 0; tank < machine.tanks().size(); tank++) {
            FluidAmount fluid = machine.tanks().get(tank);
            if (!fluid.isEmpty()) {
                reply(context, "  tank " + tank + " " + machine.tanks().role(tank) + ": " + fluid.amount() + " mB " + PlatformTags.fluidId(fluid.fluid())
                    + (fluid.hasPurity() ? " " + PurityScale.format(fluid.purity()) + "%" : ""));
            }
        }
        return 1;
    }

    private static int energy(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (at(context) instanceof MachineBlockEntity machine && machine.energy() != null) {
            machine.energy().setEnergy(IntegerArgumentType.getInteger(context, "fe"));
            reply(context, "energy " + machine.energy().getEnergy());
            return 1;
        }
        reply(context, "no FE machine here");
        return 0;
    }

    // ---- benchmark world (I27, machines/02 §6.4 rule 15) ----

    private static final List<BlockPos> BENCH_RUNNING = new ArrayList<>();

    /**
     * {@code /fidev bench <running> <sleeping>}: crushers (M11) in rows of 32 east and south of the
     * caller, one block apart: the first {@code running} get 64 gypsum ore and full energy and run, the
     * rest stay empty and sleep. A stone floor goes under each row.
     */
    private static int bench(CommandContext<CommandSourceStack> context) {
        int running = IntegerArgumentType.getInteger(context, "running");
        int sleeping = IntegerArgumentType.getInteger(context, "sleeping");
        net.minecraft.server.level.ServerLevel level = context.getSource().getLevel();
        BlockPos origin = BlockPos.containing(context.getSource().getPosition()).offset(2, 0, 2);
        net.minecraft.world.level.block.Block crusher = PlatformTags.block(ModInfo.MOD_ID + ":crusher").orElseThrow();
        net.minecraft.world.level.block.Block floor = net.minecraft.world.level.block.Blocks.STONE;
        BENCH_RUNNING.clear();
        int total = running + sleeping;
        for (int i = 0; i < total; i++) {
            BlockPos pos = origin.offset((i % 32) * 2, 0, (i / 32) * 2);
            level.setBlock(pos.below(), floor.defaultBlockState(), 2);
            level.setBlock(pos, crusher.defaultBlockState(), 3);
            if (i < running) {
                BENCH_RUNNING.add(pos.immutable());
            }
        }
        int filled = fill(level);
        reply(context, "bench: " + total + " crushers from " + origin.toShortString() + ", " + filled + " running");
        return total;
    }

    /** {@code /fidev benchfill}: refills the running bench machines (ore and energy). */
    private static int benchFill(CommandContext<CommandSourceStack> context) {
        int filled = fill(context.getSource().getLevel());
        reply(context, "bench: refilled " + filled);
        return filled;
    }

    private static int fill(net.minecraft.server.level.ServerLevel level) {
        int filled = 0;
        net.minecraft.world.item.Item ore = PlatformTags.item(ModInfo.MOD_ID + ":gypsum_ore").orElseThrow();
        for (BlockPos pos : BENCH_RUNNING) {
            if (level.getBlockEntity(pos) instanceof MachineBlockEntity machine) {
                machine.inventory().set(0, new ItemStack(ore, 64));
                for (int slot = 1; slot < machine.inventory().size(); slot++) {
                    machine.inventory().set(slot, ItemStack.EMPTY);
                }
                if (machine.energy() != null) {
                    machine.energy().setEnergy(Integer.MAX_VALUE);
                }
                machine.wake();
                filled++;
            }
        }
        return filled;
    }

    /** {@code side <face> <item|fluid> <off|input|output|both>}, {@code auto <in|out> <item|fluid> <on|off>}, {@code port <mode> <on|off>}, {@code redstone <mode>}. */
    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String[] args = StringArgumentType.getString(context, "args").trim().split("\\s+");
        BlockEntity blockEntity = at(context);
        if (args[0].equals("gui") || args[0].equals("action") || args[0].equals("carried") || args[0].equals("tool") || args[0].equals("use") || args[0].equals("useair")) {
            return screen(context, blockEntity, args);
        }
        if (args[0].equals("port") && blockEntity instanceof PortBlockEntity port) {
            port.configure(SideConfig.Mode.valueOf(args[1].toUpperCase()), args.length > 2 && args[2].equals("on"));
            reply(context, "port " + port.mode() + " auto=" + port.autoOutput());
            return 1;
        }
        if (!(blockEntity instanceof MachineBlockEntity machine)) {
            reply(context, "no machine here");
            return 0;
        }
        switch (args[0]) {
            case "side" -> {
                SideConfig.Face face = SideConfig.Face.valueOf(args[1].toUpperCase());
                SideConfig.Mode mode = SideConfig.Mode.valueOf(args[3].toUpperCase());
                if (args[2].equals("fluid")) {
                    machine.sides().setFluids(face, mode);
                } else {
                    machine.sides().setItems(face, mode);
                }
            }
            case "auto" -> machine.sides().setAuto(args[1].equals("in"), args[2].equals("fluid"), args[3].equals("on"));
            case "redstone" -> machine.setRedstone(RedstoneControl.valueOf(args[1].toUpperCase()));
            case "item" -> {
                ItemStack stack = new ItemStack(PlatformTags.item(args[2]).orElseThrow(), Integer.parseInt(args[3]));
                if (args.length > 4) {
                    stack = Purity.with(stack, PurityScale.ofPercent(Double.parseDouble(args[4])));
                }
                machine.inventory().set(Integer.parseInt(args[1]), stack);
                reply(context, "slot " + args[1] + " set");
                return 1;
            }
            case "fluid" -> {
                FluidAmount fluid = FluidAmount.of(PlatformTags.fluid(args[2]).orElseThrow(), Integer.parseInt(args[3]));
                if (args.length > 4) {
                    fluid = Purity.with(fluid, PurityScale.ofPercent(Double.parseDouble(args[4])));
                }
                machine.tanks().set(Integer.parseInt(args[1]), fluid);
                reply(context, "tank " + args[1] + " set");
                return 1;
            }
            case "mode" -> machine.setMode(Integer.parseInt(args[1]));
            case "run" -> {
                // run <batches>: that many 4-tick batches at once
                machine.runBatches(Integer.parseInt(args[1]));
                reply(context, "ran " + args[1] + " batches, status " + machine.status().id());
                return 1;
            }
            case "culture" -> {
                // culture <inoculate|identify|pick|discard> [colony]: a button of the M30 window
                if (!(machine instanceof CultureBenchBlockEntity bench)) {
                    reply(context, "not a culture bench");
                    return 0;
                }
                int action = List.of("inoculate", "identify", "pick", "discard").indexOf(args[1]);
                bench.action(action, args.length > 2 ? Integer.parseInt(args[2]) : -1);
                StringBuilder plate = new StringBuilder("plate " + bench.stage() + " identified=" + bench.identified() + " colonies:");
                for (ItemStack colony : bench.colonies()) {
                    int b = Purity.get(colony);
                    plate.append(' ').append(PlatformTags.itemId(colony.getItem())).append(b == Purity.NONE ? "" : "@" + PurityScale.format(b) + "%")
                        .append("/look").append(ColonyLook.of(colony.getItem()));
                }
                reply(context, plate.toString());
                return 1;
            }
            case "crank" -> {
                reply(context, "crank " + machine.crank() + " -> " + machine.manualPower());
                return 1;
            }
            case "recipes" -> {
                // the recipes this machine's device entry can run
                List<String> ids = new ArrayList<>();
                for (RecipeIndex.Entry entry : RecipeIndex.get(machine.getLevel()).all()) {
                    if (entry.runsOn(machine.definition().spec())) {
                        ids.add(entry.id());
                    }
                }
                reply(context, machine.definition().id() + " runs " + ids.size() + ": " + String.join(" ", ids));
                return 1;
            }
            default -> {
                reply(context, "unknown setting " + args[0]);
                return 0;
            }
        }
        machine.sidesChanged();
        reply(context, "ok");
        return 1;
    }

    private static int screen(CommandContext<CommandSourceStack> context, BlockEntity blockEntity, String[] args) throws CommandSyntaxException {
        net.minecraft.server.level.ServerPlayer player = context.getSource().getServer().getPlayerList().getPlayerByName(args[1]);
        if (player == null) {
            reply(context, "no player " + args[1]);
            return 0;
        }
        switch (args[0]) {
            case "gui" -> {
                if (blockEntity instanceof MachineBlockEntity machine) {
                    ModMenus.open(player, machine);
                } else if (blockEntity instanceof PortBlockEntity port) {
                    ModMenus.open(player, port);
                }
            }
            case "action" -> {
                if (player.containerMenu instanceof FIMenu menu) {
                    menu.runAction(player, Integer.parseInt(args[2]), Integer.parseInt(args[3]), Integer.parseInt(args[4]));
                    menu.broadcastChanges();
                } else {
                    reply(context, "no machine screen open");
                    return 0;
                }
            }
            case "carried" -> player.containerMenu.setCarried(args[2].equals("empty") ? ItemStack.EMPTY
                : new ItemStack(PlatformTags.item(args[2]).orElseThrow(), Integer.parseInt(args[3])));
            case "use" -> {
                // a right click with the main hand item on the top face of <pos>, as the server handles it
                BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
                net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                    net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), net.minecraft.core.Direction.UP, pos, false);
                player.setShiftKeyDown(args.length > 2 && args[2].equals("shift"));
                reply(context, "use " + player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(),
                    net.minecraft.world.InteractionHand.MAIN_HAND, hit));
                player.setShiftKeyDown(false);
            }
            case "useair" -> {
                // a right click in the air with the main hand item, sneaking when "shift" is given
                player.setShiftKeyDown(args.length > 2 && args[2].equals("shift"));
                reply(context, "use " + player.gameMode.useItem(player, player.level(), player.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND));
                player.setShiftKeyDown(false);
            }
            case "tool" -> {
                if (!(blockEntity instanceof MachineBlockEntity machine)) {
                    reply(context, "no machine here");
                    return 0;
                }
                ItemStack held = player.getMainHandItem();
                if (!(held.getItem() instanceof MachineTool tool)) {
                    reply(context, "hold a machine tool");
                    return 0;
                }
                reply(context, "tool " + tool.useOnMachine(player.level(), machine, player, held, args.length > 3 && args[3].equals("shift")));
            }
            default -> {
            }
        }
        reply(context, "ok " + args[0]);
        return 1;
    }

    private static String describe(FluidAmount fluid) {
        return fluid.isEmpty() ? "empty" : fluid.amount() + " " + PlatformTags.fluidId(fluid.fluid())
            + (fluid.hasPurity() ? " " + PurityScale.format(fluid.purity()) + "%" : "");
    }

    private static void reply(CommandContext<CommandSourceStack> context, String text) {
        context.getSource().sendSuccess(() -> Component.literal(text), false);
    }
}

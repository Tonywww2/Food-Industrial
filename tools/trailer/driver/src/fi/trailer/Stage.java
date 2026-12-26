package fi.trailer;

import net.minecraft.server.level.ServerPlayer;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import com.tonywww.foodindustrial.platform.network.PlatformNetwork;
import com.tonywww.foodindustrial.core.machine.display.client.ImmersiveDisplay;
import com.tonywww.foodindustrial.core.machine.display.MachineDisplay;
import com.tonywww.foodindustrial.api.purity.PurityAPI;
import com.tonywww.foodindustrial.api.purity.PurityGrade;
import com.tonywww.foodindustrial.core.machine.ModMachines;
import com.tonywww.foodindustrial.core.machine.component.MachineInventory;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.definition.StructurePattern;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.MultiblockControllerBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.PortBlockEntity;
import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.purity.PlatformIngredients;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Places Food Industrial machines, whole multiblocks included, and keeps them supplied so that they really run. Server thread. */
final class Stage {
    private record Running(BlockPos pos, String recipe) {
    }

    private static final List<Running> RUNNING = new ArrayList<>();
    private static final List<BlockPos> POWERED = new ArrayList<>();
    private static int turn;
    private static Method capture;
    private static PlatformNetwork.Channel<MachineDisplay.Reply> reply;

    private Stage() {
    }

    private static BlockState block(String id) {
        return ((Block) BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("foodindustrial", id))).m_49966_();
    }

    /** Builds {@code id} with its front to {@code facing}; ports go to the top layer from the back. */
    static String build(ServerLevel level, String id, BlockPos origin, Direction facing) {
        MachineDefinition definition = MachineDefinition.byId(id);
        StructurePattern pattern = definition.structure();
        if (pattern != null) {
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
            BlockState wall = pattern.member('#').blocks().get(0).get().m_49966_();
            casings.forEach(pos -> level.m_7731_(pos, wall, 3));
            // the top layer's back row and the ones before it, seen only from above
            int top = casings.size() - pattern.width() * pattern.depth();
            int n = 0;
            for (String need : MultiblockControllerBlockEntity.portNeeds(definition)) {
                BlockPos pos = casings.get(top + n++);
                ModMachines.Port port = need.startsWith("item") ? ModMachines.ITEM_PORT : need.startsWith("fluid") ? ModMachines.FLUID_PORT : ModMachines.ENERGY_PORT;
                level.m_7731_(pos, port.block().get().m_49966_(), 3);
                ((PortBlockEntity) level.m_7702_(pos)).configure(need.endsWith("output") ? SideConfig.Mode.OUTPUT : SideConfig.Mode.INPUT, false);
            }
            if (definition.airIntake()) {
                level.m_7731_(casings.get(top + n), block("air_intake"), 3);
            }
        }
        level.m_7731_(origin, (BlockState) block(id).m_61124_(BlockStateProperties.f_61374_, facing), 3);
        if (level.m_7702_(origin) instanceof MultiblockControllerBlockEntity controller) {
            controller.structureChanged();
        }
        return "built " + id;
    }

    static String supply(ServerLevel level, BlockPos pos, String recipe) {
        ProcessRecipe r = recipe(level, recipe);
        MachineBlockEntity machine = (MachineBlockEntity) level.m_7702_(pos);
        if (r.mode().isPresent()) {
            List<MachineMode> modes = machine.definition().modes();
            for (int i = 0; i < modes.size(); i++) {
                if (modes.get(i).id().equals(r.mode().get())) {
                    machine.setMode(i);
                }
            }
        }
        RUNNING.removeIf(running -> running.pos().equals(pos));
        RUNNING.add(new Running(pos, recipe));
        return "supplying " + machine.definition().id();
    }

    private static ProcessRecipe recipe(ServerLevel level, String path) {
        RecipeIndex.Entry entry = RecipeIndex.get(level).byId("foodindustrial:" + path);
        if (entry == null) {
            throw new IllegalArgumentException("no recipe " + path);
        }
        return entry.recipe();
    }

    static void clear() {
        RUNNING.clear();
        POWERED.clear();
    }

    /** Keeps a machine without a recipe (the seawater pump) in power and its tank from filling up. */
    static String power(ServerLevel level, BlockPos pos) {
        MachineBlockEntity machine = (MachineBlockEntity) level.m_7702_(pos);
        POWERED.add(pos);
        return "powering " + machine.definition().id();
    }

    /** Tops up inputs, energy and catalysts and empties full outputs. */
    static void tick(ServerLevel level) {
        for (BlockPos pos : POWERED) {
            if (level.m_7702_(pos) instanceof MachineBlockEntity machine) {
                machine.energy().setEnergy(machine.energy().getCapacity());
                for (int i = machine.tanks().inputs(); i < machine.tanks().size(); i++) {
                    if (machine.tanks().get(i).amount() > 2500) {
                        machine.tanks().set(i, machine.tanks().get(i).withAmount(500));
                    }
                }
            }
        }
        if (++turn % 2 == 0) {
            tell(level);
        }
        for (Running running : RUNNING) {
            if (!(level.m_7702_(running.pos()) instanceof MachineBlockEntity machine)) {
                continue;
            }
            ProcessRecipe recipe = recipe(level, running.recipe());
            MachineInventory slots = machine.inventory();
            int item = 0;
            int tank = 0;
            for (ProcessInput input : recipe.inputs()) {
                if (input instanceof ProcessInput.ItemInput in) {
                    int slot = slots.slot(SlotRole.INPUT, item++);
                    if (slots.get(slot).m_41613_() < in.count() * 2) {
                        slots.set(slot, in.displayStacks().get(0).m_255036_(Math.min(64, in.count() * 12)));
                    }
                } else if (input instanceof ProcessInput.FluidInput in) {
                    if (machine.tanks().get(tank).amount() < 6000) {
                        machine.tanks().set(tank, in.fluid().displayFluids().get(0).withAmount(12000));
                    }
                    tank++;
                }
            }
            int c = 0;
            for (Catalyst catalyst : recipe.catalysts()) {
                int slot = slots.slot(SlotRole.CATALYST, c++);
                if (slots.get(slot).m_41619_()) {
                    slots.set(slot, PlatformIngredients.displayStacks(catalyst.ingredient()).get(0).m_255036_(1));
                }
            }
            for (int i = 0; i < slots.count(SlotRole.OUTPUT); i++) {
                int slot = slots.slot(SlotRole.OUTPUT, i);
                // products leave before the slot is full, as if something took them away
                if (slots.get(slot).m_41613_() >= Math.max(2, Math.min(24, slots.get(slot).m_41741_() / 2))) {
                    slots.set(slot, slots.get(slot).m_41613_() > 4 ? slots.get(slot).m_255036_(2) : ItemStack.f_41583_);
                }
            }
            for (int i = machine.tanks().inputs(); i < machine.tanks().size(); i++) {
                int capacity = machine.tanks().capacity();
                if (machine.tanks().get(i).amount() > capacity * 3 / 4) {
                    machine.tanks().set(i, machine.tanks().get(i).withAmount(capacity / 4));
                }
            }
            if (machine.energy() != null) {
                machine.energy().setEnergy(machine.energy().getCapacity());
            }
        }
    }

    /**
     * Tells the client about every supplied machine, on screen or not: the replay is seen from other places than the
     * player's, and a replay cannot ask.
     */
    private static void tell(ServerLevel level) {
        if (RUNNING.isEmpty() || !ImmersiveDisplay.enabled()) {
            return;
        }
        try {
            if (capture == null) {
                capture = MachineDisplay.class.getDeclaredMethod("capture", MachineBlockEntity.class, int.class, boolean.class);
                capture.setAccessible(true);
                Field field = MachineDisplay.class.getDeclaredField("REPLY");
                field.setAccessible(true);
                reply = (PlatformNetwork.Channel<MachineDisplay.Reply>) field.get(null);
            }
            List<MachineDisplay.Update> updates = new ArrayList<>();
            for (Running running : RUNNING) {
                if (level.m_46749_(running.pos()) && level.m_7702_(running.pos()) instanceof MachineBlockEntity machine) {
                    updates.add((MachineDisplay.Update) capture.invoke(null, machine, 0, false));
                }
            }
            for (ServerPlayer player : level.m_6907_()) {
                for (int i = 0; i < updates.size(); i += 16) {
                    PlatformNetwork.sendToPlayer(player, reply, new MachineDisplay.Reply(List.copyOf(updates.subList(i, Math.min(updates.size(), i + 16)))));
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static String status(ServerLevel level) {
        StringBuilder text = new StringBuilder();
        for (BlockPos pos : POWERED) {
            text.append(((MachineBlockEntity) level.m_7702_(pos)).definition().id()).append('=').append(((MachineBlockEntity) level.m_7702_(pos)).status()).append("; ");
        }
        for (Running running : RUNNING) {
            MachineBlockEntity machine = (MachineBlockEntity) level.m_7702_(running.pos());
            text.append(machine.definition().id()).append('=').append(machine.status()).append(machine.lacking() == null ? "" : "(" + machine.lacking() + ")");
            if (machine instanceof MultiblockControllerBlockEntity controller && !controller.formed()) {
                text.append(" wrong ").append(controller.wrongBlocks()).append(" needs ").append(controller.missingPorts());
            }
            text.append("; ");
        }
        return text.toString();
    }

    /** {@code semi:<product>|<stage>} or an item id (this mod's without a namespace), then {@code @<purity grade>}, with a quality code. */
    static ItemStack stack(String text, int count, int quality) {
        String id = text.split("@")[0];
        ItemStack stack = id.startsWith("semi:") ? FoodStacks.semiFinished(id.substring(5), count)
            : new ItemStack(BuiltInRegistries.f_257033_.m_7745_(id.contains(":") ? new ResourceLocation(id) : new ResourceLocation("foodindustrial", id)), count);
        if (stack.m_41619_() && count > 0) {
            throw new IllegalArgumentException("no item " + id);
        }
        if (text.contains("@")) {
            stack = PurityAPI.withPurity(stack, PurityGrade.byId(text.split("@")[1]));
        }
        return quality > 0 ? FoodStacks.withQuality(stack, quality) : stack;
    }

    static String inspect(ServerLevel level, BlockPos pos) {
        MachineBlockEntity machine = (MachineBlockEntity) level.m_7702_(pos);
        StringBuilder text = new StringBuilder(machine.definition().id() + " " + machine.status());
        for (int i = 0; i < machine.inventory().size(); i++) {
            ItemStack stack = machine.inventory().get(i);
            if (!stack.m_41619_()) {
                text.append("; ").append(machine.inventory().role(i)).append(' ').append(i).append(' ').append(stack).append(' ')
                    .append(FoodStacks.semiFinishedKey(stack)).append(" quality ").append(FoodStacks.quality(stack));
            }
        }
        return text.toString();
    }

    static void slot(ServerLevel level, BlockPos pos, SlotRole role, int index, ItemStack stack) {
        MachineInventory slots = ((MachineBlockEntity) level.m_7702_(pos)).inventory();
        slots.set(slots.slot(role, index), stack);
    }
}

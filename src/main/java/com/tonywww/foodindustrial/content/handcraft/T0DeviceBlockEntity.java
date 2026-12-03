package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.machine.entity.FIBlockEntity;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import com.tonywww.foodindustrial.platform.machine.PlatformEntityBlock.UseResult;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.Environment;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A placed T0 device (additives/07 §操作与实现规格, 2026-11-10): contents that change in place, one
 * {@link InPlaceProcess} per unit. Passive devices run one batch every 20 ticks at a phase spread by
 * position (machines/02 §6.1 rule 3); the pots advance one step per stir. No screen and no automation,
 * except that the leaching barrel drains its liquor into the block below.
 * <p>
 * The entity holds the contents and the units, what the device offers (capabilities), the readouts and the ticker;
 * {@link DeviceInteraction} handles right clicks, {@link DeviceProcessing} runs the passive batches and
 * {@link DevicePersistence} saves and loads.
 */
public class T0DeviceBlockEntity extends FIBlockEntity {
    /** Largest group of joined salt pans. */
    private static final int MAX_PANS = 64;

    final T0Kind kind;
    final DeviceContents contents;
    final InPlaceProcess[] units;
    private final int phase;
    private boolean pendingSync;
    private final DeviceInteraction interaction = new DeviceInteraction(this);
    final DeviceProcessing processing = new DeviceProcessing(this);
    private final DevicePersistence persistence = new DevicePersistence(this);

    public T0DeviceBlockEntity(BlockEntityType<?> type, T0Kind kind, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.kind = kind;
        this.contents = kind.newContents();
        InPlaceProcess.Unit[] layout = kind.units();
        this.units = new InPlaceProcess[layout.length];
        for (int i = 0; i < layout.length; i++) {
            units[i] = new InPlaceProcess(layout[i]);
        }
        this.phase = Math.floorMod((int) (pos.asLong() ^ (pos.asLong() >>> 32)), T0Kind.BATCH);
    }

    public T0Kind kind() {
        return kind;
    }

    public DeviceContents contents() {
        return contents;
    }

    // ---- capabilities ----

    /** What the device offers right now: its state, and for passive devices the environment. */
    public Capabilities capabilities() {
        return switch (kind) {
            case CLAY_POT, IRON_POT -> heated() ? kind.ownCapabilities() : Capabilities.NONE;
            case CROCK -> {
                Capabilities environment = Environment.at(level, worldPosition);
                Capabilities crock = Capabilities.of(sealed() ? "atmosphere.airtight" : "atmosphere.air", "method.settling")
                    .with(CROCK_MODES).with(environment);
                // R28 chilling (I41, foods/07 §4): in a cold biome, or next to ice
                yield cold(environment) || besideIce() ? crock.with(COOLING) : crock;
            }
            case DRYING_RACK -> {
                Capabilities environment = Environment.at(level, worldPosition);
                Capabilities rack = kind.ownCapabilities().with(environment);
                // R28 freezing (I41): out in the open in a cold biome
                yield cold(environment) && environment.keys().contains("environment.open_sky") ? rack.with(FREEZING) : rack;
            }
            default -> kind.ownCapabilities().with(Environment.at(level, worldPosition));
        };
    }

    private static final Capabilities CROCK_MODES = T0Kind.crockModes();
    private static final Capabilities COOLING = Capabilities.of("temperature.cooling");
    private static final Capabilities FREEZING = T0Kind.rackFreezing();

    private static boolean cold(Capabilities environment) {
        return environment.keys().contains("environment.cold_biome");
    }

    /** Ice, packed ice or blue ice on one of the six sides (the crock's R28 chilling). */
    private boolean besideIce() {
        if (level == null) {
            return false;
        }
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
            net.minecraft.world.level.block.state.BlockState state = level.getBlockState(worldPosition.relative(side));
            if (state.is(net.minecraft.world.level.block.Blocks.ICE) || state.is(net.minecraft.world.level.block.Blocks.PACKED_ICE)
                || state.is(net.minecraft.world.level.block.Blocks.BLUE_ICE)) {
                return true;
            }
        }
        return false;
    }

    /** Whether a lit heat source sits right below (the pots). */
    public boolean heated() {
        return level != null && Handcraft.isHeatSource(level.getBlockState(worldPosition.below()));
    }

    public boolean sealed() {
        BlockState state = getBlockState();
        return state.hasProperty(T0DeviceBlock.SEALED) && state.getValue(T0DeviceBlock.SEALED);
    }

    // ---- ticking ----

    @Override
    public void serverTick() {
        if (pendingSync) {
            pendingSync = false;
            syncToClient();
        }
        if (kind.manual() || (level.getGameTime() + phase) % T0Kind.BATCH != 0 || contents.isEmpty()) {
            return;
        }
        runBatch(T0Kind.BATCH);
    }

    /** One batch of a passive device covering {@code delta} ticks; development commands pass more to skip time. */
    public void runBatch(int delta) {
        processing.runBatch(delta);
    }

    /** The contents changed: reported now, and sent to the client on the next tick. */
    void contentsChanged() {
        markDirty();
        flushDirty();
        pendingSync = true;
    }

    /** Reports collected changes now (for the parts, which cannot call the protected {@code flushDirty}). */
    void flush() {
        flushDirty();
    }

    // ---- interaction (DeviceInteraction) ----

    /** A right click on the block with {@code held} in the main hand. */
    public UseResult use(Player player, InteractionHand hand, ItemStack held, BlockHitResult hit) {
        return interaction.use(player, hand, held, hit);
    }

    /** Salt pans joined to this one through horizontal neighbours (this one first). */
    public List<T0DeviceBlockEntity> group() {
        List<T0DeviceBlockEntity> group = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(worldPosition);
        seen.add(worldPosition);
        while (!open.isEmpty() && group.size() < MAX_PANS) {
            BlockPos pos = open.poll();
            if (!(level.getBlockEntity(pos) instanceof T0DeviceBlockEntity pan) || pan.kind != T0Kind.SALT_PAN) {
                continue;
            }
            group.add(pan);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next)) {
                    open.add(next);
                }
            }
        }
        return group;
    }

    /** Contents, progress and missing conditions for the action bar. */
    public Component describe() {
        MutableComponent line = Component.empty();
        boolean any = false;
        for (int i = 0; i < contents.itemSlots(); i++) {
            ItemStack stack = contents.item(i);
            if (!stack.isEmpty()) {
                line.append(any ? Component.literal("  ") : Component.empty()).append(stack.getHoverName()).append(" ×" + stack.getCount());
                any = true;
            }
        }
        for (int i = 0; i < contents.tankCount(); i++) {
            FluidAmount fluid = contents.tank(i);
            if (!fluid.isEmpty()) {
                line.append(any ? Component.literal("  ") : Component.empty()).append(PlatformFluids.displayName(fluid))
                    .append(" " + fluid.amount() + " mB");
                any = true;
            }
        }
        for (int i = 0; i < contents.catalystSlots(); i++) {
            ItemStack stack = contents.catalyst(i);
            if (!stack.isEmpty()) {
                line.append(any ? Component.literal("  ") : Component.empty()).append(stack.getHoverName()).append(" ×" + stack.getCount());
                any = true;
            }
        }
        if (!any) {
            line.append(Component.translatable(GuiText.key("tank", "empty")));
        }
        if (kind == T0Kind.CROCK) {
            line.append("  ").append(Component.translatable(GuiText.key("manual", sealed() ? "sealed" : "open")));
        }
        Capabilities current = capabilities();
        for (InPlaceProcess unit : units) {
            RecipeIndex.Entry next = unit.preview(level, kind.spec(), contents, current);
            long progress = next != null && next == unit.current() ? unit.progress() : 0;
            if (next != null && kind.manual()) {
                line.append("  ").append(Component.translatable(GuiText.key("manual", "stir"), progress, next.recipe().manualActions()));
            } else if (next != null) {
                long goal = InPlaceProcess.goalTicks(next, current);
                line.append("  ").append(Component.translatable(GuiText.key("manual", "progress"), Math.min(99, progress * 100 / goal)));
            } else if (unit.missing() != null && !unit.missing().isEmpty()) {
                line.append("  ").append(Component.translatable(GuiText.key("manual", "missing"), Handcraft.conditionNames(unit.missing())));
            }
        }
        return line;
    }

    /**
     * What one unit is doing (server side, for overlays such as Jade): a stirred pot counts stirs against
     * {@code goal} actions, a passive unit running ticks against {@code goal} ticks; {@code goal} is 0
     * when nothing runs, and {@code missing} lists the conditions a recipe for the contents lacks.
     */
    public record UnitState(boolean manual, long progress, long goal, Set<String> missing) {
    }

    /** The state of every unit, as {@link #describe} reads it. */
    public List<UnitState> unitStates() {
        Capabilities current = capabilities();
        List<UnitState> states = new ArrayList<>(units.length);
        for (InPlaceProcess unit : units) {
            RecipeIndex.Entry next = unit.preview(level, kind.spec(), contents, current);
            long progress = next != null && next == unit.current() ? unit.progress() : 0;
            if (next != null && kind.manual()) {
                states.add(new UnitState(true, progress, next.recipe().manualActions(), Set.of()));
            } else if (next != null) {
                states.add(new UnitState(false, progress, InPlaceProcess.goalTicks(next, current), Set.of()));
            } else {
                Set<String> missing = unit.missing();
                states.add(new UnitState(kind.manual(), 0, 0, missing == null ? Set.of() : Set.copyOf(missing)));
            }
        }
        return states;
    }

    /** Everything the device holds, dropped when it is broken. */
    List<ItemStack> dropContents() {
        List<ItemStack> drops = new ArrayList<>();
        for (int i = 0; i < contents.itemSlots(); i++) {
            if (!contents.item(i).isEmpty()) {
                drops.add(contents.item(i).copy());
            }
        }
        for (int i = 0; i < contents.catalystSlots(); i++) {
            if (!contents.catalyst(i).isEmpty()) {
                drops.add(contents.catalyst(i).copy());
            }
        }
        return drops;
    }

    /** Outputs of the recipe running on unit {@code index}, for the client view; empty when idle. */
    @Nullable
    public ProcessOutput runningOutput(int index) {
        RecipeIndex.Entry entry = units[index].current();
        return entry == null ? null : entry.recipe().outputs().get(0);
    }

    // ---- persistence and client data ----

    @Override
    protected void saveData(DataWriter out) {
        persistence.save(out);
    }

    @Override
    protected void loadData(DataReader in) {
        persistence.load(in);
    }

    @Override
    protected void saveSyncData(DataWriter out) {
        persistence.saveSync(out);
    }

    @Override
    protected void loadSyncData(DataReader in) {
        persistence.loadSync(in);
    }
}

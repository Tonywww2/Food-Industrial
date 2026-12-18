package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;
import com.tonywww.foodindustrial.core.storage.EnergyStore;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.storage.FluidTanks;
import com.tonywww.foodindustrial.core.storage.ItemSlots;
import com.tonywww.foodindustrial.core.storage.StorageHost;
import com.tonywww.foodindustrial.core.machine.block.MachineBlock;
import com.tonywww.foodindustrial.core.machine.component.CatalystCounters;
import com.tonywww.foodindustrial.core.machine.component.EnergyBuffer;
import com.tonywww.foodindustrial.core.machine.component.HeatSource;
import com.tonywww.foodindustrial.core.machine.component.MachineInventory;
import com.tonywww.foodindustrial.core.machine.component.RedstoneControl;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.TankSet;
import com.tonywww.foodindustrial.core.machine.component.UpgradeSet;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.machine.definition.Climate;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * A machine (machines/02 §4–6): owns the components, runs a batch every 4 ticks on its type's phase,
 * sleeps when there is nothing to do and wakes on events, exposes its slots per face and moves items
 * and fluids in and out automatically with back-off.
 * <p>
 * The entity assembles the parts and delegates to them. The storage components are its fields (inventory, tanks,
 * energy or heat, sides, upgrades, catalyst counters); the rest of the state and the code are in package-private
 * parts: {@link MachineSettings} (what the player sets), {@link MachineConditions} (air, gas, outdoor environment,
 * climate, hand crank and fuel, and the capabilities they give), {@link MachineScheduler} (the batch on the phase,
 * sleeping and waking), {@link MachineAutomation} (automatic input and output), {@link MachineViews} (the slots and
 * tanks each face shows to automation) and {@link MachinePersistence} (saving and loading). The entity keeps the
 * public methods, the hooks of machines with their own rules and its reactions to contents changes and world events.
 * <p>
 * Hot path (machines/02 §6.3 rule 10): {@link #serverTick} and a batch that completes nothing allocate
 * nothing; matching runs only after the contents changed.
 */
public abstract class MachineBlockEntity extends FIBlockEntity implements StorageHost {
    /** Item data key of the settings a dismantled machine keeps (machines/04 §4). */
    public static final String CONFIG_ITEM_KEY = "FoodIndustrialConfig";

    protected final MachineDefinition definition;
    protected final MachineInventory inventory;
    protected final TankSet tanks;
    @Nullable
    protected final EnergyBuffer energy;
    @Nullable
    protected final HeatSource heat;
    protected final SideConfig sides = new SideConfig();
    protected final UpgradeSet upgrades = new UpgradeSet();
    protected final CatalystCounters catalysts;
    /** Translation key of what the machine lacks to run (a {@code MachineRequirement}), or {@code null}. */
    @Nullable
    protected String lacking;
    private boolean powered;

    final MachineSettings settings = new MachineSettings(this);
    final MachineConditions conditions = new MachineConditions(this);
    final MachineScheduler scheduler = new MachineScheduler(this);
    final MachineAutomation automation = new MachineAutomation(this);
    final MachineViews views = new MachineViews(this);
    final MachinePersistence persistence = new MachinePersistence(this);
    final ToxicVenting toxicVenting = new ToxicVenting(this);

    protected MachineBlockEntity(MachineDefinition definition, BlockPos pos, BlockState state) {
        super(definition.blockEntityType(), pos, state);
        this.definition = definition;
        this.inventory = new MachineInventory(definition.layout(), this::slotsChanged);
        this.tanks = new TankSet(definition.layout().fluidIn(), definition.layout().fluidOut(), definition.tankCapacity(), this::tanksChanged);
        this.energy = definition.power() == PowerKind.ENERGY
            ? new EnergyBuffer(definition.energyCapacity(), Math.max(1, definition.energyCapacity() / 20), this::energyReceived) : null;
        // a coolant in the fuel slots (M50, I47.5) does not burn
        this.heat = definition.layout().fuel() > 0 && !definition.coolant() ? new HeatSource() : null;
        this.catalysts = new CatalystCounters(definition.layout().catalyst());
        conditions.capabilities = definition.capabilities();
        recomputeCapabilities();
    }

    /** Room for the panel of the immersive display around and above the block (machines/04 §9). */
    @Override
    protected int renderReach() {
        return 1;
    }

    // ---- accessors ----

    public MachineDefinition definition() {
        return definition;
    }

    public MachineInventory inventory() {
        return inventory;
    }

    public TankSet tanks() {
        return tanks;
    }

    @Nullable
    public EnergyBuffer energy() {
        return energy;
    }

    @Nullable
    public HeatSource heat() {
        return heat;
    }

    public SideConfig sides() {
        return sides;
    }

    public UpgradeSet upgrades() {
        return upgrades;
    }

    public CatalystCounters catalysts() {
        return catalysts;
    }

    public MachineStatus status() {
        return scheduler.status;
    }

    public boolean isPowered() {
        return powered;
    }

    public RedstoneControl redstone() {
        return settings.redstone;
    }

    /** Front of the machine. */
    public Direction facing() {
        return MachineBlock.facing(getBlockState());
    }

    /** Current mode, or {@code null} for machines without modes. */
    @Nullable
    public MachineMode mode() {
        return definition.modes().isEmpty() ? null : definition.modes().get(settings.mode);
    }

    /** Index of the current mode (0 for machines without modes). */
    public int modeIndex() {
        return settings.mode;
    }

    /** Running ticks the hand crank has stored (manual machines). */
    public int manualPower() {
        return conditions.manualPower;
    }

    /** Translation key of what the machine lacks to run, or {@code null}. */
    @Nullable
    public String lacking() {
        return lacking;
    }

    /** Whether fuel burns while the room runs (M06: warm). */
    public boolean warm() {
        return conditions.warm;
    }

    /** Whether water is used while the room runs (M06: humid). */
    public boolean humid() {
        return conditions.humid;
    }

    /** Capabilities right now: the machine's own, the mode's and the installed modules'. */
    public Capabilities capabilities() {
        return conditions.capabilities;
    }

    /** Whether the current mode allows recipes of {@code type}. */
    public boolean allows(ProcessType type) {
        MachineMode current = mode();
        return current == null || current.allows(type);
    }

    // ---- settings (also used by the configuration screens, I10; MachineSettings) ----

    public void setRedstone(RedstoneControl value) {
        settings.setRedstone(value);
    }

    public void setMode(int index) {
        settings.setMode(index);
    }

    /** After the side configuration or automation switches changed. */
    public void sidesChanged() {
        settings.sidesChanged();
    }

    protected void settingsChanged() {
        markDirty();
        wake();
    }

    /** Called when the mode changed; processing machines drop progress the new mode cannot finish. */
    protected void modeChanged() {
    }

    /** Flavour type the machine makes (I48, 2026-11-19, user): {@code -1} automatic, else a {@link FlavorType} ordinal. */
    public int flavorTarget() {
        return settings.flavorTarget;
    }

    /** Sets the flavour type the machine makes ({@code -1}: automatic), on the machines that choose one. */
    public void setFlavorTarget(int target) {
        settings.setFlavorTarget(target);
    }

    /** Sets the venting switch of an output tank (machines/04 §1). */
    public void setVent(int tank, VentMode mode) {
        settings.setVent(tank, mode);
    }

    /**
     * Applies settings from a dismantled machine's item or a redprint (machines/04 §4) to a machine in
     * the world: faces stay relative to the front, so they follow this machine's facing.
     */
    public void applyConfig(DataReader in) {
        settings.applyConfig(in);
    }

    /**
     * Alt + click on an input slot: unlocks a locked slot; otherwise locks it to its contents, or to
     * {@code carried} when empty.
     */
    public void toggleSlotLock(int slot, ItemStack carried) {
        settings.toggleSlotLock(slot, carried);
    }

    /** Locks input slot {@code slot} to {@code item} (JEI drop, I22). */
    public void lockSlotTo(int slot, ItemStack item) {
        settings.lockSlotTo(slot, item);
    }

    /** Locks tank {@code tank} to {@code fluid} (JEI drop, I22). */
    public void lockTankTo(int tank, FluidAmount fluid) {
        settings.lockTankTo(tank, fluid);
    }

    /** Alt + click on a tank: unlocks, or locks to its contents or to {@code carried} when empty. */
    public void toggleTankLock(int tank, FluidAmount carried) {
        settings.toggleTankLock(tank, carried);
    }

    /** Device wrench: turns the machine 90° clockwise (seen from above). */
    public void rotate() {
        settings.rotate();
    }

    /** Settings changed from outside a batch (screens, tools): report them now. */
    public void settingsApplied() {
        flushDirty();
    }

    // ---- hooks of machines with their own rules (I16, I17) ----

    /**
     * Whether the machine takes {@code recipe} at all right now; recipes it does not take are passed
     * over without a message (M25: only regeneration recipes while the adsorbent is saturated).
     */
    public boolean offers(ProcessRecipe recipe) {
        return true;
    }

    /**
     * Translation key of what the machine lacks for {@code recipe} besides capabilities (M22: trays for
     * the fractions), or {@code null}.
     */
    @Nullable
    public String recipeLacking(ProcessRecipe recipe) {
        return flavorLacking(recipe);
    }

    /**
     * Why the machine does not run a flavouring recipe: it makes a flavouring (or the coarse emulsion of one) of another
     * type than the one set, or on "automatic" than the first group of the first flavouring material in the inputs.
     */
    @Nullable
    protected String flavorLacking(ProcessRecipe recipe) {
        return settings.flavorLacking(recipe);
    }

    /** Copies the structure allows per parallel copy of the upgrades (M29: one per vessel layer). */
    public int structureParallel() {
        return 1;
    }

    /** Ticks at speed ×1 in front of every run (M29: sterilization in place). */
    public int setupTicks() {
        return 0;
    }

    /** Amount of output {@code index} of the completion being made, per mille (M27 cracking, M29 contamination). */
    public int outputPermille(ProcessRecipe recipe, int index) {
        return 1000;
    }

    /** A completion of {@code recipe} is about to be made. */
    public void completing(ProcessRecipe recipe) {
    }

    /** A completion of {@code recipe} was made with the catalysts in {@code catalystSlots}. */
    public void completed(ProcessRecipe recipe, int[] catalystSlots) {
    }

    /** One use of the catalyst in catalyst slot {@code index}: at {@code runs} uses one item is used up. */
    public void wearCatalyst(int index, int runs) {
        if (catalysts.wear(index, runs)) {
            inventory.shrink(inventory.slot(SlotRole.CATALYST, index), 1);
        }
    }

    /** Whether the last batch was contaminated (M29, info panel). */
    public boolean lastBatchContaminated() {
        return false;
    }

    /** Whether the catalyst in slot {@code index} is spent but kept for regeneration (M25 adsorbents). */
    public boolean catalystSaturated(int index) {
        return false;
    }

    /** The catalyst slot {@code index} was emptied: its count starts over. */
    protected void catalystEmptied(int index) {
        catalysts.reset(index);
    }

    /** Capabilities a machine class adds now (computed with the others; call {@link #recomputeCapabilities} when they change). */
    protected Capabilities extraCapabilities() {
        return Capabilities.NONE;
    }

    /** Speed from the structure (variable-height multiblocks), per mille. */
    protected int structureSpeedPermille() {
        return 1000;
    }

    /** Single block: whether the block behind the machine lets air in. */
    protected boolean checkAir() {
        return level != null && level.getBlockState(worldPosition.relative(facing().getOpposite())).isAir();
    }

    // ---- conditions: air, gas, speed (I15), manual power and climate (I14), fuel (MachineConditions) ----

    protected final void recomputeCapabilities() {
        conditions.recomputeCapabilities();
    }

    /** Speed multiplier of the upgrades and, for a tall multiblock, its height (per mille). */
    public int speedPermille() {
        return conditions.speedPermille();
    }

    /** Whether the machine has air now (machines/03 §1). */
    public boolean airOpen() {
        return conditions.airOpen;
    }

    /** Whether an input tank holds the machine's gas supply now (M14 nitrogen). */
    public boolean gasPresent() {
        return conditions.gasPresent;
    }

    /**
     * Whether the machine vented a toxic gas in the last {@link com.tonywww.foodindustrial.core.machine.component.ToxicGas#INTERVAL}
     * ticks and the consequences are on (machines/03 §4.1; Jade's line). Server side.
     */
    public boolean ventingToxicGas() {
        return level != null && toxicVenting.active(level.getGameTime());
    }

    /**
     * The block the venting switches let the gas out of (machines/03 §4.1): the machine itself; a multiblock's fluid
     * output port. The smoke rises there and the harm of a toxic gas spreads from there.
     */
    protected BlockPos ventPos() {
        return worldPosition;
    }

    /** Looks at the air intake again; a change re-matches the recipe. */
    protected final void refreshAir() {
        conditions.refreshAir();
    }

    /** A running batch of a recipe that needs the gas's capability: uses gas every interval. */
    public void gasBatch(int delta) {
        conditions.gasBatch(delta);
    }

    /**
     * One turn of the hand crank: stores {@link PowerKind#MANUAL_PER_TURN} running ticks, up to
     * {@link PowerKind#MANUAL_MAX}; returns whether anything was stored.
     */
    public boolean crank() {
        return conditions.crank();
    }

    /**
     * Sets the Create integration's switch (compatibility layer, {@code compat.external.Integrations}, during mod
     * construction); until then drives count as off, as an integration that is not declared yet.
     */
    public static void setCreateDrive(BooleanSupplier enabled) {
        MachineConditions.setCreateDrive(enabled);
    }

    /**
     * Speed of a drive by Create's transmission interface on top (I25, 2026-11-11), per mille of the hand
     * crank: 32 RPM runs as fast as cranking, faster shafts faster, at most ×4; 0 without a turning
     * interface (or with the Create integration switched off).
     */
    public int drivePermille() {
        return conditions.drivePermille();
    }

    /** Takes up to {@code ticks} of stored manual power for a run; returns the ticks taken. */
    public int takeManualPower(int ticks) {
        return conditions.takeManualPower(ticks);
    }

    /**
     * A running batch of {@code delta} ticks of a fermentation room (M06): optional fuel is lit as in a
     * furnace; water in an input tank makes it humid and is used every {@link Climate#interval()} ticks;
     * returns whether the room is warm and humid.
     */
    public boolean climateBatch(int delta) {
        return conditions.climateBatch(delta);
    }

    /**
     * For a run: lights a new fuel item if none burns; returns whether the fire is lit (furnace rules,
     * 2026-11-04).
     */
    public boolean fireForRecipe() {
        return conditions.fireForRecipe();
    }

    // ---- events (machines/02 §6.2 rule 6) ----

    /** Wakes the machine: the next batch on its phase runs. */
    public final void wake() {
        scheduler.wake();
    }

    private void slotsChanged(SlotRole role) {
        markDirty();
        switch (role) {
            case INPUT -> inputsChanged();
            case CATALYST -> {
                for (int i = 0; i < inventory.count(SlotRole.CATALYST); i++) {
                    if (inventory.get(SlotRole.CATALYST, i).isEmpty()) {
                        catalystEmptied(i);
                    }
                }
                inputsChanged();
            }
            case OUTPUT -> {
                outputsChanged();
                automation.pushItems.reset();
            }
            case UPGRADE, MODULE -> {
                upgrades.recompute(inventory);
                recomputeCapabilities();
                inputsChanged();
            }
            case ADDITIVE -> inputsChanged();
            case FUEL -> {
                // M50's coolant decides what the machine can do (I47.5)
                if (definition.coolant()) {
                    inputsChanged();
                }
            }
        }
        wake();
    }

    private void tanksChanged(SlotRole role) {
        markDirty();
        if (role == SlotRole.INPUT) {
            conditions.refreshGas();
            inputsChanged();
        } else {
            outputsChanged();
            automation.pushFluids.reset();
        }
        wake();
    }

    private void energyReceived() {
        markUnsaved();
        if (scheduler.status == MachineStatus.NO_POWER) {
            wake();
        } else if (scheduler.sleeping) {
            flushDirty();
        }
    }

    /** The recipe inputs (items, fluids, catalysts) or capabilities changed. */
    protected void inputsChanged() {
    }

    /** The output slots or tanks changed. */
    protected void outputsChanged() {
    }

    /**
     * The menu changed slot contents directly (vanilla slot handling can change a stack in place):
     * re-reads everything that depends on the slots.
     */
    public void contentsEdited() {
        upgrades.recompute(inventory);
        recomputeCapabilities();
        inputsChanged();
        outputsChanged();
        automation.pushItems.reset();
        markDirty();
        wake();
        flushDirty();
    }

    @Override
    protected void onNeighborBlockChanged() {
        boolean now = level != null && level.hasNeighborSignal(worldPosition);
        if (now != powered) {
            powered = now;
            wake();
        }
        if (definition.watchesNeighbours()) {
            wake();
        }
        refreshAir();
    }

    @Override
    protected void onLoaded() {
        if (level != null && !level.isClientSide()) {
            powered = level.hasNeighborSignal(worldPosition);
            upgrades.recompute(inventory);
            conditions.airOpen = definition.airIntake() && checkAir();
            conditions.gasPresent = definition.gas() != null && conditions.gasTank(definition.gas()) >= 0;
            recomputeCapabilities();
            wake();
        }
    }

    /** Placed by a player (after the block entity exists). */
    public void onPlaced() {
        refreshAir();
        wake();
    }

    /** Drops the item contents when the block is broken (also by the device wrench). */
    @Override
    protected void onBroken() {
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.get(slot);
            if (!stack.isEmpty()) {
                Block.popResource(level, worldPosition, stack.copy());
            }
        }
    }

    // ---- scheduling (machines/02 §6.1; MachineScheduler) ----

    @Override
    public final void serverTick() {
        scheduler.serverTick();
    }

    /** Development: runs {@code count} batches at once, as if that many 4-tick cycles passed. */
    public void runBatches(int count) {
        scheduler.runBatches(count);
    }

    /**
     * One batch of work over {@code delta} ticks.
     *
     * @return the status after the batch; sleeping states end the batch work until an event
     */
    protected abstract MachineStatus tickBatch(int delta, long gameTime);

    /** Whether the planned fluid products do not fit (processing machines). */
    protected boolean outputFluidsBlocked() {
        return false;
    }

    // ---- automatic input and output (machines/02 §6.3 rule 7, machines/04 §3.3; MachineAutomation) ----

    /** Whether item outputs are pushed automatically (the side switch; multiblocks ask their ports). */
    protected boolean autoOutputsItems() {
        return sides.autoOutputItems();
    }

    protected boolean autoOutputsFluids() {
        return sides.autoOutputFluids();
    }

    /** Neighbouring storage changed (Forge / NeoForge neighbour notifications): retry automation. */
    @Override
    protected void onNeighborStorageChanged() {
        automation.neighborStorageChanged();
    }

    /** Pushes one output stack into a neighbour on an item output face; returns whether something moved. */
    protected boolean pushItems() {
        return automation.pushItems();
    }

    /** Pushes one output tank into a neighbour on a fluid output face. */
    protected boolean pushFluids() {
        return automation.pushFluids();
    }

    /** Pulls one stack a recipe of this machine can use from a neighbour on an item input face. */
    protected boolean pullItems() {
        return automation.pullItems();
    }

    /** Pulls fluid a recipe of this machine can use from a neighbour on a fluid input face. */
    protected boolean pullFluids() {
        return automation.pullFluids();
    }

    /**
     * Whether automation should put {@code stack} only into the fuel slots: a fuel slot takes it (fuel, or M50's
     * coolant) and no recipe of the machine uses the item (I14: an item port also takes fuel).
     */
    public boolean fuelOnly(ItemStack stack) {
        return automation.fuelOnly(stack);
    }

    // ---- automation views (StorageHost; MachineViews) ----

    @Override
    public @Nullable ItemSlots itemsFor(@Nullable Direction side) {
        return views.itemsFor(side);
    }

    @Override
    public @Nullable FluidTanks fluidsFor(@Nullable Direction side) {
        return views.fluidsFor(side);
    }

    @Override
    public @Nullable EnergyStore energyFor(@Nullable Direction side) {
        return views.energyFor(side);
    }

    // ---- persistence (MachinePersistence) ----

    @Override
    protected void saveData(DataWriter out) {
        persistence.save(out);
    }

    @Override
    protected void loadData(DataReader in) {
        persistence.load(in);
    }

    /**
     * Settings a player made (machines/04 §4): sides with their scopes, automation, redstone, mode, locks
     * and venting switches. Written only when not default, so dismantled machines with default settings still stack.
     */
    public void saveConfig(DataWriter out) {
        persistence.saveConfig(out);
    }

    public void loadConfig(DataReader in) {
        persistence.loadConfig(in);
    }

    /** Whether the settings are all default. */
    public boolean hasDefaultConfig() {
        return persistence.hasDefaultConfig();
    }
}

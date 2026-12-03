package com.tonywww.foodindustrial.core.machine.processing;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.machine.definition.GasSupply;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;


/**
 * Processing state machine of a recipe-driven machine (machines/02 §5). Each batch:
 * <ol>
 *   <li>redstone forbids → sleep;</li>
 *   <li>without a recipe, look one up only if the inputs changed (index by first input); none → sleep;</li>
 *   <li>products of this run (largest amount) do not fit → sleep until outputs are taken; with parallel
 *       upgrades the run makes as many copies as the inputs allow and the products fit (I15);</li>
 *   <li>take the batch's energy ({@code FE/t × 4}), keep the fire lit or take the hand crank's
 *       stored power; missing → sleep;</li>
 *   <li>advance progress by {@code 4 × speed}; at the recipe time consume inputs, settle purity and
 *       amounts, store products, wear catalysts and keep the remainder of the progress.</li>
 * </ol>
 * Progress is counted in thousandths of a tick so speed multipliers stay integer. When the running
 * recipe only lacks a condition for now (night over a sun mode, a module taken out, another mode) and no
 * other recipe can take over, it pauses with its progress (I14, additives/06 §T1 作坊).
 * <p>
 * The processor holds the state and runs the batch; {@link RecipeMatcher} finds the recipe after the inputs changed and
 * {@link RecipeSettlement} plans and makes the completions (quality by {@code core.quality.QualitySettlement}).
 */
public final class RecipeProcessor {
    /** The recipe the machine runs, with its match and catalyst slots ({@link RecipeMatcher#accept}). */
    @Nullable
    RecipeIndex.Entry entry;
    @Nullable
    ProcessRecipe.Match match;
    int[] catalystSlots = new int[0];
    long progress;
    boolean inputsDirty = true;
    boolean outputsDirty = true;
    private boolean fits;
    private boolean fluidsFit = true;
    @Nullable
    String savedRecipe;
    @Nullable
    String missing;
    /** The current recipe lacks a condition for now: keep it and its progress, do not run. */
    boolean paused;
    /** Copies the next completion makes: the most the inputs allow whose products fit. */
    int runs = 1;
    final RecipeMatcher matcher = new RecipeMatcher(this);
    final RecipeSettlement settlement = new RecipeSettlement(this);

    public void inputsChanged() {
        inputsDirty = true;
    }

    public void outputsChanged() {
        outputsDirty = true;
    }

    @Nullable
    public RecipeIndex.Entry current() {
        return entry;
    }

    /** Progress in ticks (at speed ×1). */
    public int progressTicks() {
        return (int) (progress / 1000);
    }

    /** Whether the planned fluid products do not fit the output tanks (venting “overflow”). */
    public boolean fluidsBlocked() {
        return entry != null && !fluidsFit;
    }

    /** Ticks of one run of the current recipe at speed ×1 (with the machine's setup ticks), or 0 without a recipe. */
    public int totalTicks() {
        return entry == null ? 0 : entry.recipe().batchTime() + settlement.setup;
    }

    /** Main product of the next completion (base amount, planned purity), or empty. */
    public ItemStack plannedItem() {
        return settlement.plannedMain >= 0 && settlement.plannedMain < settlement.plannedItems.length
            ? settlement.plannedItems[settlement.plannedMain] : ItemStack.EMPTY;
    }

    /** Main product when it is a fluid, or empty. */
    public FluidAmount plannedFluid() {
        if (entry == null || settlement.plannedMain >= 0 || settlement.plannedFluids.length == 0) {
            return FluidAmount.EMPTY;
        }
        ProcessOutput first = entry.recipe().outputs().get(0);
        return first.isFluid() ? settlement.plannedFluids[0] : FluidAmount.EMPTY;
    }

    /**
     * Uses of the recipe's catalyst in catalyst slot {@code index} before one item is used up
     * (machines/04 §1), or 0 when the current recipe does not use that slot.
     */
    public int catalystRuns(int index) {
        if (entry == null) {
            return 0;
        }
        for (int i = 0; i < catalystSlots.length && i < entry.recipe().catalysts().size(); i++) {
            if (catalystSlots[i] == index) {
                return entry.recipe().catalysts().get(i).runs();
            }
        }
        return 0;
    }

    /** The condition missing right now (vocabulary keys), for the status line; {@code null} otherwise. */
    @Nullable
    public String missing() {
        return missing;
    }

    public MachineStatus tick(MachineBlockEntity machine, int delta) {
        if (!machine.redstone().allows(machine.isPowered())) {
            return MachineStatus.REDSTONE;
        }
        if (inputsDirty) {
            inputsDirty = false;
            matcher.rematch(machine);
        }
        if (entry == null) {
            progress = 0;
            return missing != null ? MachineStatus.MISSING : MachineStatus.WAITING;
        }
        if (paused) {
            return MachineStatus.MISSING;
        }
        if (outputsDirty) {
            outputsDirty = false;
            fluidsFit = machine.tanks().outputsFit(settlement.plannedFluids, settlement.plannedFluids.length);
            runs = 0;
            for (int n = settlement.maxRuns; n >= 1 && runs == 0; n--) {
                FluidAmount[] fluids = RecipeSettlement.scaled(settlement.plannedFluids, n);
                ItemStack[] items = RecipeSettlement.scaled(settlement.plannedItems, n);
                if ((n == 1 ? fluidsFit : machine.tanks().outputsFit(fluids, fluids.length))
                    && machine.inventory().outputsFit(items, items.length, settlement.plannedMain)) {
                    runs = n;
                }
            }
            fits = runs > 0;
            runs = Math.max(1, runs);
        }
        if (!fits) {
            return MachineStatus.OUTPUT_FULL;
        }
        ProcessRecipe recipe = entry.recipe();
        DeviceProfile profile = machine.definition().profile();
        PowerKind power = machine.definition().power();
        int run = delta;
        int drive = 0;
        if (power == PowerKind.ENERGY) {
            long need = profile.energyPerTick(recipe) * machine.upgrades().energyPermille() / 1000L * delta * runs;
            if (!machine.energy().consume(need)) {
                return MachineStatus.NO_POWER;
            }
        } else if (power == PowerKind.FUEL && !machine.fireForRecipe()) {
            return MachineStatus.NO_POWER;
        } else if (power == PowerKind.MANUAL) {
            // A turning Create transmission interface drives the machine instead of the hand crank (I25).
            drive = machine.drivePermille();
            if (drive == 0) {
                run = machine.takeManualPower(delta);
                if (run == 0) {
                    return MachineStatus.NO_POWER;
                }
            }
        }
        boolean climate = false;
        if (machine.definition().climate() != null) {
            climate = machine.climateBatch(run);
        } else if (power == PowerKind.NONE && machine.heat() != null) {
            machine.fireForRecipe();
        }
        GasSupply gas = machine.definition().gas();
        if (gas != null && recipe.required().keys().contains(gas.capability())) {
            machine.gasBatch(run);
        }
        long gain = (long) run * profile.speed() * machine.speedPermille();
        progress += drive > 0 ? gain * drive / 1000L : gain;
        long goal = (recipe.batchTime() + settlement.setup) * 1000L;
        if (progress >= goal) {
            progress -= goal;
            settlement.complete(machine, climate);
        }
        machine.markUnsaved();
        return MachineStatus.RUNNING;
    }

    /** Copies the next completion makes (for the screen). */
    public int runs() {
        return entry == null ? 0 : runs;
    }

    // ---- persistence ----

    public void save(DataWriter out) {
        if (entry != null) {
            out.putString("Recipe", entry.id());
            out.putLong("Progress", progress);
        }
    }

    public void load(DataReader in) {
        String id = in.getString("Recipe", "");
        savedRecipe = id.isEmpty() ? null : id;
        progress = savedRecipe == null ? 0 : Math.max(0, in.getLong("Progress", 0));
        entry = null;
        inputsDirty = true;
        outputsDirty = true;
    }
}

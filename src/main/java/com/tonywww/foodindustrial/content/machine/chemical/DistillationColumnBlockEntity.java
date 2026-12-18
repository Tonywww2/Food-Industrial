package com.tonywww.foodindustrial.content.machine.chemical;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.entity.MultiblockControllerBlockEntity;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.OutcomeResolver;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.text.Lang;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * M22 distillation column (I16, additives/06 §T3 化工：操作与实现规格): one tray per layer between the
 * bottom and the top (2–6); a recipe may not have more fluid products (fractions) than trays. In cryogenic separation with
 * empty input tanks it separates air from its intakes instead ({@link AirSeparationRecipe}, I56, 11 问题 83): no material,
 * the products every batch, the trays checked as for a recipe.
 */
public class DistillationColumnBlockEntity extends MultiblockControllerBlockEntity {
    /** Translation key of the missing trays. */
    public static final String NEED_TRAYS = "gui.foodindustrial.need.trays";
    /** The mode that separates air. */
    public static final String CRYOGENIC = "cryogenic_separation";

    private long airProgress;
    private boolean airBlocked;
    /** The air separation running, or {@code null}. */
    @Nullable
    private AirSeparationRecipe air;

    public DistillationColumnBlockEntity(MachineDefinition definition, BlockPos pos, BlockState state) {
        super(definition, pos, state);
    }

    /** Trays of the formed column. */
    public int trays() {
        return formed() ? Math.max(0, layers() - 2) : 0;
    }

    /** Fluid products of {@code recipe} this column makes (its fractions). */
    static int fractions(ProcessRecipe recipe, MachineDefinition definition) {
        int fractions = 0;
        for (ProcessOutput output : recipe.outputs()) {
            if (output.isFluid() && output.producedAt(definition.tier())) {
                fractions++;
            }
        }
        return fractions;
    }

    @Override
    @Nullable
    public String recipeLacking(ProcessRecipe recipe) {
        return fractions(recipe, definition) > trays() ? NEED_TRAYS : null;
    }

    // ---- air separation (I56) ----

    /** Whether the column separates air now: cryogenic mode, nothing in the input tanks. */
    private boolean separatesAir() {
        MachineMode current = mode();
        if (current == null || !current.id().equals(CRYOGENIC)) {
            return false;
        }
        for (int tank = 0; tank < tanks().inputs(); tank++) {
            if (!tanks().get(tank).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    @Nullable
    protected MachineStatus batchWithoutRecipe(int delta) {
        if (level == null || !separatesAir()) {
            stopAir();
            return null;
        }
        List<AirSeparationRecipe> recipes = AirSeparationRecipe.all(level);
        if (recipes.isEmpty()) {
            stopAir();
            return null;
        }
        if (!redstone().allows(isPowered())) {
            return MachineStatus.REDSTONE;
        }
        AirSeparationRecipe found = null;
        for (AirSeparationRecipe recipe : recipes) {
            if (capabilities().covers(recipe.page().required())) {
                found = recipe;
                break;
            }
        }
        if (found == null) {
            Set<String> missing = capabilities().missing(recipes.get(0).page().required());
            lacking = missing.isEmpty() ? null : Lang.condition(missing.iterator().next());
            stopAir();
            return lacking != null ? MachineStatus.MISSING : MachineStatus.WAITING;
        }
        ProcessRecipe page = found.page();
        if (fractions(page, definition) > trays()) {
            lacking = NEED_TRAYS;
            stopAir();
            return MachineStatus.MISSING;
        }
        if (air != null && found != air) {
            airProgress = 0;
        }
        // after loading, the saved progress carries on with the first recipe found
        air = found;
        FluidAmount[] products = products(page);
        airBlocked = !tanks().outputsFit(products, products.length);
        if (airBlocked) {
            return MachineStatus.OUTPUT_FULL;
        }
        DeviceProfile profile = definition.profile();
        long need = profile.energyPerTick(page) * upgrades().energyPermille() / 1000L * delta;
        if (!energy().consume(need)) {
            return MachineStatus.NO_POWER;
        }
        // as the recipe processor: speed is the tier multiplier, speedPermille the upgrades and the structure
        airProgress += (long) delta * profile.speed() * speedPermille();
        long goal = page.batchTime() * 1000L;
        if (airProgress >= goal) {
            airProgress -= goal;
            for (FluidAmount product : products) {
                tanks().fillOutput(product, false);
            }
            outputsChanged();
        }
        markUnsaved();
        return MachineStatus.RUNNING;
    }

    /** The products of one batch of {@code page}, with the purity its outputs give without inputs. */
    private FluidAmount[] products(ProcessRecipe page) {
        List<ProcessOutput> outputs = page.outputs();
        FluidAmount[] products = new FluidAmount[outputs.size()];
        for (int i = 0; i < products.length; i++) {
            ProcessOutput output = outputs.get(i);
            FluidAmount fluid = output.fluidAmount(output.amount());
            int purity = OutcomeResolver.purity(page, i, definition.profile(), definition.tier(), new int[0], new long[0], level.getRandom());
            products[i] = purity == OutcomeResolver.NONE ? fluid : fluid.withPurity(purity);
        }
        return products;
    }

    private void stopAir() {
        air = null;
        airProgress = 0;
        airBlocked = false;
    }

    @Override
    protected boolean outputFluidsBlocked() {
        return air != null ? airBlocked : super.outputFluidsBlocked();
    }

    @Override
    @Nullable
    public Job job() {
        if (air == null) {
            return super.job();
        }
        ProcessRecipe page = air.page();
        long energy = definition.profile().energyPerTick(page) * upgrades().energyPermille() / 1000L;
        ProcessOutput first = page.outputs().get(0);
        return new Job((int) (airProgress / 1000), page.batchTime(), energy, ItemStack.EMPTY, first.fluidAmount(first.amount()), 1000);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (airProgress > 0) {
            out.putLong("AirProgress", airProgress);
        }
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        airProgress = Math.max(0, in.getLong("AirProgress", 0));
    }
}

package com.tonywww.foodindustrial.content.machine.chemical;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tonywww.foodindustrial.core.data.StrictCodecs;
import com.tonywww.foodindustrial.core.gui.RecipeInfo;
import com.tonywww.foodindustrial.core.text.ConditionVocabulary;
import com.tonywww.foodindustrial.core.recipe.Conditions;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipes;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * Air separation in the distillation column (I56, additives/11 问题 83, machines/03 §1): no material inputs, fluid products
 * per batch while the column is in its {@code mode} and has what {@code requirements} name (air from an intake). Process
 * recipes need an input, so this is a kind of its own, the way W03 pumping is ({@code PumpingRecipe}); {@link #page} shows it
 * on the distillation page like the column's other recipes.
 * <pre>
 * { "type": "foodindustrial:air_separation", "mode": "cryogenic_separation",
 *   "outputs": [ { "fluid": "foodindustrial:nitrogen", "amount": 780, "purity": { "mode": "source" } }, … ],
 *   "requirements": { "atmosphere": "air", "min_tier": "t3" }, "time": 200 }
 * </pre>
 */
public final class AirSeparationRecipe {
    public static final MapCodec<AirSeparationRecipe> CODEC = RecordCodecBuilder.<AirSeparationRecipe>mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("mode").forGetter(AirSeparationRecipe::mode),
        ProcessOutput.CODEC.listOf().fieldOf("outputs").forGetter(AirSeparationRecipe::outputs),
        StrictCodecs.optional("requirements", Conditions.CODEC, Conditions.NONE).forGetter(AirSeparationRecipe::requirements),
        Codec.INT.fieldOf("time").forGetter(AirSeparationRecipe::time)
    ).apply(instance, AirSeparationRecipe::new)).flatXmap(AirSeparationRecipe::validate, DataResult::success);

    public static final PlatformRecipes.Kind<AirSeparationRecipe> KIND = PlatformRecipes.register("air_separation", CODEC);

    private final String mode;
    private final List<ProcessOutput> outputs;
    private final Conditions requirements;
    private final int time;
    private final ProcessRecipe page;

    public AirSeparationRecipe(String mode, List<ProcessOutput> outputs, Conditions requirements, int time) {
        this.mode = mode;
        this.outputs = List.copyOf(outputs);
        this.requirements = requirements;
        this.time = time;
        this.page = new ProcessRecipe(ProcessTypes.DISTILLING, List.of(), this.outputs, Optional.empty(), Optional.empty(), time, 0,
            requirements, Optional.of(mode), 0, List.of(), List.of());
    }

    public String mode() {
        return mode;
    }

    public List<ProcessOutput> outputs() {
        return outputs;
    }

    public Conditions requirements() {
        return requirements;
    }

    public int time() {
        return time;
    }

    private static DataResult<AirSeparationRecipe> validate(AirSeparationRecipe recipe) {
        if (ConditionVocabulary.find("mode", recipe.mode).isEmpty()) {
            return DataResult.error(() -> "air_separation: unknown mode " + recipe.mode);
        }
        if (recipe.outputs.isEmpty() || !recipe.outputs.stream().allMatch(ProcessOutput::isFluid)) {
            return DataResult.error(() -> "air_separation: the outputs are fluids, at least one");
        }
        return recipe.time > 0 ? DataResult.success(recipe) : DataResult.error(() -> "air_separation: time must be positive");
    }

    /** Registers the recipe kind and the JEI pages of where the two gases come from. Called during mod construction. */
    static void bootstrap() {
        RecipeInfo.fluidPage("nitrogen", "装有进气口的精馏塔在深冷分离模式下可从空气中分离出氮气",
            "A distillation column with an air intake separates nitrogen from air in cryogenic mode");
        RecipeInfo.fluidPage("oxygen", "装有进气口的精馏塔在深冷分离模式下可从空气中分离出氧气",
            "A distillation column with an air intake separates oxygen from air in cryogenic mode");
    }

    /** All loaded air separation recipes. */
    public static List<AirSeparationRecipe> all(Level level) {
        return PlatformRecipes.all(level, KIND);
    }

    /**
     * The recipe as a distillation recipe without inputs, for the JEI page, the energy and the purity of its products.
     * Never matched or run by the recipe processor.
     */
    public ProcessRecipe page() {
        return page;
    }
}

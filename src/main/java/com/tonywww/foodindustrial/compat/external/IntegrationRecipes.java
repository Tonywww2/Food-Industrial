package com.tonywww.foodindustrial.compat.external;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.compat.external.PlatformIntegrationFormats;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.platform.purity.PlatformIngredients;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipeConditions;
import com.tonywww.foodindustrial.content.recipes.food.FoodGraph;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.OutcomeResolver;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Data generation of this mod's recipes for other mods' machines (additives/06 §他模组机器参与, additives/10
 * §7, I25). For every {@link ExternalMachine} on this node and every recipe it can hold, one file per
 * group of device tiers with the same result: outputs carry the purity a device of that tier gives
 * with every input at its threshold (or external default). Each file loads only with the other mod
 * installed and the integration enabled at one of its tiers ({@code foodindustrial:integration}).
 */
public final class IntegrationRecipes {
    private static final List<Tier> TIERS = List.of(Tier.T1, Tier.T2, Tier.T3, Tier.T4);

    private IntegrationRecipes() {
    }

    /** Writes the integration recipes of {@code recipes} (by path) and a report of how many each machine got. */
    public static void generate(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        StringBuilder report = new StringBuilder("# 联动配方（I25）\n\n“输入可能带品质，不生成”：他模组机器的产物不带品质，"
            + "输入可能带品质的配方（按物品 ID 从配料段往下推，宁宽勿窄，I54 的 FoodGraph）不给他模组机器生成（用户定 2026-12-15），"
            + "此列是因此去掉的配方数；只带河豚标记的输入去掉生河豚。\n\n"
            + "| 机器 | 配方数 | 输入可能带品质，不生成 |\n| --- | --- | --- |\n");
        StringBuilder clashes = new StringBuilder();
        Set<String> types = new HashSet<>();
        ExternalMachine.ALL.forEach(machine -> types.add(machine.type()));
        ForeignRecipes foreign = ForeignRecipes.load(types);
        // a hand (T0) recipe with a machine recipe of the same inputs stays with the T0 devices: machines take the machine
        // recipe (11 问题 41, the rule the uniqueness check of RecipeGen lets such pairs through by)
        Set<String> machineKeys = new HashSet<>();
        Set<String> handOnly = new HashSet<>();
        recipes.forEach((path, recipe) -> {
            if (!path.startsWith("manual/")) {
                machineKeys.add(RecipeGen.uniquenessKey(RecipeGen.toJson(recipe, sink.ops())));
            }
        });
        recipes.forEach((path, recipe) -> {
            if (path.startsWith("manual/") && machineKeys.contains(RecipeGen.uniquenessKey(RecipeGen.toJson(recipe, sink.ops())))) {
                handOnly.add(path);
            }
        });
        FoodGraph graph = FoodGraph.of(recipes);
        for (ExternalMachine machine : ExternalMachine.ALL) {
            if (!PlatformIntegrationFormats.available(machine.mod().id())) {
                continue;
            }
            int count = 0;
            int dropped = 0;
            for (Map.Entry<String, ProcessRecipe> entry : recipes.entrySet()) {
                // a recipe loaded only with another mod's raw material (I49) is not copied to other machines
                if (handOnly.contains(entry.getKey()) || RecipeGen.tagCondition(entry.getKey()) != null) {
                    continue;
                }
                Map<Tier, ExternalRecipe> plans = new LinkedHashMap<>();
                for (Tier tier : TIERS) {
                    ExternalRecipe plan = plan(entry.getKey(), entry.getValue(), machine, tier, sink.ops(), graph);
                    if (plan != null && PlatformIntegrationFormats.write(machine.type(), plan) != null) {
                        plans.put(tier, plan);
                    }
                }
                if (plans.isEmpty()) {
                    if (TIERS.stream().anyMatch(tier -> runs(entry.getKey(), entry.getValue(), machine, tier, sink.ops()))) {
                        dropped++;
                    }
                    continue;
                }
                // the inputs the machine's own recipes take are left to those (2026-11-11, user); a recipe of
                // the machine that loads only with a further mod (Create's for Thermal's ore) cuts ours only then
                ExternalRecipe first = plans.values().iterator().next();
                String own = machine.mod().modid();
                Set<String> extra = new TreeSet<>(foreign.requiredMods(machine.type(), first));
                extra.remove(own);
                List<Variant> variants = new ArrayList<>();
                if (!extra.isEmpty()) {
                    Set<String> present = new HashSet<>(extra);
                    present.add(own);
                    variants.add(new Variant(foreign.narrow(machine.type(), first, present), extra, true));
                }
                variants.add(new Variant(foreign.narrow(machine.type(), first, Set.of(own)), extra, false));
                boolean written = false;
                for (Variant variant : variants) {
                    ForeignRecipes.Narrowing narrowing = variant.narrowing();
                    Map<String, JsonObject> files = new LinkedHashMap<>();
                    Map<String, List<Tier>> tiers = new LinkedHashMap<>();
                    if (narrowing == null || narrowing.recipe() != null) {
                        plans.forEach((tier, plan) -> {
                            ExternalRecipe narrowed = narrowing == null ? plan
                                : plan.withItems(narrowing.recipe().items()).withFluids(narrowing.recipe().fluids());
                            JsonObject json = PlatformIntegrationFormats.write(machine.type(), narrowed);
                            if (json != null) {
                                files.putIfAbsent(json.toString(), json);
                                tiers.computeIfAbsent(json.toString(), k -> new ArrayList<>()).add(tier);
                            }
                        });
                    }
                    if (narrowing != null) {
                        String when = variant.mods().isEmpty() ? "" : (variant.loaded() ? "装有 " : "未装 ") + String.join("、", variant.mods()) + " 时：";
                        clashes.append("| ").append(machine.type()).append(" | ").append(entry.getKey()).append(" | ")
                            .append(String.join("、", narrowing.foreign())).append(" | ").append(when)
                            .append(files.isEmpty() ? "整条不生成" : "只留 " + narrowing.kept()).append(" |\n");
                    }
                    String base = "compat/" + machine.mod().id() + "/" + machine.path() + "/" + entry.getKey()
                        + (variant.loaded() ? "_with_" + String.join("_", variant.mods()) : "");
                    for (Map.Entry<String, JsonObject> file : files.entrySet()) {
                        List<Tier> group = tiers.get(file.getKey());
                        boolean all = files.size() == 1 && group.equals(TIERS);
                        List<String> tierIds = all ? List.of() : group.stream().map(Tier::id).toList();
                        String path = all ? base : base + "_" + String.join("_", tierIds);
                        sink.json(PlatformDatagen.Kind.RECIPE, ModInfo.MOD_ID, path, PlatformRecipeConditions.conditional(
                            file.getValue(), machine.mod().modid(), machine.mod().id(), tierIds, variant.mods(), variant.loaded()));
                        written = true;
                    }
                }
                if (written) {
                    count++;
                }
            }
            report.append("| ").append(machine.type()).append(" | ").append(count).append(" | ").append(dropped).append(" |\n");
        }
        if (!foreign.loaded()) {
            report.append("\n未读取他模组的配方，没有去掉与其自带配方重叠的输入。\n");
        } else if (!clashes.isEmpty()) {
            report.append("\n## 与他模组自带配方输入重叠的联动配方（重叠部分交给他模组）\n\n| 机器 | 本模组配方 | 他模组配方 | 结果 |\n| --- | --- | --- | --- |\n").append(clashes);
        }
        sink.report("integration_report.md", report.toString());
    }

    /**
     * One file set of a recipe on a machine: narrowed by {@code narrowing} ({@code null}: as it is), and
     * loading only when the further {@code mods} are all installed ({@code loaded}) or not all installed.
     */
    private record Variant(ForeignRecipes.@Nullable Narrowing narrowing, Set<String> mods, boolean loaded) {
    }

    /**
     * Recipe {@code path} as {@code machine} at {@code tier} runs it, or {@code null} when it cannot. A machine with a tool
     * takes recipes whose catalysts are that tool (the knives on Farmer's Delight's cutting board, I54); no machine takes a
     * semi-finished input (its standard ingredient cannot tell the stage). The products of other mods' machines never
     * carry the inputs' quality, so no machine takes a recipe whose inputs can carry it ({@link FoodGraph#inputCarry},
     * foods/05 §6, 用户定（2026-12-15）: first Farmer's Delight, then all); raw pufferfish, which brings only its flag, is
     * left out of such an input instead. {@code graph} {@code null}: without that rule, to count what it takes away.
     */
    @Nullable
    static ExternalRecipe plan(String path, ProcessRecipe recipe, ExternalMachine machine, Tier tier, DynamicOps<JsonElement> ops,
                               @Nullable FoodGraph graph) {
        if (!machine.types().contains(recipe.type()) || recipe.plate().isPresent()
            || !recipe.environmentFactors().isEmpty() || !machine.capabilities().covers(recipe.required())) {
            return null;
        }
        for (Catalyst catalyst : recipe.catalysts()) {
            if (machine.tool() == null || !RecipeGen.refs(catalyst.ingredient()).equals(List.of("#" + ModInfo.MOD_ID + ":" + machine.tool()))) {
                return null;
            }
        }
        if (!machine.anyOf().isEmpty() && machine.anyOf().stream().noneMatch(key -> recipe.required().keys().contains(key))) {
            return null;
        }
        Tier minTier = recipe.conditions().minTier();
        if (minTier != null && !tier.atLeast(minTier)) {
            return null;
        }
        List<ExternalRecipe.ItemIn> items = new ArrayList<>();
        List<ExternalRecipe.FluidIn> fluids = new ArrayList<>();
        for (int index = 0; index < recipe.inputs().size(); index++) {
            ProcessInput input = recipe.inputs().get(index);
            FoodGraph.Carry carry = graph == null ? FoodGraph.Carry.NONE : graph.inputCarry(path, index);
            if (carry == FoodGraph.Carry.QUALITY) {
                return null;
            }
            if (input instanceof ProcessInput.ItemInput item) {
                boolean purity = input.threshold().isPresent();
                if (item.isSemi() || purity && !machine.purityInputs() || item.count() > machine.maxCount()) {
                    return null;
                }
                JsonElement json = PlatformIngredients.codec().encodeStart(ops, item.ingredient()).result().orElse(null);
                if (json == null) {
                    return null;
                }
                if (carry == FoodGraph.Carry.PUFFERFISH) {
                    json = withoutPufferfish(json);
                }
                items.add(new ExternalRecipe.ItemIn(json, item.count(), purity));
            } else if (input instanceof ProcessInput.FluidInput fluid) {
                if (input.threshold().isPresent()) {
                    return null;
                }
                String tag = fluid.fluid().tag().map(key -> key.location().toString()).orElse(null);
                String id = fluid.fluid().fluid().map(PlatformTags::fluidId).orElse(null);
                fluids.add(new ExternalRecipe.FluidIn(tag, id, fluid.amount()));
            }
        }
        if (!machine.items().contains(items.size()) || !machine.fluids().contains(fluids.size())) {
            return null;
        }
        List<DeviceSpec> runners = DeviceSpec.runnersOf(recipe);
        Tier base = runners.isEmpty() ? Tier.T0 : runners.get(0).tier();
        DeviceProfile profile = DeviceProfile.standard(tier);
        List<ExternalRecipe.ItemOut> itemOutputs = new ArrayList<>();
        List<ExternalRecipe.FluidOut> fluidOutputs = new ArrayList<>();
        for (int i = 0; i < recipe.outputs().size(); i++) {
            ProcessOutput output = recipe.outputs().get(i);
            if (!output.producedAt(tier)) {
                continue;
            }
            if (output.isChanced() && !machine.chances()) {
                return null;
            }
            int purity = OutcomeResolver.atThreshold(recipe, i, profile, base);
            if (output.isFluid()) {
                if (purity != Purity.NONE && !machine.fluidPurity()) {
                    return null;
                }
                fluidOutputs.add(new ExternalRecipe.FluidOut(output.id(), output.amount(), purity));
            } else {
                itemOutputs.add(new ExternalRecipe.ItemOut(output.id(), output.amount(), output.chance(), purity, output.semi(), output.form()));
            }
        }
        if (itemOutputs.isEmpty() && fluidOutputs.isEmpty()
            || !machine.itemOutputs().contains(itemOutputs.size()) || !machine.fluidOutputs().contains(fluidOutputs.size())) {
            return null;
        }
        int energyPerTick = recipe.energy() > 0 ? recipe.energy() : recipe.type().defaultEnergy();
        return new ExternalRecipe(recipe.type().id(), items, fluids, itemOutputs, fluidOutputs, recipe.time(), (long) energyPerTick * recipe.time(),
            recipe.required().keys().contains("temperature.heated"), recipe.required().keys().contains("temperature.cooling"));
    }

    /** Whether {@code machine} at {@code tier} could run recipe {@code path} but for the quality its inputs may carry. */
    private static boolean runs(String path, ProcessRecipe recipe, ExternalMachine machine, Tier tier, DynamicOps<JsonElement> ops) {
        ExternalRecipe plan = plan(path, recipe, machine, tier, ops, null);
        return plan != null && PlatformIntegrationFormats.write(machine.type(), plan) != null;
    }

    /** {@code ingredient} without raw pufferfish (inside a purity ingredient, its base): the loader's difference ingredient. */
    private static JsonElement withoutPufferfish(JsonElement ingredient) {
        JsonObject pufferfish = new JsonObject();
        pufferfish.addProperty("item", "minecraft:pufferfish");
        if (ingredient.isJsonObject() && ingredient.getAsJsonObject().has("base")
            && "foodindustrial:purity".equals(ingredient.getAsJsonObject().get("type").getAsString())) {
            JsonObject copy = ingredient.getAsJsonObject().deepCopy();
            copy.add("base", PlatformIntegrationFormats.difference(copy.get("base"), pufferfish));
            return copy;
        }
        return PlatformIntegrationFormats.difference(ingredient, pufferfish);
    }
}

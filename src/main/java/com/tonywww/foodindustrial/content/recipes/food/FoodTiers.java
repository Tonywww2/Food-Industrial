package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.content.food.tool.FoodTools;
import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.content.material.tags.TagPlan;
import com.tonywww.foodindustrial.content.recipes.food.FoodRoutes.Step;
import com.tonywww.foodindustrial.content.world.interaction.WorldInteractions;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Earliest finished-product tiers without optional mods (I47 onwards), written to food_tiers.md. */
public final class FoodTiers {
    public static final String PRODUCT_LINES = "food/";
    public static final String FLAVORING_BLENDS = "food/flavorings/";
    private static final String NS = ModInfo.MOD_ID;

    private FoodTiers() {
    }

    static void bootstrap() {
        RecipeGen.addFollower(FoodTiers::report);
    }

    private static void report(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        Map<String, List<String>> itemTags = tags(false);
        Map<String, List<String>> fluidTags = tags(true);
        List<Step> steps = new ArrayList<>();
        for (FoodTools.PlasticPackaging packaging : FoodTools.PLASTIC_PACKAGING) {
            String id = NS + ":" + packaging.container();
            List<String> polymers = expand(List.of("#" + NS + ":" + packaging.ingredient()), itemTags, false);
            steps.add(new Step(id, Tier.T0, List.of(polymers), List.of(id)));
        }
        // The tin can is a conditional crafting recipe. Iron is vanilla, tin requires an external ingot.
        String tinCan = NS + ":tin_can";
        steps.add(new Step(tinCan, Tier.T0, List.of(List.of("#" + NS + ":materials/tin")), List.of(tinCan)));
        for (Workbench.Written step : Workbench.written()) {
            List<List<String>> needs = new ArrayList<>();
            for (List<String> need : step.needs()) {
                if (need.size() == 1 && need.get(0).startsWith("fluid:")) {
                    needs.add(expand(List.of(need.get(0).substring("fluid:".length())), fluidTags, true));
                } else {
                    needs.add(expand(need, itemTags, false));
                }
            }
            steps.add(new Step(step.id(), Tier.T0, needs, step.makes()));
        }
        recipes.forEach((path, recipe) -> {
            List<List<String>> needs = new ArrayList<>();
            for (ProcessInput input : recipe.inputs()) {
                if (input instanceof ProcessInput.ItemInput item) {
                    needs.add(item.isSemi() ? List.of("semi:" + item.semi()) : expand(RecipeGen.refs(item.ingredient()), itemTags, false));
                } else {
                    var fluid = ((ProcessInput.FluidInput) input).fluid();
                    String ref = fluid.tag().map(tag -> "#" + PlatformTags.tagId(tag))
                        .orElseGet(() -> PlatformTags.fluidId(fluid.fluid().orElseThrow()));
                    needs.add(expand(List.of(ref), fluidTags, true));
                }
            }
            for (Catalyst catalyst : recipe.catalysts()) {
                needs.add(expand(RecipeGen.refs(catalyst.ingredient()), itemTags, false));
            }
            // Some by-products appear only on the higher-tier devices that run the same recipe.
            Set<String> produced = new HashSet<>();
            for (DeviceSpec device : DeviceSpec.runnersOf(recipe)) {
                if (device.id().contains(":dev_")) {
                    continue;
                }
                List<String> makes = new ArrayList<>();
                for (ProcessOutput output : recipe.outputs()) {
                    if (output.producedAt(device.tier())) {
                        String id = output.isSemi() ? "semi:" + output.semi() : output.isFluid() ? "fluid:" + output.id() : output.id();
                        if (produced.add(id)) {
                            makes.add(id);
                        }
                    }
                }
                if (!makes.isEmpty()) {
                    steps.add(new Step(NS + ":" + path, device.tier(), needs, makes));
                }
            }
        });

        Set<String> sources = FoodTierSources.collect();
        FoodRoutes routes = new FoodRoutes(steps, sources);
        StringBuilder text = new StringBuilder("# 成品最早可做出的档次\n\n");
        text.append("按原版、加载器与本模组的来源推算，不计可选模组。工作台算 T0，每步取设备、输入和催化剂中最高的档次。")
            .append("同名流体（fluid:）和物品分开计算。缺料时列出沿各条路线查到的缺项，尚无成品配方的品种另列在末尾。")
            .append("未检查纯度和设备本身的合成条件。\n\n| 成品 | 名称 | 最早 | 经由或缺项 |\n| --- | --- | --- | --- |\n");
        List<String> missing = new ArrayList<>();
        int reachable = 0;
        int blocked = 0;
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            String id = NS + ":" + food.id();
            if (routes.hasRecipe(id)) {
                text.append("| ").append(food.id()).append(" | ").append(food.zh());
                appendRoute(text, routes, id);
                if (routes.tier(id) == null) {
                    blocked++;
                } else {
                    reachable++;
                }
            } else {
                missing.add("- " + food.zh() + " (`" + food.id() + "`)");
            }
        }
        text.append("\n可做出 ").append(reachable).append(" 种，缺料 ").append(blocked)
            .append(" 种，尚无成品配方 ").append(missing.size()).append(" 种。\n");
        FoodRoutes supplied = new FoodRoutes(steps, FoodTierSources.withIndustrialInputs(sources));
        text.append("\n## 包装与预混料\n\n仅本节另算一列，假定外部金属、焦炭和原油可直接取得。")
            .append("实际装包时仍需相应标签有来源。缺项汇总各条可选路线。\n\n")
            .append("| 物品 | 补齐外部原料后 | 单独安装 | 单独安装时的经由或缺项 |\n| --- | --- | --- | --- |\n");
        for (String id : List.of("plastic_bag", "plastic_casing", "pet_bottle", "premix_vitamin_b", "premix_vitamin_mineral",
                "tin_can", "luncheon_meat", "canned_fish", "fried_dace_black_bean")) {
            Tier possible = supplied.tier(NS + ":" + id);
            text.append("| ").append(id).append(" | ").append(possible == null ? "做不出" : possible.name());
            appendRoute(text, routes, NS + ":" + id);
        }
        text.append("\n## 香精\n\n| 香精 | 最早 | 经由或缺项 |\n| --- | --- | --- |\n");
        for (FlavorType type : FlavorType.values()) {
            text.append("| ").append(type.itemId());
            appendRoute(text, routes, NS + ":" + type.itemId());
        }
        Set<String> inputs = new TreeSet<>();
        for (Step step : steps) {
            if (step.id().startsWith(NS + ":" + PRODUCT_LINES)) {
                for (List<String> need : step.needs()) {
                    for (String id : need) {
                        if (!id.startsWith("semi:") && routes.tier(id) != Tier.T0) {
                            inputs.add(id);
                        }
                    }
                }
            }
        }
        text.append("\n## 成品线用到的非 T0 原料\n\n| 原料 | 最早 | 经由或缺项 |\n| --- | --- | --- |\n");
        for (String id : inputs) {
            text.append("| ").append(id);
            appendRoute(text, routes, id);
        }
        text.append("\n## 成品线各步的设备\n\n能跑该步的设备，最低档在前（只列成品批次的配方）。\n\n| 配方 | 档 | 设备 |\n| --- | --- | --- |\n");
        recipes.forEach((path, recipe) -> {
            if (!path.startsWith(PRODUCT_LINES)) {
                return;
            }
            List<String> runners = new ArrayList<>();
            Tier lowest = null;
            for (DeviceSpec device : DeviceSpec.runnersOf(recipe)) {
                if (device.id().contains(":dev_")) {
                    continue;
                }
                lowest = lowest == null ? device.tier() : lowest;
                runners.add(device.id().substring(device.id().indexOf(':') + 1));
            }
            text.append("| ").append(path).append(" | ").append(lowest == null ? "—" : lowest.name()).append(" | ")
                .append(String.join("、", runners)).append(" |\n");
        });
        if (!missing.isEmpty()) {
            text.append("\n## 尚无成品配方\n\n").append(String.join("\n", missing)).append("\n");
        }
        sink.report("food_tiers.md", text.toString());
    }

    private static void appendRoute(StringBuilder text, FoodRoutes routes, String id) {
        Tier tier = routes.tier(id);
        text.append(" | ").append(tier == null ? "做不出" : tier.name())
            .append(" | ").append(routes.explanation(id)).append(" |\n");
    }

    /** Expand only vanilla and our own entries, including our exports into common tags. Keep empty tag names for diagnosis. */
    static List<String> expand(List<String> refs, Map<String, List<String>> tags, boolean fluid) {
        Set<String> result = new LinkedHashSet<>();
        Set<String> seen = new HashSet<>();
        for (String ref : refs) {
            expand(ref, tags, fluid, result, seen);
        }
        if (result.isEmpty()) {
            return refs.isEmpty() ? List.of("（空原料）") : refs;
        }
        return List.copyOf(result);
    }

    private static void expand(String ref, Map<String, List<String>> tags, boolean fluid, Set<String> into, Set<String> seen) {
        if (ref.startsWith("#") && !ref.startsWith("#minecraft:")) {
            String tag = ref.substring(1);
            if (seen.add(tag)) {
                for (String member : tags.getOrDefault(tag, List.of())) {
                    expand(member, tags, fluid, into, seen);
                }
            }
        } else if (ref.startsWith("semi:")) {
            into.add(ref);
        } else if (ref.startsWith(NS + ":") && ref.endsWith("_bucket")) {
            into.add("fluid:" + ref.substring(0, ref.length() - "_bucket".length()));
        } else if (ref.startsWith("minecraft:") || ref.startsWith("#minecraft:")
                || (ref.startsWith(NS + ":") && !ref.startsWith(NS + ":flowing_"))) {
            into.add(fluid ? "fluid:" + ref : ref);
        }
    }

    /** The mod's own tags on this node: the material plan and the shared item tags. */
    private static Map<String, List<String>> tags(boolean fluid) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<TagPlan.Value>> entry : ModTags.planned(fluid).entrySet()) {
            List<String> ids = new ArrayList<>();
            entry.getValue().forEach(value -> ids.add(value.id()));
            result.put(entry.getKey(), ids);
        }
        if (fluid) {
            // Forge and NeoForge both supply milk from vanilla buckets, even without extra mods (I49).
            result.computeIfAbsent(NS + ":milk", key -> new ArrayList<>()).add(NS + ":milk");
        } else {
            SharedTags.items().forEach((tag, values) -> result.computeIfAbsent(tag, key -> new ArrayList<>()).addAll(values));
            // the knives tag is written by the world interactions (H15): the flint knife and the common knives (I49: R26 steps)
            result.computeIfAbsent(WorldInteractions.KNIVES, key -> new ArrayList<>())
                .add(NS + ":flint_knife");
        }
        return result;
    }
}

package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.quality.QualitySpec;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Data-generation check of the ingredient segments (I39, foods/05 §2, foods/04 §2): the quality of a finished product is
 * set at one step, its ingredient segment, and carried unchanged through the processing steps; quality from several
 * inputs merges (dough and filling of a dumpling), each brought by an ingredient segment of its own intermediate.
 * <ul>
 *   <li>A product's own line (the product, its bulk fluid, its semi-finished stages and the intermediates used only on its
 *   way, {@link FoodGraph#ownLine}) holds at most one ingredient segment along its route: exactly one for a product whose
 *   own line carries a quality spec, none for the others, whose quality, if any, comes with their inputs.</li>
 *   <li>The ingredient segment is one step whichever device makes it: every food-line step that makes its product as the
 *   main one carries the quality spec (the crafting table's T0 version and the machines' alike).</li>
 *   <li>It evaluates at most four items (foods/04 §2: 1–4; the cards' "无评价项" leave the list empty).</li>
 * </ul>
 * Writes nothing; a violation stops the data run.
 */
final class FoodIngredientSteps {
    private static final String NS = ModInfo.MOD_ID;
    /** Evaluated items an ingredient segment may list (foods/04 §2). */
    private static final int MAX_ITEMS = 4;

    private FoodIngredientSteps() {
    }

    /** Registers the check (after the recipes are generated). Called during mod construction. */
    static void bootstrap() {
        RecipeGen.addFollower(FoodIngredientSteps::check);
    }

    private static void check(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        FoodGraph graph = FoodGraph.of(recipes);
        List<String> problems = problems(graph);
        if (!problems.isEmpty()) {
            throw new IllegalStateException("Ingredient segments (foods/05 §2, foods/04 §2): " + String.join("; ", problems));
        }
        long own = FinishedFoods.foods().stream()
            .filter(food -> !FoodGraph.ingredientSteps(graph.ownLine(NS + ":" + food.id())).isEmpty()).count();
        ModInfo.LOGGER.info("Ingredient segments checked: {} products, {} with one on their own line, {} with none",
            FinishedFoods.foods().size(), own, FinishedFoods.foods().size() - own);
    }

    static List<String> problems(FoodGraph graph) {
        List<String> problems = new ArrayList<>();
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            String id = NS + ":" + food.id();
            List<FoodGraph.Node> segments = FoodGraph.ingredientSteps(graph.ownLine(id));
            if (segments.size() > 1) {
                problems.add(food.id() + " has " + segments.size() + " ingredient segments on its own line: "
                    + segments.stream().map(FoodGraph.Node::id).toList());
            }
            Set<String> stages = new LinkedHashSet<>();
            segments.forEach(segment -> stages.add(segment.main()));
            for (String stage : stages) {
                for (FoodGraph.Node maker : graph.producers(stage)) {
                    if (maker.foodLine() && maker.main().equals(stage) && maker.quality() == null) {
                        problems.add(maker.id() + " makes " + stage + " of " + food.id() + " without the ingredient segment's quality spec");
                    }
                }
            }
        }
        for (FoodGraph.Node node : graph.nodes()) {
            QualitySpec quality = node.quality();
            if (quality != null && quality.items().size() > MAX_ITEMS) {
                problems.add(node.id() + " evaluates " + quality.items().size() + " items");
            }
        }
        return problems;
    }
}

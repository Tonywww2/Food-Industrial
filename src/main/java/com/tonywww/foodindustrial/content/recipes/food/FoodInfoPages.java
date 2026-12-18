package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.gui.RecipeInfo;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * The JEI information page of every finished product (I54, additives/10 §5 原料来源 for products): how it is made, its
 * route's steps from the ingredient segment on ({@link FoodGraph#route}), and where its quality is set. The pages are
 * registered at mod construction; their texts come from the generated recipes, so the data run writes them. The chewing
 * gums add that the gum base is spat out (用户定（2026-12-15）: in the info page and the handbook, not in the tooltip).
 * Texts await review (待审).
 */
public final class FoodInfoPages {
    private static final String NS = ModInfo.MOD_ID;
    private static final String PREFIX = "product.";
    /** The gum-base products (foods/20 §2): their gum base is spat out after chewing. */
    public static final Set<String> CHEWING_GUMS = Set.of("chewing_gum", "sugar_free_gum");
    public static final String GUM_NOTE_ZH = "嚼后吐出胶基";
    public static final String GUM_NOTE_EN = "The gum base is spat out after chewing";

    private FoodInfoPages() {
    }

    /** Registers the pages and the follower that writes their texts. Called during mod construction. */
    static void bootstrap() {
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            String id = NS + ":" + food.id();
            RecipeInfo.generatedPage(PREFIX + food.id(), () -> PlatformTags.item(id).orElse(null));
        }
        RecipeGen.addFollower(FoodInfoPages::write);
    }

    private static void write(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        FoodGraph graph = FoodGraph.of(recipes);
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            List<FoodGraph.Node> route = graph.route(NS + ":" + food.id());
            String zh;
            String en;
            if (route.isEmpty()) {
                zh = "暂无配方";
                en = "No recipe yet";
            } else {
                zh = "工序：" + steps(route, true) + "。" + quality(graph, route, true);
                en = "Steps: " + steps(route, false) + ". " + quality(graph, route, false);
            }
            if (CHEWING_GUMS.contains(food.id())) {
                zh += "。" + GUM_NOTE_ZH;
                en += ". " + GUM_NOTE_EN;
            }
            RecipeInfo.text(PREFIX + food.id(), zh, en);
        }
        List<String> missing = RecipeInfo.missingTexts();
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Information pages without text: " + missing);
        }
    }

    /** The step names of a route joined by arrows. */
    public static String steps(List<FoodGraph.Node> route, boolean chinese) {
        List<String> names = new ArrayList<>();
        for (FoodGraph.Node node : route) {
            String name = FoodGraph.stepName(node, chinese);
            if (names.isEmpty() || !names.get(names.size() - 1).equals(name)) {
                names.add(name);
            }
        }
        return String.join(" → ", names);
    }

    /**
     * Where the route sets the quality; without an ingredient segment on it, that the quality comes with its inputs (another
     * product, say) or that the product has none.
     */
    public static String quality(FoodGraph graph, List<FoodGraph.Node> route, boolean chinese) {
        List<String> names = new ArrayList<>();
        for (FoodGraph.Node step : FoodGraph.ingredientSteps(route)) {
            String name = FoodGraph.stepName(step, chinese);
            if (!names.contains(name)) {
                names.add(name);
            }
        }
        if (names.isEmpty()) {
            boolean carried = route.stream().anyMatch(node -> IntStream.range(0, node.inputs())
                .anyMatch(i -> graph.carry(node.needs().get(i)) == FoodGraph.Carry.QUALITY));
            if (carried) {
                return chinese ? "品质随原料带入" : "Quality comes with the inputs";
            }
            return chinese ? "不计品质" : "No quality grade";
        }
        return chinese ? "品质在" + String.join("、", names) + "时定下" : "Quality is set at " + String.join(" and ", names);
    }
}

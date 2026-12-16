package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.recipes.food.FoodRoutes.Step;
import com.tonywww.foodindustrial.content.world.source.SourceTable;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoodRoutesTest {
    private static final String OWN = ModInfo.MOD_ID + ":";

    private static Step step(String id, Tier base, String input, String output) {
        return new Step(id, base, List.of(List.of(input)), List.of(output));
    }

    @Test
    void unfinishedRawMaterialCannotStartAChain() {
        String bean = OWN + "cured_vanilla_bean";
        String soft = "semi:vanilla_ice_cream|soft";
        String product = OWN + "vanilla_ice_cream";
        var routes = new FoodRoutes(List.of(step("freeze", Tier.T1, bean, soft),
            step("pack", Tier.T0, soft, product)), Set.of(OWN + "vanilla_pod"));
        assertNull(routes.tier(product));
        assertEquals(bean, routes.explanation(product));
    }

    @Test
    void onlyAvailableAlternativesCanLowerTheTier() {
        var refs = FoodTiers.expand(List.of("#oil"), Map.of("oil", List.of("#oil", "other:oil", OWN + "oil")), true);
        assertEquals(List.of("fluid:" + OWN + "oil"), refs);
        var routes = new FoodRoutes(List.of(
            new Step("fry", Tier.T0, List.of(refs, List.of("missing", "mold")), List.of("result")),
            step("mold", Tier.T1, "minecraft:iron_ingot", "mold"),
            step("press", Tier.T2, "minecraft:wheat", refs.get(0))), Set.of());
        assertEquals(Tier.T2, routes.tier("result"));
        assertEquals("fry", routes.explanation("result"));
    }

    @Test
    void bulkAndPackagedProductsAreDistinct() {
        String id = OWN + "yogurt";
        String fluid = "fluid:" + id;
        assertEquals(List.of(fluid), FoodTiers.expand(List.of(id + "_bucket"), Map.of(), false));
        var routes = new FoodRoutes(List.of(step("ferment", Tier.T0, "milk", fluid),
            new Step("pack", Tier.T1, List.of(List.of(fluid), List.of("jar")), List.of(id))), Set.of("milk"));
        assertEquals(Tier.T0, routes.tier(fluid));
        assertNull(routes.tier(id));
        assertEquals("jar", routes.explanation(id));
    }

    @Test
    void recyclingCannotSupplyItsOwnFirstInput() {
        var cycle = List.of(step("a", Tier.T1, "b", "a"), step("b", Tier.T0, "a", "b"));
        var routes = new FoodRoutes(cycle, Set.of());
        assertNull(routes.tier("b"));
        assertTrue(routes.explanation("b").contains("起始来源"));
        assertEquals(Tier.T1, new FoodRoutes(cycle, Set.of("b")).tier("a"));
    }

    @Test
    void industrialInputsDoNotBypassBottleManufacturingOrChangeStandaloneTiers() {
        var stages = List.of(
            step("catalyst", Tier.T2, "#" + OWN + "materials/cobalt", OWN + "cobalt_acetate"),
            step("polymer", Tier.T3, OWN + "cobalt_acetate", OWN + "pet"),
            step("blow", Tier.T2, OWN + "pet", OWN + "pet_bottle"));
        Set<String> standalone = Set.of(OWN + "glass_bottle");
        Set<String> supplied = FoodTierSources.withIndustrialInputs(standalone);
        assertFalse(supplied.contains(OWN + "cobalt_acetate"));
        assertEquals(Tier.T3, new FoodRoutes(stages, supplied).tier(OWN + "pet_bottle"));
        assertNull(new FoodRoutes(stages, standalone).tier(OWN + "pet_bottle"));
        assertTrue(supplied.contains(OWN + "glass_bottle"));
    }

    @Test
    void ownCropsAndAnimalDropsAreSourcesButProcessedMaterialsAreNot() {
        Set<String> sources = new HashSet<>();
        FoodTierSources.addHarvests(sources, SourceTable.get());
        for (String item : List.of("mung_bean", "tea_leaf", "duck_egg", "raw_duck", "shrimp")) {
            assertTrue(sources.contains(OWN + item), item);
        }
        assertFalse(sources.contains(OWN + "cured_vanilla_bean"));
        assertFalse(sources.contains(OWN + "cocoa_powder"));
    }
}

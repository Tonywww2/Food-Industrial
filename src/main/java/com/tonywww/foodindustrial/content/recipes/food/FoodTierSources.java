package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.tool.FoodTools;
import com.tonywww.foodindustrial.content.world.ModWorldBlocks;
import com.tonywww.foodindustrial.content.world.source.SourceTable;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.data.PlatformTags;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Sources outside the process and food-crafting recipe lists. */
final class FoodTierSources {
    private static final String OWN = ModInfo.MOD_ID + ":";

    private FoodTierSources() {
    }

    static Set<String> collect() {
        Set<String> sources = new HashSet<>();
        // I07 crops, minerals, the oyster reef and deposits. Sulfur ore drops sulfur without Silk Touch.
        for (ModWorldBlocks.Entry block : ModWorldBlocks.all()) {
            if (block.item() != null) {
                sources.add(PlatformTags.itemId(block.item().get()));
            }
            if (block.produce() != null) {
                sources.add(PlatformTags.itemId(block.produce().get()));
            }
        }
        sources.add(OWN + "sulfur");
        // The metal ores drop their raw metals (their produce above), which a vanilla furnace smelts into the ingots (silver
        // 2026-12-16, the other metals 2026-12-17).
        for (ModWorldBlocks.Metal metal : ModWorldBlocks.metals()) {
            sources.add(PlatformTags.itemId(metal.ingot().get()));
        }
        addHarvests(sources, SourceTable.get());

        // H15, H16 and the loader's milk from a milk bucket. W03 needs no processing machinery.
        for (String fluid : List.of("latex", "resin", "seawater", "milk")) {
            sources.add("fluid:" + OWN + fluid);
        }
        // Vanilla crafting inputs (including coal blocks and iron for the electrode), or direct harvests.
        // The membrane module is crafted from paper, glass panes and slime; tree bark drops when an axe strips a log without
        // Farmer's Delight (the fallback of 11 问题 14).
        // The wine lees come off a wooden tank with the tartar of H14 (2026-12-17 user, review 2026-12 §3.6 row 12).
        for (String item : List.of("flint_knife", "fish_liver", "graphite_electrode", "zongzi_leaf", "swallowroot", "straw",
                "paper_bag", "paper_cup", "glass_jar", "glass_bottle", "tea_bag", "membrane_module", "tree_bark", "wine_lees")) {
            sources.add(OWN + item);
        }
        FoodTools.MOLDS.forEach(mold -> sources.add(OWN + mold.id()));
        return sources;
    }

    /** Separate what-if column for packaging and premixes. Only the external feedstocks of additives/08 §B
     * are supplied, never polymers, catalysts or other processing products. */
    static Set<String> withIndustrialInputs(Set<String> ownSources) {
        Set<String> supplied = new HashSet<>(ownSources);
        supplied.add("fluid:" + OWN + "crude_oil");
        for (String material : List.of("coke", "nickel", "silver", "cobalt", "zinc", "platinum", "rhodium",
                "palladium", "vanadium", "molybdenum", "bismuth", "tungsten", "tin", "lead", "aluminum")) {
            supplied.add("#" + OWN + "materials/" + material);
        }
        return supplied;
    }

    /** Follow the actual drops of I44/I55, not every registered item or material. */
    static void addHarvests(Set<String> sources, SourceTable.Data world) {
        Consumer<SourceTable.Drop> add = drop -> sources.add(OWN + drop.item());
        world.crops().forEach(crop -> crop.drops().forEach(add));
        world.wild().forEach(plant -> plant.drops().forEach(add));
        for (SourceTable.Tree tree : world.trees()) {
            tree.flower().forEach(add);
            tree.fruit().forEach(add);
            tree.leaf().forEach(add);
            tree.strip().forEach(add);
            tree.wood().forEach(add);
            if (tree.tap() != null) {
                String prefix = tree.tap().kind().equals("fluid") ? "fluid:" : "";
                sources.add(prefix + OWN + tree.tap().result());
            }
        }
        world.gardeniaFlower().forEach(add);
        world.gardeniaFruit().forEach(add);
        world.vanillaDrops().forEach(drop -> sources.add(OWN + drop.item()));
        world.loot().forEach(loot -> sources.add(OWN + loot.item()));
        world.scrape().forEach(scrape -> sources.add(OWN + scrape.item()));
        world.organs().values().forEach(parts -> parts.forEach(add));
        for (SourceTable.Animal animal : world.animals()) {
            add.accept(animal.drop());
            if (animal.lays() != null) {
                sources.add(OWN + animal.lays());
            }
        }
    }
}

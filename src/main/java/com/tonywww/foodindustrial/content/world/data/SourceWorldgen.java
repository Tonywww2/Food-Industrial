package com.tonywww.foodindustrial.content.world.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Features;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.world.source.SourceBlocks;
import com.tonywww.foodindustrial.content.world.source.SourceTable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.tonywww.foodindustrial.core.datagen.Features.allOf;
import static com.tonywww.foodindustrial.core.datagen.Features.configured;
import static com.tonywww.foodindustrial.core.datagen.Features.count;
import static com.tonywww.foodindustrial.core.datagen.Features.heightmap;
import static com.tonywww.foodindustrial.core.datagen.Features.matchingBlocks;
import static com.tonywww.foodindustrial.core.datagen.Features.placement;
import static com.tonywww.foodindustrial.core.datagen.Features.predicateFilter;
import static com.tonywww.foodindustrial.core.datagen.Features.randomOffset;
import static com.tonywww.foodindustrial.core.datagen.Features.rarity;
import static com.tonywww.foodindustrial.core.datagen.Features.simpleBlock;
import static com.tonywww.foodindustrial.core.datagen.Features.simpleProvider;
import static com.tonywww.foodindustrial.core.datagen.Features.state;
import static com.tonywww.foodindustrial.core.datagen.Features.wouldSurvive;

/**
 * World generation of the I44 plants: a tree feature per tree (grown by its sapling too), a patch per bush, wild herb
 * and wild crop, and one biome modifier per biome group listing them. Trees spawn with leaves at mixed ages, bushes
 * and herbs grown. I44 sets the default rarities to 1 in 8 chunks for trees, 1 in 32 for bushes and 1 in 24 for herbs.
 */
public final class SourceWorldgen {
    private static final String NS = ModInfo.MOD_ID;
    private static final String VEGETATION = "vegetal_decoration";

    private SourceWorldgen() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        SourceTable.Data data = SourceTable.get();
        Map<String, List<String>> byGroup = new LinkedHashMap<>();
        for (SourceBlocks.TreeBlocks tree : SourceBlocks.trees()) {
            SourceTable.Tree t = tree.tree();
            String name;
            if (tree.bush() != null) {
                name = t.id() + "_bush";
                patch(sink, name, state(name, "age", "3"), t.rarity());
            } else {
                name = SourceBlocks.treeFeature(t);
                tree(sink, t);
            }
            byGroup.computeIfAbsent(t.biome(), key -> new ArrayList<>()).add(name);
        }
        for (SourceBlocks.WildBlocks wild : SourceBlocks.wild()) {
            String name = "wild_" + wild.wild().id();
            patch(sink, name, state(name, "age", "3"), wild.wild().rarity());
            byGroup.computeIfAbsent(wild.wild().biome(), key -> new ArrayList<>()).add(name);
        }
        for (SourceBlocks.CropBlocks crop : SourceBlocks.crops()) {
            if (crop.wild() != null) {
                String name = "wild_" + crop.crop().id();
                patch(sink, name, state(name, null, null), 16);
                byGroup.computeIfAbsent(crop.crop().wild(), key -> new ArrayList<>()).add(name);
            }
        }
        nests(sink);
        byGroup.forEach((group, features) -> {
            JsonArray list = new JsonArray();
            features.forEach(feature -> list.add(NS + ":" + feature));
            Features.biomeModifier(sink, "sources_" + group, data.biomes().get(group).biomes(), list, VEGETATION);
        });
    }

    /** A tree: vanilla trunk or own log; oak-like blob, spruce-like cone (conifer) or acacia-like fork (palm). */
    private static void tree(PlatformDatagen.Sink sink, SourceTable.Tree tree) {
        JsonObject config = new JsonObject();
        String log = tree.ownLog() ? NS + ":" + tree.id() + "_log" : "minecraft:" + tree.trunk() + "_log";
        JsonObject trunkState = new JsonObject();
        trunkState.addProperty("Name", log);
        JsonObject axis = new JsonObject();
        axis.addProperty("axis", "y");
        trunkState.add("Properties", axis);
        config.add("trunk_provider", simpleProvider(trunkState));
        JsonObject trunk = new JsonObject();
        JsonObject foliage = new JsonObject();
        JsonObject size = new JsonObject();
        size.addProperty("type", "minecraft:two_layers_feature_size");
        size.addProperty("lower_size", 0);
        switch (tree.form()) {
            case "conifer" -> {
                trunk.addProperty("type", "minecraft:straight_trunk_placer");
                trunk.addProperty("base_height", 6);
                trunk.addProperty("height_rand_a", 2);
                trunk.addProperty("height_rand_b", 1);
                foliage.addProperty("type", "minecraft:spruce_foliage_placer");
                foliage.add("radius", PlatformDatagen.uniformInt(2, 3));
                foliage.add("offset", PlatformDatagen.uniformInt(0, 2));
                foliage.add("trunk_height", PlatformDatagen.uniformInt(1, 2));
                size.addProperty("limit", 2);
                size.addProperty("upper_size", 2);
            }
            case "palm" -> {
                trunk.addProperty("type", "minecraft:forking_trunk_placer");
                trunk.addProperty("base_height", 5);
                trunk.addProperty("height_rand_a", 2);
                trunk.addProperty("height_rand_b", 2);
                foliage.addProperty("type", "minecraft:acacia_foliage_placer");
                foliage.addProperty("radius", 2);
                foliage.addProperty("offset", 0);
                size.addProperty("limit", 1);
                size.addProperty("upper_size", 2);
            }
            default -> {
                trunk.addProperty("type", "minecraft:straight_trunk_placer");
                trunk.addProperty("base_height", 4);
                trunk.addProperty("height_rand_a", 2);
                trunk.addProperty("height_rand_b", 0);
                foliage.addProperty("type", "minecraft:blob_foliage_placer");
                foliage.addProperty("radius", 2);
                foliage.addProperty("offset", 0);
                foliage.addProperty("height", 3);
                size.addProperty("limit", 1);
                size.addProperty("upper_size", 1);
            }
        }
        config.add("trunk_placer", trunk);
        config.add("foliage_placer", foliage);
        config.add("minimum_size", size);
        // leaves at mixed ages, so some trees are found in flower or fruit
        JsonArray entries = new JsonArray();
        int[][] weights = {{0, 3}, {1, 1}, {2, 1}, {3, 1}};
        for (int[] weight : weights) {
            JsonObject leaves = state(tree.id() + "_leaves", "age", String.valueOf(weight[0]));
            JsonObject properties = leaves.getAsJsonObject("Properties");
            properties.addProperty("distance", "7");
            properties.addProperty("persistent", "false");
            properties.addProperty("waterlogged", "false");
            JsonObject entry = new JsonObject();
            entry.addProperty("weight", weight[1]);
            entry.add("data", leaves);
            entries.add(entry);
        }
        JsonObject weighted = new JsonObject();
        weighted.addProperty("type", "minecraft:weighted_state_provider");
        weighted.add("entries", entries);
        config.add("foliage_provider", weighted);
        config.add("decorators", new JsonArray());
        config.addProperty("ignore_vines", true);
        PlatformDatagen.treeBelowTrunk(config);
        String name = SourceBlocks.treeFeature(tree);
        configured(sink, name, "minecraft:tree", config);
        JsonArray placements = new JsonArray();
        placements.add(rarity(tree.rarity()));
        placements.add(placement("minecraft:in_square"));
        JsonObject water = placement("minecraft:surface_water_depth_filter");
        water.addProperty("max_water_depth", 0);
        placements.add(water);
        placements.add(heightmap("OCEAN_FLOOR"));
        placements.add(predicateFilter(wouldSurvive(state(tree.id() + "_sapling", "stage", "0"))));
        placements.add(placement("minecraft:biome"));
        Features.placed(sink, name, name, placements);
    }

    /** Swiftlet nests on rock faces in mountains, Y 64–192: one feature per facing (the facing is the wall). */
    private static void nests(PlatformDatagen.Sink sink) {
        JsonArray features = new JsonArray();
        for (String facing : List.of("north", "east", "south", "west")) {
            String name = SourceBlocks.NEST_ID + "_" + facing;
            JsonObject state = state(SourceBlocks.NEST_ID, "facing", facing);
            simpleBlock(sink, name, state);
            JsonArray placements = new JsonArray();
            placements.add(count(24));
            placements.add(placement("minecraft:in_square"));
            placements.add(Features.heightRange(64, 192));
            placements.add(placement("minecraft:biome"));
            placements.add(predicateFilter(allOf(matchingBlocks("minecraft:air"), wouldSurvive(state))));
            Features.placed(sink, name, name, placements);
            features.add(NS + ":" + name);
        }
        Features.biomeModifier(sink, "sources_nests", List.of("minecraft:windswept_hills", "minecraft:windswept_gravelly_hills",
            "minecraft:stony_peaks", "minecraft:jagged_peaks", "minecraft:stony_shore"), features, VEGETATION);
    }

    /** A patch on the surface, like vanilla's berry bushes (32 tries, ±7 across, ±3 up). */
    private static void patch(PlatformDatagen.Sink sink, String name, JsonObject state, int rarity) {
        simpleBlock(sink, name, state);
        JsonArray placements = new JsonArray();
        placements.add(rarity(rarity));
        placements.add(placement("minecraft:in_square"));
        placements.add(heightmap("WORLD_SURFACE_WG"));
        placements.add(placement("minecraft:biome"));
        placements.add(count(32));
        placements.add(randomOffset(PlatformDatagen.uniformInt(-7, 7), PlatformDatagen.uniformInt(-3, 3)));
        placements.add(predicateFilter(allOf(matchingBlocks("minecraft:air"), wouldSurvive(state))));
        Features.placed(sink, name, name, placements);
    }
}

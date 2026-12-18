package com.tonywww.foodindustrial.content.world.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.content.material.tags.TagPlan;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import com.tonywww.foodindustrial.content.world.ModWorldBlocks.Entry;
import com.tonywww.foodindustrial.content.world.ModWorldBlocks.Kind;
import com.tonywww.foodindustrial.content.world.ModWorldBlocks;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.tonywww.foodindustrial.core.datagen.Json.array;
import static com.tonywww.foodindustrial.core.datagen.Loot.alternatives;
import static com.tonywww.foodindustrial.core.datagen.Loot.anyOf;
import static com.tonywww.foodindustrial.core.datagen.Loot.condition;
import static com.tonywww.foodindustrial.core.datagen.Loot.fortune;
import static com.tonywww.foodindustrial.core.datagen.Loot.fortuneBinomial;
import static com.tonywww.foodindustrial.core.datagen.Loot.fortuneUniform;
import static com.tonywww.foodindustrial.core.datagen.Loot.function;
import static com.tonywww.foodindustrial.core.datagen.Loot.inverted;
import static com.tonywww.foodindustrial.core.datagen.Loot.item;
import static com.tonywww.foodindustrial.core.datagen.Loot.pool;
import static com.tonywww.foodindustrial.core.datagen.Loot.shears;
import static com.tonywww.foodindustrial.core.datagen.Loot.shearsOrSilkTouch;
import static com.tonywww.foodindustrial.core.datagen.Loot.silkTouch;
import static com.tonywww.foodindustrial.core.datagen.Loot.stateIs;
import static com.tonywww.foodindustrial.core.datagen.Loot.tableBonus;

/**
 * Data generation for the world blocks: 26.1 item definitions, loot tables (vanilla's oak, carrot,
 * cocoa, sweet berry, coal ore and gold ore tables with our ids), vanilla and common block and item tags, the rubber
 * wood crafting recipes and the smelting recipes of the metals. Block states and models are common resources ({@code tools/models/world_assets.py}).
 */
public final class ModWorldData {
    private static final String NS = ModInfo.MOD_ID;
    /** Tag of the four rubber logs and woods, like vanilla's {@code oak_logs}. */
    static final String RUBBER_LOGS = NS + ":rubber_logs";
    static final String RUBBER_PLANKS = NS + ":rubber_planks";

    private ModWorldData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        for (Entry entry : ModWorldBlocks.all()) {
            if (entry.item() != null) {
                Models.itemDefinition(sink, entry.id());
            }
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, entry.id(), loot(entry));
        }
        for (ModWorldBlocks.Crop crop : ModWorldBlocks.crops()) {
            Models.itemDefinition(sink, crop.id());
        }
        Models.itemDefinition(sink, "gardenia_fruit");
        Models.itemDefinition(sink, "vanilla_pod");
        for (ModWorldBlocks.Metal metal : ModWorldBlocks.metals()) {
            Models.itemDefinition(sink, metal.metal().rawId());
            Models.itemDefinition(sink, metal.metal().ingotId());
        }
        Models.itemDefinition(sink, "coke");
        tags(sink);
        recipes(sink);
    }

    // ------------------------------------------------------------------ loot

    private static JsonObject loot(Entry entry) {
        String self = NS + ":" + entry.id();
        String produce = entry.produce() == null ? null : PlatformTags.itemId(entry.produce().get());
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        switch (entry.kind()) {
            case ORE -> {
                if (entry == ModWorldBlocks.SULFUR_ORE || ModWorldBlocks.metal(entry) != null) {
                    // vanilla's gold ore table: Silk Touch keeps the ore, else the drop with Fortune's ore bonus
                    JsonObject silk = item(self);
                    silk.add("conditions", array(silkTouch()));
                    JsonObject drop = item(entry == ModWorldBlocks.SULFUR_ORE ? PlatformTags.itemId(ModMaterials.get("sulfur").item().get()) : produce);
                    drop.add("functions", array(fortune("minecraft:ore_drops"), function("minecraft:explosion_decay")));
                    pools.add(pool(array(alternatives(silk, drop)), null));
                } else {
                    pools.add(Loot.selfPool(self));
                }
            }
            case REEF -> {
                // foods/23: oysters ×1–3; Silk Touch or shears keep the reef
                JsonObject keep = item(self);
                keep.add("conditions", array(anyOf(silkTouch(), shears())));
                JsonObject drop = item(produce);
                drop.add("functions", array(setCountUniform(1, 3), function("minecraft:explosion_decay")));
                pools.add(pool(array(alternatives(keep, drop)), null));
            }
            case DEPOSIT, CLAY_DEPOSIT -> {
                // I44: the lump, Silk Touch keeps the block
                JsonObject silk = item(self);
                silk.add("conditions", array(silkTouch()));
                JsonObject drop = item(produce);
                drop.add("functions", array(function("minecraft:explosion_decay")));
                pools.add(pool(array(alternatives(silk, drop)), null));
            }
            case SLAB -> {
                JsonObject item = item(self);
                JsonObject doubled = setCount(2);
                doubled.add("conditions", array(stateIs(self, "type", "double")));
                item.add("functions", array(doubled, function("minecraft:explosion_decay")));
                pools.add(pool(array(item), null));
            }
            case DOOR -> {
                JsonObject item = item(self);
                item.add("conditions", array(stateIs(self, "half", "lower")));
                pools.add(pool(array(item), array(condition("minecraft:survives_explosion"))));
            }
            case LEAVES -> leaves(pools, self);
            case CROP -> {
                table.add("functions", array(function("minecraft:explosion_decay")));
                pools.add(pool(array(item(produce)), null));
                JsonObject bonus = item(produce);
                bonus.add("functions", array(fortuneBinomial(3, 0.5714286)));
                pools.add(pool(array(bonus), array(stateIs(self, "age", "7"))));
                if (entry == ModWorldBlocks.PADDY.crop()) {
                    // the straw of the harvest, where Farmer's Delight is missing too (additives/08 §A, 2026-11-25)
                    JsonObject straw = item(NS + ":straw");
                    straw.add("functions", array(setCountUniform(1, 2)));
                    pools.add(pool(array(straw), array(stateIs(self, "age", "7"))));
                }
            }
            case WILD_PLANT -> {
                JsonObject item = item(produce);
                item.add("functions", array(setCountUniform(1, 2), function("minecraft:explosion_decay")));
                pools.add(pool(array(item), null));
            }
            case BUSH -> {
                table.add("functions", array(function("minecraft:explosion_decay")));
                pools.add(bushPool(self, produce, 3, 2, 3));
                // I44: the gardenia flowers at age 2 (08 §C), fruits at age 3
                pools.add(bushPool(self, NS + ":gardenia_flower", 2, 1, 2));
            }
            case POD -> {
                JsonObject item = item(produce);
                JsonObject three = setCount(3);
                three.add("conditions", array(stateIs(self, "age", "2")));
                item.add("functions", array(three, function("minecraft:explosion_decay")));
                pools.add(pool(array(item), null));
            }
            default -> pools.add(Loot.selfPool(self));
        }
        table.add("pools", pools);
        table.addProperty("random_sequence", NS + ":blocks/" + entry.id());
        return table;
    }

    private static void leaves(JsonArray pools, String self) {
        JsonObject shearsOrSilk = shearsOrSilkTouch();
        JsonObject leaves = item(self);
        leaves.add("conditions", array(shearsOrSilk));
        JsonObject sapling = item(NS + ":rubber_sapling");
        sapling.add("conditions", array(condition("minecraft:survives_explosion"), tableBonus(0.05, 0.0625, 0.083333336, 0.1)));
        pools.add(pool(array(alternatives(leaves, sapling)), null));
        JsonObject stick = item("minecraft:stick");
        stick.add("conditions", array(tableBonus(0.02, 0.022222223, 0.025, 0.033333335, 0.1)));
        stick.add("functions", array(setCountUniform(1, 2), function("minecraft:explosion_decay")));
        pools.add(pool(array(stick), array(inverted(shearsOrSilk))));
    }

    private static JsonObject bushPool(String self, String fruit, int age, int min, int max) {
        JsonObject pool = pool(array(item(fruit)), array(stateIs(self, "age", Integer.toString(age))));
        pool.add("functions", array(setCountUniform(min, max), fortuneUniform(1)));
        return pool;
    }

    private static JsonObject setCount(int count) {
        JsonObject function = function("minecraft:set_count");
        function.addProperty("count", (double) count);
        function.addProperty("add", false);
        return function;
    }

    private static JsonObject setCountUniform(int min, int max) {
        JsonObject count = new JsonObject();
        count.addProperty("type", "minecraft:uniform");
        count.addProperty("min", (double) min);
        count.addProperty("max", (double) max);
        JsonObject function = function("minecraft:set_count");
        function.add("count", count);
        function.addProperty("add", false);
        return function;
    }

    // ------------------------------------------------------------------ tags

    private static void tags(PlatformDatagen.Sink sink) {
        Map<String, List<String>> blocks = new LinkedHashMap<>();
        Map<String, List<String>> items = new LinkedHashMap<>();
        Set<Kind> wood = EnumSet.of(Kind.LOG, Kind.WOOD, Kind.PLANKS, Kind.STAIRS, Kind.SLAB, Kind.FENCE, Kind.FENCE_GATE,
            Kind.DOOR, Kind.TRAPDOOR, Kind.PRESSURE_PLATE, Kind.BUTTON);
        for (Entry entry : ModWorldBlocks.all()) {
            String id = NS + ":" + entry.id();
            Kind kind = entry.kind();
            switch (kind) {
                case ORE, DEPOSIT -> add(blocks, "minecraft:mineable/pickaxe", id);
                case CLAY_DEPOSIT -> add(blocks, "minecraft:mineable/shovel", id);
                case CRUST, SOIL -> add(blocks, "minecraft:mineable/shovel", id);
                case CROP -> {
                    add(blocks, "minecraft:crops", id);
                    add(blocks, "minecraft:maintains_farmland", id);
                    add(blocks, "minecraft:bee_growables", id);
                }
                case BUSH -> add(blocks, "minecraft:bee_growables", id);
                case LEAVES -> {
                    add(blocks, "minecraft:mineable/hoe", id);
                    add(blocks, "minecraft:replaceable_by_trees", id);
                }
                default -> {
                }
            }
            if (wood.contains(kind)) {
                add(blocks, "minecraft:mineable/axe", id);
            }
            String vanilla = switch (kind) {
                case LOG, WOOD -> RUBBER_LOGS;
                case PLANKS -> "minecraft:planks";
                case STAIRS -> "minecraft:wooden_stairs";
                case SLAB -> "minecraft:wooden_slabs";
                case FENCE -> "minecraft:wooden_fences";
                case FENCE_GATE -> "minecraft:fence_gates";
                case DOOR -> "minecraft:wooden_doors";
                case TRAPDOOR -> "minecraft:wooden_trapdoors";
                case PRESSURE_PLATE -> "minecraft:wooden_pressure_plates";
                case BUTTON -> "minecraft:wooden_buttons";
                case LEAVES -> "minecraft:leaves";
                case SAPLING -> "minecraft:saplings";
                default -> null;
            };
            if (vanilla != null) {
                add(blocks, vanilla, id);
                add(items, vanilla, id);
            }
        }
        metalTags(blocks, items);
        add(blocks, "minecraft:logs_that_burn", "#" + RUBBER_LOGS);
        add(items, "minecraft:logs_that_burn", "#" + RUBBER_LOGS);
        add(items, RUBBER_PLANKS, NS + ":" + ModWorldBlocks.RUBBER_PLANKS.id());
        SharedTags.blocks().forEach((tag, values) -> values.forEach(value -> add(blocks, tag, value)));
        SharedTags.items().forEach((tag, values) -> values.forEach(value -> add(items, tag, value)));
        write(sink, PlatformDatagen.Kind.BLOCK_TAG, blocks);
        write(sink, PlatformDatagen.Kind.ITEM_TAG, items);
    }

    /**
     * The metal ores and their items in the common tags of both conventions on every node (additives/08 rule 5,
     * silver 2026-12-16, the other metals 2026-12-17): ores, raw materials and ingots, as vanilla's gold; the ores need an
     * iron pickaxe. Oil shale needs a stone pickaxe; coke joins the common coke tags that {@code materials/coke} imports
     * (08 §B), so other mods' recipes take it too.
     */
    private static void metalTags(Map<String, List<String>> blocks, Map<String, List<String>> items) {
        for (ModWorldBlocks.Metal metal : ModWorldBlocks.metals()) {
            String id = metal.metal().id();
            String ore = NS + ":" + metal.ore().id();
            add(blocks, "minecraft:needs_iron_tool", ore);
            for (String common : TagPlan.COMMON) {
                add(blocks, common + ":ores/" + id, ore);
                add(items, common + ":ores/" + id, ore);
                add(items, common + ":raw_materials/" + id, PlatformTags.itemId(metal.raw().get()));
                add(items, common + ":ingots/" + id, PlatformTags.itemId(metal.ingot().get()));
            }
        }
        add(blocks, "minecraft:needs_stone_tool", NS + ":" + ModWorldBlocks.OIL_SHALE.id());
        String coke = PlatformTags.itemId(ModWorldBlocks.COKE.get());
        for (String common : TagPlan.COMMON) {
            add(items, common + ":coal_coke", coke);
            add(items, common + ":gems/coke", coke);
        }
    }

    private static void add(Map<String, List<String>> tags, String tag, String value) {
        tags.computeIfAbsent(tag, key -> new ArrayList<>()).add(value);
    }

    private static void write(PlatformDatagen.Sink sink, PlatformDatagen.Kind kind, Map<String, List<String>> tags) {
        tags.forEach((tag, values) -> {
            JsonArray array = new JsonArray();
            values.forEach(array::add);
            JsonObject json = new JsonObject();
            json.addProperty("replace", false);
            json.add("values", array);
            int colon = tag.indexOf(':');
            sink.json(kind, tag.substring(0, colon), tag.substring(colon + 1), json);
        });
    }

    // ------------------------------------------------------------------ recipes

    private static void recipes(PlatformDatagen.Sink sink) {
        String planks = "#" + RUBBER_PLANKS;
        String stick = "#" + PlatformDatagen.commonTagNamespace() + ":rods/wooden";
        shapeless(sink, "rubber_planks", "building", "planks", 4, "#" + RUBBER_LOGS);
        shaped(sink, "rubber_wood", "building", "bark", 3, Map.of('#', NS + ":rubber_log"), "##", "##");
        shaped(sink, "stripped_rubber_wood", "building", "bark", 3, Map.of('#', NS + ":stripped_rubber_log"), "##", "##");
        shaped(sink, "rubber_stairs", "building", "wooden_stairs", 4, Map.of('#', planks), "#  ", "## ", "###");
        shaped(sink, "rubber_slab", "building", "wooden_slab", 6, Map.of('#', planks), "###");
        shaped(sink, "rubber_fence", "misc", "wooden_fence", 3, Map.of('W', planks, '#', stick), "W#W", "W#W");
        shaped(sink, "rubber_fence_gate", "redstone", "wooden_fence_gate", 1, Map.of('W', planks, '#', stick), "#W#", "#W#");
        shaped(sink, "rubber_door", "redstone", "wooden_door", 3, Map.of('#', planks), "##", "##", "##");
        shaped(sink, "rubber_trapdoor", "redstone", "wooden_trapdoor", 2, Map.of('#', planks), "###", "###");
        shaped(sink, "rubber_pressure_plate", "redstone", "wooden_pressure_plate", 1, Map.of('#', planks), "##");
        shapeless(sink, "rubber_button", "redstone", "wooden_button", 1, planks);
        metalSmelting(sink);
    }

    /** Each raw metal and metal ore smelts and blasts into its ingot with vanilla gold's experience and times. */
    private static void metalSmelting(PlatformDatagen.Sink sink) {
        for (ModWorldBlocks.Metal metal : ModWorldBlocks.metals()) {
            String name = metal.metal().ingotId();
            String ingot = PlatformTags.itemId(metal.ingot().get());
            String raw = PlatformTags.itemId(metal.raw().get());
            String ore = NS + ":" + metal.ore().id();
            for (String[] input : new String[][]{{raw, metal.metal().rawId()}, {ore, metal.ore().id()}}) {
                sink.json(PlatformDatagen.Kind.RECIPE, NS, name + "_from_smelting_" + input[1],
                    Crafting.cooking("minecraft:smelting", input[0], ingot, 1.0F, 200, name));
                sink.json(PlatformDatagen.Kind.RECIPE, NS, name + "_from_blasting_" + input[1],
                    Crafting.cooking("minecraft:blasting", input[0], ingot, 1.0F, 100, name));
            }
        }
    }

    private static void shaped(PlatformDatagen.Sink sink, String result, String category, String group, int count,
                               Map<Character, String> key, String... pattern) {
        JsonObject recipe = Crafting.shaped(category, result, count, key, pattern);
        recipe.addProperty("group", group);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, result, recipe);
    }

    private static void shapeless(PlatformDatagen.Sink sink, String result, String category, String group, int count, String input) {
        JsonObject recipe = Crafting.shapeless(category, result, count, input);
        recipe.addProperty("group", group);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, result, recipe);
    }
}

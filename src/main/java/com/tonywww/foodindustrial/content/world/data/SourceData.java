package com.tonywww.foodindustrial.content.world.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.data.PlatformEnchantments;
import com.tonywww.foodindustrial.platform.data.PlatformTrades;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.world.source.SourceBlocks;
import com.tonywww.foodindustrial.content.world.source.SourceTable;

import java.util.List;

import static com.tonywww.foodindustrial.core.datagen.Json.array;
import static com.tonywww.foodindustrial.core.datagen.Loot.alternatives;
import static com.tonywww.foodindustrial.core.datagen.Loot.condition;
import static com.tonywww.foodindustrial.core.datagen.Loot.fortuneUniform;
import static com.tonywww.foodindustrial.core.datagen.Loot.function;
import static com.tonywww.foodindustrial.core.datagen.Loot.inverted;
import static com.tonywww.foodindustrial.core.datagen.Loot.item;
import static com.tonywww.foodindustrial.core.datagen.Loot.pool;
import static com.tonywww.foodindustrial.core.datagen.Loot.shearsOrSilkTouch;
import static com.tonywww.foodindustrial.core.datagen.Loot.silkTouch;
import static com.tonywww.foodindustrial.core.datagen.Loot.stateIs;
import static com.tonywww.foodindustrial.core.datagen.Loot.tableBonus;

/**
 * Data of the I44 plants: loot tables, 26.1 item definitions, the W02 tapping recipes of the own logs, the zongzi leaf
 * recipe and the 26.1 villager trades. Their tags are declared by {@code SourceBlocks} and written by {@code ModWorldData}.
 */
public final class SourceData {
    private static final String NS = ModInfo.MOD_ID;

    private SourceData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        for (SourceBlocks.CropBlocks crop : SourceBlocks.crops()) {
            SourceTable.Crop c = crop.crop();
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, c.id() + "_crop", cropLoot(c));
            if (crop.wild() != null) {
                sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, "wild_" + c.id(), table("wild_" + c.id(),
                    pool(array(counted(c.plant(), 1, 2)), null)));
            }
        }
        for (SourceTable.NewItem item : SourceTable.get().items().values()) {
            Models.itemDefinition(sink, item.id());
        }
        for (SourceBlocks.WildBlocks wild : SourceBlocks.wild()) {
            String id = "wild_" + wild.wild().id();
            Models.itemDefinition(sink, id);
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, id, plantLoot(id, wild.wild().drops(), List.of()));
        }
        for (SourceBlocks.TreeBlocks tree : SourceBlocks.trees()) {
            SourceTable.Tree t = tree.tree();
            if (tree.bush() != null) {
                Models.itemDefinition(sink, t.id() + "_bush");
                List<SourceTable.Drop> flowers = t.fruit().isEmpty() ? List.of() : t.flower();
                List<SourceTable.Drop> ripe = t.fruit().isEmpty() ? t.flower() : t.fruit();
                sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, t.id() + "_bush", bushLoot(t.id() + "_bush", ripe, flowers));
                continue;
            }
            Models.itemDefinition(sink, t.id() + "_sapling");
            Models.itemDefinition(sink, t.id() + "_leaves");
            if (t.tap() != null && t.tap().onLeaves()) {
                sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/tap_" + t.id(), tapRecipe(t));
            }
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, t.id() + "_sapling", table(t.id() + "_sapling", Loot.selfPool(NS + ":" + t.id() + "_sapling")));
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, t.id() + "_leaves", leavesLoot(t.id()));
            if (tree.log() != null) {
                Models.itemDefinition(sink, t.id() + "_log");
                sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, t.id() + "_log", logLoot(t));
                if (t.tap() != null) {
                    sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/tap_" + t.id(), tapRecipe(t));
                }
            }
        }
        for (SourceTable.Scrape scrape : SourceTable.get().scrape()) {
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", NS + ":harvesting");
            recipe.addProperty("block", "#" + NS + ":harvest/" + scrape.item());
            recipe.add("tool", PlatformDatagen.ingredient("#" + NS + ":knives"));
            JsonObject result = new JsonObject();
            result.addProperty("item", NS + ":" + scrape.item());
            recipe.add("result", result);
            recipe.addProperty("cooldown", 6000);
            sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/scrape_" + scrape.item(), recipe);
        }
        // the swiftlet nest: swallowroot when broken (Silk Touch keeps it), or scraped with a knife, resting 12,000 ticks
        Models.itemDefinition(sink, SourceBlocks.NEST_ID);
        JsonObject nestBlock = item(NS + ":" + SourceBlocks.NEST_ID);
        nestBlock.add("conditions", array(silkTouch()));
        sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, SourceBlocks.NEST_ID, table(SourceBlocks.NEST_ID,
            pool(array(alternatives(nestBlock, counted("swallowroot", 1, 2))), null)));
        JsonObject scrapeNest = new JsonObject();
        scrapeNest.addProperty("type", NS + ":harvesting");
        scrapeNest.addProperty("block", NS + ":" + SourceBlocks.NEST_ID);
        scrapeNest.add("tool", PlatformDatagen.ingredient("#" + NS + ":knives"));
        JsonObject root = new JsonObject();
        root.addProperty("item", NS + ":swallowroot");
        scrapeNest.add("result", root);
        scrapeNest.addProperty("cooldown", 12000);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/scrape_swallowroot", scrapeNest);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "zongzi_leaf", Crafting.shapeless("misc", "zongzi_leaf", 2, "minecraft:bamboo"));
        PlatformTrades.generate(sink);
        PlatformEnchantments.generate(sink);
    }

    // ------------------------------------------------------------------ loot

    /** Ripe: every drop, fortune adding to the first; unripe: the planted item back. */
    private static JsonObject cropLoot(SourceTable.Crop crop) {
        String self = NS + ":" + crop.id() + "_crop";
        JsonArray pools = new JsonArray();
        JsonObject seed = item(NS + ":" + crop.plant());
        pools.add(pool(array(seed), array(inverted(stateIs(self, "age", "7")))));
        boolean first = true;
        for (SourceTable.Drop drop : crop.drops()) {
            JsonObject entry = counted(drop.item(), Math.max(first ? 1 : 0, drop.min()), drop.max());
            if (first) {
                entry.getAsJsonArray("functions").add(fortuneUniform(1));
            }
            pools.add(pool(array(entry), array(stateIs(self, "age", "7"))));
            first = false;
        }
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        table.add("pools", pools);
        table.add("functions", array(function("minecraft:explosion_decay")));
        table.addProperty("random_sequence", NS + ":blocks/" + crop.id() + "_crop");
        return table;
    }

    /** Wild herb: shears (or Silk Touch) take the plant; otherwise the products when grown (age 3). */
    private static JsonObject plantLoot(String id, List<SourceTable.Drop> ripe, List<SourceTable.Drop> flowers) {
        String self = NS + ":" + id;
        JsonObject shearsOrSilk = shearsOrSilkTouch();
        JsonObject plant = item(self);
        plant.add("conditions", array(shearsOrSilk));
        JsonArray pools = new JsonArray();
        pools.add(pool(array(plant), null));
        JsonObject notShears = inverted(shearsOrSilk);
        for (SourceTable.Drop drop : ripe) {
            pools.add(pool(array(counted(drop.item(), Math.max(1, drop.min()), drop.max())), array(notShears, stateIs(self, "age", "3"))));
        }
        for (SourceTable.Drop drop : flowers) {
            pools.add(pool(array(counted(drop.item(), Math.max(1, drop.min()), drop.max())), array(notShears, stateIs(self, "age", "2"))));
        }
        return table(id, pools);
    }

    /** Bush: always itself (to replant), plus what is ripe on it. */
    private static JsonObject bushLoot(String id, List<SourceTable.Drop> ripe, List<SourceTable.Drop> flowers) {
        String self = NS + ":" + id;
        JsonArray pools = new JsonArray();
        pools.add(Loot.selfPool(NS + ":" + id));
        for (SourceTable.Drop drop : ripe) {
            pools.add(pool(array(counted(drop.item(), Math.max(1, drop.min()), drop.max())), array(stateIs(self, "age", "3"))));
        }
        for (SourceTable.Drop drop : flowers) {
            pools.add(pool(array(counted(drop.item(), Math.max(1, drop.min()), drop.max())), array(stateIs(self, "age", "2"))));
        }
        return table(id, pools);
    }

    /** Vanilla oak leaves: the leaves with shears or Silk Touch, else a sapling now and then and sticks. */
    private static JsonObject leavesLoot(String tree) {
        String self = NS + ":" + tree + "_leaves";
        JsonObject shearsOrSilk = shearsOrSilkTouch();
        JsonObject leaves = item(self);
        leaves.add("conditions", array(shearsOrSilk));
        JsonObject sapling = item(NS + ":" + tree + "_sapling");
        sapling.add("conditions", array(condition("minecraft:survives_explosion"), tableBonus(0.05, 0.0625, 0.083333336, 0.1)));
        JsonArray pools = new JsonArray();
        pools.add(pool(array(alternatives(leaves, sapling)), null));
        JsonObject stick = counted("minecraft:stick", 1, 2);
        stick.add("conditions", array(tableBonus(0.02, 0.022222223, 0.025, 0.033333335, 0.1)));
        pools.add(pool(array(stick), array(inverted(shearsOrSilk))));
        return table(tree + "_leaves", pools);
    }

    /** Own log: the wood product (Silk Touch keeps the log), or the log itself. */
    private static JsonObject logLoot(SourceTable.Tree tree) {
        String id = tree.id() + "_log";
        if (tree.wood().isEmpty()) {
            return table(id, Loot.selfPool(NS + ":" + id));
        }
        JsonObject log = item(NS + ":" + id);
        log.add("conditions", array(silkTouch()));
        SourceTable.Drop drop = tree.wood().get(0);
        JsonObject wood = counted(drop.item(), Math.max(1, drop.min()), drop.max());
        return table(id, pool(array(alternatives(log, wood)), array(condition("minecraft:survives_explosion"))));
    }

    // ------------------------------------------------------------------ recipes

    /**
     * W02 tapping with a knife (H15), a glass bottle in the off hand for fluids and bottled syrups: the own log, or
     * the leaves at the tap's age (the papaya's green fruit, 2026-12-17 user).
     */
    private static JsonObject tapRecipe(SourceTable.Tree tree) {
        SourceTable.Tap tap = tree.tap();
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", NS + ":harvesting");
        recipe.addProperty("block", NS + ":" + tree.id() + (tap.onLeaves() ? "_leaves" : "_log"));
        if (tap.onLeaves()) {
            recipe.addProperty("age", tap.leafAge());
        }
        recipe.add("tool", PlatformDatagen.ingredient("#" + NS + ":knives"));
        if (!tap.kind().equals("item")) {
            recipe.add("container", PlatformDatagen.ingredient("minecraft:glass_bottle"));
        }
        JsonObject result = new JsonObject();
        if (tap.kind().equals("fluid")) {
            result.addProperty("fluid", NS + ":" + tap.result());
            result.addProperty("amount", tap.amount());
        } else {
            result.addProperty("item", NS + ":" + tap.result());
            result.addProperty("count", tap.amount());
        }
        recipe.add("result", result);
        recipe.addProperty("cooldown", 6000);
        return recipe;
    }

    // ------------------------------------------------------------------ helpers

    private static JsonObject table(String id, JsonObject pool) {
        return table(id, array(pool));
    }

    private static JsonObject table(String id, JsonArray pools) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        table.add("pools", pools);
        table.addProperty("random_sequence", NS + ":blocks/" + id);
        return table;
    }

    /** An item of this mod (or {@code minecraft:} when given) with a uniform count and explosion decay. */
    private static JsonObject counted(String item, int min, int max) {
        JsonObject entry = item(item.contains(":") ? item : NS + ":" + item);
        JsonObject count = new JsonObject();
        if (min == max) {
            count.addProperty("count", (double) min);
        } else {
            JsonObject uniform = new JsonObject();
            uniform.addProperty("type", "minecraft:uniform");
            uniform.addProperty("min", (double) min);
            uniform.addProperty("max", (double) max);
            count.add("count", uniform);
        }
        count.addProperty("function", "minecraft:set_count");
        count.addProperty("add", false);
        entry.add("functions", array(count, function("minecraft:explosion_decay")));
        return entry;
    }
}

package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import org.jetbrains.annotations.Nullable;

/**
 * Parts of loot tables in the vanilla format: pools, entries, the tool conditions (Silk Touch, shears) and Fortune's
 * bonus, and the block loot table that drops the block itself.
 */
public final class Loot {
    private Loot() {
    }

    /** A block loot table with one pool: {@code item} (an item id), if the block survives an explosion ({@link #selfPool}). */
    public static JsonObject dropSelf(String item) {
        JsonArray pools = new JsonArray();
        pools.add(selfPool(item));
        JsonObject loot = new JsonObject();
        loot.addProperty("type", "minecraft:block");
        loot.add("pools", pools);
        return loot;
    }

    /** A pool that drops {@code item} (an item id) once, if the block survives an explosion. */
    public static JsonObject selfPool(String item) {
        return pool(Json.array(item(item)), Json.array(condition("minecraft:survives_explosion")));
    }

    /** A pool of one roll with the given entries and conditions ({@code null}: none). */
    public static JsonObject pool(JsonArray entries, @Nullable JsonArray conditions) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        if (conditions != null) {
            pool.add("conditions", conditions);
        }
        pool.add("entries", entries);
        return pool;
    }

    /** An item entry. */
    public static JsonObject item(String id) {
        JsonObject item = new JsonObject();
        item.addProperty("type", "minecraft:item");
        item.addProperty("name", id);
        return item;
    }

    /** A condition of the given type, without parameters. */
    public static JsonObject condition(String type) {
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", type);
        return condition;
    }

    /** A function of the given type, without parameters. */
    public static JsonObject function(String type) {
        JsonObject function = new JsonObject();
        function.addProperty("function", type);
        return function;
    }

    /** {@code minecraft:match_tool} with a tool predicate (e.g. {@code PlatformDatagen.toolIsShears()}). */
    public static JsonObject matchTool(JsonObject predicate) {
        JsonObject condition = condition("minecraft:match_tool");
        condition.add("predicate", predicate);
        return condition;
    }

    /** {@code minecraft:block_state_property}: the block's {@code property} has {@code value}. */
    public static JsonObject stateIs(String block, String property, String value) {
        JsonObject condition = condition("minecraft:block_state_property");
        condition.addProperty("block", block);
        JsonObject properties = new JsonObject();
        properties.addProperty(property, value);
        condition.add("properties", properties);
        return condition;
    }

    /** {@code minecraft:alternatives}: the first child whose conditions pass. */
    public static JsonObject alternatives(JsonObject... children) {
        JsonObject alternatives = new JsonObject();
        alternatives.addProperty("type", "minecraft:alternatives");
        alternatives.add("children", Json.array(children));
        return alternatives;
    }

    /** {@code minecraft:any_of}: one of the terms passes. */
    public static JsonObject anyOf(JsonObject... terms) {
        JsonObject condition = condition("minecraft:any_of");
        condition.add("terms", Json.array(terms));
        return condition;
    }

    /** {@code minecraft:inverted}: {@code term} does not pass (a copy of it, so the term can be used again). */
    public static JsonObject inverted(JsonObject term) {
        JsonObject condition = condition("minecraft:inverted");
        condition.add("term", term.deepCopy());
        return condition;
    }

    /** The tool has Silk Touch. */
    public static JsonObject silkTouch() {
        return matchTool(PlatformDatagen.toolHasSilkTouch());
    }

    /** The tool is shears. */
    public static JsonObject shears() {
        return matchTool(PlatformDatagen.toolIsShears());
    }

    /** Shears or Silk Touch, as vanilla's leaves and grass take themselves. */
    public static JsonObject shearsOrSilkTouch() {
        return anyOf(shears(), silkTouch());
    }

    /** {@code minecraft:apply_bonus} with Fortune and {@code formula}, without parameters ({@code minecraft:ore_drops}). */
    public static JsonObject fortune(String formula) {
        JsonObject bonus = function("minecraft:apply_bonus");
        bonus.addProperty("enchantment", "minecraft:fortune");
        bonus.addProperty("formula", formula);
        return bonus;
    }

    /** Fortune's {@code minecraft:uniform_bonus_count}: up to {@code bonusMultiplier} × the level more. */
    public static JsonObject fortuneUniform(int bonusMultiplier) {
        JsonObject bonus = fortune("minecraft:uniform_bonus_count");
        JsonObject parameters = new JsonObject();
        parameters.addProperty("bonusMultiplier", bonusMultiplier);
        bonus.add("parameters", parameters);
        return bonus;
    }

    /** Fortune's {@code minecraft:binomial_with_bonus_count}: level + {@code extra} tries at {@code probability}. */
    public static JsonObject fortuneBinomial(int extra, double probability) {
        JsonObject bonus = fortune("minecraft:binomial_with_bonus_count");
        JsonObject parameters = new JsonObject();
        parameters.addProperty("extra", extra);
        parameters.addProperty("probability", probability);
        bonus.add("parameters", parameters);
        return bonus;
    }

    /** {@code minecraft:table_bonus} with Fortune: the chance at each level from 0 on. */
    public static JsonObject tableBonus(double... chances) {
        JsonObject condition = condition("minecraft:table_bonus");
        condition.addProperty("enchantment", "minecraft:fortune");
        JsonArray list = new JsonArray();
        for (double chance : chances) {
            list.add(chance);
        }
        condition.add("chances", list);
        return condition;
    }
}

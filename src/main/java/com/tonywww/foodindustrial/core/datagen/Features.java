package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * World generation in the vanilla format: configured and placed features of the mod, their placement modifiers and
 * block predicates, and the loader biome modifiers that add them. Feature and block names are paths in the mod's
 * namespace.
 */
public final class Features {
    private static final String NS = ModInfo.MOD_ID;

    private Features() {
    }

    /** Writes the configured feature {@code name} of {@code type}. */
    public static void configured(PlatformDatagen.Sink sink, String name, String type, JsonObject config) {
        JsonObject feature = new JsonObject();
        feature.addProperty("type", type);
        feature.add("config", config);
        sink.json(PlatformDatagen.Kind.WORLDGEN, NS, "configured_feature/" + name, feature);
    }

    /** Writes the configured feature {@code name} that places one block state ({@code minecraft:simple_block}). */
    public static void simpleBlock(PlatformDatagen.Sink sink, String name, JsonObject state) {
        JsonObject config = new JsonObject();
        config.add("to_place", simpleProvider(state));
        configured(sink, name, "minecraft:simple_block", config);
    }

    /** Writes the placed feature {@code name} of the configured feature {@code feature}. */
    public static void placed(PlatformDatagen.Sink sink, String name, String feature, JsonArray placements) {
        JsonObject placed = new JsonObject();
        placed.addProperty("feature", NS + ":" + feature);
        placed.add("placement", placements);
        sink.json(PlatformDatagen.Kind.WORLDGEN, NS, "placed_feature/" + name, placed);
    }

    /**
     * Writes the loader biome modifier {@code add_<name>}, adding {@code features} (a placed feature id or a list) at the
     * generation step {@code step} to {@code biomes}: a {@code #tag} as a string, or a list of biome ids.
     */
    public static void biomeModifier(PlatformDatagen.Sink sink, String name, Object biomes, JsonElement features, String step) {
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", PlatformDatagen.loaderNamespace() + ":add_features");
        if (biomes instanceof String tag) {
            modifier.addProperty("biomes", tag);
        } else {
            JsonArray list = new JsonArray();
            for (Object biome : (List<?>) biomes) {
                list.add((String) biome);
            }
            modifier.add("biomes", list);
        }
        modifier.add("features", features);
        modifier.addProperty("step", step);
        sink.json(PlatformDatagen.Kind.BIOME_MODIFIER, NS, "add_" + name, modifier);
    }

    /** A block state of the mod's {@code block}, with one property ({@code property} null: none). */
    public static JsonObject state(String block, @Nullable String property, @Nullable String value) {
        JsonObject state = new JsonObject();
        state.addProperty("Name", NS + ":" + block);
        if (property != null) {
            JsonObject properties = new JsonObject();
            properties.addProperty(property, value);
            state.add("Properties", properties);
        }
        return state;
    }

    /** {@code minecraft:simple_state_provider} of one state. */
    public static JsonObject simpleProvider(JsonObject state) {
        JsonObject provider = new JsonObject();
        provider.addProperty("type", "minecraft:simple_state_provider");
        provider.add("state", state);
        return provider;
    }

    /** A placement modifier of the given type, without parameters. */
    public static JsonObject placement(String type) {
        JsonObject placement = new JsonObject();
        placement.addProperty("type", type);
        return placement;
    }

    /** {@code minecraft:count}. */
    public static JsonObject count(int count) {
        JsonObject placement = placement("minecraft:count");
        placement.addProperty("count", count);
        return placement;
    }

    /** {@code minecraft:rarity_filter}: once in {@code chance} chunks. */
    public static JsonObject rarity(int chance) {
        JsonObject placement = placement("minecraft:rarity_filter");
        placement.addProperty("chance", chance);
        return placement;
    }

    /** {@code minecraft:heightmap} of the given heightmap type. */
    public static JsonObject heightmap(String type) {
        JsonObject placement = placement("minecraft:heightmap");
        placement.addProperty("heightmap", type);
        return placement;
    }

    /** {@code minecraft:height_range}, uniform between two absolute heights. */
    public static JsonObject heightRange(int minY, int maxY) {
        JsonObject height = new JsonObject();
        height.addProperty("type", "minecraft:uniform");
        height.add("min_inclusive", absolute(minY));
        height.add("max_inclusive", absolute(maxY));
        JsonObject range = placement("minecraft:height_range");
        range.add("height", height);
        return range;
    }

    /** {@code minecraft:random_offset} with the given spreads (int providers). */
    public static JsonObject randomOffset(JsonElement xz, JsonElement y) {
        JsonObject placement = placement("minecraft:random_offset");
        placement.add("xz_spread", xz);
        placement.add("y_spread", y);
        return placement;
    }

    /** {@code minecraft:block_predicate_filter} with a block predicate. */
    public static JsonObject predicateFilter(JsonObject predicate) {
        JsonObject placement = placement("minecraft:block_predicate_filter");
        placement.add("predicate", predicate);
        return placement;
    }

    /** The block predicate {@code minecraft:all_of}. */
    public static JsonObject allOf(JsonObject... predicates) {
        JsonObject predicate = new JsonObject();
        predicate.addProperty("type", "minecraft:all_of");
        predicate.add("predicates", Json.array(predicates));
        return predicate;
    }

    /** The block predicate {@code minecraft:matching_blocks} of one block. */
    public static JsonObject matchingBlocks(String block) {
        JsonObject predicate = new JsonObject();
        predicate.addProperty("type", "minecraft:matching_blocks");
        predicate.addProperty("blocks", block);
        return predicate;
    }

    /** The block predicate {@code minecraft:would_survive}: the state could stand there. */
    public static JsonObject wouldSurvive(JsonObject state) {
        JsonObject predicate = new JsonObject();
        predicate.addProperty("type", "minecraft:would_survive");
        predicate.add("state", state);
        return predicate;
    }

    /** A vertical anchor at an absolute height. */
    public static JsonObject absolute(int y) {
        JsonObject anchor = new JsonObject();
        anchor.addProperty("absolute", y);
        return anchor;
    }
}

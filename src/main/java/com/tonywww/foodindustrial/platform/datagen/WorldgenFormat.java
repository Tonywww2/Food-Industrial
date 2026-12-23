package com.tonywww.foodindustrial.platform.datagen;

import com.google.gson.JsonElement;
//? if >=26.4 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
*///?}

/**
 * World generation files in the form the running node reads. The generators write vanilla's form up to 26.1, which the nodes
 * up to there read as it is. From 26.4 on:
 * <ul>
 *   <li>a feature is one file in {@code worldgen/feature}, its configuration beside its {@code type};</li>
 *   <li>a block state is {@code id} and {@code properties}, and stands for the provider that always gives it;</li>
 *   <li>the other state providers have shorter names;</li>
 *   <li>{@code minecraft:random_offset} is {@code minecraft:offset} with one spread for each axis;</li>
 *   <li>a spawner has one {@code count}.</li>
 * </ul>
 */
final class WorldgenFormat {
    private WorldgenFormat() {
    }

    //? if >=26.4 {
    /*private static final String CONFIGURED = "configured_feature/";

    /^* The path of a worldgen file ({@code <registry>/<name>}) on this node. ^/
    static String path(String path) {
        return path.startsWith(CONFIGURED) ? "feature/" + path.substring(CONFIGURED.length()) : path;
    }

    /^* A worldgen file or biome modifier in this node's form. ^/
    static JsonElement json(JsonElement json) {
        if (json.isJsonArray()) {
            JsonArray list = new JsonArray();
            json.getAsJsonArray().forEach(element -> list.add(json(element)));
            return list;
        }
        if (!json.isJsonObject()) {
            return json;
        }
        JsonObject object = new JsonObject();
        json.getAsJsonObject().entrySet().forEach(member -> object.add(member.getKey(), json(member.getValue())));
        if (object.has("config")) {
            object.remove("config").getAsJsonObject().entrySet().forEach(member -> object.add(member.getKey(), member.getValue()));
        } else if (object.has("Name")) {
            rename(object, "Name", "id");
            rename(object, "Properties", "properties");
        } else if (object.has("minCount")) {
            int min = object.remove("minCount").getAsInt();
            int max = object.remove("maxCount").getAsInt();
            object.add("count", PlatformDatagen.uniformInt(min, max));
        }
        JsonElement type = object.get("type");
        switch (type == null ? "" : type.getAsString()) {
            case "minecraft:simple_state_provider" -> {
                return object.get("state");
            }
            case "minecraft:weighted_state_provider" -> object.addProperty("type", "minecraft:weighted");
            case "minecraft:rule_based_state_provider" -> object.addProperty("type", "minecraft:rule_based");
            case "minecraft:random_offset" -> {
                object.addProperty("type", "minecraft:offset");
                object.add("x", object.get("xz_spread"));
                object.add("z", object.remove("xz_spread"));
                rename(object, "y_spread", "y");
            }
            default -> {
            }
        }
        return object;
    }

    private static void rename(JsonObject object, String from, String to) {
        if (object.has(from)) {
            object.add(to, object.remove(from));
        }
    }
    *///?} else {
    /** The path of a worldgen file ({@code <registry>/<name>}) on this node. */
    static String path(String path) {
        return path;
    }

    /** A worldgen file or biome modifier in this node's form. */
    static JsonElement json(JsonElement json) {
        return json;
    }
    //?}
}

package com.tonywww.foodindustrial.content.material.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.content.material.tags.TagPlan;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.List;
import java.util.Map;

/** Generated item and fluid tags of the materials and the common tags they export to (I06), as {@link ModTags} plans them. */
public final class TagData {
    private TagData() {
    }

    /** The generator {@code tags}. */
    public static void generate(PlatformDatagen.Sink sink) {
        TagPlan.Result result = ModTags.plan();
        write(sink, PlatformDatagen.Kind.ITEM_TAG, result.items());
        write(sink, PlatformDatagen.Kind.FLUID_TAG, result.fluids());
        ModInfo.LOGGER.info("Tags: {} item tags, {} fluid tags", result.items().size(), result.fluids().size());
        for (String dropped : result.dropped()) {
            ModInfo.LOGGER.info("Tags: left out (mod absent on this node): {}", dropped);
        }
        for (String tag : result.externalOnly()) {
            ModInfo.LOGGER.info("Tags: only other mods' tags on this node: {}", tag);
        }
    }

    private static void write(PlatformDatagen.Sink sink, PlatformDatagen.Kind kind, Map<String, List<TagPlan.Value>> tags) {
        tags.forEach((tag, values) -> {
            int colon = tag.indexOf(':');
            JsonArray array = new JsonArray();
            for (TagPlan.Value value : values) {
                if (value.required()) {
                    array.add(value.id());
                } else {
                    JsonObject optional = new JsonObject();
                    optional.addProperty("id", value.id());
                    optional.addProperty("required", false);
                    array.add(optional);
                }
            }
            JsonObject json = new JsonObject();
            json.addProperty("replace", false);
            json.add("values", array);
            sink.json(kind, tag.substring(0, colon), tag.substring(colon + 1), json);
        });
    }
}

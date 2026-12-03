package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.List;

/** Tag files written by hand-listed values. */
public final class Tags {
    private Tags() {
    }

    /**
     * Writes the tag {@code tag} ({@code namespace:path}) of {@code kind}, adding to the tag ({@code replace} false). A value
     * is an id or a {@code #tag}; with a {@code ?} prefix it is written as an optional entry.
     */
    public static void write(PlatformDatagen.Sink sink, PlatformDatagen.Kind kind, String tag, List<String> values) {
        JsonArray array = new JsonArray();
        for (String value : values) {
            if (value.startsWith("?")) {
                JsonObject optional = new JsonObject();
                optional.addProperty("id", value.substring(1));
                optional.addProperty("required", false);
                array.add(optional);
            } else {
                array.add(value);
            }
        }
        JsonObject json = new JsonObject();
        json.addProperty("replace", false);
        json.add("values", array);
        int colon = tag.indexOf(':');
        sink.json(kind, tag.substring(0, colon), tag.substring(colon + 1), json);
    }
}

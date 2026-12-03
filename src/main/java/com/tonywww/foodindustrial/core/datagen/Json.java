package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

/** JSON arrays, as the data generators write them. */
public final class Json {
    private Json() {
    }

    /** An array of numbers, e.g. the corner of a model element. */
    public static JsonArray array(int... values) {
        JsonArray array = new JsonArray();
        for (int value : values) {
            array.add(value);
        }
        return array;
    }

    /** An array of the given elements, in order. */
    public static JsonArray array(JsonElement... elements) {
        JsonArray array = new JsonArray();
        for (JsonElement element : elements) {
            array.add(element);
        }
        return array;
    }
}

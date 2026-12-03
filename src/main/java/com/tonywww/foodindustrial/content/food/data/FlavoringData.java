package com.tonywww.foodindustrial.content.food.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.quality.DosageForm;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

/**
 * Generated item models of the flavourings (I48): the dosage form is the item's custom model data, which selects one
 * model per form (overrides up to 1.21.1, a range dispatch in the 26.1 item definition).
 */
public final class FlavoringData {
    private static final String NS = ModInfo.MOD_ID;

    private FlavoringData() {
    }

    /** The generator {@code flavorings}: per flavour type, the item model with one model per dosage form, and the 26.1 item definition. */
    public static void generate(PlatformDatagen.Sink sink) {
        for (FlavorType type : FlavorType.values()) {
            String id = type.itemId();
            JsonObject base = Models.generatedModel(id);
            JsonArray overrides = new JsonArray();
            for (int variant = 1; variant < DosageForm.VARIANTS.length; variant++) {
                String name = id + "_" + DosageForm.VARIANTS[variant];
                sink.json(PlatformDatagen.Kind.MODEL, NS, "item/" + name, Models.generatedModel(name));
                JsonObject predicate = new JsonObject();
                predicate.addProperty("custom_model_data", variant);
                JsonObject override = new JsonObject();
                override.add("predicate", predicate);
                override.addProperty("model", NS + ":item/" + name);
                overrides.add(override);
            }
            base.add("overrides", overrides);
            sink.json(PlatformDatagen.Kind.MODEL, NS, "item/" + id, base);
            // 26.1: the variant from the first float of the custom model data
            JsonObject dispatch = new JsonObject();
            dispatch.addProperty("type", "minecraft:range_dispatch");
            dispatch.addProperty("property", "minecraft:custom_model_data");
            dispatch.addProperty("index", 0);
            JsonArray entries = new JsonArray();
            for (int variant = 1; variant < DosageForm.VARIANTS.length; variant++) {
                JsonObject entry = new JsonObject();
                entry.addProperty("threshold", (float) variant);
                entry.add("model", Models.plainModel(NS + ":item/" + id + "_" + DosageForm.VARIANTS[variant]));
                entries.add(entry);
            }
            dispatch.add("entries", entries);
            dispatch.add("fallback", Models.plainModel(NS + ":item/" + id));
            JsonObject definition = new JsonObject();
            definition.add("model", dispatch);
            sink.json(PlatformDatagen.Kind.ITEM_DEFINITION, NS, id, definition);
        }
    }
}

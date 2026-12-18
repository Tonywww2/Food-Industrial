package com.tonywww.foodindustrial.content.material.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.content.material.tags.TagPlan;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Tags;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.material.MaterialDef;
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
        toxicGases(sink);
        ModInfo.LOGGER.info("Tags: {} item tags, {} fluid tags", result.items().size(), result.fluids().size());
        for (String dropped : result.dropped()) {
            ModInfo.LOGGER.info("Tags: left out (mod absent on this node): {}", dropped);
        }
        for (String tag : result.externalOnly()) {
            ModInfo.LOGGER.info("Tags: only other mods' tags on this node: {}", tag);
        }
    }

    /** The highly toxic gases (machines/03 §4.1: NIOSH IDLH at most 50 ppm; sulphur trioxide as sulphuric acid mist). */
    static final List<String> HIGHLY_TOXIC_GASES = List.of("phosgene", "ketene", "chlorine_dioxide", "chlorine", "nitrogen_dioxide",
        "hydrogen_fluoride", "hydrogen_chloride", "sulfur_trioxide");
    /** The toxic gases (machines/03 §4.1: IDLH 50–1,500 ppm); methanethiol is the material {@code methyl_mercaptan}. */
    static final List<String> TOXIC_GASES = List.of("nitric_oxide", "sulfur_dioxide", "hydrogen_sulfide", "methylamine", "methyl_mercaptan",
        "ammonia", "ethylamine", "ethylene_oxide", "carbon_monoxide");

    /**
     * The fluid tags of the two tiers of toxic gases vented into the world (I56, machines/03 §4.1), which the machine
     * framework reads ({@code ToxicGas}); a pack changes the lists by these tags. Every entry must be a gas of the
     * material table.
     */
    private static void toxicGases(PlatformDatagen.Sink sink) {
        writeGases(sink, ToxicGas.HIGHLY_TOXIC_TAG, HIGHLY_TOXIC_GASES);
        writeGases(sink, ToxicGas.TOXIC_TAG, TOXIC_GASES);
    }

    private static void writeGases(PlatformDatagen.Sink sink, String tag, List<String> gases) {
        List<String> values = new java.util.ArrayList<>();
        for (String gas : gases) {
            ModMaterials.Entry material = ModMaterials.get(gas);
            if (material == null || material.def().state() != MaterialDef.State.GAS) {
                throw new IllegalStateException(tag + ": " + gas + " is not a gas of the material table");
            }
            values.add(ModInfo.MOD_ID + ":" + gas);
        }
        Tags.write(sink, PlatformDatagen.Kind.FLUID_TAG, tag, values);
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

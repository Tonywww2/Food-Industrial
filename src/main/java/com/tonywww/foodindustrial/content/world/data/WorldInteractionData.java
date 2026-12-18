package com.tonywww.foodindustrial.content.world.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.datagen.Tags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.world.interaction.FluidBottleItem;
import com.tonywww.foodindustrial.content.world.interaction.WorldInteractions;

import java.util.ArrayList;
import java.util.List;

/**
 * Generated data of the world interactions (I12): the knife, the liquid bottle, the H11 nitre soil
 * transformation and the H15 harvests (latex from rubber logs, resin from spruce logs), with their
 * tags. Numbers are game settings (2026-11-10).
 */
public final class WorldInteractionData {
    private static final String NS = ModInfo.MOD_ID;

    private WorldInteractionData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        Models.handheldItem(sink, "flint_knife");
        Models.generatedItem(sink, FluidBottleItem.ID);
        Tags.write(sink, PlatformDatagen.Kind.ITEM_TAG, common + ":tools/knives", List.of(NS + ":flint_knife"));
        List<String> knives = new ArrayList<>(List.of("?#" + common + ":tools/knives"));
        PlatformDatagen.otherKnifeTags().forEach(tag -> knives.add("?#" + tag));
        knives.add(NS + ":flint_knife");
        Tags.write(sink, PlatformDatagen.Kind.ITEM_TAG, WorldInteractions.KNIVES, knives);
        Tags.write(sink, PlatformDatagen.Kind.BLOCK_TAG, NS + ":nitre_soil_sources", List.of("minecraft:dirt", "minecraft:coarse_dirt"));
        Tags.write(sink, PlatformDatagen.Kind.BLOCK_TAG, NS + ":harvest/latex", List.of("#" + NS + ":rubber_logs", "?#" + common + ":logs/rubber"));
        Tags.write(sink, PlatformDatagen.Kind.BLOCK_TAG, NS + ":harvest/resin", List.of("#minecraft:spruce_logs"));
        Tags.write(sink, PlatformDatagen.Kind.ENTITY_TAG, NS + ":livestock", List.of("minecraft:cow", "minecraft:mooshroom", "minecraft:sheep",
            "minecraft:pig", "minecraft:chicken", "minecraft:horse", "minecraft:donkey", "minecraft:mule", "minecraft:goat", "minecraft:llama"));

        sink.json(PlatformDatagen.Kind.RECIPE, NS, "flint_knife", Crafting.shaped("equipment", "flint_knife", 1,
            Crafting.keys('F', "minecraft:flint", 'S', "#" + common + ":rods/wooden"), " F", "S "));
        sink.json(PlatformDatagen.Kind.RECIPE, NS, FluidBottleItem.ID, Crafting.shapeless("misc", FluidBottleItem.ID, 1, "minecraft:glass_bottle"));

        JsonObject nitre = new JsonObject();
        nitre.addProperty("type", NS + ":block_transform");
        nitre.addProperty("block", "#" + NS + ":nitre_soil_sources");
        nitre.addProperty("result", NS + ":nitre_soil");
        nitre.addProperty("random_tick_chance", 0.01);
        nitre.addProperty("entities", "#" + NS + ":livestock");
        nitre.addProperty("entity_chance", 0.1);
        JsonObject requirements = new JsonObject();
        JsonArray environment = new JsonArray();
        environment.add("sheltered");
        requirements.add("environment", environment);
        nitre.add("requirements", requirements);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/nitre_soil", nitre);

        // W03 (I43, additives/07 §H16, M54): a batch of seawater on the coast
        JsonObject seawater = new JsonObject();
        seawater.addProperty("type", NS + ":pumping");
        JsonObject result = new JsonObject();
        result.addProperty("fluid", NS + ":seawater");
        result.addProperty("amount", 1000);
        seawater.add("result", result);
        JsonObject coast = new JsonObject();
        JsonArray coastal = new JsonArray();
        coastal.add("coastal");
        coast.add("environment", coastal);
        seawater.add("requirements", coast);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/seawater", seawater);
        harvest(sink, "latex", "#" + NS + ":harvest/latex");
        harvest(sink, "resin", "#" + NS + ":harvest/resin");
    }

    private static void harvest(PlatformDatagen.Sink sink, String fluid, String block) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", NS + ":harvesting");
        recipe.addProperty("block", block);
        recipe.add("tool", PlatformDatagen.ingredient("#" + WorldInteractions.KNIVES));
        recipe.add("container", PlatformDatagen.ingredient("minecraft:glass_bottle"));
        JsonObject result = new JsonObject();
        result.addProperty("fluid", NS + ":" + fluid);
        result.addProperty("amount", FluidBottleItem.CAPACITY);
        recipe.add("result", result);
        recipe.addProperty("cooldown", 6000);
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "world/harvest_" + fluid, recipe);
    }
}

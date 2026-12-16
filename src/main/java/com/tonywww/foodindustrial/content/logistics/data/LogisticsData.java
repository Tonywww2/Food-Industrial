package com.tonywww.foodindustrial.content.logistics.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Json;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.logistics.GasCylinderItem;
import com.tonywww.foodindustrial.content.logistics.Logistics;
import com.tonywww.foodindustrial.content.logistics.TankKind;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Generated assets and data of the tanks and the gas cylinder (machines/03 §5): block states, the
 * open-top wooden tank model, the framed metal tank model (cutout), item models, loot tables (the block
 * drops itself; the fluid is added to the dropped item by the block) and recipes; the tool tags are
 * declared by {@code Logistics}. Tank textures come from {@code tools/art/draw/tanks.py}.
 */
public final class LogisticsData {
    private static final String NS = ModInfo.MOD_ID;

    private LogisticsData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        for (Logistics.Tank tank : Logistics.tanks()) {
            String id = tank.kind().id();
            Models.blockState(sink, id);
            sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, tank.kind() == TankKind.WOODEN ? woodenModel() : metalModel());
            Models.blockItem(sink, id);
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, id, Loot.dropSelf(NS + ":" + id));
        }
        Models.generatedItem(sink, GasCylinderItem.ID);
        recipes(sink);
    }

    /** Open-top tub: a 1-pixel bottom and four 2-pixel walls. */
    private static JsonObject woodenModel() {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();
        String base = NS + ":block/" + TankKind.WOODEN.id();
        textures.addProperty("particle", base + "_side");
        textures.addProperty("side", base + "_side");
        textures.addProperty("inner", base + "_inner");
        textures.addProperty("bottom", base + "_bottom");
        model.add("textures", textures);
        JsonArray elements = new JsonArray();
        // The horizontal boards have end grain around the rim and a recessed floor in the middle.
        elements.add(element(0, 0, 0, 16, 1, 16, "bottom", "bottom", "side", "side", "side", "side"));
        elements.add(element(0, 1, 0, 16, 16, 2, null, "bottom", "side", "inner", "side", "side"));
        elements.add(element(0, 1, 14, 16, 16, 16, null, "bottom", "inner", "side", "side", "side"));
        elements.add(element(0, 1, 2, 2, 16, 14, null, "bottom", null, null, "side", "inner"));
        elements.add(element(14, 1, 2, 16, 16, 14, null, "bottom", null, null, "inner", "side"));
        model.add("elements", elements);
        return model;
    }

    /** An element; faces in the order down, up, north, south, west, east ({@code null} = no face). */
    private static JsonObject element(int x0, int y0, int z0, int x1, int y1, int z1, String down, String up,
                                      String north, String south, String west, String east) {
        JsonObject element = new JsonObject();
        element.add("from", Json.array(x0, y0, z0));
        element.add("to", Json.array(x1, y1, z1));
        JsonObject faces = new JsonObject();
        String[] names = {"down", "up", "north", "south", "west", "east"};
        String[] textures = {down, up, north, south, west, east};
        for (int i = 0; i < 6; i++) {
            if (textures[i] == null) {
                continue;
            }
            JsonObject face = new JsonObject();
            face.addProperty("texture", "#" + textures[i]);
            boolean outer = (i == 0 && y0 == 0) || (i == 1 && y1 == 16) || (i == 2 && z0 == 0)
                || (i == 3 && z1 == 16) || (i == 4 && x0 == 0) || (i == 5 && x1 == 16);
            if (outer) {
                face.addProperty("cullface", names[i]);
            }
            faces.add(names[i], face);
        }
        element.add("faces", faces);
        return element;
    }

    /** The inside faces of the posts and caps remain visible through the opposite window. */
    private static JsonObject metalModel() {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        PlatformDatagen.cutoutRenderType(false).ifPresent(type -> model.addProperty("render_type", type));
        JsonObject textures = new JsonObject();
        String base = NS + ":block/" + TankKind.METAL.id();
        textures.addProperty("particle", base + "_top");
        textures.addProperty("side", base + "_side");
        textures.addProperty("inner", base + "_inner");
        textures.addProperty("top", base + "_top");
        model.add("textures", textures);
        JsonArray elements = new JsonArray();
        elements.add(element(0, 0, 0, 16, 2, 16, "top", "inner", "side", "side", "side", "side"));
        elements.add(element(0, 14, 0, 16, 16, 16, "inner", "top", "side", "side", "side", "side"));
        for (int x : new int[]{0, 14}) {
            for (int z : new int[]{0, 14}) {
                elements.add(element(x, 2, z, x + 2, 14, z + 2, null, null,
                    z == 0 ? "side" : "inner", z == 0 ? "inner" : "side",
                    x == 0 ? "side" : "inner", x == 0 ? "inner" : "side"));
            }
        }
        // Recess each pane one pixel. Default block UVs select just the 12x12 window in the side texture.
        elements.add(element(2, 2, 1, 14, 14, 15, null, null, "side", "side", null, null));
        elements.add(element(1, 2, 2, 15, 14, 14, null, null, null, null, "side", "side"));
        model.add("elements", elements);
        return model;
    }

    /** Recipes of machines/03 §5 (2026-11-05). */
    private static void recipes(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        shaped(sink, TankKind.WOODEN.id(), 1, keys('P', "#minecraft:planks", 'S', "#minecraft:wooden_slabs"), "P P", "P P", "PSP");
        shaped(sink, TankKind.METAL.id(), 1, keys('I', "#" + common + ":ingots/iron", 'G', "minecraft:glass"), "IGI", "G G", "IGI");
        shaped(sink, GasCylinderItem.ID, 1, keys('I', "#" + common + ":ingots/iron", 'C', "#" + common + ":ingots/copper"),
            " C ", "I I", " I ");
    }
}

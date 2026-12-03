package com.tonywww.foodindustrial.content.handcraft.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.datagen.Tags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.handcraft.Fumigation;
import com.tonywww.foodindustrial.content.handcraft.HandTool;
import com.tonywww.foodindustrial.content.handcraft.Handcraft;
import com.tonywww.foodindustrial.content.handcraft.T0Kind;

import java.util.List;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Generated assets and data of the T0 tools and devices (I12, additives/07 §操作与实现规格): block
 * states, simple element models, item models, loot tables, tags and the crafting recipes (game
 * settings, 2026-11-10). Textures come from {@code tools/art/placeholders/manual.py}.
 */
public final class ManualData {
    private static final String NS = ModInfo.MOD_ID;

    private ManualData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        for (T0Kind kind : T0Kind.values()) {
            blockState(sink, kind);
            Models.blockItem(sink, kind.id());
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, kind.id(), Loot.dropSelf(NS + ":" + kind.id()));
        }
        models(sink);
        // H16 hand seawater pump (I43): barrel body, crank on top, intake pipe on the side
        Models.blockState(sink, "hand_seawater_pump");
        Model pump = new Model("hand_seawater_pump");
        pump.box(3, 0, 3, 13, 14, 13);
        pump.box(7, 14, 7, 9, 16, 9);
        pump.box(9, 15, 7, 16, 16, 9);
        pump.box(0, 2, 7, 3, 4, 9);
        pump.box(0, 0, 7, 2, 2, 9);
        pump.write(sink, "block/hand_seawater_pump");
        Models.blockItem(sink, "hand_seawater_pump");
        sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, "hand_seawater_pump", Loot.dropSelf(NS + ":hand_seawater_pump"));
        for (HandTool tool : HandTool.values()) {
            Models.handheldItem(sink, tool.id());
        }
        Models.handheldItem(sink, "dried_apple");
        Models.handheldItem(sink, "dried_berries");
        tags(sink);
        recipes(sink);
    }

    // ---- block states and models ----

    private static void blockState(PlatformDatagen.Sink sink, T0Kind kind) {
        JsonObject state = new JsonObject();
        String model = NS + ":block/" + kind.id();
        if (kind == T0Kind.CROCK) {
            JsonObject variants = new JsonObject();
            variants.add("sealed=false", variant(model));
            variants.add("sealed=true", variant(model + "_sealed"));
            state.add("variants", variants);
        } else if (kind == T0Kind.SALT_PAN) {
            JsonArray multipart = new JsonArray();
            JsonObject base = new JsonObject();
            base.add("apply", variant(model));
            multipart.add(base);
            String[] sides = {"north", "east", "south", "west"};
            for (int i = 0; i < 4; i++) {
                JsonObject part = new JsonObject();
                JsonObject when = new JsonObject();
                when.addProperty(sides[i], "false");
                part.add("when", when);
                JsonObject apply = variant(NS + ":block/salt_pan_rim");
                if (i > 0) {
                    apply.addProperty("y", i * 90);
                }
                part.add("apply", apply);
                multipart.add(part);
            }
            state.add("multipart", multipart);
        } else {
            JsonObject variants = new JsonObject();
            variants.add("", variant(model));
            state.add("variants", variants);
        }
        sink.json(PlatformDatagen.Kind.BLOCKSTATE, NS, kind.id(), state);
    }

    private static JsonObject variant(String model) {
        JsonObject variant = new JsonObject();
        variant.addProperty("model", model);
        return variant;
    }

    private static void models(PlatformDatagen.Sink sink) {
        for (String pot : new String[]{"clay_pot", "iron_pot"}) {
            Model model = new Model(pot);
            model.box(2, 0, 2, 14, 1, 14);
            model.box(2, 1, 2, 14, 8, 3);
            model.box(2, 1, 13, 14, 8, 14);
            model.box(2, 1, 3, 3, 8, 13);
            model.box(13, 1, 3, 14, 8, 13);
            model.write(sink, "block/" + pot);
        }
        Model crock = new Model("crock");
        crock.box(3, 0, 3, 13, 12, 13);
        crock.box(5, 12, 5, 11, 14, 11);
        crock.write(sink, "block/crock");
        Model sealed = new Model("crock");
        sealed.box(3, 0, 3, 13, 12, 13);
        sealed.box(5, 12, 5, 11, 14, 11);
        sealed.box(4, 14, 4, 12, 15, 12);
        sealed.write(sink, "block/crock_sealed");
        Model barrel = new Model("leach_barrel");
        barrel.box(0, 0, 0, 16, 2, 16);
        barrel.box(0, 2, 0, 16, 16, 2);
        barrel.box(0, 2, 14, 16, 16, 16);
        barrel.box(0, 2, 2, 2, 16, 14);
        barrel.box(14, 2, 2, 16, 16, 14);
        barrel.write(sink, "block/leach_barrel");
        Model pan = new Model("salt_pan");
        pan.box(0, 0, 0, 16, 1, 16);
        pan.write(sink, "block/salt_pan");
        Model rim = new Model("salt_pan");
        rim.box(0, 1, 0, 16, 4, 2);
        rim.write(sink, "block/salt_pan_rim");
        Model rack = new Model("drying_rack");
        rack.box(0, 0, 0, 2, 12, 2);
        rack.box(14, 0, 0, 16, 12, 2);
        rack.box(0, 0, 14, 2, 12, 16);
        rack.box(14, 0, 14, 16, 12, 16);
        for (int z = 1; z < 16; z += 3) {
            rack.box(0, 11, z, 16, 12, Math.min(16, z + 2));
        }
        rack.write(sink, "block/drying_rack");
        Model tray = new Model("koji_tray");
        tray.box(1, 0, 1, 15, 1, 15);
        tray.box(1, 1, 1, 15, 3, 2);
        tray.box(1, 1, 14, 15, 3, 15);
        tray.box(1, 1, 2, 2, 3, 14);
        tray.box(14, 1, 2, 15, 3, 14);
        tray.write(sink, "block/koji_tray");
        Model box = new Model("fumigation_box");
        box.box(0, 0, 0, 16, 16, 16);
        box.write(sink, "block/fumigation_box");
    }

    /** A model of axis-aligned boxes with one texture ({@code block/<texture>}) on every face. */
    private static final class Model {
        private final String texture;
        private final JsonArray elements = new JsonArray();

        Model(String texture) {
            this.texture = texture;
        }

        void box(int x0, int y0, int z0, int x1, int y1, int z1) {
            elements.add(Models.box(x0, y0, z0, x1, y1, z1, "all"));
        }

        void write(PlatformDatagen.Sink sink, String path) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/block");
            JsonObject textures = new JsonObject();
            textures.addProperty("all", NS + ":block/" + texture);
            textures.addProperty("particle", NS + ":block/" + texture);
            model.add("textures", textures);
            model.add("elements", elements);
            sink.json(PlatformDatagen.Kind.MODEL, NS, path, model);
        }
    }

    // ---- tags ----

    private static void tags(PlatformDatagen.Sink sink) {
        Tags.write(sink, PlatformDatagen.Kind.BLOCK_TAG, Handcraft.HEAT_SOURCES, List.of("minecraft:campfire", "minecraft:soul_campfire"));
        Tags.write(sink, PlatformDatagen.Kind.ITEM_TAG, Fumigation.FOOD_TAG, List.of(NS + ":dried_apple", NS + ":dried_berries"));
    }

    // ---- recipes (game settings, 2026-11-10) ----

    private static void recipes(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        String stick = "#" + common + ":rods/wooden";
        String string = "minecraft:string";
        String iron = "#" + common + ":ingots/iron";
        shaped(sink, "mortar", 1, keys('S', "#foodindustrial:mortar_stones", 'K', stick), "  K", "S S", " S ");
        shaped(sink, "sieve", 1, keys('K', stick, 'T', string), "K K", "TTT", "K K");
        shaped(sink, "cloth_bag", 1, keys('T', string, 'W', "#minecraft:wool"), "T T", " W ");
        shaped(sink, "clay_pot", 1, keys('B', "minecraft:brick"), "B B", "BBB");
        shaped(sink, "iron_pot", 1, keys('I', iron), "I I", "III");
        shaped(sink, "crock", 1, keys('B', "minecraft:brick"), "B B", "B B", "BBB");
        shaped(sink, "leach_barrel", 1, keys('L', "minecraft:barrel", 'H', "minecraft:hay_block"), "H", "L");
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "leach_barrel_from_wool",
            Crafting.shaped("misc", "leach_barrel", 1, keys('L', "minecraft:barrel", 'W', "#minecraft:wool"), "W", "L"));
        shaped(sink, "salt_pan", 1, keys('B', "minecraft:brick"), "B B", "BBB");
        shaped(sink, "drying_rack", 1, keys('K', stick, 'P', "#minecraft:planks"), "PPP", "K K", "K K");
        shaped(sink, "koji_tray", 1, keys('B', "minecraft:bamboo"), "B B", "BBB", "BBB");
        shaped(sink, "fumigation_box", 1, keys('P', "#minecraft:planks", 'I', iron), "PPP", "P P", "PIP");
        // H16 (I43, additives/07): barrel ×1 + iron ingot ×2 + stick ×1
        shaped(sink, "hand_seawater_pump", 1, keys('B', "minecraft:barrel", 'I', iron, 'K', stick), " K ", "IBI");
        Tags.write(sink, PlatformDatagen.Kind.ITEM_TAG, NS + ":mortar_stones", List.of("minecraft:stone", "minecraft:calcite"));

        // 07 #107: the liver of a cod (game setting)
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "fish_liver", Crafting.shapeless("misc", "fish_liver", 1, "minecraft:cod"));
    }
}

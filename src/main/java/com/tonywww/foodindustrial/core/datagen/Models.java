package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

/**
 * Block states, block and item models and the 26.1 item definitions of the mod's blocks and items, written the same
 * way by every content module. Ids and texture names are paths in the mod's namespace.
 */
public final class Models {
    private static final String NS = ModInfo.MOD_ID;
    private static final String[] FACES = {"down", "up", "north", "south", "west", "east"};

    private Models() {
    }

    /** A {@code minecraft:block/cube_all} model with the texture {@code block/<texture>}. */
    public static JsonObject cubeAll(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", NS + ":block/" + texture);
        model.add("textures", textures);
        return model;
    }

    /** A model element from one corner to the other with the texture variable {@code #<texture>} on all six faces. */
    public static JsonObject box(int x0, int y0, int z0, int x1, int y1, int z1, String texture) {
        JsonObject element = new JsonObject();
        element.add("from", Json.array(x0, y0, z0));
        element.add("to", Json.array(x1, y1, z1));
        JsonObject faces = new JsonObject();
        for (String face : FACES) {
            JsonObject entry = new JsonObject();
            entry.addProperty("texture", "#" + texture);
            faces.add(face, entry);
        }
        element.add("faces", faces);
        return element;
    }

    /** The block state of a block with one model, {@code block/<id>}. */
    public static void blockState(PlatformDatagen.Sink sink, String id) {
        JsonObject variant = new JsonObject();
        variant.addProperty("model", NS + ":block/" + id);
        JsonObject variants = new JsonObject();
        variants.add("", variant);
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        sink.json(PlatformDatagen.Kind.BLOCKSTATE, NS, id, state);
    }

    /** A block with one model: its block state, the model {@code block/<id>}, the block item and a self drop. */
    public static void simpleBlock(PlatformDatagen.Sink sink, String id, JsonObject model) {
        blockState(sink, id);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, model);
        blockItem(sink, id);
        sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, id, Loot.dropSelf(NS + ":" + id));
    }

    /** The model of a block's item, {@code item/<id>} with the block model {@code block/<id>} as parent, and its item definition. */
    public static void blockItem(PlatformDatagen.Sink sink, String id) {
        JsonObject item = new JsonObject();
        item.addProperty("parent", NS + ":block/" + id);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "item/" + id, item);
        itemDefinition(sink, id, NS + ":block/" + id);
    }

    /** A flat item model, {@code minecraft:item/generated} with the texture {@code item/<texture>}. */
    public static JsonObject generatedModel(String texture) {
        return layered("minecraft:item/generated", texture);
    }

    /** A flat item: the model {@code item/<id>} ({@link #generatedModel}) and its item definition. */
    public static void generatedItem(PlatformDatagen.Sink sink, String id) {
        sink.json(PlatformDatagen.Kind.MODEL, NS, "item/" + id, generatedModel(id));
        itemDefinition(sink, id);
    }

    /** An item held like a tool: the model {@code item/<id>} ({@code minecraft:item/handheld}, texture {@code item/<id>}) and its item definition. */
    public static void handheldItem(PlatformDatagen.Sink sink, String id) {
        sink.json(PlatformDatagen.Kind.MODEL, NS, "item/" + id, layered("minecraft:item/handheld", id));
        itemDefinition(sink, id);
    }

    private static JsonObject layered(String parent, String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", NS + ":item/" + texture);
        model.add("textures", textures);
        return model;
    }

    /** The item model of an item definition that shows one model ({@code minecraft:model}). */
    public static JsonObject plainModel(String model) {
        JsonObject inner = new JsonObject();
        inner.addProperty("type", "minecraft:model");
        inner.addProperty("model", model);
        return inner;
    }

    /** The item definition {@code items/<id>} of an item with its own item model, {@code item/<id>} (26.1). */
    public static void itemDefinition(PlatformDatagen.Sink sink, String id) {
        itemDefinition(sink, id, NS + ":item/" + id);
    }

    /** The item definition {@code items/<id>} that shows {@code model}; written on the nodes that use item definitions (26.1). */
    public static void itemDefinition(PlatformDatagen.Sink sink, String id, String model) {
        JsonObject definition = new JsonObject();
        definition.add("model", plainModel(model));
        sink.json(PlatformDatagen.Kind.ITEM_DEFINITION, NS, id, definition);
    }

    /**
     * A fluid of the mod with a source block: the bucket ({@link PlatformDatagen#bucketModel}), and the liquid block's
     * model (only the particle texture) and block state.
     */
    public static void fluidBlock(PlatformDatagen.Sink sink, String id) {
        PlatformDatagen.bucketModel(sink, NS, id + "_bucket", NS + ":" + id);
        JsonObject model = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", NS + ":block/fluid_still");
        model.add("textures", textures);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, model);
        blockState(sink, id);
    }
}

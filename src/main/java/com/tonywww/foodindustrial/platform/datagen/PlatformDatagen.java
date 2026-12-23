package com.tonywww.foodindustrial.platform.datagen;

import com.google.common.hash.Hashing;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import com.tonywww.foodindustrial.platform.data.PlatformLoot;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
//? if forge {
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
*///?}

/**
 * Data generation without version-specific providers. Business generators describe <em>what</em>
 * to write ({@link Kind} + namespace + path + JSON); this class maps each kind to the running node's
 * directory layout (plural folders on 1.20.1, singular from 1.21 on; {@code forge/} vs
 * {@code neoforge/} biome modifiers; item definitions only from 26.1 on) and writes the files. Loot tables, features and
 * biome modifiers are described in vanilla's form up to 26.1 and written in the node's ({@link PlatformLoot#nodeFormat},
 * {@link WorldgenFormat}).
 * <p>
 * A generator that throws fails the data run; use that for content checks.
 */
public final class PlatformDatagen {
    private static final List<Generator> GENERATORS = new ArrayList<>();
    /** Generators that run after all others (the language files, which name the tags the others wrote). */
    private static final List<Generator> LAST = new ArrayList<>();
    private static final List<Map.Entry<Kind, Check>> CHECKS = new ArrayList<>();
    /** Text files written beside the generated resources (see {@link #registerSnapshot}). */
    private static final List<Map.Entry<String, Supplier<String>>> SNAPSHOTS = new ArrayList<>();

    private PlatformDatagen() {
    }

    /** Logical kinds of generated files. */
    public enum Kind {
        /** {@code assets/<ns>/lang/<path>.json}. */
        LANG,
        /** {@code assets/<ns>/blockstates/<path>.json}. */
        BLOCKSTATE,
        /** {@code assets/<ns>/models/<path>.json} ({@code path} starts with {@code item/} or {@code block/}). */
        MODEL,
        /** {@code assets/<ns>/items/<path>.json}; written from 26.1 on. */
        ITEM_DEFINITION,
        /** Item tag. */
        ITEM_TAG,
        /** Block tag. */
        BLOCK_TAG,
        /** Fluid tag. */
        FLUID_TAG,
        /** Entity type tag. */
        ENTITY_TAG,
        /** Block loot table ({@code path} without {@code blocks/}). */
        BLOCK_LOOT,
        /** Entity loot table ({@code path} without {@code entities/}). */
        ENTITY_LOOT,
        /** Recipe. */
        RECIPE,
        /**
         * {@code data/<ns>/worldgen/<path>.json} ({@code path} starts with the worldgen registry of 26.1 and before, e.g.
         * {@code configured_feature/}).
         */
        WORLDGEN,
        /** Loader biome modifier ({@code forge/} or {@code neoforge/} folder). */
        BIOME_MODIFIER,
        /** {@code data/<ns>/<path>.json}, same on every node. */
        DATA,
        /** {@code assets/<ns>/<path>.json}, same on every node. */
        ASSET
    }

    /** Receives generated files. */
    public interface Sink {
        /** Writes a file the way vanilla data providers do (sorted keys, {@code null} members left out). */
        void json(Kind kind, String namespace, String path, JsonElement json);

        /** Writes a file whose {@code null} members carry meaning, keeping them (members in insertion order). */
        void jsonKeepingNulls(Kind kind, String namespace, String path, JsonElement json);

        /**
         * Writes a text report for the designers to {@code build/reports/foodindustrial/<name>} of the
         * node project; it is not part of the resources.
         */
        void report(String name, String text);

        /**
         * JSON ops that know the game's registries: encode and decode recipe parts with them so tag
         * ingredients stay tags on every node.
         */
        DynamicOps<JsonElement> ops();

        /** Item ingredient of an item id or {@code #tag}, built against the data run's registries. */
        Ingredient ingredient(String itemOrTag);
    }

    private static final Gson KEEPING_NULLS = new GsonBuilder().serializeNulls().setPrettyPrinting().disableHtmlEscaping().create();

    private record Generator(String name, Consumer<Sink> body) {
    }

    /** A content check of generated files; throwing fails the data run. */
    @FunctionalInterface
    public interface Check {
        /**
         * @param id   {@code namespace:path} of the file
         * @param json the file content
         * @param ops  JSON ops that know the data run's registries (decode recipe parts with them)
         */
        void check(String id, JsonElement json, DynamicOps<JsonElement> ops);
    }

    /** Registers a check that runs on every generated file of {@code kind}, from any generator. */
    public static void addCheck(Kind kind, Check check) {
        CHECKS.add(Map.entry(kind, check));
    }

    private static void runChecks(Kind kind, String namespace, String path, JsonElement json, DynamicOps<JsonElement> ops) {
        for (Map.Entry<Kind, Check> check : CHECKS) {
            if (check.getKey() == kind) {
                check.getValue().check(namespace + ":" + path, json, ops);
            }
        }
    }

    /**
     * Result item id of a vanilla-format recipe file on the running node ({@code result} as an id, or
     * an object with {@code item} on 1.20.1 and {@code id} from 1.21 on); empty when it has none.
     */
    public static Optional<String> recipeResultItem(JsonElement recipe) {
        if (!recipe.isJsonObject() || !recipe.getAsJsonObject().has("result")) {
            return Optional.empty();
        }
        JsonElement result = recipe.getAsJsonObject().get("result");
        if (result.isJsonPrimitive()) {
            return Optional.of(result.getAsString());
        }
        if (result.isJsonObject()) {
            JsonObject object = result.getAsJsonObject();
            JsonElement id = object.has("id") ? object.get("id") : object.get("item");
            return id != null && id.isJsonPrimitive() ? Optional.of(id.getAsString()) : Optional.empty();
        }
        return Optional.empty();
    }

    /**
     * Ingredients of a vanilla-format recipe file: the values of a shaped recipe's {@code key}, a
     * shapeless recipe's {@code ingredients}, and a cooking or stonecutting recipe's {@code ingredient},
     * as JSON to decode with {@link com.tonywww.foodindustrial.platform.purity.PlatformIngredients#codec()}.
     */
    public static List<JsonElement> recipeIngredients(JsonElement recipe) {
        List<JsonElement> found = new ArrayList<>();
        if (!recipe.isJsonObject()) {
            return found;
        }
        JsonObject object = recipe.getAsJsonObject();
        if (object.has("key") && object.get("key").isJsonObject()) {
            object.getAsJsonObject("key").entrySet().forEach(entry -> found.add(entry.getValue()));
        }
        if (object.has("ingredients") && object.get("ingredients").isJsonArray()) {
            object.getAsJsonArray("ingredients").forEach(found::add);
        }
        if (object.has("ingredient")) {
            found.add(object.get("ingredient"));
        }
        return found;
    }

    /** Registers a generator; it runs once per data run. */
    public static void register(String name, Consumer<Sink> generator) {
        GENERATORS.add(new Generator(name, generator));
    }

    /**
     * Registers a generator that runs after every generator of {@link #register} (data providers run one after another,
     * in the order added), so it sees what the others wrote through {@link #addCheck}.
     */
    public static void registerLast(String name, Consumer<Sink> generator) {
        LAST.add(new Generator(name, generator));
    }

    /**
     * Registers a text snapshot that the data run writes to {@code src/generated/<name>} of the node project, beside
     * the generated resources: tracked by git, so a change shows in {@code git status}, but neither a resource nor in
     * the jar. It is written when the data run starts, after all registration, and only when its content changed;
     * it is no data provider, so it adds nothing to the resources' {@code .cache}.
     */
    public static void registerSnapshot(String name, Supplier<String> text) {
        SNAPSHOTS.add(Map.entry(name, text));
    }

    /** Namespace of the common tags: {@code forge} on 1.20.1, {@code c} from 1.21 on. */
    public static String commonTagNamespace() {
        //? if <1.21 {
        return "forge";
        //?} else {
        /*return "c";
        *///?}
    }

    /**
     * Knife tags that mods of this node use besides {@code <common>:tools/knives}: Farmer's Delight 1.3 tags its knives
     * {@code c:tools/knife} on 1.21.1 (I54, 用户定 2026-12-15); none on 1.20.1 ({@code forge:tools/knives} for all) and
     * from 26.1 on (no knife tag there).
     */
    public static List<String> otherKnifeTags() {
        //? if >=1.21 && <26.1 {
        /*return List.of("c:tools/knife");
        *///?} else {
        return List.of();
        //?}
    }

    /**
     * A tag entry that is skipped where the game has no such thing. For tags written from what is registered: the data run
     * also has the development test content, which the released game lacks, and one missing plain entry would drop the whole
     * tag, vanilla's part included.
     */
    public static JsonObject optionalTagEntry(String id) {
        JsonObject entry = new JsonObject();
        entry.addProperty("id", id);
        entry.addProperty("required", false);
        return entry;
    }

    /** A uniform int provider ({@code minecraft:uniform}); 1.20.1 nests the bounds under {@code value}. */
    public static JsonObject uniformInt(int min, int max) {
        JsonObject bounds = new JsonObject();
        bounds.addProperty("min_inclusive", min);
        bounds.addProperty("max_inclusive", max);
        JsonObject provider = new JsonObject();
        provider.addProperty("type", "minecraft:uniform");
        //? if forge {
        provider.add("value", bounds);
        //?} else {
        /*bounds.entrySet().forEach(entry -> provider.add(entry.getKey(), entry.getValue()));
        *///?}
        return provider;
    }

    /**
     * Adds what a {@code minecraft:tree} config places below the trunk, like vanilla oak: dirt via
     * {@code dirt_provider} and {@code force_dirt} before 26.1, {@code below_trunk_provider} from 26.1 on.
     */
    public static void treeBelowTrunk(JsonObject treeConfig) {
        JsonObject state = new JsonObject();
        state.addProperty("Name", "minecraft:dirt");
        JsonObject dirt = new JsonObject();
        dirt.addProperty("type", "minecraft:simple_state_provider");
        dirt.add("state", state);
        //? if >=26.1 {
        /*JsonObject keep = new JsonObject();
        keep.addProperty("type", "minecraft:matching_block_tag");
        keep.addProperty("tag", "minecraft:cannot_replace_below_tree_trunk");
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "minecraft:not");
        condition.add("predicate", keep);
        JsonObject rule = new JsonObject();
        rule.add("if_true", condition);
        rule.add("then", dirt);
        JsonArray rules = new JsonArray();
        rules.add(rule);
        JsonObject provider = new JsonObject();
        provider.addProperty("type", "minecraft:rule_based_state_provider");
        provider.add("rules", rules);
        treeConfig.add("below_trunk_provider", provider);
        *///?} else {
        treeConfig.add("dirt_provider", dirt);
        treeConfig.addProperty("force_dirt", false);
        //?}
    }

    /** A recipe ingredient for an item id or a {@code #tag}. */
    public static JsonElement ingredient(String itemOrTag) {
        //? if >=26.1 {
        /*return new JsonPrimitive(itemOrTag);
        *///?} else {
        JsonObject ingredient = new JsonObject();
        if (itemOrTag.startsWith("#")) {
            ingredient.addProperty("tag", itemOrTag.substring(1));
        } else {
            ingredient.addProperty("item", itemOrTag);
        }
        return ingredient;
        //?}
    }

    /** A crafting recipe result ({@code item} on 1.20.1, {@code id} from 1.20.5 on). */
    public static JsonObject recipeResult(String item, int count) {
        JsonObject result = new JsonObject();
        //? if forge {
        result.addProperty("item", item);
        //?} else {
        /*result.addProperty("id", item);
        *///?}
        result.addProperty("count", count);
        return result;
    }

    /** A cooking recipe's result (furnace, blast furnace): the item id on 1.20.1, {@code {"id": ...}} from 1.20.5 on. */
    public static JsonElement cookingResult(String item) {
        //? if forge {
        return new JsonPrimitive(item);
        //?} else {
        /*JsonObject result = new JsonObject();
        result.addProperty("id", item);
        return result;
        *///?}
    }

    /** {@code match_tool} predicate: the tool has Silk Touch. */
    public static JsonObject toolHasSilkTouch() {
        JsonObject levels = new JsonObject();
        levels.addProperty("min", 1);
        JsonObject enchantment = new JsonObject();
        enchantment.add("levels", levels);
        JsonArray list = new JsonArray();
        list.add(enchantment);
        JsonObject predicate = new JsonObject();
        //? if forge {
        enchantment.addProperty("enchantment", "minecraft:silk_touch");
        predicate.add("enchantments", list);
        //?} else {
        /*enchantment.addProperty("enchantments", "minecraft:silk_touch");
        JsonObject components = new JsonObject();
        components.add("minecraft:enchantments", list);
        predicate.add("predicates", components);
        *///?}
        return predicate;
    }

    /** {@code match_tool} predicate: the tool is shears. */
    public static JsonObject toolIsShears() {
        JsonObject predicate = new JsonObject();
        //? if forge {
        JsonArray items = new JsonArray();
        items.add("minecraft:shears");
        predicate.add("items", items);
        //?} else {
        /*predicate.addProperty("items", "minecraft:shears");
        *///?}
        return predicate;
    }

    /**
     * The {@code render_type} a block model needs for cut-out textures ({@code minecraft:cutout} or
     * {@code minecraft:cutout_mipped}) before 26.1; empty from 26.1 on, where the layer follows the
     * texture's transparency.
     */
    public static Optional<String> cutoutRenderType(boolean mipped) {
        //? if >=26.1 {
        /*return Optional.empty();
        *///?} else {
        return Optional.of(mipped ? "minecraft:cutout_mipped" : "minecraft:cutout");
        //?}
    }

    /** Loader namespace for loader-specific data ({@code forge} / {@code neoforge}). */
    public static String loaderNamespace() {
        //? if forge {
        return "forge";
        //?} else {
        /*return "neoforge";
        *///?}
    }

    /**
     * Model of a mod bucket: the loader's dynamic bucket (vanilla bucket with the fluid's still texture
     * in its opening, tinted like the fluid). Writes {@code models/item/<bucket>.json} up to 1.21.1
     * and the item definition {@code items/<bucket>.json} from 26.1.
     *
     * @param bucket bucket item path, e.g. {@code bittern_bucket}
     * @param fluid  source fluid id, e.g. {@code foodindustrial:bittern}
     */
    public static void bucketModel(Sink sink, String namespace, String bucket, String fluid) {
        JsonObject json = new JsonObject();
        //? if >=26.1 {
        /*JsonObject textures = new JsonObject();
        textures.addProperty("base", "minecraft:item/bucket");
        textures.addProperty("fluid", "neoforge:item/mask/bucket_fluid");
        JsonObject model = new JsonObject();
        model.addProperty("type", "neoforge:fluid_container");
        model.add("textures", textures);
        model.addProperty("fluid", fluid);
        json.add("model", model);
        sink.json(Kind.ITEM_DEFINITION, namespace, bucket, json);
        *///?} else {
        json.addProperty("parent", loaderNamespace() + ":item/bucket");
        json.addProperty("loader", loaderNamespace() + ":fluid_container");
        json.addProperty("fluid", fluid);
        sink.json(Kind.MODEL, namespace, "item/" + bucket, json);
        //?}
    }

    /** Whether the node uses item definition files ({@code assets/<ns>/items}). */
    public static boolean usesItemDefinitions() {
        //? if >=26.1 {
        /*return true;
        *///?} else {
        return false;
        //?}
    }

    /** Path of a file of {@code kind} relative to the pack root, or {@code null} if this node does not use it. */
    public static String relativePath(Kind kind, String namespace, String path) {
        boolean plural = commonTagNamespace().equals("forge");
        return switch (kind) {
            case LANG -> "assets/" + namespace + "/lang/" + path + ".json";
            case BLOCKSTATE -> "assets/" + namespace + "/blockstates/" + path + ".json";
            case MODEL -> "assets/" + namespace + "/models/" + path + ".json";
            case ITEM_DEFINITION -> usesItemDefinitions() ? "assets/" + namespace + "/items/" + path + ".json" : null;
            case ITEM_TAG -> "data/" + namespace + "/tags/" + (plural ? "items/" : "item/") + path + ".json";
            case BLOCK_TAG -> "data/" + namespace + "/tags/" + (plural ? "blocks/" : "block/") + path + ".json";
            case FLUID_TAG -> "data/" + namespace + "/tags/" + (plural ? "fluids/" : "fluid/") + path + ".json";
            case ENTITY_TAG -> "data/" + namespace + "/tags/" + (plural ? "entity_types/" : "entity_type/") + path + ".json";
            case BLOCK_LOOT -> "data/" + namespace + "/" + (plural ? "loot_tables" : "loot_table") + "/blocks/" + path + ".json";
            case ENTITY_LOOT -> "data/" + namespace + "/" + (plural ? "loot_tables" : "loot_table") + "/entities/" + path + ".json";
            case RECIPE -> "data/" + namespace + "/" + (plural ? "recipes/" : "recipe/") + path + ".json";
            case WORLDGEN -> "data/" + namespace + "/worldgen/" + WorldgenFormat.path(path) + ".json";
            case BIOME_MODIFIER -> "data/" + namespace + "/" + loaderNamespace() + "/biome_modifier/" + path + ".json";
            case DATA -> "data/" + namespace + "/" + path + ".json";
            case ASSET -> "assets/" + namespace + "/" + path + ".json";
        };
    }

    private static JsonElement nodeFormat(Kind kind, JsonElement json) {
        return switch (kind) {
            case BLOCK_LOOT, ENTITY_LOOT -> PlatformLoot.nodeFormat(json.getAsJsonObject());
            case WORLDGEN, BIOME_MODIFIER -> WorldgenFormat.json(json);
            default -> json;
        };
    }

    private static DataProvider provider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, Generator generator) {
        Path root = output.getOutputFolder();
        return new DataProvider() {
            @Override
            public CompletableFuture<?> run(CachedOutput cache) {
                return lookup.thenCompose(registries -> write(cache, registries));
            }

            private CompletableFuture<?> write(CachedOutput cache, HolderLookup.Provider registries) {
                //? if >=1.21 {
                /*DynamicOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
                *///?} else {
                DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
                //?}
                List<CompletableFuture<?>> writes = new ArrayList<>();
                generator.body().accept(new Sink() {
                    @Override
                    public DynamicOps<JsonElement> ops() {
                        return ops;
                    }

                    @Override
                    public Ingredient ingredient(String itemOrTag) {
                        return datagenIngredient(registries, itemOrTag);
                    }

                    @Override
                    public void json(Kind kind, String namespace, String path, JsonElement json) {
                        runChecks(kind, namespace, path, json, ops);
                        String relative = relativePath(kind, namespace, path);
                        if (relative != null) {
                            writes.add(DataProvider.saveStable(cache, nodeFormat(kind, json), root.resolve(relative)));
                        }
                    }

                    @Override
                    public void jsonKeepingNulls(Kind kind, String namespace, String path, JsonElement json) {
                        runChecks(kind, namespace, path, json, ops);
                        String relative = relativePath(kind, namespace, path);
                        if (relative != null) {
                            writes.add(saveKeepingNulls(cache, json, root.resolve(relative)));
                        }
                    }

                    @Override
                    public void report(String name, String text) {
                        // root is <node project>/src/generated/resources
                        Path file = root.resolve("../../../build/reports/foodindustrial").normalize().resolve(name);
                        try {
                            Files.createDirectories(file.getParent());
                            Files.writeString(file, text, StandardCharsets.UTF_8);
                        } catch (IOException exception) {
                            throw new UncheckedIOException(exception);
                        }
                    }
                });
                return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
            }

            @Override
            public String getName() {
                return "Food Industrial: " + generator.name();
            }
        };
    }

    @SuppressWarnings({"deprecation", "UnstableApiUsage"})
    private static CompletableFuture<?> saveKeepingNulls(CachedOutput cache, JsonElement json, Path path) {
        return CompletableFuture.runAsync(() -> {
            byte[] bytes = (KEEPING_NULLS.toJson(json) + "\n").getBytes(StandardCharsets.UTF_8);
            try {
                cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        });
    }

    /**
     * Ingredient built the way the node's own recipe providers do, so it encodes with the data run's
     * registry ops (26.1 checks that a tag belongs to the registries it is written with).
     */
    private static Ingredient datagenIngredient(HolderLookup.Provider registries, String itemOrTag) {
        if (itemOrTag.startsWith("#")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, PlatformIdentifier.parse(itemOrTag.substring(1)));
            //? if >=26.1 {
            /*return Ingredient.of(registries.lookupOrThrow(Registries.ITEM).getOrThrow(tag));
            *///?} else {
            return Ingredient.of(tag);
            //?}
        }
        Item item = BuiltInRegistries.ITEM.getOptional(PlatformIdentifier.parse(itemOrTag))
            .orElseThrow(() -> new IllegalArgumentException("Unknown item " + itemOrTag));
        return Ingredient.of(item);
    }

    /** Hooks the data run. Called by the mod entrypoint. */
    public static void bind(IEventBus modBus) {
        //? if >=26.1 {
        /*modBus.addListener((GatherDataEvent.Client event) -> addProviders(event));
        *///?} else {
        modBus.addListener(PlatformDatagen::addProviders);
        //?}
    }

    private static void addProviders(GatherDataEvent event) {
        // the output folder is <node project>/src/generated/resources
        Path generated = outputFolder(event).getParent();
        for (Map.Entry<String, Supplier<String>> snapshot : SNAPSHOTS) {
            Path file = generated.resolve(snapshot.getKey());
            byte[] bytes = snapshot.getValue().get().getBytes(StandardCharsets.UTF_8);
            try {
                if (!Files.isRegularFile(file) || !Arrays.equals(Files.readAllBytes(file), bytes)) {
                    Files.createDirectories(generated);
                    Files.write(file, bytes);
                }
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        }
        for (Generator generator : GENERATORS) {
            addProvider(event, generator);
        }
        for (Generator generator : LAST) {
            addProvider(event, generator);
        }
    }

    //? if >=26.4 {
    /*private static Path outputFolder(GatherDataEvent event) {
        return event.getGenerator().getOutputFolder();
    }

    private static void addProvider(GatherDataEvent event, Generator generator) {
        event.addProvider(output -> provider(output, event.registries(), generator));
    }
    *///?} else {
    private static Path outputFolder(GatherDataEvent event) {
        return event.getGenerator().getPackOutput().getOutputFolder();
    }

    private static void addProvider(GatherDataEvent event, Generator generator) {
        event.getGenerator().addProvider(true, provider(event.getGenerator().getPackOutput(), event.getLookupProvider(), generator));
    }
    //?}
}

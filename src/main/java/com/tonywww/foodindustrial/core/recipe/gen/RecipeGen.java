package com.tonywww.foodindustrial.core.recipe.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.datagen.Generators;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.purity.PurityThreshold;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.VanillaCookingBridge;
import com.tonywww.foodindustrial.core.recipe.VanillaDevice;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.platform.purity.PlatformIngredients;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipeConditions;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipes;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Data generation of this mod's process recipes. Content registers generators here; the data run
 * writes their recipes in the node's format, runs {@link RecipeChecks} (errors fail the run) and writes
 * the purity report ({@link PurityReport}) to {@code build/reports/foodindustrial/purity_report.md}.
 */
public final class RecipeGen {
    private static final List<Consumer<Output>> GENERATORS = new ArrayList<>();
    private static final List<Function<Map<String, ProcessRecipe>, List<String>>> SET_CHECKS = new ArrayList<>();
    private static final List<BiConsumer<PlatformDatagen.Sink, Map<String, ProcessRecipe>>> FOLLOWERS = new ArrayList<>();

    private RecipeGen() {
    }

    /** What a recipe generator writes to. */
    public interface Output {
        /** Adds recipe {@code foodindustrial:<path>}. */
        void add(String path, ProcessRecipe recipe);

        /** Ingredient of an item id or {@code #tag}, built against the data run's registries. */
        Ingredient ingredient(String itemOrTag);

        /**
         * Decodes a recipe written as JSON (without {@code type}), its item ingredients (inputs and
         * catalysts) written as plain strings, an item id or {@code #tag}, which are built like
         * {@link #ingredient}. Fails the data run on errors.
         */
        ProcessRecipe parse(ProcessType type, JsonObject body);

        /** The data run's sink, for generators that also write other recipe types (I47: the crafting-table steps). */
        PlatformDatagen.Sink sink();
    }

    /**
     * Registers a check over all generated recipes (by path); the problems it returns fail the data run
     * (2026-11-11, the M30 slot tags).
     */
    public static void addSetCheck(Function<Map<String, ProcessRecipe>, List<String>> check) {
        SET_CHECKS.add(check);
    }

    /**
     * Registers a generator that writes files derived from all generated recipes (by path), such as the
     * recipes for other mods' machines (I25); it runs after the checks passed.
     */
    public static void addFollower(BiConsumer<PlatformDatagen.Sink, Map<String, ProcessRecipe>> follower) {
        FOLLOWERS.add(follower);
    }

    /** Item tag (full id) that must have entries for a recipe to load, by recipe path (I49). */
    private static final Map<String, String> TAG_CONDITIONS = new HashMap<>();

    /** Loads recipe {@code foodindustrial:<path>} (and its vanilla bridges) only while item tag {@code tag} has entries. */
    public static void whenTagNotEmpty(String path, String tag) {
        TAG_CONDITIONS.put(path, tag);
    }

    /** The item tag recipe {@code path} needs to load, or {@code null}. */
    @org.jetbrains.annotations.Nullable
    public static String tagCondition(String path) {
        return TAG_CONDITIONS.get(path);
    }

    /** Registers a recipe generator; it runs once per data run. */
    public static void register(Consumer<Output> generator) {
        GENERATORS.add(generator);
    }

    /**
     * Recipe JSON as a data pack writes it, {@code type} included.
     *
     * @param ops JSON ops with registry access ({@link PlatformRecipes#jsonOps}, {@link PlatformDatagen.Sink#ops})
     */
    public static JsonObject toJson(ProcessRecipe recipe, DynamicOps<JsonElement> ops) {
        DataResult<JsonElement> result = ProcessRecipe.mapCodec(recipe.type()).codec().encodeStart(ops, recipe);
        JsonElement body = result.result().orElseThrow(() -> new IllegalStateException("Cannot encode recipe: "
            + result.error().map(error -> error.message()).orElse("?")));
        JsonObject json = new JsonObject();
        json.addProperty("type", ModInfo.MOD_ID + ":" + recipe.type().id());
        body.getAsJsonObject().entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
        return json;
    }

    /**
     * What makes two recipes candidates for a conflict (machines/01 §3.2, I31 2026-11-12): recipe type, mode,
     * catalysts and the set of input materials, amounts and purity thresholds left out; the conditions are checked
     * against the devices.
     */
    public static String uniquenessKey(JsonObject json) {
        List<String> inputs = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("inputs")) {
            JsonObject input = element.getAsJsonObject();
            if (input.has("ingredient")) {
                inputs.add("item " + canonical(base(input.get("ingredient"))));
            } else if (input.has("semi_finished")) {
                inputs.add("semi " + input.get("semi_finished").getAsString());
            } else {
                JsonObject fluid = input.getAsJsonObject("fluid").deepCopy();
                fluid.remove("amount");
                fluid.remove("min_purity");
                inputs.add("fluid " + canonical(fluid));
            }
        }
        List<String> catalysts = new ArrayList<>();
        if (json.has("catalyst")) {
            JsonElement written = json.get("catalyst");
            List<JsonElement> entries = new ArrayList<>();
            if (written.isJsonArray()) {
                written.getAsJsonArray().forEach(entries::add);
            } else {
                entries.add(written);
            }
            entries.forEach(entry -> catalysts.add(canonical(base(entry.getAsJsonObject().get("ingredient")))));
        }
        return json.get("type").getAsString() + "|" + (json.has("mode") ? json.get("mode").getAsString() : "") + "|"
            + new TreeSet<>(catalysts) + "|" + new TreeSet<>(inputs);
    }

    /** The material of an ingredient written with a purity threshold. */
    private static JsonElement base(JsonElement ingredient) {
        if (ingredient.isJsonObject() && ingredient.getAsJsonObject().has("base")) {
            return base(ingredient.getAsJsonObject().get("base"));
        }
        return ingredient;
    }

    /** JSON with its object keys sorted. */
    private static String canonical(JsonElement element) {
        if (element.isJsonObject()) {
            TreeMap<String, String> sorted = new TreeMap<>();
            element.getAsJsonObject().entrySet().forEach(entry -> sorted.put(entry.getKey(), canonical(entry.getValue())));
            return sorted.toString();
        }
        if (element.isJsonArray()) {
            List<String> items = new ArrayList<>();
            element.getAsJsonArray().forEach(item -> items.add(canonical(item)));
            return items.toString();
        }
        return element.toString();
    }

    /** Item that stands in for the written ingredients while decoding: tags are not bound in a data run (26.1). */
    private static final String PLACEHOLDER = "minecraft:stone";

    /**
     * {@link Output#parse}: the string ingredients are swapped for a placeholder item, the rest is
     * decoded, then the ingredients are put back built against the data run's registries.
     */
    private static ProcessRecipe parse(PlatformDatagen.Sink sink, ProcessType type, JsonObject body) {
        JsonObject json = body.deepCopy();
        List<String> inputs = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("inputs")) {
            JsonObject input = element.getAsJsonObject();
            if (input.has("ingredient")) {
                inputs.add(input.get("ingredient").getAsString());
                input.add("ingredient", PlatformDatagen.ingredient(PLACEHOLDER));
            }
        }
        List<String> catalysts = new ArrayList<>();
        if (json.has("catalyst")) {
            JsonElement written = json.get("catalyst");
            List<JsonElement> entries = new ArrayList<>();
            if (written.isJsonArray()) {
                written.getAsJsonArray().forEach(entries::add);
            } else {
                entries.add(written);
            }
            for (JsonElement element : entries) {
                JsonObject catalyst = element.getAsJsonObject();
                catalysts.add(catalyst.get("ingredient").getAsString());
                catalyst.add("ingredient", PlatformDatagen.ingredient(PLACEHOLDER));
            }
        }
        DataResult<ProcessRecipe> result = ProcessRecipe.mapCodec(type).codec().parse(sink.ops(), json);
        ProcessRecipe parsed = result.result().orElseThrow(() -> new IllegalStateException("Bad recipe " + body + ": "
            + result.error().map(error -> error.message()).orElse("?")));
        List<ProcessInput> rebuilt = new ArrayList<>();
        int item = 0;
        for (ProcessInput input : parsed.inputs()) {
            rebuilt.add(input instanceof ProcessInput.ItemInput itemInput && !itemInput.isSemi()
                ? ProcessInput.ItemInput.of(ingredient(sink, inputs.get(item++)), itemInput.count()) : input);
        }
        List<Catalyst> rebuiltCatalysts = new ArrayList<>();
        for (int i = 0; i < parsed.catalysts().size(); i++) {
            rebuiltCatalysts.add(new Catalyst(ingredient(sink, catalysts.get(i)), parsed.catalysts().get(i).runs()));
        }
        return new ProcessRecipe(type, rebuilt, parsed.outputs(), parsed.puritySources(), parsed.purityRange(), parsed.time(),
            parsed.energy(), parsed.conditions(), parsed.mode(), parsed.manualActions(), parsed.vanillaDevices(), rebuiltCatalysts,
            parsed.environmentFactors(), parsed.plate(), parsed.quality());
    }

    /**
     * A written item ingredient: an item id or {@code #tag}, optionally followed by {@code |} and a
     * {@code min_purity} (grade name or percentage) that wraps it in a purity ingredient (additives/10 §4.1).
     */
    public static Ingredient ingredient(PlatformDatagen.Sink sink, String written) {
        int bar = written.indexOf('|');
        if (bar < 0) {
            return sink.ingredient(written);
        }
        Ingredient base = sink.ingredient(written.substring(0, bar));
        String minimum = written.substring(bar + 1);
        String hint = Purity.materialHint(PlatformIngredients.references(base), false);
        Either<String, Double> threshold;
        try {
            threshold = Either.right(Double.parseDouble(minimum));
        } catch (NumberFormatException exception) {
            threshold = Either.left(minimum);
        }
        return PlatformIngredients.purity(base, PurityThreshold.resolve(threshold, null, hint));
    }

    /** What an item ingredient stands for: item ids and {@code #tags}, read from the loader's form. */
    public static List<String> refs(Ingredient ingredient) {
        List<String> result = new ArrayList<>();
        collect(PlatformIngredients.references(PlatformIngredients.unwrap(ingredient)), result);
        return result;
    }

    private static void collect(@Nullable JsonElement json, List<String> into) {
        if (json == null || json.isJsonNull()) {
            return;
        }
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(element -> collect(element, into));
        } else if (json.isJsonPrimitive()) {
            into.add(json.getAsString());
        } else if (json.isJsonObject()) {
            if (json.getAsJsonObject().has("tag")) {
                into.add("#" + json.getAsJsonObject().get("tag").getAsString());
            } else if (json.getAsJsonObject().has("item")) {
                into.add(json.getAsJsonObject().get("item").getAsString());
            }
        }
    }

    /**
     * Two recipes told apart by where the device stands (additives/07: the T0 devices take the environment of
     * their position, the recipe with the most conditions wins): the player chooses the place, as a mode.
     */
    private static boolean byPlace(ProcessRecipe a, ProcessRecipe b) {
        return !environment(a).equals(environment(b));
    }

    private static Set<String> environment(ProcessRecipe recipe) {
        Set<String> keys = new TreeSet<>();
        for (String key : recipe.required().keys()) {
            if (key.startsWith("environment.")) {
                keys.add(key);
            }
        }
        return keys;
    }

    /** Whichever runs, the same: the same inputs give the same products in the same proportion (purity and time aside). */
    static boolean sameProducts(JsonObject a, JsonObject b) {
        List<String> keysA = new ArrayList<>();
        List<Double> amountsA = new ArrayList<>();
        List<String> keysB = new ArrayList<>();
        List<Double> amountsB = new ArrayList<>();
        amounts(a, keysA, amountsA);
        amounts(b, keysB, amountsB);
        if (!keysA.equals(keysB) || amountsA.isEmpty()) {
            return false;
        }
        double ratio = amountsB.get(0) / amountsA.get(0);
        for (int i = 0; i < amountsA.size(); i++) {
            if (Math.abs(amountsA.get(i) * ratio - amountsB.get(i)) > 1e-6) {
                return false;
            }
        }
        return true;
    }

    private static void amounts(JsonObject json, List<String> keys, List<Double> amounts) {
        for (JsonElement element : json.getAsJsonArray("inputs")) {
            JsonObject input = element.getAsJsonObject();
            if (input.has("ingredient")) {
                keys.add("in " + canonical(base(input.get("ingredient"))));
                amounts.add(input.has("count") ? input.get("count").getAsDouble() : 1);
            } else {
                JsonObject fluid = input.getAsJsonObject("fluid").deepCopy();
                double amount = fluid.remove("amount").getAsDouble();
                fluid.remove("min_purity");
                keys.add("in " + canonical(fluid));
                amounts.add(amount);
            }
        }
        for (JsonElement element : json.getAsJsonArray("outputs")) {
            JsonObject output = element.getAsJsonObject();
            String chance = output.has("chance") ? " " + output.get("chance").getAsString() : "";
            if (output.has("fluid")) {
                keys.add("out fluid " + output.get("fluid").getAsString() + chance);
                amounts.add(output.get("amount").getAsDouble());
            } else {
                keys.add("out " + output.get("item").getAsString() + chance);
                amounts.add(output.has("count") ? output.get("count").getAsDouble() : 1);
            }
        }
    }

    /**
     * A hand (T0) recipe and a machine recipe for the same step, the devices different (I31: slaked lime, mogroside):
     * only one runs on the T0 devices, the other on none, and every machine that could run both picks the machine
     * recipe (more conditions, or as many and the smaller id: the rule of {@code RecipeProcessor}).
     */
    private static boolean handAndMachine(String pathA, ProcessRecipe a, String pathB, ProcessRecipe b, List<DeviceSpec> devices,
                                          List<DeviceSpec> shared) {
        boolean handA = devices.stream().anyMatch(device -> device.tier() == Tier.T0 && device.canRun(a));
        boolean handB = devices.stream().anyMatch(device -> device.tier() == Tier.T0 && device.canRun(b));
        if (handA == handB) {
            return false;
        }
        String hand = handA ? pathA : pathB;
        String machine = handA ? pathB : pathA;
        ProcessRecipe handRecipe = handA ? a : b;
        ProcessRecipe machineRecipe = handA ? b : a;
        int order = Integer.compare(machineRecipe.specificity(), handRecipe.specificity());
        return !shared.isEmpty() && (order > 0 || (order == 0 && machine.compareTo(hand) < 0));
    }

    /** Adds the check of every crafting-table recipe file. The content catalogue adds the generator ({@link #generate}). */
    public static void bootstrap() {
        Generators.check(PlatformDatagen.Kind.RECIPE, RecipeChecks::checkCraftingJson);
    }

    /** The generator {@code process recipes}: the recipes of the registered generators, checked, and their followers. */
    public static void generate(PlatformDatagen.Sink sink) {
        Map<String, ProcessRecipe> recipes = new LinkedHashMap<>();
        Output output = new Output() {
            @Override
            public void add(String path, ProcessRecipe recipe) {
                if (recipes.putIfAbsent(path, recipe) != null) {
                    throw new IllegalStateException("Duplicate recipe " + path);
                }
            }

            @Override
            public Ingredient ingredient(String itemOrTag) {
                return sink.ingredient(itemOrTag);
            }

            @Override
            public ProcessRecipe parse(ProcessType type, JsonObject body) {
                return RecipeGen.parse(sink, type, body);
            }

            @Override
            public PlatformDatagen.Sink sink() {
                return sink;
            }
        };
        GENERATORS.forEach(generator -> generator.accept(output));

        List<PlatformRecipes.Loaded<ProcessRecipe>> loaded = new ArrayList<>();
        List<RecipeChecks.Problem> errors = new ArrayList<>();
        List<DeviceSpec> devices = DeviceSpec.all();
        Map<String, List<String>> byKey = new TreeMap<>();
        Map<String, JsonObject> writtenByPath = new HashMap<>();
        recipes.forEach((path, recipe) -> {
            String id = ModInfo.MOD_ID + ":" + path;
            JsonObject written = toJson(recipe, sink.ops());
            writtenByPath.put(path, written);
            byKey.computeIfAbsent(uniquenessKey(written), key -> new ArrayList<>()).add(path);
            String condition = TAG_CONDITIONS.get(path);
            sink.json(PlatformDatagen.Kind.RECIPE, ModInfo.MOD_ID, path, condition == null ? written
                : PlatformRecipeConditions.whenTagNotEmpty(written, condition));
            for (VanillaDevice device : recipe.vanillaDevices()) {
                JsonObject bridge = VanillaCookingBridge.bridgeJson(recipe, device, sink.ops());
                sink.json(PlatformDatagen.Kind.RECIPE, ModInfo.MOD_ID, "vanilla/" + device.id() + "/" + path, condition == null ? bridge
                    : PlatformRecipeConditions.whenTagNotEmpty(bridge, condition));
            }
            loaded.add(new PlatformRecipes.Loaded<>(id, recipe));
            for (RecipeChecks.Problem problem : RecipeChecks.check(id, recipe, devices)) {
                if (problem.error()) {
                    errors.add(problem);
                } else {
                    ModInfo.LOGGER.warn("{}", problem);
                }
            }
        });
        // recipes of the same type, mode, catalysts and input materials conflict when one device can run both at one time,
        // in one mode: conditions only tell them apart when they change which devices can (machines/01 §3.2, 2026-11-12)
        List<DeviceSpec> runners = devices.stream().filter(device -> !device.id().contains(":dev_")).toList();
        for (List<String> paths : byKey.values()) {
            for (int i = 0; i < paths.size(); i++) {
                for (int j = i + 1; j < paths.size(); j++) {
                    String pathA = paths.get(i);
                    String pathB = paths.get(j);
                    ProcessRecipe a = recipes.get(pathA);
                    ProcessRecipe b = recipes.get(pathB);
                    List<DeviceSpec> shared = runners.stream().filter(device -> device.runsTogether(a, b)).toList();
                    if (shared.isEmpty()) {
                        continue;
                    }
                    String allowed = byPlace(a, b) ? "told apart by the place" : sameProducts(writtenByPath.get(pathA), writtenByPath.get(pathB))
                        ? "the same products" : handAndMachine(pathA, a, pathB, b, runners, shared) ? "hand recipe and machine recipe" : null;
                    if (allowed != null) {
                        ModInfo.LOGGER.info("Same inputs on {}, allowed ({}): {} / {}", shared.get(0).id(), allowed, pathA, pathB);
                        continue;
                    }
                    List<String> pair = List.of(pathA, pathB);
                    errors.add(new RecipeChecks.Problem("(all)", true, "same type, mode, catalysts and input materials, both run on "
                        + shared.get(0).id() + " (machines/01 §3.2): " + pair));
                }
            }
        }
        for (Function<Map<String, ProcessRecipe>, List<String>> check : SET_CHECKS) {
            for (String message : check.apply(Collections.unmodifiableMap(recipes))) {
                errors.add(new RecipeChecks.Problem("(all)", true, message));
            }
        }
        sink.report("purity_report.md", PurityReport.markdown(PurityReport.compute(loaded, devices), PurityReport.earliest(loaded, devices),
            PurityReport.pendingRoutes(loaded)));
        if (!errors.isEmpty()) {
            errors.forEach(problem -> ModInfo.LOGGER.error("{}", problem));
            throw new IllegalStateException(errors.size() + " recipe errors, first: " + errors.get(0));
        }
        Map<String, ProcessRecipe> all = Collections.unmodifiableMap(recipes);
        FOLLOWERS.forEach(follower -> follower.accept(sink, all));
    }
}

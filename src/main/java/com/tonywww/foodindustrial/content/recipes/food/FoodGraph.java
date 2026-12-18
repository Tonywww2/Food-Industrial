package com.tonywww.foodindustrial.content.recipes.food;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.content.food.tool.FoodTools;
import com.tonywww.foodindustrial.content.recipes.food.FoodRoutes.Step;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.MachineModule;
import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.core.quality.QualitySpec;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The recipes of a data run as one graph (I54): every process recipe and crafting-table step with what it needs (each
 * input a list of alternatives, tags opened up as {@link FoodTiers#expand} does) and what it makes; the earliest tier of
 * everything (the routes of the food-tier report); which items, fluids and semi-finished stages can carry quality; and
 * the route of a product, its steps from the ingredient segment on. The food-tier report, the info pages, the handbook's
 * food chapter, the coverage report and the recipes for other mods' machines all read it.
 */
public final class FoodGraph {
    private static final String NS = ModInfo.MOD_ID;
    /** The food line's recipes and crafting-table steps: paths under {@code food/}. */
    private static final String FOOD_LINE = NS + ":" + FoodTiers.PRODUCT_LINES;
    /**
     * References that may stand for raw pufferfish, whose flag goes on what it is made into (foods/18 §6,
     * {@code QualitySettlement#ingredientQuality}): the item itself and the vanilla tag of fish that holds it.
     */
    public static final Set<String> PUFFERFISH = Set.of("minecraft:pufferfish", "#minecraft:fishes");

    /** What an input can bring into the quality of its products. */
    public enum Carry {
        /** Nothing: no alternative carries quality. */
        NONE,
        /** Only the flag of raw pufferfish (foods/18 §6). */
        PUFFERFISH,
        /** Quality: some alternative is made by or after an ingredient segment. */
        QUALITY
    }

    /**
     * One process recipe or crafting-table step.
     *
     * @param id      recipe id ({@code foodindustrial:<path>})
     * @param recipe  the process recipe, or {@code null} for a crafting-table step
     * @param process the crafting-table step's process, or {@code null} for a process recipe
     * @param needs   each input (then each catalyst or tool) as its alternatives
     * @param inputs  how many of {@code needs} are inputs (the rest are catalysts)
     * @param makes   what it makes, the main product first ({@code semi:<key>} and {@code fluid:<id>} as in the routes)
     * @param quality the ingredient segment's quality items, or {@code null} for a processing step
     */
    public record Node(String id, @Nullable ProcessRecipe recipe, @Nullable ProcessType process, List<List<String>> needs, int inputs,
                       List<String> makes, @Nullable QualitySpec quality) {
        public boolean workbench() {
            return recipe == null;
        }

        public ProcessType type() {
            return recipe != null ? recipe.type() : process;
        }

        public Optional<String> mode() {
            return recipe != null ? recipe.mode() : Optional.empty();
        }

        public String main() {
            return makes.get(0);
        }

        /** Whether it is a step of the food line (a product, an intermediate or a flavouring blend). */
        public boolean foodLine() {
            return id.startsWith(FOOD_LINE);
        }
    }

    private static Map<String, ProcessRecipe> cachedFor;
    private static FoodGraph cached;

    private final List<Step> steps = new ArrayList<>();
    private final FoodRoutes routes;
    private final FoodRoutes supplied;
    private final Map<String, Node> nodes = new LinkedHashMap<>();
    private final Map<String, List<Node>> producers = new LinkedHashMap<>();
    private final Map<String, List<Node>> consumers = new LinkedHashMap<>();
    private final Set<String> carriers = new HashSet<>();
    /** The finished products, as items and bulk fluids: each has a route of its own, so another's route stops there. */
    private final Set<String> products = new HashSet<>();

    private FoodGraph(Map<String, ProcessRecipe> recipes) {
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            products.add(NS + ":" + food.id());
            products.add("fluid:" + NS + ":" + food.id());
        }
        Map<String, List<String>> itemTags = FoodTiers.tags(false);
        Map<String, List<String>> fluidTags = FoodTiers.tags(true);
        for (FoodTools.PlasticPackaging packaging : FoodTools.PLASTIC_PACKAGING) {
            String id = NS + ":" + packaging.container();
            List<String> polymers = FoodTiers.expand(List.of("#" + NS + ":" + packaging.ingredient()), itemTags, false);
            steps.add(new Step(id, Tier.T0, List.of(polymers), List.of(id)));
        }
        // The tin can is a conditional crafting recipe. Iron is vanilla; tin comes from the mod's tin ingot (tin ore, 2026-12-17)
        // or another mod's, so the tag is expanded like a recipe input's.
        String tinCan = NS + ":tin_can";
        steps.add(new Step(tinCan, Tier.T0, List.of(FoodTiers.expand(List.of("#" + NS + ":materials/tin"), itemTags, false)),
            List.of(tinCan)));
        // The aluminium can likewise needs an aluminium ingot (I53), the mod's (aluminium ore, 2026-12-17) or another mod's
        String aluminumCan = NS + ":aluminum_can";
        steps.add(new Step(aluminumCan, Tier.T0, List.of(FoodTiers.expand(List.of("#" + NS + ":materials/aluminum"), itemTags, false)),
            List.of(aluminumCan)));
        for (Workbench.Written step : Workbench.written()) {
            List<List<String>> needs = new ArrayList<>();
            for (List<String> need : step.needs()) {
                if (need.size() == 1 && need.get(0).startsWith("fluid:")) {
                    needs.add(FoodTiers.expand(List.of(need.get(0).substring("fluid:".length())), fluidTags, true));
                } else {
                    needs.add(FoodTiers.expand(need, itemTags, false));
                }
            }
            steps.add(new Step(step.id(), Tier.T0, needs, step.makes()));
            add(new Node(step.id(), null, step.process(), List.copyOf(needs), needs.size(), List.copyOf(step.makes()), quality(step.quality())));
        }
        recipes.forEach((path, recipe) -> {
            List<List<String>> needs = new ArrayList<>();
            for (ProcessInput input : recipe.inputs()) {
                if (input instanceof ProcessInput.ItemInput item) {
                    needs.add(item.isSemi() ? List.of("semi:" + item.semi())
                        : FoodTiers.expand(RecipeGen.refs(item.ingredient()), itemTags, false));
                } else {
                    var fluid = ((ProcessInput.FluidInput) input).fluid();
                    String ref = fluid.tag().map(tag -> "#" + PlatformTags.tagId(tag))
                        .orElseGet(() -> PlatformTags.fluidId(fluid.fluid().orElseThrow()));
                    needs.add(FoodTiers.expand(List.of(ref), fluidTags, true));
                }
            }
            for (Catalyst catalyst : recipe.catalysts()) {
                needs.add(FoodTiers.expand(RecipeGen.refs(catalyst.ingredient()), itemTags, false));
            }
            List<String> makes = new ArrayList<>();
            for (ProcessOutput output : recipe.outputs()) {
                makes.add(ref(output));
            }
            add(new Node(NS + ":" + path, recipe, null, List.copyOf(needs), recipe.inputs().size(), List.copyOf(makes),
                recipe.quality().orElse(null)));
            // Some by-products appear only on the higher-tier devices that run the same recipe.
            Set<String> produced = new HashSet<>();
            for (DeviceSpec device : DeviceSpec.runnersOf(recipe)) {
                if (device.id().contains(":dev_")) {
                    continue;
                }
                List<String> deviceMakes = new ArrayList<>();
                for (ProcessOutput output : recipe.outputs()) {
                    if (output.producedAt(device.tier())) {
                        String id = ref(output);
                        if (produced.add(id)) {
                            deviceMakes.add(id);
                        }
                    }
                }
                if (!deviceMakes.isEmpty()) {
                    steps.add(new Step(NS + ":" + path, withModules(device, recipe), needs, deviceMakes));
                }
            }
        });
        Set<String> sources = FoodTierSources.collect();
        routes = new FoodRoutes(steps, sources);
        supplied = new FoodRoutes(steps, FoodTierSources.withIndustrialInputs(sources));
        spreadQuality();
    }

    /** The graph of {@code recipes} (the map every follower of the recipe generator receives); built once per data run. */
    public static synchronized FoodGraph of(Map<String, ProcessRecipe> recipes) {
        if (cachedFor != recipes) {
            cached = new FoodGraph(recipes);
            cachedFor = recipes;
        }
        return cached;
    }

    private static String ref(ProcessOutput output) {
        return output.isSemi() ? "semi:" + output.semi() : output.isFluid() ? "fluid:" + output.id() : output.id();
    }

    @Nullable
    private static QualitySpec quality(@Nullable JsonObject written) {
        if (written == null) {
            return null;
        }
        return QualitySpec.CODEC.parse(JsonOps.INSTANCE, written).result()
            .orElseThrow(() -> new IllegalStateException("Bad quality items " + written));
    }

    private void add(Node node) {
        nodes.put(node.id(), node);
        for (String made : node.makes()) {
            producers.computeIfAbsent(made, key -> new ArrayList<>()).add(node);
        }
        Set<String> needed = new HashSet<>();
        node.needs().forEach(needed::addAll);
        for (String id : needed) {
            consumers.computeIfAbsent(id, key -> new ArrayList<>()).add(node);
        }
    }

    /**
     * Which items, fluids and stages can carry quality: the products of an ingredient segment, and those of any step that
     * takes something carrying quality or raw pufferfish; the main product always, the others when they are declared
     * carriers (as {@code QualitySettlement#stamped}). Reaching more than the game does keeps the reading on the safe side.
     */
    private void spreadQuality() {
        boolean changed;
        do {
            changed = false;
            for (Node node : nodes.values()) {
                if (node.quality() == null && !takesQuality(node)) {
                    continue;
                }
                for (int i = 0; i < node.makes().size(); i++) {
                    String made = node.makes().get(i);
                    if ((i == 0 || carrier(made)) && carriers.add(made)) {
                        changed = true;
                    }
                }
            }
        } while (changed);
    }

    private boolean takesQuality(Node node) {
        for (int i = 0; i < node.inputs(); i++) {
            if (carry(node.needs().get(i)) != Carry.NONE) {
                return true;
            }
        }
        return false;
    }

    private static boolean carrier(String id) {
        if (id.startsWith("semi:")) {
            return true;
        }
        return FoodStacks.carriesId(id.startsWith("fluid:") ? id.substring("fluid:".length()) : id);
    }

    /** What one need (its alternatives) can bring into the quality of the products. */
    public Carry carry(List<String> alternatives) {
        boolean pufferfish = false;
        for (String id : alternatives) {
            if (carriers.contains(id)) {
                return Carry.QUALITY;
            }
            pufferfish |= PUFFERFISH.contains(id);
        }
        return pufferfish ? Carry.PUFFERFISH : Carry.NONE;
    }

    /** What input {@code index} of recipe {@code foodindustrial:<path>} can bring into the quality of its products. */
    public Carry inputCarry(String path, int index) {
        Node node = nodes.get(NS + ":" + path);
        return node == null ? Carry.NONE : carry(node.needs().get(index));
    }

    /** Whether {@code id} (an item or fluid id, {@code fluid:<id>} or {@code semi:<key>}) can carry quality. */
    public boolean canCarryQuality(String id) {
        return carriers.contains(id);
    }

    /** The device-level steps of the routes, in the order of the food-tier report. */
    List<Step> steps() {
        return Collections.unmodifiableList(steps);
    }

    /** Earliest tiers without optional mods. */
    FoodRoutes routes() {
        return routes;
    }

    /** Earliest tiers with the external feedstocks of additives/08 §B supplied (the packaging column of the report). */
    FoodRoutes supplied() {
        return supplied;
    }

    /** Earliest tier of {@code id} without optional mods, or {@code null} when it cannot be made. */
    @Nullable
    public Tier tier(String id) {
        return routes.tier(id);
    }

    /** Earliest tier of {@code id} with external metals, coke and crude oil supplied, or {@code null}. */
    @Nullable
    public Tier suppliedTier(String id) {
        return supplied.tier(id);
    }

    /**
     * What keeps {@code id} from being made without optional mods: the things on its routes that nothing makes and no
     * source gives (as the food-tier report lists them); {@code id} itself when nothing makes it; empty when it can be made.
     */
    public Set<String> lacking(String id) {
        return routes.lacking(id);
    }

    /** Everything some step takes as an alternative of an input, catalyst or tool. */
    public Set<String> consumed() {
        return Collections.unmodifiableSet(consumers.keySet());
    }

    public Collection<Node> nodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }

    @Nullable
    public Node node(String id) {
        return nodes.get(id);
    }

    /** The steps that make {@code id}. */
    public List<Node> producers(String id) {
        return producers.getOrDefault(id, List.of());
    }

    /** The steps that take {@code id} as one alternative of an input, catalyst or tool. */
    public List<Node> consumers(String id) {
        return consumers.getOrDefault(id, List.of());
    }

    /**
     * The name of a step in player text: its mode, else its recipe type (the JEI category); a crafting-table step adds
     * "（工作台）". Reads the language entries, so only after they are added (data generation).
     */
    public static String stepName(Node node, boolean chinese) {
        Map<String, String> lang = chinese ? Lang.zh() : Lang.en();
        String key = node.mode().map(mode -> Lang.condition("mode." + mode)).orElse(Lang.jeiCategory(node.type().id()));
        String name = lang.getOrDefault(key, key);
        if (node.workbench()) {
            name += chinese ? "（工作台）" : " (crafting table)";
        }
        return name;
    }

    /** The ingredient segments on {@code route}, in order. */
    public static List<Node> ingredientSteps(List<Node> route) {
        return route.stream().filter(node -> node.quality() != null).toList();
    }

    /**
     * The route of product {@code id}: the steps that make it, each after the steps that make its inputs of the product's
     * own line (its semi-finished stages, its bulk fluid, and the intermediates used only on its way, such as a beer's
     * wort) and the inputs that carry quality into a processing step (the shared intermediates of an ingredient segment,
     * such as a dough or a filling). The walk stops at other intermediates, other finished products (they have routes of
     * their own) and raw materials. Each thing is made by one step: the one of its earliest tier, else the first food-line
     * step that makes it.
     */
    public List<Node> route(String id) {
        List<Node> result = new ArrayList<>();
        visit(id, own(id), new HashMap<>(), new HashSet<>(), result);
        return result;
    }

    /**
     * The steps of {@link #route} that make product {@code id}'s own line: the product, its bulk fluid, its semi-finished
     * stages and the intermediates used only on its way; not the shared intermediates that carry quality into it.
     */
    public List<Node> ownLine(String id) {
        Predicate<String> own = own(id);
        Map<String, Boolean> memo = new HashMap<>();
        return route(id).stream().filter(node -> own.test(node.main()) || exclusive(node.main(), own, memo)).toList();
    }

    /** What belongs to product {@code id} itself: the product, its bulk fluid and its semi-finished stages. */
    private static Predicate<String> own(String id) {
        String stages = "semi:" + id.substring(id.indexOf(':') + 1) + "|";
        return ref -> ref.equals(id) || ref.equals("fluid:" + id) || ref.startsWith(stages);
    }

    private void visit(String id, Predicate<String> own, Map<String, Boolean> exclusive, Set<String> seen, List<Node> into) {
        if (!seen.add(id)) {
            return;
        }
        Node node = maker(id);
        if (node == null || into.contains(node)) {
            return;
        }
        for (int i = 0; i < node.inputs(); i++) {
            for (String alternative : node.needs().get(i)) {
                boolean other = !own.test(alternative) && products.contains(alternative);
                if (own.test(alternative) || !other && (exclusive(alternative, own, exclusive)
                    || node.quality() == null && carriers.contains(alternative) && producers(alternative).stream().anyMatch(Node::foodLine))) {
                    visit(alternative, own, exclusive, seen, into);
                    break;
                }
            }
        }
        if (!into.contains(node)) {
            into.add(node);
        }
    }

    /** Whether {@code id} is a food-line intermediate whose every use leads only into the product's own line. */
    private boolean exclusive(String id, Predicate<String> own, Map<String, Boolean> memo) {
        Boolean known = memo.get(id);
        if (known != null) {
            return known;
        }
        memo.put(id, false);
        List<Node> users = consumers(id);
        boolean result = !users.isEmpty() && producers(id).stream().anyMatch(Node::foodLine);
        for (Node user : users) {
            if (!result) {
                break;
            }
            result = own.test(user.main()) || exclusive(user.main(), own, memo);
        }
        memo.put(id, result);
        return result;
    }

    @Nullable
    private Node maker(String id) {
        String via = routes.via(id);
        Node node = via == null ? null : nodes.get(via);
        if (node != null) {
            return node;
        }
        List<Node> makers = producers(id);
        return makers.stream().filter(Node::foodLine).findFirst().orElse(makers.isEmpty() ? null : makers.get(0));
    }

    /**
     * The tier of a step on {@code device}: the device's, or that of a module of a higher tier whose capability the recipe
     * needs there and nothing else on the machine gives (I52: M19's T3 high-pressure unit for popping candy).
     */
    private static Tier withModules(DeviceSpec device, ProcessRecipe recipe) {
        Tier tier = device.tier();
        MachineDefinition machine = MachineDefinition.byId(device.id().substring(device.id().indexOf(':') + 1));
        if (machine == null) {
            return tier;
        }
        Set<String> needed = recipe.required().keys();
        for (MachineModule module : machine.modules()) {
            if (module.tier() == null || tier.atLeast(module.tier())) {
                continue;
            }
            for (String key : module.capabilities().keys()) {
                if (needed.contains(key) && !givenWithout(machine, module, key)) {
                    tier = module.tier();
                    break;
                }
            }
        }
        return tier;
    }

    /** Whether the machine has {@code key} without {@code module}: by itself, in a mode, or from a module of its own tier. */
    private static boolean givenWithout(MachineDefinition machine, MachineModule module, String key) {
        if (machine.capabilities().keys().contains(key)) {
            return true;
        }
        for (MachineMode mode : machine.modes()) {
            if (mode.possibleCapabilities().keys().contains(key)) {
                return true;
            }
        }
        for (MachineModule other : machine.modules()) {
            if (other != module && other.tier() == null && other.capabilities().keys().contains(key)) {
                return true;
            }
        }
        return false;
    }
}

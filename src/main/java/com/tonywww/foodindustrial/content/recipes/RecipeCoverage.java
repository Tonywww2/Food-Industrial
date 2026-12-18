package com.tonywww.foodindustrial.content.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.content.recipes.food.FoodGraph;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.material.MaterialDef;
import com.tonywww.foodindustrial.core.material.MaterialTable;
import com.tonywww.foodindustrial.core.quality.AdditiveFunctions;
import com.tonywww.foodindustrial.core.quality.Flavors;
import com.tonywww.foodindustrial.core.quality.QualitySpec;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The coverage report of the data run (I54, foods/01 §10 覆盖检查): whether every finished product has a recipe, and
 * whether every additive of GB 2760 appendix D and every flavouring of tables B.2 and B.3 has something downstream: a
 * recipe that takes it (other than one that only makes it again), and for additives also the quality slot of an
 * ingredient step that accepts it; and which materials the recipes take have no source without optional mods (the missing
 * roots of the food-tier report, with what each blocks). Written to {@code coverage_report.md}; what lacks is listed. The report does not
 * fail the run: a gap is a design question.
 */
final class RecipeCoverage {
    private static final String NS = ModInfo.MOD_ID;
    /** The two rows of foods/12 that name additive 29 (l-menthol) instead of a flavouring material (not in flavor_notes.json). */
    private static final Map<String, String> ADDITIVE_ROWS = Map.of("N018", "menthol", "S0066", "menthol");

    private RecipeCoverage() {
    }

    static void bootstrap() {
        RecipeGen.addFollower(RecipeCoverage::write);
    }

    private static void write(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        FoodGraph graph = FoodGraph.of(recipes);
        List<QualitySpec.Slot> slots = new ArrayList<>();
        for (FoodGraph.Node node : graph.nodes()) {
            if (node.quality() != null) {
                slots.addAll(node.quality().items());
            }
        }
        StringBuilder details = new StringBuilder();

        // finished products
        List<String> noRecipe = new ArrayList<>();
        List<String> blocked = new ArrayList<>();
        int used = 0;
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            String id = NS + ":" + food.id();
            if (graph.producers(id).isEmpty()) {
                noRecipe.add(food.zh() + "（`" + food.id() + "`）");
                continue;
            }
            if (graph.tier(id) == null) {
                Tier supplied = graph.suppliedTier(id);
                blocked.add(food.zh() + "（`" + food.id() + "`，" + (supplied == null ? "补齐外部原料后仍做不出" : "补齐外部原料后 " + supplied.name()) + "）");
            }
            if (!downstream(graph, food.id()).isEmpty()) {
                used++;
            }
        }
        int products = FinishedFoods.foods().size();
        details.append("## 成品\n\n").append(products).append(" 种，有配方 ").append(products - noRecipe.size()).append(" 种，")
            .append("其中不装可选模组就做得出 ").append(products - noRecipe.size() - blocked.size()).append(" 种；")
            .append(used).append(" 种另作其他配方的原料。\n\n");
        list(details, "没有配方", noRecipe);
        list(details, "要其他模组的原料（同 food_tiers.md 的缺料）", blocked);

        // additives
        Set<String> additives = new LinkedHashSet<>();
        Map<String, String> classOf = new LinkedHashMap<>();
        for (String name : AdditiveFunctions.classes()) {
            for (String material : AdditiveFunctions.members(name)) {
                additives.add(material);
                classOf.putIfAbsent(material, name);
            }
        }
        int byRecipe = 0;
        int bySlot = 0;
        int both = 0;
        List<String> noDownstream = new ArrayList<>();
        for (String material : additives) {
            boolean recipe = !downstream(graph, material).isEmpty();
            boolean slot = slots.stream().anyMatch(each -> each.accepts(material));
            if (recipe && slot) {
                both++;
            } else if (recipe) {
                byRecipe++;
            } else if (slot) {
                bySlot++;
            } else {
                noDownstream.add(name(material) + "（`" + material + "`，" + Lang.zh().getOrDefault("quality." + NS + ".class." + classOf.get(material),
                    classOf.get(material)) + "）");
            }
        }
        details.append("## 添加剂\n\nGB 2760 附录 D 的分类明细（additives/02）经 additive_functions.json 收 ").append(entries()).append(" 行，合 ")
            .append(additives.size()).append(" 种物料：配方作原料并有品质位接受 ").append(both).append(" 种，只作配方原料 ").append(byRecipe)
            .append(" 种，只由品质位接受 ").append(bySlot).append(" 种，没有下游 ").append(noDownstream.size()).append(" 种。")
            .append("设计一侧（foods/01 §10）同为 338 行、345 种（用户定（2026-12-15））。\n\n");
        list(details, "没有下游的添加剂", noDownstream);

        // flavourings
        List<String[]> flavorings = flavorings();
        List<String> noUse = new ArrayList<>();
        int grouped = 0;
        for (String[] row : flavorings) {
            String material = row[1];
            if (!Flavors.groups(material).isEmpty()) {
                grouped++;
            }
            if (downstream(graph, material).isEmpty()) {
                noUse.add(row[0] + " " + name(material) + "（`" + material + "`）");
            }
        }
        details.append("## 香料\n\nfoods/12 的 1,887 条中，flavor_notes.json 收 ").append(flavorings.size() - ADDITIVE_ROWS.size())
            .append(" 条，另 ").append(ADDITIVE_ROWS.size()).append(" 条（").append(String.join("、", ADDITIVE_ROWS.keySet().stream().sorted().toList()))
            .append("）写作 29 号添加剂 l-薄荷醇，按其物料计。归入风味组 ").append(grouped).append(" 条，只作辅香 ").append(flavorings.size() - grouped)
            .append(" 条；有下游 ").append(flavorings.size() - noUse.size()).append(" 条，没有下游 ").append(noUse.size()).append(" 条。\n\n");
        list(details, "没有下游的香料", noUse);

        // enzyme preparations (I56: 98 glucose oxidase got its downstream, 11 问题 86): the materials tagged enzymes/
        List<String> enzymes = new ArrayList<>();
        for (MaterialDef material : MaterialTable.load()) {
            if (material.tag().startsWith("enzymes/")) {
                enzymes.add(material.id());
            }
        }
        List<String> idle = new ArrayList<>();
        for (String material : enzymes) {
            if (downstream(graph, material).isEmpty()) {
                idle.add(name(material) + "（`" + material + "`）");
            }
        }
        details.append("## 酶制剂\n\n物料表里标签为 enzymes/ 的 ").append(enzymes.size()).append(" 种：有下游 ").append(enzymes.size() - idle.size())
            .append(" 种（作原料或催化剂），没有下游 ").append(idle.size()).append(" 种。\n\n");
        list(details, "没有下游的酶制剂", idle);

        // materials the recipes take that nothing gives without optional mods
        Set<String> consumed = new TreeSet<>();
        for (String id : graph.consumed()) {
            String ref = id.startsWith("fluid:") ? id.substring("fluid:".length()) : id;
            if (!id.startsWith("semi:") && !ref.startsWith("minecraft:") && !ref.startsWith("#minecraft:")) {
                consumed.add(id);
            }
        }
        // per missing root: materials whose routes lack it, those lacking only it, finished products lacking it
        Map<String, int[]> roots = new LinkedHashMap<>();
        int unsourced = 0;
        for (String id : consumed) {
            Set<String> lacking = graph.lacking(id);
            if (lacking.isEmpty()) {
                continue;
            }
            unsourced++;
            for (String root : lacking) {
                int[] counts = roots.computeIfAbsent(root, key -> new int[3]);
                if (!root.equals(id)) {
                    counts[0]++;
                    if (lacking.size() == 1) {
                        counts[1]++;
                    }
                }
            }
        }
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            String id = NS + ":" + food.id();
            if (!graph.producers(id).isEmpty()) {
                for (String root : graph.lacking(id)) {
                    roots.computeIfAbsent(root, key -> new int[3])[2]++;
                }
            }
        }
        List<Map.Entry<String, int[]>> rootRows = new ArrayList<>(roots.entrySet());
        rootRows.sort(Comparator.<Map.Entry<String, int[]>>comparingInt(entry -> -entry.getValue()[0])
            .thenComparingInt(entry -> -entry.getValue()[2]).thenComparing(Map.Entry::getKey));
        details.append("## 没有来源的物料\n\n配方与工作台步骤作原料、催化剂或工具用到的本模组物品、流体与标签（原版的不计）共 ").append(consumed.size())
            .append(" 种，只装本模组时做不出 ").append(unsourced).append(" 种；沿各条路线查到的起点 ").append(roots.size())
            .append(" 个，即没有配方产出、也不由世界、战利品、交易或原版物品给出的物料，以及只收他模组物品、未装时为空的标签。")
            .append("同 food_tiers.md 的缺项，按卡住的物料数排列。\n\n");
        if (rootRows.isEmpty()) {
            details.append("起点：无。\n\n");
        } else {
            details.append("| 起点 | 名称 | 用它的配方 | 缺它的物料 | 其中只缺它 | 缺它的成品 |\n| --- | --- | --- | --- | --- | --- |\n");
            for (Map.Entry<String, int[]> row : rootRows) {
                String id = row.getKey();
                int[] counts = row.getValue();
                details.append("| ").append(id.replace("|", "\\|")).append(" | ").append(rootName(id)).append(" | ")
                    .append(graph.consumers(id).size()).append(" | ").append(counts[0]).append(" | ").append(counts[1]).append(" | ")
                    .append(counts[2]).append(" |\n");
            }
            details.append("\n");
        }

        // registered materials no recipe makes and no recipe takes (2026-12-17: the user has them listed, not changed;
        // review 2026-12 §3.9). The idle ones are mostly components and impurities named in 09 for the Tooltip.
        List<String> unused = new ArrayList<>();
        for (MaterialDef material : MaterialTable.load()) {
            String id = (material.isFluid() ? "fluid:" + NS + ":" : NS + ":") + material.id();
            if (graph.producers(id).isEmpty() && graph.consumers(id).isEmpty()) {
                unused.add(name(material.id()) + "（`" + material.id() + "`）");
            }
        }
        details.append("## 既无配方产出、也无配方使用的物料\n\n登记了的物料里，没有任何配方、工作台步骤产出，也没有任何配方作原料、催化剂或工具用到的共 ")
            .append(unused.size()).append(" 种（多是 09 为 Tooltip 登记的成分与杂质名目；2026-12-17 用户定：先列进审定页，本轮不动）。\n\n");
        list(details, "没有配方产出也没有配方使用的物料", unused);

        StringBuilder text = new StringBuilder("# 覆盖报表（I54）\n\n");
        text.append("下游指一条配方或工作台步骤把它作原料（只把它再做一遍的不算，如精制）；添加剂另算配料段品质位接受它（按功能类别或配方列出的品种）。")
            .append("设计一侧的对照见 foods/01 §10。\n\n| 项 | 总数 | 有下游或配方 | 缺 |\n| --- | --- | --- | --- |\n");
        text.append("| 成品（有配方） | ").append(products).append(" | ").append(products - noRecipe.size()).append(" | ").append(noRecipe.size()).append(" |\n");
        text.append("| 添加剂物料 | ").append(additives.size()).append(" | ").append(additives.size() - noDownstream.size()).append(" | ")
            .append(noDownstream.size()).append(" |\n");
        text.append("| 香料 | ").append(flavorings.size()).append(" | ").append(flavorings.size() - noUse.size()).append(" | ").append(noUse.size()).append(" |\n");
        text.append("| 酶制剂 | ").append(enzymes.size()).append(" | ").append(enzymes.size() - idle.size()).append(" | ").append(idle.size()).append(" |\n");
        text.append("| 配方用到的物料（只装本模组时有来源） | ").append(consumed.size()).append(" | ").append(consumed.size() - unsourced).append(" | ")
            .append(unsourced).append(" |\n\n");
        text.append(details);
        sink.report("coverage_report.md", text.toString());
    }

    /**
     * The steps that take {@code material} (this mod's item or fluid of that path) as an input or catalyst, without those
     * that also make it (refining it again).
     */
    private static List<FoodGraph.Node> downstream(FoodGraph graph, String material) {
        List<String> ids = List.of(NS + ":" + material, "fluid:" + NS + ":" + material);
        List<FoodGraph.Node> result = new ArrayList<>();
        for (String id : ids) {
            for (FoodGraph.Node node : graph.consumers(id)) {
                if (!result.contains(node) && node.makes().stream().noneMatch(ids::contains)) {
                    result.add(node);
                }
            }
        }
        return result;
    }

    /** The name of a missing root: this mod's item or fluid by its language entry, anything else (a tag) as it is. */
    private static String rootName(String id) {
        String ref = id.startsWith("fluid:") ? id.substring("fluid:".length()) : id;
        return ref.startsWith(NS + ":") ? name(ref.substring(NS.length() + 1)) : "—";
    }

    private static String name(String material) {
        String item = Lang.zh().get(Lang.item(material));
        return item != null ? item : Lang.zh().getOrDefault(Lang.fluid(material), material);
    }

    private static void list(StringBuilder text, String title, List<String> entries) {
        if (entries.isEmpty()) {
            text.append(title).append("：无。\n\n");
            return;
        }
        text.append("### ").append(title).append("（").append(entries.size()).append("）\n\n");
        entries.forEach(entry -> text.append("- ").append(entry).append("\n"));
        text.append("\n");
    }

    /** Rows of additive_functions.json ({@code entries}, the CNS rows of additives/02). */
    private static int entries() {
        return read(AdditiveFunctions.RESOURCE).get("entries").getAsInt();
    }

    /** The flavourings of foods/12 as code and material: flavor_notes.json, and the rows naming an additive. */
    private static List<String[]> flavorings() {
        List<String[]> rows = new ArrayList<>();
        for (JsonElement element : read(Flavors.RESOURCE).getAsJsonArray("flavors")) {
            JsonObject flavor = element.getAsJsonObject();
            rows.add(new String[]{flavor.get("code").getAsString(), flavor.get("id").getAsString()});
        }
        ADDITIVE_ROWS.entrySet().stream().sorted(Map.Entry.comparingByKey())
            .forEach(entry -> rows.add(new String[]{entry.getKey(), entry.getValue()}));
        return rows;
    }

    private static JsonObject read(String resource) {
        try (InputStream in = RecipeCoverage.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + resource);
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + resource, exception);
        }
    }
}

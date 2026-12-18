package com.tonywww.foodindustrial.compat.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.content.recipes.food.FoodGraph;
import com.tonywww.foodindustrial.content.recipes.food.FoodInfoPages;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The handbook's food chapter (I54, Patchouli): one entry per food category (the 16 {@code food_categories} tags, in the
 * order of the product table), listing each product with the steps of its route ({@link FoodGraph#route}, as its JEI
 * information page) and the earliest stage that makes it, the stage name in the tier's colour and never a tier
 * (text-standard §3.4); before them a page on quality and one on metabolism. The products' lines come from the generated
 * recipes, so the data run writes the entries; the chapter's own texts are added at mod construction. Texts await
 * review (待审).
 */
final class FoodChapter {
    private static final String NS = ModInfo.MOD_ID;
    private static final String CATEGORY = "foods";
    private static final String BASE = "patchouli_books/" + ManualBook.ID + "/en_us/";
    /** Lines of a text page and of an entry's first page (its title takes the rest), estimated for Patchouli's page. */
    private static final int PAGE_LINES = 12;
    private static final int FIRST_PAGE_LINES = 9;
    /** Characters of a line: Han characters, and Latin characters for the English text. */
    private static final double HAN_PER_LINE = 11.5;
    private static final double LATIN_PER_LINE = 21;
    private static final Pattern BOOK_CODE = Pattern.compile("\\$\\([^)]*\\)");

    private FoodChapter() {
    }

    private static String add(String path, String zh, String en) {
        Lang.add(ManualBook.key(path), zh, en);
        return ManualBook.key(path);
    }

    /** The chapter's own texts and the follower that writes its entries. Called by the handbook at mod construction. */
    static void bootstrap() {
        add("category." + CATEGORY, "成品", "Finished Foods");
        add("category." + CATEGORY + ".desc",
            "按食品大类列出每种成品的工序与最早做出的阶段。前两页介绍品质与代谢。",
            "Every finished product by food category, with its steps and the earliest stage that makes it. The first two entries cover quality and metabolism.");
        add("entry.food_quality", "品质", "Quality");
        add("entry.food_quality.text",
            "成品的品质在配料段定下，也就是加入添加剂的那一步，如调配、搅打、和面。之后的蒸、烤、灌装等工序只把品质带下去。"
                + "$(br2)配料段的机器有 8 格添加剂槽，工作台用空余的合成格。每个评价项最多放两种添加剂：放一个为良好，两个构成协同组合时为优；"
                + "滋味和气味另可用风味对路的香精达到优。各项的档取平均，得出一般、良好或优。",
            "A product's quality is set in its ingredient step, where the additives go in: blending, whipping, dough mixing and the like. "
                + "Later steps such as steaming, baking and filling carry it over.$(br2)Ingredient machines have 8 additive slots; the crafting "
                + "table uses its free slots. Each evaluated item takes up to two additives: one makes it good, a synergy pair excellent; taste "
                + "and smell also reach excellent with a matching flavouring. The items' grades average to ordinary, good or excellent.");
        add("entry.food_quality.text2",
            "原料纯度都比要求高一档时，成品带“特级”标签，品质再升一档。低一档为“土法”，低两档为“劣质”，这两种只多带杂质，不降品质。"
                + "$(br2)JEI 配料段配方页的星形图标列出各项接受的添加剂与能达到的档。",
            "When every input is one purity grade above the requirement, the product is labelled premium and rises one grade. One grade "
                + "below gives homemade, two below poor; these only add impurity and never lower the quality.$(br2)On the JEI page of an "
                + "ingredient step, the star icon lists what each item accepts and its best grade.");
        add("entry.food_metabolism", "代谢", "Metabolism");
        add("entry.food_metabolism.text",
            "食物 Tooltip 的末尾列出每份所含的成分：咖啡因、酒精、快吸收糖、亚硝酸盐和营养素。按住 Shift 换成表格，营养素后的“日需”是每份能补上的每日需要量。"
                + "$(br2)营养素按储备天数计：每天消耗 1 天，吃下食物补回。储备用完进入缺乏，持续缺乏会加重；一天内摄入超过可耐受最高量为过量。",
            "The end of a food's tooltip lists what one serving holds: caffeine, alcohol, fast sugar, nitrite and nutrients. Hold Shift for a "
                + "table; the daily share after a nutrient is how much of a day's need one serving covers.$(br2)Nutrients are kept as days of "
                + "reserve: each day uses one, and food tops it up. An empty reserve means deficiency, which worsens if it lasts; more than the "
                + "tolerable upper level in one day is excess.");
        add("entry.food_metabolism.text2",
            "缺乏和过量只带减益，补足也不加属性。生存背包副手栏上方的按钮打开“体内”面板，悬停查看当前值、档位、效果与倒计时；跨档时动作栏会提示。"
                + "$(br2)“土法”“劣质”成品带杂质，杂质在体内慢慢消退。",
            "Deficiency and excess only bring penalties, and a full reserve adds nothing. The button above the offhand slot of the survival "
                + "inventory opens the body panel: hover for the current value, level, effects and countdown. The action bar tells when a "
                + "level changes.$(br2)Homemade and poor products add impurity, which fades in the body over time.");
        RecipeGen.addFollower(FoodChapter::write);
    }

    /** The chapter's category and entries, from the generated recipes. */
    private static void write(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        FoodGraph graph = FoodGraph.of(recipes);
        Map<String, List<FinishedFoods.Food>> categories = new LinkedHashMap<>();
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            categories.computeIfAbsent(food.category(), key -> new ArrayList<>()).add(food);
        }
        JsonObject category = new JsonObject();
        category.addProperty("name", ManualBook.key("category." + CATEGORY));
        category.addProperty("description", ManualBook.key("category." + CATEGORY + ".desc"));
        category.addProperty("icon", NS + ":" + FinishedFoods.foods().get(0).id());
        category.addProperty("sortnum", 5);
        sink.json(PlatformDatagen.Kind.ASSET, NS, BASE + "categories/" + CATEGORY, category);
        int sort = 0;
        entry(sink, "food_quality", "minecraft:golden_apple", ManualBook.key("entry.food_quality"),
            List.of(ManualBook.key("entry.food_quality.text"), ManualBook.key("entry.food_quality.text2")), sort++);
        entry(sink, "food_metabolism", "minecraft:apple", ManualBook.key("entry.food_metabolism"),
            List.of(ManualBook.key("entry.food_metabolism.text"), ManualBook.key("entry.food_metabolism.text2")), sort++);
        for (Map.Entry<String, List<FinishedFoods.Food>> group : categories.entrySet()) {
            String id = "food_" + group.getKey();
            List<String> zhLines = new ArrayList<>();
            List<String> enLines = new ArrayList<>();
            for (FinishedFoods.Food food : group.getValue()) {
                zhLines.add(line(graph, food, true));
                enLines.add(line(graph, food, false));
            }
            String introZh = "共 " + group.getValue().size() + " 种成品，括号内为最早做出的阶段。";
            String introEn = group.getValue().size() + " products; the stage in brackets is the earliest that makes it.";
            List<String> pages = new ArrayList<>();
            int start = 0;
            while (start < zhLines.size()) {
                boolean first = pages.isEmpty();
                double used = first ? Math.max(lines(introZh, true), lines(introEn, false)) : 0;
                int capacity = first ? FIRST_PAGE_LINES : PAGE_LINES;
                int end = start;
                StringBuilder zh = new StringBuilder(first ? introZh : "");
                StringBuilder en = new StringBuilder(first ? introEn : "");
                while (end < zhLines.size()) {
                    double needed = Math.max(lines(zhLines.get(end), true), lines(enLines.get(end), false));
                    if (end > start && used + needed > capacity) {
                        break;
                    }
                    zh.append(zhLines.get(end));
                    en.append(enLines.get(end));
                    used += needed;
                    end++;
                }
                pages.add(add("entry." + id + ".page" + (pages.size() + 1), zh.toString(), en.toString()));
                start = end;
            }
            entry(sink, id, NS + ":" + group.getValue().get(0).id(), "tag.item." + NS + ".food_categories." + group.getKey(), pages, sort++);
        }
    }

    /** One product as a list item: its name, its steps, the earliest stage (and the chewing gums' note). */
    private static String line(FoodGraph graph, FinishedFoods.Food food, boolean chinese) {
        String id = NS + ":" + food.id();
        Map<String, String> lang = chinese ? Lang.zh() : Lang.en();
        String name = lang.getOrDefault(Lang.item(food.id()), chinese ? food.zh() : food.en());
        List<FoodGraph.Node> route = graph.route(id);
        String steps = route.isEmpty() ? (chinese ? "暂无配方" : "no recipe yet") : FoodInfoPages.steps(route, chinese);
        Tier tier = graph.tier(id);
        Tier supplied = graph.suppliedTier(id);
        String stage;
        if (tier != null) {
            stage = ManualBook.stage(tier, chinese);
        } else if (supplied != null) {
            stage = ManualBook.stage(supplied, chinese) + (chinese ? "，需其他模组的原料" : ", with other mods' materials");
        } else {
            stage = chinese ? "需其他模组的原料" : "needs other mods' materials";
        }
        StringBuilder line = new StringBuilder("$(li)$(item)").append(name).append("$()").append(chinese ? "：" : ": ")
            .append(steps).append(chinese ? "（" : " (").append(stage).append(chinese ? "）" : ")");
        if (FoodInfoPages.CHEWING_GUMS.contains(food.id())) {
            line.append(chinese ? "。" + FoodInfoPages.GUM_NOTE_ZH : ". " + FoodInfoPages.GUM_NOTE_EN);
        }
        return line.toString();
    }

    /** Estimated lines {@code text} takes on a page (book codes left out; a list item starts a line). */
    private static double lines(String text, boolean chinese) {
        String plain = BOOK_CODE.matcher(text).replaceAll("");
        double han = 0;
        double latin = 0;
        for (int i = 0; i < plain.length(); i++) {
            if (Character.UnicodeScript.of(plain.codePointAt(i)) == Character.UnicodeScript.HAN || plain.charAt(i) > 0x3000) {
                han++;
            } else {
                latin++;
            }
        }
        double perLine = chinese ? HAN_PER_LINE : LATIN_PER_LINE;
        double width = chinese ? han + latin / 2 : latin + han * 2;
        return Math.ceil(width / perLine);
    }

    private static void entry(PlatformDatagen.Sink sink, String id, String icon, String name, List<String> texts, int sort) {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("icon", icon);
        json.addProperty("category", NS + ":" + CATEGORY);
        json.addProperty("sortnum", sort);
        JsonArray pages = new JsonArray();
        for (String text : texts) {
            JsonObject page = new JsonObject();
            page.addProperty("type", "patchouli:text");
            page.addProperty("text", text);
            pages.add(page);
        }
        json.add("pages", pages);
        sink.json(PlatformDatagen.Kind.ASSET, NS, BASE + "entries/" + CATEGORY + "/" + id, json);
    }
}

package com.tonywww.foodindustrial.content.world.source;

import com.tonywww.foodindustrial.core.gui.RecipeInfo;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * JEI information pages saying where each I44 product comes from (additives/10 §5 原料来源), built from the
 * generation list and the same farmer levels used to register the trades.
 */
final class SourceTexts {
    private SourceTexts() {
    }

    static void bootstrap() {
        SourceTable.Data data = SourceTable.get();
        Set<String> done = new LinkedHashSet<>();
        data.info().forEach((item, info) -> page(done, item, info.zh(), info.en()));
        for (SourceTable.Crop crop : data.crops()) {
            String plant = crop.plant();
            int level = SourceVillages.villagerLevel(crop);
            SourceTable.Biomes wild = crop.wild() == null ? null : data.biomes().get(crop.wild());
            String wildZh = wild == null ? "" : "在" + wild.zh() + "采集、";
            String wildEn = wild == null ? "" : " or gather it in " + wild.en();
            page(done, plant, "可" + wildZh + "向 " + level + " 级农民购买或在村庄的箱子里寻找。右键耕地即可种植" + crop.zh(),
                "Buy from a level " + level + " farmer or search village chests" + wildEn + ". Plant on farmland to grow " + crop.en());
            for (SourceTable.Drop drop : crop.drops()) {
                if (!drop.item().equals(plant)) {
                    page(done, drop.item(), "收获成熟的" + crop.zh() + "时" + (drop.min() == 0 ? "有机会获得" : "会额外获得"),
                        (drop.min() == 0 ? "Sometimes comes" : "Comes") + " with a ripe " + crop.en() + " harvest");
                }
            }
        }
        for (SourceTable.Wild wild : data.wild()) {
            SourceTable.Biomes biomes = data.biomes().get(wild.biome());
            for (SourceTable.Drop drop : wild.drops()) {
                page(done, drop.item(), wild.zh() + "生长在" + biomes.zh() + "，成熟后空手右键采收。用剪刀或精准采集工具可整株移栽",
                    wild.en() + " grows wild in " + biomes.en() + "; pick it when grown, or use shears or Silk Touch to replant it");
            }
        }
        for (SourceTable.Tree tree : data.trees()) {
            SourceTable.Biomes biomes = data.biomes().get(tree.biome());
            String whereZh = (tree.bush() ? tree.zh() + "丛" : tree.zh().endsWith("树") ? tree.zh() : tree.zh() + "树") + "生长在" + biomes.zh() + "。";
            String whereEn = tree.en() + (tree.bush() ? " bushes grow" : " trees grow") + " in " + biomes.en() + "; ";
            String partZh = tree.bush() ? "灌木" : "树叶";
            String partEn = tree.bush() ? "the bush" : "the leaves";
            for (SourceTable.Drop drop : tree.flower()) {
                page(done, drop.item(), whereZh + "开花时空手右键" + partZh + (drop.min() == 0 ? "，有机会采到" : "即可采摘"),
                    whereEn + "pick from " + partEn + " in bloom");
            }
            for (SourceTable.Drop drop : tree.fruit()) {
                page(done, drop.item(), whereZh + "结果后空手右键" + partZh + (drop.min() == 0 ? "，有机会采到" : "即可采摘"),
                    whereEn + "pick from " + partEn + " when it bears fruit");
            }
            for (SourceTable.Drop drop : tree.leaf()) {
                page(done, drop.item(), whereZh + "成熟后用剪刀右键" + partZh + "即可采收", whereEn + "shear " + partEn + " when grown");
            }
            for (SourceTable.Drop drop : tree.strip()) {
                page(done, drop.item(), whereZh + "用斧右键原木即可剥下树皮", whereEn + "strip its log with an axe");
            }
            for (SourceTable.Drop drop : tree.wood()) {
                page(done, drop.item(), whereZh + "用不带精准采集的工具砍下原木即可获得", whereEn + "chop its log without Silk Touch");
            }
            if (tree.tap() != null) {
                boolean bottle = !tree.tap().kind().equals("item");
                String result = tree.tap().kind().equals("fluid") ? tree.tap().result() + "_bucket" : tree.tap().result();
                String whatZh = tree.tap().onLeaves() ? "结出青果的树叶" : "原木";
                String whatEn = tree.tap().onLeaves() ? "the leaves bearing green fruit" : "its log";
                page(done, result, whereZh + (bottle ? "副手拿玻璃瓶，用主手的刀右键" + whatZh + "采集" : "主手持刀右键" + whatZh + "采集"),
                    whereEn + (bottle ? "tap " + whatEn + " with a knife, a glass bottle in the other hand"
                        : "tap " + whatEn + " with a knife"));
            }
        }
        for (SourceTable.Drop drop : data.gardeniaFlower()) {
            page(done, drop.item(), "栀子丛生长在丛林中，开花时空手右键即可采摘", "Pick it from gardenia bushes in jungles when they bloom");
        }
        for (SourceTable.VanillaDrop drop : data.vanillaDrops()) {
            var sources = data.vanillaDrops().stream().filter(source -> source.item().equals(drop.item())).toList();
            String blocks = sources.stream().map(SourceTable.VanillaDrop::zh).collect(Collectors.joining("和"));
            String names = sources.stream().map(SourceTable.VanillaDrop::en).collect(Collectors.joining(" and "));
            page(done, drop.item(), (drop.age() == null ? "破坏" : "收获") + blocks + "时有机会获得", "Sometimes dropped by " + names);
        }
        data.smoked().forEach((input, result) -> page(done, result, "用烟熏炉熏制梅子", "Smoke ume plums in a smoker"));
        for (SourceTable.Scrape scrape : data.scrape()) {
            page(done, scrape.item(), "主手持刀右键" + scrape.zh() + "即可刮取", "Scrape it off " + scrape.en() + " with a knife");
        }
        for (SourceTable.Loot loot : data.loot()) {
            if (loot.zh() == null) {
                page(done, loot.item(), "钓鱼或搜寻沉船宝箱时有机会获得", "Now and then fished up or found in shipwreck chests");
            } else if (!loot.zh().isEmpty()) {
                page(done, loot.item(), loot.zh(), loot.en());
            }
        }
    }

    /** One page per item: the first source written (an item with several sources keeps the first text). */
    private static void page(Set<String> done, String item, String zh, String en) {
        if (done.add(item)) {
            RecipeInfo.page(item, zh, en);
        }
    }
}

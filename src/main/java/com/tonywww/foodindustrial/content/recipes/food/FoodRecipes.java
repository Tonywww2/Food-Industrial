package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.SemiFinished;
import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.registry.SharedTags;

import static com.tonywww.foodindustrial.content.recipes.food.FoodSteps.KANSUI;
import static com.tonywww.foodindustrial.content.recipes.food.FoodSteps.LAMIAN_ALKALI;

/**
 * The entry of the finished-product recipes: the semi-finished stages and tags the product lines declare, and their
 * generators (one class per food category of GB 2760 appendix E as foods.json names it, the flavouring blends and the
 * shared intermediates), and the food-tier report.
 */
public final class FoodRecipes {
    private static final String NS = ModInfo.MOD_ID;

    private FoodRecipes() {
    }

    /**
     * Declares the semi-finished stages and the tags of the product lines and registers their generators, in the order
     * of the product batches (the stages' and tags' order is that of the generated data). Called during mod
     * construction by the recipes' entry ({@code content.recipes.Recipes}).
     */
    public static void bootstrap() {
        oilSugarCondimentStages();
        oilSugarCondimentTags();
        FatsAndOils.bootstrap();
        Sweeteners.bootstrap();
        Condiments.bootstrap();
        FlavoringBlends.bootstrap();
        grainBakeryStages();
        grainBakeryTags();
        Intermediates.bootstrap();
        Cereals.bootstrap();
        Bakery.bootstrap();
        FoodTiers.bootstrap();
    }

    // ---- stages and tags ----

    private static void oilSugarCondimentStages() {
        SemiFinished.stage("wet_sugar", "湿糖", "Wet Sugar");
        SemiFinished.stage("wet_cube", "湿坯", "Wet Cube");
        SemiFinished.stage("molten_sugar", "熔糖", "Molten Sugar");
        SemiFinished.stage("powder", "粉", "Powder");
        SemiFinished.stage("block", "块", "Block");
        SemiFinished.stage("fermented_grains", "酒醅", "Fermented Grains");
        SemiFinished.stage("vinegar_grains", "醋醅", "Vinegar Grains");
        SemiFinished.stage("smoked_grains", "熏醅", "Smoked Grains");
        SemiFinished.stage("bean_koji", "豆瓣曲", "Bean Koji");
        SemiFinished.stage("dough_cake", "面糕", "Steamed Dough");
        SemiFinished.stage("koji_cake", "面糕曲", "Dough Koji");
        SemiFinished.stage("mustard_powder", "芥末粉", "Mustard Powder");
        SemiFinished.stage("chili_mash", "辣椒坯", "Chili Mash");
        SemiFinished.stage("wet_mix", "湿料", "Wet Mix");
        SemiFinished.stage("wet_granules", "湿粒", "Wet Granules");
        SemiFinished.stage("granules", "颗粒", "Granules");
        SemiFinished.stage("paste", "浓汤膏", "Stock Paste");
        SemiFinished.stage("mix", "料", "Mix");
        SemiFinished.stage("roux", "油面糊", "Roux");
        SemiFinished.stage("spice_blend_a", "香料甲", "Spice Blend A");
        SemiFinished.stage("sealed", "封瓶", "Sealed");  // huangjiu (foods/22 §2.2)
    }

    private static void oilSugarCondimentTags() {
        // foods/09 §5: what used animal fat takes lard, tallow or animal fat
        ModTags.extra("animal_fats", "#" + NS + ":chemicals/animal_fat");
        ModTags.extra("animal_fats", NS + ":lard");
        ModTags.extra("animal_fats", NS + ":tallow");
        // cards: 猪油或牛油 (stock cube, curry roux)
        ModTags.extra("cooking_fats", NS + ":lard");
        ModTags.extra("cooking_fats", NS + ":tallow");
        // margarine: the emulsifier the card requires (monoglycerides, lecithin)
        ModTags.extra("food_emulsifiers", "#" + NS + ":chemicals/glyceryl_monostearate");
        ModTags.extra("food_emulsifiers", "#" + NS + ":chemicals/lecithin");
        // mustard: 白芥子或芥菜籽
        ModTags.extra("mustard_seeds", "#" + NS + ":materials/yellow_mustard_seed");
        ModTags.extra("mustard_seeds", "#" + NS + ":materials/mustard_seed");
        // meat stock: 生肉（鸡、猪、牛的标签）
        for (String meat : new String[]{"raw_chicken", "raw_pork", "raw_beef"}) {
            ModTags.extra("stock_meats", "#" + NS + ":materials/" + meat);
        }
        // raw materials with no source yet (foods/08 §6): oyster sauce, thirteen-spice
        ModTags.declare("materials/oyster");
        ModTags.declare("materials/amomum");
        // foods/08 §5: the bulk form of vegetable cooking oil is the vegetable oil tag, refined soybean oil in it
        ModTags.extraFluid("vegetable_oil", NS + ":refined_soybean_oil");
        // foods/08 §4.6 product groups, as items (packaged) and fluids (bulk)
        group("soy_sauce", "light_soy_sauce", "dark_soy_sauce", "premium_soy_sauce");
        group("vinegar", "rice_vinegar", "aged_vinegar", "apple_cider_vinegar", "white_vinegar");
        group("cooking_oil", "edible_oil", "peanut_oil", "sesame_oil");
        ModTags.extraFluid("foods/cooking_oil", "#" + NS + ":vegetable_oil");
        ModTags.extraFluid("foods/cooking_oil", NS + ":crude_peanut_oil");
        ModTags.extraFluid("foods/cooking_oil", NS + ":sesame_oil");
        for (String id : new String[]{"light_soy_sauce", "dark_soy_sauce", "premium_soy_sauce"}) {
            ModTags.extraFluid("foods/soy_sauce", NS + ":" + id);
        }
        for (String id : new String[]{"rice_vinegar", "aged_vinegar", "apple_cider_vinegar", "white_vinegar"}) {
            ModTags.extraFluid("foods/vinegar", NS + ":" + id);
        }
        // I30 left the immobilized enzymes out of their catalyst tags; the recipes name catalysts/<id>
        for (String enzyme : new String[]{"lipase", "glucose_isomerase", "aspartate_decarboxylase", "psicose_epimerase"}) {
            ModTags.extra("catalysts/immobilized_" + enzyme, "#" + NS + ":chemicals/immobilized_" + enzyme);
        }
    }

    // ---- stages and tags ----

    private static void grainBakeryStages() {
        String[][] stages = {
            {"bulk", "散装", "Bulk"}, {"dough", "面团", "Dough"}, {"wet_noodles", "湿面", "Wet Noodles"},
            {"dry_noodles", "干面", "Dried Noodles"}, {"raw_noodles", "生面", "Raw Noodles"}, {"steamed_noodles", "蒸面", "Steamed Noodles"},
            {"noodle_cake", "面饼", "Noodle Block"}, {"raw", "生", "Raw"}, {"filling", "馅", "Filling"}, {"blank", "生坯", "Shaped"},
            {"frozen_dumpling", "冻饺", "Frozen Dumplings"}, {"frozen", "冻", "Frozen"}, {"cake_blank", "糕坯", "Cake Block"},
            {"wet_vermicelli", "湿粉", "Wet Vermicelli"}, {"dry_vermicelli", "干粉", "Dried Vermicelli"}, {"rice_sheet", "粉皮", "Rice Sheet"},
            {"raw_strands", "生丝", "Raw Strands"}, {"cooked_strands", "熟丝", "Cooked Strands"}, {"dry_strands", "干丝", "Dried Strands"},
            {"raw_strips", "生条", "Raw Strips"}, {"cooked_strips", "熟条", "Cooked Strips"}, {"dry_strips", "干条", "Dried Strips"},
            {"dough_sheet", "面皮", "Dough Sheet"}, {"starch_paste", "粉浆", "Starch Paste"}, {"jelly_block", "粉坨", "Jelly Block"},
            {"lye_rice", "碱米", "Lye-soaked Rice"}, {"raw_zongzi", "生粽", "Raw Zongzi"}, {"proofed_dough", "醒好的面团", "Proofed Dough"},
            {"dough_strands", "面条坯", "Dough Ropes"}, {"proofed_blank", "醒好的生坯", "Proofed Shape"}, {"batter", "面糊", "Batter"},
            {"risen_batter", "发好的面糊", "Risen Batter"}, {"steamed_oats", "蒸麦", "Steamed Oats"}, {"wet_flakes", "湿片", "Wet Flakes"},
            {"dry_flakes", "干片", "Dried Flakes"}, {"mix", "料", "Mix"}, {"puffed", "膨化料", "Puffed Mix"}, {"toasted", "烘干料", "Toasted Mix"},
            {"coated", "糖衣片", "Sugar-coated Flakes"}, {"congee", "米粥", "Rice Porridge"}, {"raw_pearls", "生圆", "Raw Pearls"},
            {"dry_pearls", "干圆", "Dried Pearls"}, {"rice_dough", "糯米面团", "Rice Dough"}, {"sesame_filling", "芝麻馅", "Sesame Filling"},
            {"loaf", "整条", "Whole Loaf"}, {"poolish", "波兰种", "Poolish"}, {"laminated", "酥坯", "Laminated Dough"},
            {"boiled", "烫坯", "Boiled"}, {"lye_dipped", "碱坯", "Lye-dipped"}, {"fried", "炸圈", "Fried Ring"}, {"baked", "烤好", "Baked"},
            {"whipped_cream", "打发奶油", "Whipped Cream"}, {"nut_filling", "五仁馅", "Five-nut Filling"}, {"pastry", "酥皮", "Pastry"},
            {"pancake", "饼", "Pancake"}, {"risen_dough", "发好的面团", "Risen Dough"}, {"wafer_sheet", "威化片", "Wafer Sheet"},
            {"biscuit", "饼片", "Biscuit"}, {"choux_paste", "烫面", "Choux Paste"}, {"shell", "壳", "Shell"}, {"tart_shell", "挞皮", "Tart Shell"},
            {"bean_mash", "豆泥", "Bean Mash"}};
        for (String[] stage : stages) {
            SemiFinished.stage(stage[0], stage[1], stage[2]);
        }
    }

    private static void grainBakeryTags() {
        // 蓬灰 (plant ash, foods/08 §5) or potassium carbonate, the lamian alkali
        ModTags.extra(LAMIAN_ALKALI, "#" + NS + ":chemicals/wood_ash");
        ModTags.extra(LAMIAN_ALKALI, "#" + NS + ":chemicals/potassium_carbonate");
        // 枧水: the existing soda lye and potash lye (foods/08 §5)
        ModTags.extraFluid(KANSUI, "#" + NS + ":soda_lye");
        ModTags.extraFluid(KANSUI, "#" + NS + ":potash_lye");
        // foods/14 §7 #5, #6: group tags
        group("cake_base", "sponge_cake", "chiffon_cake");
        group("biscuits", "taosu", "butter_cookie", "soda_cracker");
    }

    private static void group(String group, String... products) {
        for (String product : products) {
            SharedTags.item(NS + ":foods/" + group, "#" + NS + ":foods/" + product);
        }
    }
}

package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.SemiFinished;
import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;
import com.tonywww.foodindustrial.core.registry.SharedTags;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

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
        dairyFrozenEggStages();
        dairyFrozenEggTags();
        meatAndFishStages();
        produceConfectioneryStages();
        produceConfectioneryTags();
        Intermediates.bootstrap();
        Cereals.bootstrap();
        Bakery.bootstrap();
        Dairy.bootstrap();
        FrozenDesserts.bootstrap();
        Eggs.bootstrap();
        Meat.bootstrap();
        Aquatic.bootstrap();
        Produce.bootstrap();
        SoyProducts.bootstrap();
        NutsAndSeaweed.bootstrap();
        Confectionery.bootstrap();
        beverageAlcoholStages();
        beverageAlcoholTags();
        Beverages.bootstrap();
        SpecialDiets.bootstrap();
        AlcoholicDrinks.bootstrap();
        OtherFoods.bootstrap();
        FoodTiers.bootstrap();
        FoodInfoPages.bootstrap();
        FoodIngredientSteps.bootstrap();
        RecipeGen.addSetCheck(FoodRecipes::undeclaredStages);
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
        // 09 油酸甘油三酯 is the stand-in for vegetable oil: this mod's own vegetable oils count as well, so S1030
        // (glycerolysis) works without other mods (2026-12-17 user, review 2026-12 §3.6 row 8). The same evening the
        // user had the mod's own triolein fluid dropped (nothing made it), so this tag is now written only here and
        // keeps importing the other mods' oils the material's own tag used to import (review 2026-12 §3.9).
        ModTags.extraFluid("triolein", "#" + NS + ":vegetable_oil");
        for (String common : new String[]{"forge", "c"}) {
            ModTags.extraFluid("triolein", "#" + common + ":triolein");
            ModTags.extraFluid("triolein", "#" + common + ":seed_oil");
        }
        // foods/08 §4.6 product groups, as items (packaged) and fluids (bulk)
        group("soy_sauce", "light_soy_sauce", "dark_soy_sauce", "premium_soy_sauce");
        group("vinegar", "rice_vinegar", "aged_vinegar", "apple_cider_vinegar", "white_vinegar");
        group("cooking_oil", "edible_oil", "peanut_oil", "sesame_oil");
        ModTags.extraFluid("foods/cooking_oil", "#" + NS + ":vegetable_oil");
        ModTags.extraFluid("foods/cooking_oil", NS + ":crude_peanut_oil");
        ModTags.extraFluid("foods/cooking_oil", NS + ":sesame_oil");
        // the T0 liquid oil: lard melted in the pot (2026-12-16 user, pending review; FatsAndOils)
        ModTags.extraFluid("foods/cooking_oil", NS + ":lard_melted");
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

    /** foods/15, foods/16: the stages batch 4 adds (blank, powder, granules, raw and frozen are earlier batches'). */
    private static void dairyFrozenEggStages() {
        String[][] stages = {
            {"curd", "凝乳", "Curd"}, {"hot_curd", "热凝乳", "Hot Curd"}, {"salted_curd", "盐渍凝乳", "Salted Curd"},
            {"curd_block", "凝乳块", "Curd Block"}, {"final_mix", "成料", "Finished Mix"}, {"raw_mix", "生料", "Raw Mix"},
            {"slice", "片", "Slice"}, {"curd_mass", "凝块", "Curd Mass"}, {"tablet", "片", "Tablet"},
            {"skinned_milk", "结皮奶", "Skinned Milk"}, {"soft", "软", "Soft"}, {"ice_cream_stick", "冰淇淋棒", "Ice Cream Stick"},
            {"dipped", "挂衣", "Coated"}, {"cooked_beans", "煮豆", "Cooked Beans"}, {"sweet_beans", "蜜豆", "Sweetened Beans"},
            {"steamed_leaves", "蒸青叶", "Steamed Leaves"}, {"tencha", "碾茶", "Tencha"}, {"soft_boiled", "溏心", "Soft-boiled"},
            {"fermented_leaves", "发酵叶", "Fermented Leaves"}, {"blanched", "已杀青", "Blanched"}};
        for (String[] stage : stages) {
            SemiFinished.stage(stage[0], stage[1], stage[2]);
        }
    }

    private static void dairyFrozenEggTags() {
        // foods/08 §4.6 groups; jam and chocolate are batch 6's products, the ice cream group is kept without a use
        group("cheese", "mozzarella", "cheddar_cheese");
        group("jam", "apple_jam", "berry_jam", "glow_berry_jam", "marmalade", "low_sugar_jam");
        group("chocolate", "dark_chocolate", "milk_chocolate", "white_chocolate");
        group("ice_cream", "vanilla_ice_cream", "chocolate_ice_cream", "mint_ice_cream", "berry_ice_cream", "matcha_ice_cream");
        // 鸭蛋或鸡蛋 (foods/16 §1.1): century, raw salted and wine-preserved eggs
        ModTags.extra(FoodSteps.POULTRY_EGGS, "#" + NS + ":materials/duck_egg");
        ModTags.extra(FoodSteps.POULTRY_EGGS, "#" + NS + ":materials/egg");
        // 木棍 (foods/16 §1.1): the vanilla stick; recipes name this mod's tags only
        ModTags.extra(FoodSteps.STICK, "minecraft:stick");
        ModTags.extraCommon(FoodSteps.STICK, "rods/wooden");
    }

    /** foods/17–19: shared names for processing stages, including the douchi used in canned fish. */
    private static void meatAndFishStages() {
        String[][] stages = {
            {"scraped", "刮净", "Scraped"}, {"salted", "腌坯", "Salted"}, {"brined", "卤坯", "Brined"},
            {"cured", "腌好", "Cured"}, {"curing_mix", "腌料", "Curing Mix"}, {"air_dried", "风干", "Air-dried"},
            {"meat_mix", "肉料", "Meat Mix"}, {"meat_paste", "肉糊", "Meat Paste"}, {"stuffed", "生肠", "Stuffed"},
            {"smoked", "熏肠", "Smoked"}, {"canned", "封罐", "Sealed Can"}, {"scalded", "烫皮", "Scalded"},
            {"glazed", "坯", "Glazed"}, {"cooked_chicken", "熟鸡", "Cooked Chicken"}, {"browned", "上色", "Browned"},
            {"braised", "焖", "Braised"}, {"raw_balls", "生丸", "Raw Balls"}, {"fried_balls", "炸丸", "Fried Balls"},
            {"meat_emulsion", "肉胶", "Meat Emulsion"}, {"skin_broth", "皮汤", "Skin Broth"}, {"cooked_meat", "熟肉", "Cooked Meat"},
            {"shredded", "肉丝", "Shredded Meat"}, {"fried_strips", "炸条", "Fried Strips"}, {"braised_strips", "卤条", "Braised Strips"},
            {"meat_sheet", "肉片", "Meat Sheet"}, {"fish_paste", "鱼浆", "Fish Paste"}, {"cooked_sheet", "熟片", "Cooked Sheet"},
            {"fish_cake", "鱼糕", "Fish Cake"}, {"ground_shrimp", "虾泥", "Ground Shrimp"}, {"mash", "酱醅", "Mash"},
            {"seasoned_fish", "调味坯", "Seasoned Fish"}, {"fried_fish", "炸鱼", "Fried Fish"},
            {"battered_fish", "挂糊鱼块", "Battered Fish"}, {"fried_pieces", "炸鱼块", "Fried Pieces"},
            {"gelatin_stock", "胶液", "Gelatin Stock"}, {"black_bean_koji", "豆曲", "Bean Koji"},
            {"salted_mash", "盐醅", "Salted Mash"}, {"wet_douchi", "湿豆豉", "Wet Douchi"}};
        for (String[] stage : stages) {
            SemiFinished.stage(stage[0], stage[1], stage[2]);
        }
    }

    /** foods/19, foods/20: the stages batch 6 adds (mix, bulk, sealed can, brined, seasoned, gel and wet cube are earlier batches'). */
    private static void produceConfectioneryStages() {
        String[][] stages = {
            {"peel_and_pulp", "果肉与皮丝", "Pulp and Peel"}, {"scalded_berries", "烫过的浆果", "Scalded Berries"},
            {"candied", "糖渍", "Candied"}, {"sugar_infused", "渗糖果片", "Sugar-infused Slices"}, {"debittered", "脱苦皮", "Debittered Peel"},
            {"sugar_infused_peel", "渗糖皮", "Sugar-infused Peel"}, {"desalted", "脱盐坯", "Desalted"}, {"dried_blank", "干坯", "Dried Blank"},
            {"cleaned", "净菜", "Trimmed Vegetables"}, {"salt_cured", "盐坯", "Salt-cured"}, {"pickled", "泡菜", "Pickled"},
            {"air_dried_head", "风干菜头", "Air-dried Stems"}, {"pressed", "榨坯", "Pressed"}, {"seasoned_mash", "料坯", "Spiced"},
            {"vinegar_cured", "醋坯", "Vinegar-cured"}, {"cooked_beet", "熟甜菜", "Cooked Beetroot"}, {"carrot_sticks", "胡萝卜条", "Carrot Sticks"},
            {"cooked_carrot", "熟胡萝卜", "Cooked Carrots"}, {"vegetable_pulp", "菜浆", "Vegetable Pulp"},
            {"vegetable_chunks", "菜块", "Vegetable Chunks"}, {"cooked_vegetables", "熟菜", "Cooked Vegetables"},
            {"vegetable_slices", "菜片", "Vegetable Slices"}, {"blanched_slices", "烫漂菜片", "Blanched Slices"},
            {"curd_flower", "豆腐花", "Curds"}, {"sealed_box", "封盒", "Sealed Pack"}, {"white_blank", "白坯", "Pressed Blank"},
            {"oven_dried", "烘坯", "Oven-dried"}, {"wet_film", "湿膜", "Wet Film"}, {"jarred", "装坛", "Jarred"},
            {"stinky_blank", "臭坯", "Brine-soaked"}, {"conditioned", "调质料", "Conditioned Mix"}, {"extruded", "挤出条", "Extrudate"},
            {"cooked_kelp", "熟海带", "Cooked Kelp"}, {"cubes", "坯块", "Cubes"}, {"moldy", "毛坯", "Mold-grown Cubes"},
            {"salt_soaked", "盐渍", "Salt-soaked"}, {"protein_curd", "蛋白沉淀", "Protein Precipitate"},
            {"jelly_cubes", "凉粉块", "Jelly Cubes"}, {"seasoned_sheet", "调味片", "Seasoned Sheets"},
            {"cooked_mushroom", "熟蘑菇", "Cooked Mushrooms"}, {"deastringed", "去涩核桃", "Blanched Walnuts"},
            {"sugar_coated", "糖衣核桃", "Sugar-coated Walnuts"}, {"peanut_paste", "花生浆", "Ground Peanuts"},
            {"finished_paste", "成酱", "Finished Paste"}, {"candy_mass", "糖膏", "Candy Syrup"},
            {"flavored_mass", "调味糖膏", "Flavoured Candy Syrup"}, {"tablet_mix", "压片料", "Tablet Mix"},
            {"lozenge_mix", "含片料", "Lozenge Mix"}, {"thick_gel", "浓胶液", "Thickened Gel"}, {"wet_candy", "湿糖坯", "Wet Candy"},
            {"oiled", "上油糖", "Oiled"}, {"sugar_rolled", "裹糖糖", "Sugar-rolled"}, {"syrup", "糖浆", "Syrup"},
            {"sugar_paste", "糖胶", "Aerated Syrup"}, {"candy_blank", "糖坯", "Candy Base"}, {"candy_slab", "糖板", "Candy Slab"},
            {"gum_mix", "胶料", "Gum Mix"}, {"gum_strips", "胶条", "Gum Strips"}, {"sugar_lump", "糖坨", "Sugar Lump"},
            {"sugar_threads", "糖丝", "Sugar Threads"}, {"carbonated", "含气糖块", "Carbonated Candy"}, {"cooled", "冷糖块", "Cooled Candy"}};
        for (String[] stage : stages) {
            SemiFinished.stage(stage[0], stage[1], stage[2]);
        }
    }

    /** foods/19, foods/20 (I52, names to review): the tofu group and the raw-material tags batch 6 adds. */
    private static void produceConfectioneryTags() {
        // foods/08 §4.6: brine and gypsum tofu (frozen tofu, dried tofu, fermented and stinky tofu)
        group("tofu", "brine_tofu", "gypsum_tofu");
        // foods/19 §1.1: vanilla pumpkin seeds and the common seed tags
        ModTags.extra("materials/pumpkin_seeds", "minecraft:pumpkin_seeds");
        ModTags.extraCommon("materials/pumpkin_seeds", "seeds/pumpkin");
        // foods/19 §6.6: 蘑菇（棕色或红色）; materials/mushroom is the brown one
        ModTags.extra("materials/red_mushroom", "minecraft:red_mushroom");
        ModTags.extra(FoodSteps.PICKLING_MUSHROOMS, "#" + NS + ":materials/mushroom");
        ModTags.extra(FoodSteps.PICKLING_MUSHROOMS, "#" + NS + ":materials/red_mushroom");
        // foods/19 §5.4 (2026-12-15 user): douhua is set with gypsum or plaster of Paris
        ModTags.extra(FoodSteps.GYPSUM_COAGULANTS, "#" + NS + ":chemicals/gypsum");
        ModTags.extra(FoodSteps.GYPSUM_COAGULANTS, "#" + NS + ":chemicals/plaster");
    }

    /**
     * foods/21, foods/22, foods/20 §3.6 (I53, names to review): the stages batch 7 adds (sealed, sealed can, bulk, mix, shaped,
     * dried flakes, wet flakes, dried blank and tempered chocolate are earlier batches').
     */
    private static void beverageAlcoholStages() {
        String[][] stages = {
            {"fruit_powder", "果粉", "Fruit Powder"}, {"cooked_pearls", "熟粉圆", "Cooked Pearls"}, {"rice_flakes", "米片", "Rice Flakes"},
            {"rice_flour", "米粉", "Rice Flour"}, {"whey_powder", "乳清粉", "Whey Powder"},
            {"bottle_fermenting", "瓶内发酵", "Bottle-fermenting"}, {"on_lees", "带酒脚", "On the Lees"},
            {"pasteurized", "杀菌后", "Pasteurized"}, {"cooked_blank", "熟坯", "Cooked Blank"}, {"hardened", "硬坯", "Hardened Blank"},
            {"raw_cubes", "生块", "Raw Cubes"}, {"candied_cubes", "糖渍块", "Candied Cubes"}, {"raw_slices", "生片", "Raw Slices"},
            {"scalded_slices", "烫片", "Scalded Slices"}, {"soaked_slices", "浸片", "Soaked Slices"}, {"fried_slices", "炸片", "Fried Slices"},
            {"cooked_grains", "熟粒", "Cooked Grains"}, {"conditioned_grains", "调湿粒", "Conditioned Grains"},
            {"conditioned_corn", "调湿玉米", "Conditioned Corn"}, {"plain_puffed", "素坯", "Unseasoned"},
            {"plain_cake", "素饼", "Unseasoned Cake"}, {"tea_blend", "拼配茶", "Tea Blend"}, {"acid_hide", "酸皮", "Acid-treated Hide"},
            {"wet_tube", "湿管", "Wet Tube"}, {"set_tube", "定形管", "Set Tube"}, {"hollow_shell", "空壳", "Hollow Shell"},
            {"filled", "灌心", "Filled Shell"}};
        for (String[] stage : stages) {
            SemiFinished.stage(stage[0], stage[1], stage[2]);
        }
    }

    /**
     * foods/21, foods/22 (I53, names to review): the liqueur group of the liqueur chocolate (2026-12-15 user), the fruit wines
     * the distillation takes (foods/08 §5), the juices of the fruit jelly, dry yeast as brewer's yeast and barley malt as malt
     * (2026-12-15 user).
     */
    private static void beverageAlcoholTags() {
        group("liqueur", "mint_liqueur", "herbal_liqueur");
        ModTags.extraFluid("foods/liqueur", NS + ":mint_liqueur");
        ModTags.extraFluid("foods/liqueur", NS + ":herbal_liqueur");
        for (String wine : new String[]{"fruit_wine", "apple_wine", "berry_wine"}) {
            ModTags.extraFluid("fruit_wines", NS + ":" + wine);
        }
        for (String juice : new String[]{"raw_berry_juice", "raw_citrus_juice", "raw_apple_juice"}) {
            ModTags.extraFluid(OtherFoods.JELLY_JUICES, NS + ":" + juice);
        }
        ModTags.extra("cultures/yeast", NS + ":dry_yeast");
        ModTags.extra("enzymes/malt", "#" + NS + ":enzymes/barley_malt");
    }

    /** Every semi-finished stage the product lines make or use has a name (foods/08 §3; I52 check). */
    private static List<String> undeclaredStages(Map<String, ProcessRecipe> recipes) {
        Set<String> keys = new TreeSet<>();
        recipes.values().forEach(recipe -> {
            for (ProcessInput input : recipe.inputs()) {
                if (input instanceof ProcessInput.ItemInput item && item.isSemi()) {
                    keys.add(item.semi());
                }
            }
            for (ProcessOutput output : recipe.outputs()) {
                if (output.isSemi()) {
                    keys.add(output.semi());
                }
            }
        });
        for (Workbench.Written step : Workbench.written()) {
            step.needs().forEach(need -> need.stream().filter(ref -> ref.startsWith("semi:")).forEach(ref -> keys.add(ref.substring(5))));
            step.makes().stream().filter(ref -> ref.startsWith("semi:")).forEach(ref -> keys.add(ref.substring(5)));
        }
        List<String> problems = new ArrayList<>();
        for (String key : keys) {
            int bar = key.indexOf('|');
            if (bar <= 0 || !SemiFinished.stages().containsKey(key.substring(bar + 1))) {
                problems.add("semi-finished " + key + " has no declared stage name (SemiFinished.stage)");
            }
        }
        return problems;
    }

    private static void group(String group, String... products) {
        for (String product : products) {
            SharedTags.item(NS + ":foods/" + group, "#" + NS + ":foods/" + product);
        }
    }
}

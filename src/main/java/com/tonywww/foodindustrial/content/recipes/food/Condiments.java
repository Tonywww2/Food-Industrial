package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.COOKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FUMIGATING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PRESSING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SOLID_FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.STERILIZING;

/**
 * Condiments (GB 2760 E 12 调味品; foods.json {@code condiments}): foods/10 §2–6 – salts, soy sauces and vinegars, pastes,
 * the compound seasonings (with the huangjiu the cooking wine takes, brought forward from foods/22 §2.2) and the spice
 * blends and flavoured oils.
 */
public final class Condiments extends FoodSteps {
    private Condiments(RecipeGen.Output out) {
        super(out, "food/condiments");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Condiments(out).generate());
    }

    private void generate() {
        workbench(bench);
        salts();
        soySauceAndVinegar();
        pastes();
        compound();
        spices();
    }

    /** foods/10 §2. */
    private void salts() {
        r(MIXING).in(SALT, 8).in("chemicals/potassium_iodate", 1).out("iodized_salt", 8).mode("blending")
            .quality("food", "state").add("iodized_salt");
        r(MIXING).in(SALT, 6).in("chemicals/potassium_chloride", 2).out("low_sodium_salt", 8).mode("blending")
            .quality("food", "state").add("low_sodium_salt");
        r(DRYING).in(SALT, 4).out("sea_salt", 4).tier(0).add("sea_salt");
    }

    /** foods/10 §3. */
    private void soySauceAndVinegar() {
        // light soy sauce (§3.1): koji in brine, sealed (the soybean paste ferments open); the mash pressed (R02; M02 takes a
        // fluid from I47.5), pasteurized
        r(FERMENTING).in("materials/soy_koji", 4).in(SALT, 2).fin("water", 2 * B).fout("light_soy_sauce_moromi", 2 * B).airtight()
            .tier(0).add("light_soy_sauce_moromi");
        r(PRESSING).fin("light_soy_sauce_moromi", 2 * B).fout("light_soy_sauce_raw", 1500).add("light_soy_sauce_raw");
        r(STERILIZING).fin("light_soy_sauce_raw", 1500).fout("light_soy_sauce", 1500).mode("pasteurizing").temp("heated").manual(STIRS)
            .tier(0).add("light_soy_sauce");
        bottle("light_soy_sauce", "light_soy_sauce");
        // dark soy sauce (§3.2): colour and preservative in, aged in the sun
        r(MIXING).fin("light_soy_sauce", B).fout("dark_soy_sauce_base", B).mode("blending").quality("food", "color", "preservation")
            .add("dark_soy_sauce_base");
        r(CURING).fin("dark_soy_sauce_base", B).fout("dark_soy_sauce", B).mode("aging").tier(0).add("dark_soy_sauce");
        bottle("dark_soy_sauce", "dark_soy_sauce");
        // premium soy sauce (§3.3, §9): light soy sauce with high-fructose syrup, flavour enhancers on the taste item
        r(MIXING).fin("light_soy_sauce", 750).fin("high_fructose_syrup", BOTTLE).fout("premium_soy_sauce", B).mode("blending")
            .quality("food", "taste", "preservation").add("premium_soy_sauce");
        bottle("premium_soy_sauce", "premium_soy_sauce");
        // rice vinegar (§3.4): sealed alcoholic fermentation on rice mould and brewer's yeast (two culture slots from I47.5), then
        // open acetic fermentation, pasteurized with the filtering merged in. Brewer's yeast comes only from the culture bench
        // (T4), so the rice mould alone still makes the wine mash (I47), until I44 gives the yeast an earlier source
        r(FERMENTING).in("materials/steamed_rice", 4).fin("water", 2 * B).cat("cultures/rhizopus", CULTURE_RUNS)
            .cat("cultures/yeast", CULTURE_RUNS).fout("rice_vinegar_wine_mash", 2 * B).airtight().tier(0).add("rice_vinegar_wine_mash");
        r(FERMENTING).in("materials/steamed_rice", 4).fin("water", 2 * B).cat("cultures/rhizopus", CULTURE_RUNS)
            .fout("rice_vinegar_wine_mash", 2 * B).airtight().tier(0).add("rice_vinegar_wine_mash_by_rhizopus");
        r(FERMENTING).fin("rice_vinegar_wine_mash", 2 * B).cat("cultures/acetobacter", CULTURE_RUNS).fout("rice_vinegar_acetic_mash", 2 * B)
            .air().tier(0).add("rice_vinegar_acetic_mash");
        r(STERILIZING).fin("rice_vinegar_acetic_mash", 2 * B).fout("rice_vinegar", 1500).mode("pasteurizing").temp("heated").manual(STIRS)
            .tier(0).add("rice_vinegar");
        bottle("rice_vinegar", "rice_vinegar");
        // aged vinegar (§3.5, five steps): solid alcoholic and acetic fermentation, half the grains smoked, leached together; the
        // alcoholic fermentation is the baijiu mash, shared with baijiu (I53, 2026-12-15 user; Intermediates)
        r(SOLID_FERMENTING).in("materials/baijiu_mash", 4).in("materials/wheat_bran", 4).cat("cultures/acetobacter", CULTURE_RUNS)
            .sout("aged_vinegar|vinegar_grains", 4).add("aged_vinegar_vinegar_grains");
        r(FUMIGATING).semi("aged_vinegar|vinegar_grains", 2).sout("aged_vinegar|smoked_grains", 2).temp("heated").add("aged_vinegar_smoked_grains");
        r(EXTRACTING).semi("aged_vinegar|vinegar_grains", 2).semi("aged_vinegar|smoked_grains", 2).fin("water", B).fout("aged_vinegar", B)
            .tier(0).add("aged_vinegar");
        bottle("aged_vinegar", "aged_vinegar");
        // apple cider vinegar (§3.6): the apple juice fermented to cider (batch 7's bulk cider), then to vinegar
        r(FERMENTING).fin("raw_apple_juice", B).cat("cultures/yeast", CULTURE_RUNS).fout("apple_wine", B).airtight().tier(0)
            .add("apple_wine");
        // and on its own wild yeasts in a sealed crock, slower, as the fruit wines of the T0 chains (I12)
        r(FERMENTING).fin("raw_apple_juice", B).fout("apple_wine", B).airtight().time(48000).tier(0).add("apple_wine_wild");
        r(FERMENTING).fin("apple_wine", B).cat("cultures/acetobacter", CULTURE_RUNS).fout("apple_cider_vinegar", B).air().tier(0)
            .add("apple_cider_vinegar");
        bottle("apple_cider_vinegar", "apple_cider_vinegar");
        // white vinegar (§3.7): food-grade acetic acid let down
        r(MIXING).fin("acetic_acid", B).fout("white_vinegar", B).mode("blending").quality("food").add("white_vinegar");
        bottle("white_vinegar", "white_vinegar");
    }

    /** foods/10 §4. */
    private void pastes() {
        // doubanjiang (§4.1): bean koji, brine-fermented to the sweet mash, aged in the sun with salted chili
        r(SOLID_FERMENTING).in("materials/broad_bean", 4).in("materials/wheat_flour", 1).cat("cultures/aspergillus_oryzae", CULTURE_RUNS)
            .sout("doubanjiang|bean_koji", 4).add("doubanjiang_bean_koji");
        r(FERMENTING).semi("doubanjiang|bean_koji", 4).in(SALT, 2).fin("water", B).fout("doubanjiang_sweet_mash", B).tier(0)
            .add("doubanjiang_sweet_mash");
        r(CURING).fin("doubanjiang_sweet_mash", B).in("materials/chili", 4).in(SALT, 1).fout("doubanjiang", B).mode("aging").tier(0)
            .add("doubanjiang");
        bottle("doubanjiang", "doubanjiang", GLASS_JAR);
        // sweet bean sauce (§4.2): flour steamed to cakes, koji grown on them, brine-fermented
        r(COOKING).in("materials/wheat_flour", 4).fin("water", BOTTLE).sout("sweet_bean_sauce|dough_cake", 4).mode("steaming").temp("heated")
            .manual(STIRS).tier(0).add("sweet_bean_sauce_dough_cake");
        r(SOLID_FERMENTING).semi("sweet_bean_sauce|dough_cake", 4).cat("cultures/aspergillus_oryzae", CULTURE_RUNS)
            .sout("sweet_bean_sauce|koji_cake", 4).add("sweet_bean_sauce_koji_cake");
        r(FERMENTING).semi("sweet_bean_sauce|koji_cake", 4).in(SALT, 1).fin("water", B).fout("sweet_bean_sauce", B).tier(0)
            .add("sweet_bean_sauce");
        bottle("sweet_bean_sauce", "sweet_bean_sauce", GLASS_JAR);
        // soybean paste (§4.3): the soy koji in less brine, fermented open (the soy sauce ferments sealed)
        r(FERMENTING).in("materials/soy_koji", 4).in(SALT, 2).fin("water", 500).fout("soybean_paste", B).air().tier(0)
            .add("soybean_paste");
        bottle("soybean_paste", "soybean_paste", GLASS_JAR);
    }

    /** foods/10 §5. */
    private void compound() {
        // ketchup (§5.1)
        r(GRINDING).in("materials/tomato", 8).fout("ketchup_puree", B).mode("wet_grinding").add("ketchup_puree");
        r(BOILING).fin("ketchup_puree", B).fout("ketchup_concentrate", 500).temp("heated").manual(STIRS).tier(0).add("ketchup_concentrate");
        r(MIXING).fin("ketchup_concentrate", 500).in("chemicals/sucrose", 1).fin("foods/vinegar", BOTTLE).in(SALT, 1)
            .fout("ketchup", 750).mode("blending").quality("food", "taste", "state", "preservation").add("ketchup");
        bottle("ketchup", "ketchup");
        // salad dressing (§5.2): whipped with the emulsifying merged in
        r(MIXING).fin(COOKING_OIL, 500).in("materials/egg_yolk", 2).fin("foods/vinegar", BOTTLE).in("chemicals/sucrose", 1)
            .in("chemicals/starch", 1).fin("water", BOTTLE).fout("salad_dressing", B).mode("whipping")
            .quality("food", "taste", "state", "preservation").add("salad_dressing");
        bottle("salad_dressing", "salad_dressing", GLASS_JAR);
        // mayonnaise (§5.3)
        r(MIXING).fin(COOKING_OIL, 750).in("materials/egg_yolk", 2).fin("foods/vinegar", 50).in(SALT, 1)
            .fout("mayonnaise", B).mode("whipping").quality("food", "taste", "preservation").add("mayonnaise");
        bottle("mayonnaise", "mayonnaise", GLASS_JAR);
        // mustard (§5.4)
        r(GRINDING).in("mustard_seeds", 4).sout("mustard|mustard_powder", 4).manual(GRIND).tier(0).add("mustard_powder");
        r(MIXING).semi("mustard|mustard_powder", 4).fin("water", 500).fin("foods/vinegar", BOTTLE).in(SALT, 1).fout("mustard", B)
            .mode("blending").quality("food", "color", "taste").add("mustard");
        bottle("mustard", "mustard", GLASS_JAR);
        // chili sauce (§5.5)
        r(CURING).in("materials/chili", 8).in(SALT, 1).sout("chili_sauce|chili_mash", 4).mode("marinating").tier(0)
            .add("chili_sauce_mash");
        r(BOILING).semi("chili_sauce|chili_mash", 4).fin("water", BOTTLE).fout("chili_sauce_base", B).temp("heated").manual(STIRS).tier(0)
            .add("chili_sauce_base");
        r(MIXING).fin("chili_sauce_base", B).fout("chili_sauce", B).mode("blending").quality("food", "preservation").add("chili_sauce");
        bottle("chili_sauce", "chili_sauce", GLASS_JAR);
        // oyster sauce (§5.6; oysters have no source yet, foods/08 §6)
        r(BOILING).in("materials/oyster", 4).fin("water", B).fout("oyster_sauce_extract", 500).temp("heated").manual(STIRS).tier(0)
            .add("oyster_sauce_extract");
        r(MIXING).fin("oyster_sauce_extract", 500).in("chemicals/sucrose", 1).in(SALT, 1).in("chemicals/starch", 1)
            .fout("oyster_sauce_base", B).mode("blending").quality("food", "color", "taste:flavor_enhancer," + SAVORY).add("oyster_sauce_base");
        r(BOILING).fin("oyster_sauce_base", B).fout("oyster_sauce", B).temp("heated").manual(STIRS).tier(0).add("oyster_sauce");
        bottle("oyster_sauce", "oyster_sauce");
        // chicken bouillon powder (§5.7)
        r(MIXING).in("chemicals/monosodium_glutamate", 4).in(SALT, 2).fin("meat_stock", BOTTLE).in("chemicals/starch", 1)
            .sout("chicken_bouillon_powder|wet_mix", 4).mode("blending").quality("food", "taste:flavor_enhancer," + SAVORY)
            .add("chicken_bouillon_powder_wet_mix");
        r(FORMING).semi("chicken_bouillon_powder|wet_mix", 4).cat(GRANULATING_SCREEN, 64).sout("chicken_bouillon_powder|wet_granules", 4)
            .mode("molding").add("chicken_bouillon_powder_wet_granules");
        r(DRYING).semi("chicken_bouillon_powder|wet_granules", 1).sout("chicken_bouillon_powder|granules", 1).tier(0)
            .add("chicken_bouillon_powder_granules");
        jar("chicken_bouillon_powder", "chicken_bouillon_powder|granules", PAPER_BAG);
        // stock cube (§5.8)
        r(BOILING).fin("meat_stock", B).sout("stock_cube|paste", 2).temp("heated").manual(STIRS).tier(0).add("stock_cube_paste");
        r(MIXING).semi("stock_cube|paste", 2).in(SALT, 2).in("cooking_fats", 1).sout("stock_cube|mix", 4).mode("blending")
            .quality("food", "color", "taste:flavor_enhancer," + SAVORY).add("stock_cube_mix");
        r(FORMING).semi("stock_cube|mix", 1).cat(TABLET_DIE, 64).out("stock_cube", 1).mode("molding").add("stock_cube");
        // kombu dashi (§5.9): cold steeping
        r(EXTRACTING).in("materials/dried_kelp", 1).fin("water", B).fout("kombu_dashi", B).tier(0).add("kombu_dashi");
        bottle("kombu_dashi", "kombu_dashi");
        // master stock (§5.10)
        r(MIXING).fin("foods/soy_sauce", BOTTLE).in("chemicals/sucrose", 1).in("materials/star_anise", 1).in("materials/cinnamon", 1)
            .fin("water", 750).fout("master_stock_raw", B).mode("blending").quality("food", "color").add("master_stock_raw");
        r(BOILING).fin("master_stock_raw", B).fout("master_stock", B).temp("heated").manual(STIRS).tier(0).add("master_stock");
        bottle("master_stock", "master_stock");
        // huangjiu (foods/22 §2.2, brought forward for the cooking wine: foods/23 §6, 2026-11-25 user): wheat qu cultured like
        // the daqu; steamed glutinous rice, wheat qu and water fermented sealed on brewer's yeast; pressed, the raw wine
        // blended into the bulk huangjiu, bottled and pasteurized in the bottle (煎酒)
        r(SOLID_FERMENTING).in("materials/wheat", 4).fin("water", BOTTLE).out("wheat_qu", 4).add("wheat_qu");
        r(FERMENTING).in("materials/steamed_glutinous_rice", 4).in("materials/wheat_qu", 1).fin("water", B).cat("cultures/yeast", CULTURE_RUNS)
            .fout("huangjiu_mash", B).airtight().tier(0).add("huangjiu_mash");
        r(SEPARATING).fin("huangjiu_mash", B).fout("huangjiu_raw", 750).out("vinasse", 1).add("huangjiu_pressing");
        // the ingredient step for the card's quality (I53, 2026-12-15 user), before bottling and the cooking wine
        r(MIXING).fin("huangjiu_raw", B).fout("huangjiu", B).mode("blending").quality("food", "taste", "preservation")
            .add("huangjiu_mix");
        r(PACKAGING).fin("huangjiu", BOTTLE).in(GLASS_BOTTLE, 1).sout("huangjiu|sealed", 1).add("huangjiu_sealed");
        r(STERILIZING).semi("huangjiu|sealed", 1).out("huangjiu", 1).mode("pasteurizing").temp("heated").add("huangjiu");
        // cooking wine (§5.11): on the bulk huangjiu above
        r(MIXING).fin("huangjiu", 750).in(SALT, 1).fin("ginger_juice", BOTTLE).fout("cooking_wine", B).mode("blending")
            .quality("food").add("cooking_wine");
        bottle("cooking_wine", "cooking_wine");
        // hotpot base (§5.12): stir-fried in tallow over an open flame (R05; the iron pot and M03 take four solids from I47.5)
        r(BOILING).in("foods/tallow", 4).fin("doubanjiang", BOTTLE).in("materials/dried_chili", 2).in("materials/sichuan_pepper", 1)
            .fout("hotpot_base_melt", B).temp("heated").method("open_flame").manual(STIRS).tier(0).add("hotpot_base_melt");
        r(CHILLING).fin("hotpot_base_melt", BOTTLE).out("hotpot_base", 1).mode("chilling").temp("cooling").tier(0).add("hotpot_base");
        // curry roux (§5.13)
        r(BOILING).in("cooking_fats", 2).in("materials/wheat_flour", 2).sout("curry_roux|roux", 4).temp("heated").method("open_flame")
            .manual(STIRS).tier(0).add("curry_roux_roux");
        r(MIXING).semi("curry_roux|roux", 4).in("materials/dried_turmeric", 1).in("materials/coriander_seed", 1).in("materials/cumin_seed", 1)
            .in(SALT, 1).sout("curry_roux|mix", 4).mode("blending").quality("food", "state", "taste").add("curry_roux_mix");
        r(CHILLING).semi("curry_roux|mix", 1).out("curry_roux", 1).mode("chilling").temp("cooling").tier(0).add("curry_roux");
    }

    /** foods/10 §6; the two thirteen-spice blends take seven and eight solids, which the ingredient-step devices hold from I47.5. */
    private void spices() {
        r(MIXING).in("materials/sichuan_pepper", 1).in("materials/star_anise", 1).in("materials/cinnamon", 1).in("materials/clove_bud", 1)
            .in("materials/fennel_seed", 1).out("five_spice_powder", 5).mode("blending").add("five_spice_powder");
        r(MIXING).in("materials/star_anise", 1).in("materials/fennel_seed", 1).in("materials/sichuan_pepper", 1)
            .in("materials/galangal_root", 1).in("materials/citrus_peel", 1).in("materials/black_pepper", 1).in("materials/nutmeg", 1)
            .sout("thirteen_spice|spice_blend_a", 1).mode("blending").add("thirteen_spice_blend_a");
        r(MIXING).semi("thirteen_spice|spice_blend_a", 1).in("materials/cinnamon", 1).in("materials/ginger", 1)
            .in("materials/hawthorn_fruit", 1).in("materials/licorice_root", 1).in("materials/amomum", 1).in("materials/clove_bud", 1)
            .in("materials/angelica_dahurica_root", 1).out("thirteen_spice", 8).mode("blending").add("thirteen_spice");
        r(BOILING).fin("foods/cooking_oil", B).in("materials/dried_chili", 2).fout("chili_oil", B).temp("heated").method("open_flame")
            .manual(STIRS).tier(0).add("chili_oil");
        bottle("chili_oil", "chili_oil");
        r(EXTRACTING).fin("foods/cooking_oil", B).in("materials/sichuan_pepper", 2).fout("sichuan_pepper_oil", B).temp("heated")
            .manual(STIRS).tier(0).add("sichuan_pepper_oil");
        bottle("sichuan_pepper_oil", "sichuan_pepper_oil");
    }

    // ---- the crafting table (T0 of R19, R20, R29) ----

    private static void workbench(Workbench w) {
        w.of(MIXING).in(SALT, 8).in("chemicals/potassium_iodate", 1).out("iodized_salt", 8).quality("food", "state")
            .add("iodized_salt");
        w.of(MIXING).in(SALT, 6).in("chemicals/potassium_chloride", 2).out("low_sodium_salt", 8).quality("food", "state")
            .add("low_sodium_salt");
        w.of(FORMING).semi("chicken_bouillon_powder|wet_mix", 4).tool(GRANULATING_SCREEN).sout("chicken_bouillon_powder|wet_granules", 4)
            .add("chicken_bouillon_powder_wet_granules");
        w.of(MIXING).semi("stock_cube|paste", 2).in(SALT, 2).in("cooking_fats", 1).sout("stock_cube|mix", 4)
            .quality("food", "color", "taste:flavor_enhancer," + SAVORY).add("stock_cube_mix");
        w.of(FORMING).semi("stock_cube|mix", 1).tool(TABLET_DIE).out("stock_cube", 1).add("stock_cube");
        w.of(MIXING).semi("curry_roux|roux", 4).in("materials/dried_turmeric", 1).in("materials/coriander_seed", 1)
            .in("materials/cumin_seed", 1).in(SALT, 1).sout("curry_roux|mix", 4).quality("food", "state", "taste").add("curry_roux_mix");
        w.of(MIXING).in("materials/sichuan_pepper", 1).in("materials/star_anise", 1).in("materials/cinnamon", 1).in("materials/clove_bud", 1)
            .in("materials/fennel_seed", 1).out("five_spice_powder", 5).add("five_spice_powder");
        // thirteen-spice (foods/10 §6.2, §8 #3): fourteen spices in two blends; dried ginger stands in as ginger
        w.of(MIXING).in("materials/star_anise", 1).in("materials/fennel_seed", 1).in("materials/sichuan_pepper", 1)
            .in("materials/galangal_root", 1).in("materials/citrus_peel", 1).in("materials/black_pepper", 1).in("materials/nutmeg", 1)
            .sout("thirteen_spice|spice_blend_a", 1).add("thirteen_spice_blend_a");
        w.of(MIXING).semi("thirteen_spice|spice_blend_a", 1).in("materials/cinnamon", 1).in("materials/ginger", 1)
            .in("materials/hawthorn_fruit", 1).in("materials/licorice_root", 1).in("materials/amomum", 1).in("materials/clove_bud", 1)
            .in("materials/angelica_dahurica_root", 1).out("thirteen_spice", 8).add("thirteen_spice");
        // R29 by hand: a bucket of the bulk fluid fills four bottles or jars; a solid stage one container
        String[][] liquids = {
            {"light_soy_sauce", "light_soy_sauce"}, {"dark_soy_sauce", "dark_soy_sauce"},
            {"premium_soy_sauce", "premium_soy_sauce"}, {"rice_vinegar", "rice_vinegar"}, {"aged_vinegar", "aged_vinegar"},
            {"apple_cider_vinegar", "apple_cider_vinegar"}, {"white_vinegar", "white_vinegar"}, {"ketchup", "ketchup"},
            {"oyster_sauce", "oyster_sauce"}, {"kombu_dashi", "kombu_dashi"}, {"master_stock", "master_stock"},
            {"cooking_wine", "cooking_wine"}, {"chili_oil", "chili_oil"}, {"sichuan_pepper_oil", "sichuan_pepper_oil"}};
        for (String[] liquid : liquids) {
            w.of(PACKAGING).in(NS + ":" + liquid[1] + "_bucket", 1).in(GLASS_BOTTLE, 4).out(liquid[0], 4).add(liquid[0] + "_packaging");
        }
        for (String paste : new String[]{"doubanjiang", "sweet_bean_sauce", "soybean_paste", "salad_dressing", "mayonnaise", "mustard",
            "chili_sauce"}) {
            w.of(PACKAGING).in(NS + ":" + paste + "_bucket", 1).in(GLASS_JAR, 4).out(paste, 4).add(paste + "_packaging");
        }
        w.of(PACKAGING).semi("chicken_bouillon_powder|granules", 1).in(PAPER_BAG, 1).out("chicken_bouillon_powder", 1)
            .add("chicken_bouillon_powder_packaging");
    }
}

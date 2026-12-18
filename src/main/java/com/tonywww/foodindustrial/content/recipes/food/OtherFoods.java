package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.ContentRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.COOKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;

/**
 * Other foods (foods/22 §3): jellies and desserts, snacks, the flavoured tea bag, collagen casing and dry yeast. Jellies are
 * items only, filled at {@link #BOTTLE} mB of their gel (2026-12-15 user); agar and carrageenan set without cold, gelatin and the
 * custard in the cold (R28). Optional inputs that are additives of the quality column go on the quality items, the others are
 * left out (2026-12-15 user). The bagged snacks, popping boba and dry yeast end in a bagging step, four of the bulk to a bag as
 * I52's chips (2026-12-15 user: the cards' forms; the plastic bag makes the snacks T3).
 */
final class OtherFoods extends FoodSteps {
    /** 果汁换柑橘原汁、苹果原汁的按同一配方 (foods/22 §3.1, 2026-12-15 user: a fluid tag; name to review). */
    static final String JELLY_JUICES = "jelly_juices";
    private static final String CITRIC = "chemicals/citric_acid";
    private static final String SORBATE = "preservation:potassium_sorbate";

    private OtherFoods(RecipeGen.Output out) {
        super(out, "food/other");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new OtherFoods(out).generate());
    }

    private void generate() {
        jellies();
        desserts();
        chips();
        puffedSnacks();
        teaBag();
        casingAndYeast();
        logMachineOnly();
    }

    /** R28 setting without a temperature (agar, carrageenan): any R28 device, the crock anywhere (machines/05 §1.1). */
    private ContentRecipe set() {
        return r(CHILLING).mode("chilling").tier(0);
    }

    /** A jelly's gel filled into a glass jar ({@code product|canned}), a bucket into four on the crafting table. */
    private void fillJar(String product, String gel) {
        r(PACKAGING).fin(gel, BOTTLE).in(GLASS_JAR, 1).sout(product + "|" + CANNED, 1).add(product + "_canned");
        bench.of(PACKAGING).in(NS + ":" + gel + "_bucket", 1).in(GLASS_JAR, 4).sout(product + "|" + CANNED, 4).add(product + "_canned");
    }

    /** foods/22 §3.1–3.3: blended, the gel dissolved by boiling, jarred, pasteurized and set; gelatin is not boiled. */
    private void jellies() {
        jelly("fruit_jelly", blendFluid().fin(WATER, 750).fin(JELLY_JUICES, BOTTLE).in(SUGAR, 2).in("chemicals/carrageenan", 1).in(CITRIC, 1),
            "taste", "color", SORBATE);
        jelly("agar_jelly_dessert", blendFluid().fin("agar_broth", B).in(SUGAR, 2), "taste", "color", "preservation");
        // 3.3 gelatin jelly: the optional citric acid left out; chilled in the jar (R28 in the cold)
        blendFluid().fin(WATER, 750).fin("raw_citrus_juice", BOTTLE).in(SUGAR, 2).in("chemicals/gelatin", 1).fout("gelatin_jelly_mix", B)
            .quality("food", "taste", "color", "preservation").add("gelatin_jelly_mix");
        fillJar("gelatin_jelly", "gelatin_jelly_mix");
        chill().semi("gelatin_jelly|" + CANNED, 1).out("gelatin_jelly", 1).add("gelatin_jelly");
    }

    private void jelly(String product, ContentRecipe mix, String... quality) {
        mix.fout(product + "_mix", B).quality("food", quality).add(product + "_mix");
        simmer().fin(product + "_mix", B).fout(product + "_sol", B).add(product + "_sol");
        fillJar(product, product + "_sol");
        pasteurize().semi(product + "|" + CANNED, 1).sout(product + "|pasteurized", 1).add(product + "_pasteurized");
        set().semi(product + "|pasteurized", 1).out(product, 1).add(product);
    }

    /** foods/22 §3.4–3.8. */
    private void desserts() {
        // 3.4 almond tofu: apricot kernels wet-ground (the residue off), set with agar broth, not chilled
        r(GRINDING).mode("wet_grinding").in("materials/apricot_kernel", 4).fin(WATER, B).fout("almond_slurry", B).out(RESIDUE, 1)
            .add("almond_slurry");
        blendFluid().fin("almond_slurry", 750).fin("agar_broth", BOTTLE).in(SUGAR, 1).fout("almond_tofu_mix", B)
            .quality("food", "taste", "preservation").add("almond_tofu_mix");
        simmer().fin("almond_tofu_mix", B).fout("almond_tofu_sol", B).add("almond_tofu_sol");
        fillJar("almond_tofu", "almond_tofu_sol");
        set().semi("almond_tofu|" + CANNED, 1).out("almond_tofu", 1).add("almond_tofu");
        // 3.5 caramel custard: the existing caramel syrup under the egg custard mix (2026-12-15 user), steamed, chilled; a jar takes
        // a fifth of caramel syrup and four fifths of custard, as the card's 25 + 100 mB, at 250 mB
        r(PACKAGING).fin("caramel_syrup", 50).fin("egg_custard_mix", 200).in(GLASS_JAR, 1).sout("caramel_custard|blank", 1)
            .add("caramel_custard_blank");
        steam().semi("caramel_custard|blank", 1).sout("caramel_custard|cooked_blank", 1).add("caramel_custard_cooked");
        chill().semi("caramel_custard|cooked_blank", 1).out("caramel_custard", 1).add("caramel_custard");
        // 3.6 herbal jelly: herbs boiled, strained (the residue off), thickened with starch (the optional honey left out), canned,
        // retorted (low acid, T2)
        simmer().in("materials/herbs", 3).fin(WATER, B).fout("guilinggao_broth", B).add("guilinggao_broth");
        r(SEPARATING).fin("guilinggao_broth", B).fout("herbal_jelly_clear", 950).out(RESIDUE, 1).add("herbal_jelly_clear");
        blendFluid().fin("herbal_jelly_clear", B).in(STARCH, 1).in(SUGAR, 1).fout("herbal_jelly_mix", B)
            .quality("food", "taste", "preservation").add("herbal_jelly_mix");
        simmer().fin("herbal_jelly_mix", B).fout("herbal_jelly_paste", B).add("herbal_jelly_paste");
        r(PACKAGING).fin("herbal_jelly_paste", BOTTLE).in(TIN_CAN, 1).sout("herbal_jelly|" + CANNED, 1).add("herbal_jelly_canned");
        bench.of(PACKAGING).in(NS + ":herbal_jelly_paste_bucket", 1).in(TIN_CAN, 4).sout("herbal_jelly|" + CANNED, 4)
            .add("herbal_jelly_canned");
        retort("herbal_jelly");
        // 3.7 popping boba: berry juice with alginate dropped into calcium chloride (a catalyst, used 16 times as the citric acid
        // of invert syrup)
        blendFluid().fin("raw_berry_juice", 750).in(SUGAR, 1).in("chemicals/sodium_alginate", 1).fout("popping_boba_mix", B)
            .quality("food", "taste", "color").add("popping_boba_mix");
        r(REACTING).mode("coagulating").fin("popping_boba_mix", B).cat("chemicals/calcium_chloride", ENZYME_RUNS).sout("popping_boba|bulk", 4)
            .manual(STIRS).tier(0).add("popping_boba_bulk");
        pack("popping_boba", "popping_boba|bulk", 4, PLASTIC_BAG);
        // 3.8 nata de coco: coconut water fermented open on acetic bacteria into the pellicle, cut, candied, jarred, pasteurized
        r(SEPARATING).in("materials/coconut", 4).fout("coconut_water", B).add("coconut_water");
        r(FERMENTING).fin("coconut_water", B).in(SUGAR, 1).in("chemicals/ammonium_sulfate", 1).fin("acetic_acid", 100)
            .cat("cultures/acetobacter", CULTURE_RUNS).out("nata_pellicle", 4).air().tier(0).add("nata_pellicle");
        step(CUTTING, "slicing").in("materials/nata_pellicle", 1).tool(KNIFE).sout("nata_de_coco|raw_cubes", 4).add("nata_de_coco_raw_cubes");
        simmer().semi("nata_de_coco|raw_cubes", 4).in(SUGAR, 1).fin(WATER, BOTTLE).sout("nata_de_coco|candied_cubes", 4)
            .add("nata_de_coco_candied");
        step(PACKAGING, null).semi("nata_de_coco|candied_cubes", 1).in(GLASS_JAR, 1).sout("nata_de_coco|" + CANNED, 1)
            .add("nata_de_coco_canned");
        pasteurize().semi("nata_de_coco|" + CANNED, 1).out("nata_de_coco", 1).add("nata_de_coco");
    }

    /** foods/22 §3.9–3.10: sliced and fried snacks (250 mB of oil, the cards' amount). */
    private void chips() {
        // 3.9 potato chips: sliced, blanched, soaked (the optional calcium chloride left out), dried, fried, seasoned
        step(CUTTING, "slicing").in("materials/potato", 1).tool(KNIFE).sout("potato_chips|raw_slices", 4).add("potato_chips_raw_slices");
        boil().semi("potato_chips|raw_slices", 4).fin(WATER, BOTTLE).sout("potato_chips|scalded_slices", 4).add("potato_chips_scalded");
        r(EXTRACTING).semi("potato_chips|scalded_slices", 4).fin(WATER, BOTTLE).sout("potato_chips|soaked_slices", 4).tier(0)
            .add("potato_chips_soaked");
        dry().semi("potato_chips|soaked_slices", 4).sout("potato_chips|dry_flakes", 4).add("potato_chips_dried");
        fry().semi("potato_chips|dry_flakes", 4).fin(COOKING_OIL, BOTTLE).sout("potato_chips|fried_slices", 4).add("potato_chips_fried");
        step(MIXING, "blending").semi("potato_chips|fried_slices", 4).in(SALT, 1).sout("potato_chips|bulk", 4)
            .quality("taste", "color", "preservation").add("potato_chips_bulk");
        pack("potato_chips", "potato_chips|bulk", 4, PLASTIC_BAG);
        // 3.10 shrimp chips: the dough extruded (its ingredient step; the optional fish sauce left out, MSG on taste), steamed,
        // chilled hard, sliced, dried, fried
        step(FORMING, "molding").in("materials/shrimp", 2).in(STARCH, 4).in(SUGAR, 1).in(EGG, 1).in(SALT, 1).fin(WATER, BOTTLE)
            .tool(EXTRUSION_DIE).sout("shrimp_chips|blank", 4).quality("taste", "color", "preservation").add("shrimp_chips_blank");
        steam().semi("shrimp_chips|blank", 4).sout("shrimp_chips|cooked_blank", 4).add("shrimp_chips_cooked");
        chill().semi("shrimp_chips|cooked_blank", 4).sout("shrimp_chips|hardened", 4).add("shrimp_chips_hardened");
        step(CUTTING, "slicing").semi("shrimp_chips|hardened", 1).tool(KNIFE).sout("shrimp_chips|wet_flakes", 4).add("shrimp_chips_sliced");
        dry().semi("shrimp_chips|wet_flakes", 4).out("dried_shrimp_chips", 4).add("dried_shrimp_chips");
        fry().in("materials/dried_shrimp_chips", 4).fin(COOKING_OIL, BOTTLE).sout("shrimp_chips|bulk", 4).add("shrimp_chips_bulk");
        pack("shrimp_chips", "shrimp_chips|bulk", 4, PLASTIC_BAG);
    }

    /** foods/22 §3.11–3.14. */
    private void puffedSnacks() {
        // 3.11 corn flakes: blended (the quality), steamed at T2 without pressure (2026-12-15 user), dried, sheeted, toasted
        step(MIXING, "blending").in("materials/corn", 4).in(SUGAR, 1).in(SALT, 1).fin("maltose_syrup", 125).fin(WATER, BOTTLE)
            .sout("corn_flakes|mix", 4).quality("taste", "color", "preservation").add("corn_flakes_mix");
        r(COOKING).mode("steaming").temp("heated").tier(2).semi("corn_flakes|mix", 4).sout("corn_flakes|cooked_grains", 4)
            .add("corn_flakes_cooked");
        dry().semi("corn_flakes|cooked_grains", 4).sout("corn_flakes|conditioned_grains", 4).add("corn_flakes_conditioned");
        step(FORMING, "sheeting").semi("corn_flakes|conditioned_grains", 4).out("corn_flake_base", 4).add("corn_flake_base");
        bake().in("materials/corn_flake_base", 4).sout("corn_flakes|bulk", 4).add("corn_flakes_bulk");
        pack("corn_flakes", "corn_flakes|bulk", 4, PLASTIC_BAG);
        // 3.12 popcorn: corn conditioned, popped with oil in the pan, salted (the optional butter left out)
        dry().in("materials/corn", 4).sout("popcorn|conditioned_corn", 4).add("popcorn_conditioned");
        panRoast().semi("popcorn|conditioned_corn", 4).fin(COOKING_OIL, 125).sout("popcorn|plain_puffed", 4).add("popcorn_puffed");
        step(MIXING, "blending").semi("popcorn|plain_puffed", 4).in(SALT, 1).sout("popcorn|bulk", 4).quality("taste", "preservation")
            .add("popcorn_bulk");
        pack("popcorn", "popcorn|bulk", 4, PLASTIC_BAG);
        // 3.13 rice crust: steamed rice sheeted with the seasoning (its ingredient step), dried, fried
        step(FORMING, "sheeting").in("materials/steamed_rice", 4).in(SUGAR, 1).in(SALT, 1).in("enzymes/malt", 1).out("rice_chip_base", 4)
            .quality("taste", "color", "preservation").add("rice_chip_base");
        dry().in("materials/rice_chip_base", 4).sout("rice_crust|dried_blank", 4).add("rice_crust_dried");
        fry().semi("rice_crust|dried_blank", 4).fin(COOKING_OIL, BOTTLE).sout("rice_crust|bulk", 4).add("rice_crust_bulk");
        pack("rice_crust", "rice_crust|bulk", 4, PLASTIC_BAG);
        // 3.14 rice cracker: rice puffed in the hot mold (the forming line, T2), dried
        r(FORMING).mode("molding").temp("high").tier(2).in("materials/rice", 4).in(SALT, 1).fin(COOKING_OIL, 125)
            .sout("rice_cracker|plain_cake", 4).quality("food", "taste", "color", "preservation").add("rice_cracker_plain_cake");
        dry().semi("rice_cracker|plain_cake", 4).sout("rice_cracker|bulk", 4).add("rice_cracker_bulk");
        pack("rice_cracker", "rice_cracker|bulk", 4, PLASTIC_BAG);
    }

    /**
     * foods/22 §3.15: black tea blended with mint (the optional citrus peel left out, a flavouring on taste), one blend into four
     * tea bags (the card). The bags brew in hot water: four in a bucket of water give the shared tea infusion of foods/21 §1.4
     * (2026-12-15 user; draft to review).
     */
    private void teaBag() {
        step(MIXING, "blending").in("materials/black_tea", 2).in("materials/mint", 1).sout("flavoured_tea_bag|tea_blend", 4)
            .quality("taste").add("flavoured_tea_bag_blend");
        step(PACKAGING, null).semi("flavoured_tea_bag|tea_blend", 1).in(TEA_BAG, 1).out("flavoured_tea_bag", 4).add("flavoured_tea_bag");
        r(EXTRACTING).in("foods/flavoured_tea_bag", 4).fin(WATER, B).fout("black_tea_infusion", B).temp("heated").manual(STIRS).tier(0)
            .add("flavoured_tea_bag_brewing");
    }

    /** foods/22 §3.16–3.17. */
    private void casingAndYeast() {
        // 3.16 collagen casing: hide acid-treated, homogenized, extruded, set with ammonia, dried with glycerol (plain R07, T2)
        r(EXTRACTING).in("materials/cowhide", 4).fin("hydrochloric_acid", 100).fin(WATER, BOTTLE).sout("collagen_casing|acid_hide", 4).tier(0)
            .add("collagen_casing_acid_hide");
        r(GRINDING).mode("wet_grinding").semi("collagen_casing|acid_hide", 4).fin(WATER, B).fout("collagen_slurry", B).add("collagen_slurry");
        step(FORMING, "molding").fin("collagen_slurry", B).tool(EXTRUSION_DIE).sout("collagen_casing|wet_tube", 4)
            .add("collagen_casing_wet_tube");
        r(REACTING).mode("coagulating").semi("collagen_casing|wet_tube", 4).fin("ammonia", BOTTLE).sout("collagen_casing|set_tube", 4)
            .manual(STIRS).tier(0).add("collagen_casing_set_tube");
        r(DRYING).semi("collagen_casing|set_tube", 4).fin("glycerol", BOTTLE).out("collagen_casing", 4).tier(2).add("collagen_casing");
        // 3.17 dry yeast: molasses with ammonium sulfate (which tells it from the rum's wash) aerated on yeast, centrifuged, dried
        r(FERMENTING).fin("molasses", 500).fin(WATER, 500).in("chemicals/ammonium_sulfate", 1).cat("cultures/yeast", CULTURE_RUNS)
            .fout("dry_yeast_broth", B).air().tier(0).add("dry_yeast_broth");
        r(SEPARATING).method("centrifuge").fin("dry_yeast_broth", B).out("fresh_yeast", 4).add("fresh_yeast");
        dry().in("materials/fresh_yeast", 4).sout("dry_yeast|bulk", 4).add("dry_yeast_bulk");
        pack("dry_yeast", "dry_yeast|bulk", 4, PAPER_BAG);
    }
}

package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CONFECTIONERY;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;

/**
 * Cereals and cereal products (GB 2760 E 06 粮食和粮食制品; foods.json {@code cereals}): foods/13 §3–7 – noodles, dumplings,
 * wontons and tangyuan, rice and starch products, fried and steamed dough, and the cereal foods.
 */
public final class Cereals extends FoodSteps {
    /** The cards' quality items (foods/04 §2): the classes each card names, so that no other step's input passes as an additive. */
    private static final String SWEET = "taste:sweet_flavoring";

    private Cereals(RecipeGen.Output out) {
        super(out, "food/cereals");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Cereals(out).generate());
    }

    private void generate() {
        noodles();
        dumplings();
        riceAndStarch();
        friedAndSteamed();
        cerealFoods();
        logMachineOnly();
    }

    /** foods/13 §3. */
    private void noodles() {
        // 3.1 self-rising flour
        step(MIXING, "blending").in(FLOUR, 8).in(SODA, 1).in("chemicals/sodium_acid_pyrophosphate", 1).in(SALT, 1)
            .sout("self_rising_flour|bulk", 8).quality().add("self_rising_flour_bulk");
        pack("self_rising_flour", "self_rising_flour|bulk", 1, PAPER_BAG);
        // 3.2 dried noodles
        step(FORMING, "slitting").in("materials/wheat_dough", 1).sout("dried_noodles|wet_noodles", 1).add("dried_noodles_wet");
        dry().semi("dried_noodles|wet_noodles", 1).sout("dried_noodles|dry_noodles", 1).add("dried_noodles_dry");
        pack("dried_noodles", "dried_noodles|dry_noodles", 1, PAPER_BAG);
        // 3.3 Lanzhou pulled noodles: the alkali the pulling needs
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).in(SALT, 1).in(LAMIAN_ALKALI, 1)
            .sout("lanzhou_pulled_noodles|dough", 4).quality().add("lanzhou_pulled_noodles_dough");
        step(FORMING, "molding").semi("lanzhou_pulled_noodles|dough", 1).tool(STRETCHING_MOLD).sout("lanzhou_pulled_noodles|raw_noodles", 1)
            .add("lanzhou_pulled_noodles_raw");
        boil().semi("lanzhou_pulled_noodles|raw_noodles", 1).fin(WATER, BOTTLE).out("lanzhou_pulled_noodles", 1).add("lanzhou_pulled_noodles");
        // 3.4 alkaline noodles
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(KANSUI, BOTTLE).in(SALT, 1).sout("alkaline_noodles|dough", 4).quality()
            .add("alkaline_noodles_dough");
        step(FORMING, "slitting").semi("alkaline_noodles|dough", 1).sout("alkaline_noodles|wet_noodles", 1).add("alkaline_noodles_wet");
        pack("alkaline_noodles", "alkaline_noodles|wet_noodles", 1, PLASTIC_BAG);
        // 3.5 egg noodles
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(EGG, 1).fin(WATER, BOTTLE).sout("egg_noodles|dough", 4).quality("state:emulsifier")
            .add("egg_noodles_dough");
        step(FORMING, "slitting").semi("egg_noodles|dough", 1).sout("egg_noodles|wet_noodles", 1).add("egg_noodles_wet");
        dry().semi("egg_noodles|wet_noodles", 1).sout("egg_noodles|dry_noodles", 1).add("egg_noodles_dry");
        pack("egg_noodles", "egg_noodles|dry_noodles", 1, PAPER_BAG);
        // 3.6 instant noodles: steamed and fried are two recipe types, five steps
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).in(SALT, 1).in("chemicals/soda_ash", 1)
            .sout("instant_noodles|dough", 4).quality("state:humectant,emulsifier").add("instant_noodles_dough");
        step(FORMING, "slitting").semi("instant_noodles|dough", 1).sout("instant_noodles|raw_noodles", 1).add("instant_noodles_raw");
        steam().semi("instant_noodles|raw_noodles", 1).sout("instant_noodles|steamed_noodles", 1).add("instant_noodles_steamed");
        fry().semi("instant_noodles|steamed_noodles", 1).fin(OIL, FRY_OIL).sout("instant_noodles|noodle_cake", 1).add("instant_noodles_fried");
        pack("instant_noodles", "instant_noodles|noodle_cake", 1, PLASTIC_BAG);
        // 3.7 knife-cut noodles
        step(CUTTING, "slicing").in("materials/wheat_dough", 1).tool(KNIFE).sout("knife_cut_noodles|raw_noodles", 1).add("knife_cut_noodles_raw");
        boil().semi("knife_cut_noodles|raw_noodles", 1).fin(WATER, BOTTLE).out("knife_cut_noodles", 1).add("knife_cut_noodles");
    }

    /** foods/13 §4. */
    private void dumplings() {
        boil().in("materials/raw_dumplings", 4).fin(WATER, BOTTLE).out("dumplings", 4).add("dumplings");
        boil().in("foods/frozen_dumplings", 1).fin(WATER, BOTTLE).out("dumplings", 1).add("dumplings_from_frozen");
        step(FORMING, "molding").in("materials/wonton_wrapper", 2).in("materials/meat_filling", 1).tool(FILLING_MOLD).sout("wontons|raw", 4)
            .add("wontons_raw");
        boil().semi("wontons|raw", 4).fin(WATER, BOTTLE).out("wontons", 4).add("wontons");
        step(MIXING, "blending").in("materials/steamed_glutinous_rice", 2).in("materials/meat_filling", 1).fin("light_soy_sauce", BOTTLE)
            .sout("shumai|filling", 4).quality("taste:flavor_enhancer", "state:thickener").add("shumai_filling");
        step(FORMING, "molding").in("materials/wonton_wrapper", 2).semi("shumai|filling", 1).tool(FILLING_MOLD).sout("shumai|blank", 2)
            .add("shumai_blank");
        steam().semi("shumai|blank", 1).out("shumai", 1).add("shumai");
        freeze().in("materials/raw_dumplings", 8).sout("frozen_dumplings|frozen_dumpling", 8).add("frozen_dumplings_frozen");
        pack("frozen_dumplings", "frozen_dumplings|frozen_dumpling", 8, PLASTIC_BAG);
        boil().in("materials/raw_tangyuan", 4).fin(WATER, BOTTLE).out("tangyuan", 4).add("tangyuan");
        boil().in("foods/frozen_tangyuan", 1).fin(WATER, BOTTLE).out("tangyuan", 1).add("tangyuan_from_frozen");
        freeze().in("materials/raw_tangyuan", 8).sout("frozen_tangyuan|frozen", 8).add("frozen_tangyuan_frozen");
        pack("frozen_tangyuan", "frozen_tangyuan|frozen", 8, PLASTIC_BAG);
    }

    /** foods/13 §5. */
    private void riceAndStarch() {
        // 5.1 niangao: pounded, cut
        step(FORMING, "sheeting").in("materials/steamed_rice_dough", 1).sout("niangao|cake_blank", 1).add("niangao_blank");
        step(CUTTING, "slicing").semi("niangao|cake_blank", 1).tool(KNIFE).out("niangao", 2).add("niangao");
        // 5.2 rice vermicelli
        step(FORMING, "molding").in("materials/steamed_rice_dough", 1).tool(EXTRUSION_DIE).sout("rice_vermicelli|wet_vermicelli", 1)
            .add("rice_vermicelli_wet");
        dry().semi("rice_vermicelli|wet_vermicelli", 1).sout("rice_vermicelli|dry_vermicelli", 1).add("rice_vermicelli_dry");
        pack("rice_vermicelli", "rice_vermicelli|dry_vermicelli", 1, PAPER_BAG);
        // 5.3 hor fun: the slurry with starch, steamed in sheets
        steam().fin("rice_slurry", B).in(STARCH, 1).sout("hor_fun|rice_sheet", 2).add("hor_fun_sheet");
        step(CUTTING, "slicing").semi("hor_fun|rice_sheet", 1).tool(KNIFE).out("hor_fun", 2).add("hor_fun");
        // 5.4 glass noodles: extruded, boiled, dried (the retrogradation merged in)
        step(FORMING, "molding").in("materials/starch_dough", 1).tool(EXTRUSION_DIE).sout("glass_noodles|raw_strands", 1)
            .add("glass_noodles_raw");
        boil().semi("glass_noodles|raw_strands", 1).fin(WATER, BOTTLE).sout("glass_noodles|cooked_strands", 1).add("glass_noodles_cooked");
        dry().semi("glass_noodles|cooked_strands", 1).sout("glass_noodles|dry_strands", 1).add("glass_noodles_dry");
        pack("glass_noodles", "glass_noodles|dry_strands", 1, PAPER_BAG);
        // 5.5 starch noodles: the wide ones, slit (foods/13 §9 #7)
        step(FORMING, "slitting").in("materials/starch_dough", 1).sout("starch_noodles|raw_strips", 1).add("starch_noodles_raw");
        boil().semi("starch_noodles|raw_strips", 1).fin(WATER, BOTTLE).sout("starch_noodles|cooked_strips", 1).add("starch_noodles_cooked");
        dry().semi("starch_noodles|cooked_strips", 1).sout("starch_noodles|dry_strips", 1).add("starch_noodles_dry");
        pack("starch_noodles", "starch_noodles|dry_strips", 1, PAPER_BAG);
        // 5.6 liangpi: the dough washed (gluten out), the starch batter steamed, cut; no ingredient step
        r(EXTRACTING).in(FLOUR, 4).fin(WATER, B).fout("liangpi_batter", B).out("gluten", 1).src().tier(0).add("liangpi_batter");
        steam().fin("liangpi_batter", B).sout("liangpi|dough_sheet", 2).add("liangpi_sheet");
        step(CUTTING, "slicing").semi("liangpi|dough_sheet", 1).tool(KNIFE).out("liangpi", 2).add("liangpi");
        // 5.7 starch jelly: boiled, cooled, cut
        r(BOILING).in(STARCH, 1).fin(WATER, B).sout("starch_jelly|starch_paste", 4).temp("heated").manual(STIRS).tier(0)
            .add("starch_jelly_paste");
        r(CHILLING).semi("starch_jelly|starch_paste", 1).sout("starch_jelly|jelly_block", 1).mode("chilling").temp("cooling").tier(0)
            .add("starch_jelly_block");
        step(CUTTING, "slicing").semi("starch_jelly|jelly_block", 1).tool(KNIFE).out("starch_jelly", 2).add("starch_jelly");
        // 5.8 alkaline zongzi
        r(EXTRACTING).in("materials/glutinous_rice", 4).fin(KANSUI, BOTTLE).fin(WATER, BOTTLE).sout("alkaline_zongzi|lye_rice", 4).tier(0)
            .add("alkaline_zongzi_rice");
        step(FORMING, "molding").semi("alkaline_zongzi|lye_rice", 2).in("materials/zongzi_leaf", 2).tool(FILLING_MOLD)
            .sout("alkaline_zongzi|raw_zongzi", 1).add("alkaline_zongzi_raw");
        boil().semi("alkaline_zongzi|raw_zongzi", 1).fin(WATER, BOTTLE).out("alkaline_zongzi", 1).add("alkaline_zongzi");
    }

    /** foods/13 §6. */
    private void friedAndSteamed() {
        // 6.1 youtiao
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).in(SALT, 1).in(SODA, 1).sout("youtiao|dough", 4)
            .quality("state:leavening,sodium_acid_pyrophosphate").add("youtiao_dough");
        proof().semi("youtiao|dough", 4).sout("youtiao|proofed_dough", 4).add("youtiao_proofed");
        step(CUTTING, "slicing").semi("youtiao|proofed_dough", 1).tool(KNIFE).sout("youtiao|blank", 2).add("youtiao_blank");
        fry().semi("youtiao|blank", 1).fin(COOKING_OIL, FRY_OIL).out("youtiao", 1).add("youtiao");
        // 6.2 mahua
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(SUGAR, 1).in(EGG, 1).sout("mahua|dough", 4).quality("state:leavening")
            .add("mahua_dough");
        proof().semi("mahua|dough", 4).sout("mahua|proofed_dough", 4).add("mahua_proofed");
        step(FORMING, "molding").semi("mahua|proofed_dough", 1).tool(STRETCHING_MOLD).sout("mahua|blank", 2).add("mahua_blank");
        fry().semi("mahua|blank", 1).fin(COOKING_OIL, FRY_OIL).out("mahua", 1).add("mahua");
        // 6.3 sanzi
        proof().in("materials/wheat_dough", 4).sout("sanzi|dough_strands", 4).add("sanzi_strands");
        step(FORMING, "molding").semi("sanzi|dough_strands", 1).tool(STRETCHING_MOLD).sout("sanzi|blank", 2).add("sanzi_blank");
        fry().semi("sanzi|blank", 1).fin(COOKING_OIL, FRY_OIL).out("sanzi", 1).add("sanzi");
        // 6.4 steamed bun
        step(CUTTING, "slicing").in("materials/leavened_dough", 1).tool(KNIFE).sout("steamed_bun|blank", 2).add("steamed_bun_blank");
        proof().semi("steamed_bun|blank", 2).sout("steamed_bun|proofed_blank", 2).add("steamed_bun_proofed");
        steam().semi("steamed_bun|proofed_blank", 1).out("steamed_bun", 1).add("steamed_bun");
        // 6.5 baozi
        step(FORMING, "molding").in("materials/leavened_dough", 2).in("materials/meat_filling", 1).tool(FILLING_MOLD).sout("baozi|blank", 2)
            .add("baozi_blank");
        proof().semi("baozi|blank", 2).sout("baozi|proofed_blank", 2).add("baozi_proofed");
        steam().semi("baozi|proofed_blank", 1).out("baozi", 1).add("baozi");
        // 6.6 flower roll: rolled with scallion oil (scallion: foods/23, 2026-11-25 user, before the onion tag)
        step(FORMING, "sheeting").in("materials/leavened_dough", 2).in("materials/scallion", 1).in(SALT, 1).fin(COOKING_OIL, BOTTLE)
            .sout("flower_roll|blank", 4).add("flower_roll_blank");
        proof().semi("flower_roll|blank", 4).sout("flower_roll|proofed_blank", 4).add("flower_roll_proofed");
        steam().semi("flower_roll|proofed_blank", 1).out("flower_roll", 1).add("flower_roll");
        // 6.7 fagao
        step(MIXING, "blending").fin("rice_slurry", B).in(FLOUR, 1).in(SUGAR, 2).yeast().sout("fagao|batter", 4).quality("state:leavening")
            .add("fagao_batter");
        proof().semi("fagao|batter", 4).sout("fagao|risen_batter", 4).add("fagao_risen");
        steam().semi("fagao|risen_batter", 1).out("fagao", 6).add("fagao");
    }

    /** foods/13 §7. */
    private void cerealFoods() {
        // 7.1 oat flakes (oats: this mod's crop since foods/23, or other mods')
        String oats = "materials/oats";
        steam().in(oats, 4).sout("oat_flakes|steamed_oats", 4).add("oat_flakes_steamed");
        step(FORMING, "sheeting").semi("oat_flakes|steamed_oats", 1).sout("oat_flakes|wet_flakes", 1).add("oat_flakes_wet");
        dry().semi("oat_flakes|wet_flakes", 1).sout("oat_flakes|dry_flakes", 1).add("oat_flakes_dry");
        step(PACKAGING, null).semi("oat_flakes|dry_flakes", 1).in(PAPER_BAG, 1).out("oat_flakes", 1).add("oat_flakes_packaging");
        // 7.2 breakfast cereal: the extrusion puffing only on the forming line with its extrusion section (T2)
        step(MIXING, "blending").in("materials/corn", 4).in(SUGAR, 1).in("enzymes/malt", 1).in(SALT, 1).sout("breakfast_cereal|mix", 4)
            .quality("color", "preservation").add("breakfast_cereal_mix");
        r(FORMING).semi("breakfast_cereal|mix", 1).sout("breakfast_cereal|puffed", 1).mode("molding").temp("high").tier(2)
            .add("breakfast_cereal_puffed");
        bake().semi("breakfast_cereal|puffed", 1).sout("breakfast_cereal|toasted", 1).vanilla("campfire", "furnace", "smoker").tier(0)
            .add("breakfast_cereal_toasted");
        step(CONFECTIONERY, "panning").semi("breakfast_cereal|toasted", 1).in(SUGAR, 1).sout("breakfast_cereal|coated", 1)
            .add("breakfast_cereal_coated");
        pack("breakfast_cereal", "breakfast_cereal|coated", 1, PAPER_BAG);
        // 7.3 rice pudding: a bulk fluid, jarred
        boil().in("materials/rice", 1).fin(MILK, B).sout("rice_pudding|congee", 4).add("rice_pudding_congee");
        r(MIXING).semi("rice_pudding|congee", 4).in(SUGAR, 1).fout("rice_pudding", B).mode("blending").quality("food", "state:thickener", SWEET)
            .add("rice_pudding_bulk");
        r(PACKAGING).fin("rice_pudding", BOTTLE).in(GLASS_JAR, 1).out("rice_pudding", 1).add("rice_pudding_packaging");
        bench.of(PACKAGING).in(NS + ":rice_pudding_bucket", 1).in(GLASS_JAR, 4).out("rice_pudding", 4).add("rice_pudding_packaging");
        // 7.4 tapioca pearls
        step(FORMING, "dough_mixing").in(STARCH, 4).in(SUGAR, 1).fin(WATER, BOTTLE).sout("tapioca_pearls|dough", 4).quality("color")
            .add("tapioca_pearls_dough");
        step(FORMING, "molding").semi("tapioca_pearls|dough", 1).tool(SCREEN).sout("tapioca_pearls|raw_pearls", 1).add("tapioca_pearls_raw");
        dry().semi("tapioca_pearls|raw_pearls", 1).sout("tapioca_pearls|dry_pearls", 1).add("tapioca_pearls_dry");
        pack("tapioca_pearls", "tapioca_pearls|dry_pearls", 1, PAPER_BAG);
    }
}

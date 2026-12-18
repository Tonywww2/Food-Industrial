package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CONFECTIONERY;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;

/**
 * Edible fungi, algae, nuts and seeds (foods/19 §6; food category fruits_vegetables, the prefix of {@link Produce}). Kelp strips
 * and roasted peanuts are shared intermediates ({@link Intermediates}); sesame paste pours from the bulk fluid batch 1 grinds
 * for sesame oil (foods/09 §3.5).
 */
final class NutsAndSeaweed extends FoodSteps {
    private static final String KELP_STRIPS = "materials/kelp_strips";

    private NutsAndSeaweed(RecipeGen.Output out) {
        super(out, Produce.PREFIX);
    }

    static void bootstrap() {
        RecipeGen.register(out -> new NutsAndSeaweed(out).generate());
    }

    private void generate() {
        seaweed();
        mushrooms();
        nutsAndSeeds();
        logMachineOnly();
    }

    /** foods/19 §6.1–6.4. */
    private void seaweed() {
        // 6.1 kelp salad: the strips dressed (its ingredient step)
        step(MIXING, "blending").in(KELP_STRIPS, 4).fin(VINEGAR, BOTTLE).fin(COOKING_OIL, BOTTLE).in(SALT, 1).out("kelp_salad", 4)
            .quality("taste:flavor_enhancer", "color", "preservation").add("kelp_salad");
        // 6.2 kelp knots: the strips tied (R20 molding, the stretching mold)
        step(FORMING, "molding").in(KELP_STRIPS, 4).tool(STRETCHING_MOLD).out("kelp_knots", 8).add("kelp_knots");
        // 6.3 agar cold jelly: agar boiled into a gel, set (no temperature needed, machines/05 §1.1), cut and dressed
        boil().in("chemicals/agar", 1).fin(WATER, B).fout("agar_cold_jelly_gel", B).add("agar_cold_jelly_gel");
        r(CHILLING).mode("chilling").fin("agar_cold_jelly_gel", B).sout("agar_cold_jelly|jelly_cubes", 4).tier(0)
            .add("agar_cold_jelly_cubes");
        step(MIXING, "blending").semi("agar_cold_jelly|jelly_cubes", 4).fin(VINEGAR, BOTTLE).in(SALT, 1).out("agar_cold_jelly", 4)
            .quality("taste", "state").add("agar_cold_jelly");
        // 6.4 seasoned seaweed: oiled and salted, toasted one sheet at a time (the vanilla ovens as well), bagged
        step(MIXING, "blending").in("materials/laver", 4).fin(COOKING_OIL, BOTTLE).in(SALT, 1).sout("seasoned_seaweed_snack|seasoned_sheet", 4)
            .quality("taste:flavor_enhancer", "preservation").add("seasoned_seaweed_snack_sheet");
        bake().semi("seasoned_seaweed_snack|seasoned_sheet", 1).sout("seasoned_seaweed_snack|bulk", 1).vanilla("campfire", "furnace", "smoker")
            .tier(0).add("seasoned_seaweed_snack_bulk");
        pack("seasoned_seaweed_snack", "seasoned_seaweed_snack|bulk", 4, PAPER_BAG);
    }

    /** foods/19 §6.5–6.6. Canned mushrooms have no ingredient step, so no quality (2026-12-15 user). */
    private void mushrooms() {
        boil().in("materials/mushroom", 4).in(SALT, 1).fin(WATER, 500).sout("canned_mushrooms|cooked_mushroom", 4).add("canned_mushrooms_cooked");
        step(PACKAGING, null).semi("canned_mushrooms|cooked_mushroom", 4).in(TIN_CAN, 1).sout("canned_mushrooms|canned", 1)
            .add("canned_mushrooms_canned");
        retort("canned_mushrooms");
        boil().in(PICKLING_MUSHROOMS, 4).fin(WATER, BOTTLE).sout("pickled_mushrooms|cooked_mushroom", 4).add("pickled_mushrooms_cooked");
        marinate().semi("pickled_mushrooms|cooked_mushroom", 4).fin(VINEGAR, 500).fin(COOKING_OIL, BOTTLE).in(SALT, 1)
            .sout("pickled_mushrooms|vinegar_cured", 4).add("pickled_mushrooms_vinegar_cured");
        pack("pickled_mushrooms", "pickled_mushrooms|vinegar_cured", 4, GLASS_JAR);
    }

    /** foods/19 §6.7–6.11. Amber walnuts have no ingredient step, so no quality (2026-12-15 user). */
    private void nutsAndSeeds() {
        // 6.7 roasted pumpkin seeds: soaked in salt water, pan-roasted one at a time (the vanilla ovens as well), bagged
        marinate().in("materials/pumpkin_seeds", 4).in(SALT, 1).fin(WATER, BOTTLE).sout("roasted_pumpkin_seeds|salt_cured", 4)
            .add("roasted_pumpkin_seeds_salt_cured");
        panRoast().semi("roasted_pumpkin_seeds|salt_cured", 1).sout("roasted_pumpkin_seeds|bulk", 1).vanilla("campfire", "furnace", "smoker")
            .add("roasted_pumpkin_seeds_bulk");
        pack("roasted_pumpkin_seeds", "roasted_pumpkin_seeds|bulk", 4, PAPER_BAG);
        // 6.8 salted nuts: as the seeds, roasted with Sichuan pepper
        marinate().in("materials/nuts", 4).in(SALT, 1).fin(WATER, BOTTLE).sout("salted_nuts|salt_cured", 4).add("salted_nuts_salt_cured");
        panRoast().semi("salted_nuts|salt_cured", 1).in("materials/sichuan_pepper", 1).sout("salted_nuts|bulk", 1).add("salted_nuts_bulk");
        pack("salted_nuts", "salted_nuts|bulk", 4, PAPER_BAG);
        // 6.9 amber walnuts: boiled, sugar-coated by hand (no panning drum), fried, bagged
        // the green hull comes off in the first step that takes raw walnuts (08 §C 青核桃皮, 2026-12-17 user,
        // review 2026-12 §3.6 row 13): no separate hulling step or item
        boil().in("materials/walnut", 4).fin(WATER, BOTTLE).sout("amber_walnuts|deastringed", 4).out("walnut_hull", 1)
            .add("amber_walnuts_deastringed");
        step(CONFECTIONERY, "panning").semi("amber_walnuts|deastringed", 4).in(SUGAR, 1).in(SALT, 1).sout("amber_walnuts|sugar_coated", 4)
            .add("amber_walnuts_sugar_coated");
        fry().semi("amber_walnuts|sugar_coated", 4).fin(COOKING_OIL, BOTTLE).sout("amber_walnuts|bulk", 4).add("amber_walnuts_bulk");
        pack("amber_walnuts", "amber_walnuts|bulk", 4, PLASTIC_BAG);
        // 6.10 peanut butter: the roasted peanuts ground (skinning merged in), stabilized, jarred
        r(GRINDING).in("materials/roasted_peanut", 4).sout("peanut_butter|peanut_paste", 4).manual(GRIND).tier(0).add("peanut_butter_paste");
        step(MIXING, "blending").semi("peanut_butter|peanut_paste", 4).in(SALT, 1).in("chemicals/glyceryl_monostearate", 1)
            .sout("peanut_butter|finished_paste", 4).quality("state:emulsifier,stabilizer", "taste", "preservation").add("peanut_butter_finished");
        pack("peanut_butter", "peanut_butter|finished_paste", 4, GLASS_JAR);
        // 6.11 sesame paste: the bulk sesame paste of batch 1 (roasted sesame ground, foods/09 §3.5), jarred
        fill("sesame_paste", GLASS_JAR);
    }
}

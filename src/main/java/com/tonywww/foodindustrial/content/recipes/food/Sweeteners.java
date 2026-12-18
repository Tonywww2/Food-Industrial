package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PURIFYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Sweeteners (GB 2760 E 11 甜味料; foods.json {@code sweeteners}): foods/09 §4 – the sugars, the syrups and the tabletop
 * sweetener.
 */
public final class Sweeteners extends FoodSteps {
    /** The sweet flavouring of a card that names one (I48, foods/11 §4). */
    private static final String SWEET = "sweet_flavoring";

    private Sweeteners(RecipeGen.Output out) {
        super(out, "food/sweeteners");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Sweeteners(out).generate());
    }

    private void generate() {
        workbench(bench);
        sweeteners();
    }

    /** foods/09 §4. */
    private void sweeteners() {
        // soft white sugar (§4.1): sugar sprayed with invert syrup, dried
        r(MIXING).in("chemicals/sucrose", 8).fin("invert_syrup", BOTTLE).sout("soft_white_sugar|wet_sugar", 8).mode("blending")
            .quality("food").add("soft_white_sugar_wet");
        r(DRYING).semi("soft_white_sugar|wet_sugar", 8).out("soft_white_sugar", 8).tier(0).add("soft_white_sugar");
        // brown sugar (§4.2): cane juice boiled down over an open fire, stirred to a powder as it cools
        r(BOILING).fin("cane_juice", B).out("brown_sugar", 2).temp("heated").method("open_flame").manual(STIRS).tier(0).add("brown_sugar");
        // rock sugar (§4.3): dissolved and cleared with egg white, crystallized on cooling
        r(BOILING).in("chemicals/sucrose", 4).in("materials/egg_white", 1).fin("water", B).fout("rock_sugar_liquor", B)
            .temp("heated").manual(STIRS).tier(0).add("rock_sugar_liquor");
        r(CRYSTALLIZING).fin("rock_sugar_liquor", B).out("rock_sugar", 3).temp("cooling").add("rock_sugar");
        // sugar cube (§4.4; 2026-11-19: the tablet die): moistened sugar pressed, dried warm
        r(FORMING).in("chemicals/sucrose", 4).fin("water", 50).cat(TABLET_DIE, 64).sout("sugar_cube|wet_cube", 4).mode("molding")
            .add("sugar_cube_wet");
        r(DRYING).semi("sugar_cube|wet_cube", 1).out("sugar_cube", 1).temp("heated").add("sugar_cube");
        // icing sugar (§4.5): ground with starch (M01 and M11 take two solids from I47.5)
        r(GRINDING).in("chemicals/sucrose", 4).in("chemicals/starch", 1).out("icing_sugar", 4).add("icing_sugar");
        // maltose syrup (§4.6): steamed rice saccharified with malt, boiled down
        r(REACTING).in("materials/steamed_rice", 4).in("enzymes/malt", 1).fin("water", B).fout("maltose_syrup_wort", B)
            .mode("enzymolysis").temp("heated").manual(STIRS).tier(0).add("maltose_syrup_wort");
        r(BOILING).fin("maltose_syrup_wort", B).fout("maltose_syrup", 500).temp("heated").manual(STIRS).tier(0).add("maltose_syrup");
        bottle("maltose_syrup", "maltose_syrup");
        // glucose syrup (§4.7): the liquefied starch saccharified (formerly crystallized to glucose), decolourized, concentrated
        r(REACTING).fin("liquefied_starch", B).cat("enzymes/glucoamylase", ENZYME_RUNS).fout("glucose_syrup_saccharified", B)
            .mode("enzymolysis").temp("heated").tier(2).add("glucose_syrup_saccharified");
        r(PURIFYING).fin("glucose_syrup_saccharified", B).cat("catalysts/activated_carbon", CARBON_RUNS)
            .fout("glucose_syrup_decolorized", B).tier(0).add("glucose_syrup_decolorized");
        r(BOILING).fin("glucose_syrup_decolorized", B).fout("glucose_syrup", 500).temp("heated").manual(STIRS).tier(0).add("glucose_syrup");
        // and by acid conversion, the lower-tier route (I52 follow-up, 2026-12-15 user; draft to review): starch boiled with dilute
        // sulfuric acid, the acid neutralized with chalk and the gypsum filtered off (merged), the liquor boiled down without carbon
        // (Scientific American 13(48) 1858; US 269,779; the card's 酸法糖浆 DE 42). From T1: the boiling stove, the stirred reactor
        r(REACTING).in(STARCH, 4).in("chemicals/calcium_carbonate", 1).fin("water", B).fin("sulfuric_acid", 100)
            .fout("glucose_syrup_acid_hydrolysate", B).out("gypsum", 1).temp("heated").add("glucose_syrup_acid_hydrolysate");
        r(BOILING).fin("glucose_syrup_acid_hydrolysate", B).fout("glucose_syrup", 500).temp("heated").manual(STIRS).tier(0)
            .add("glucose_syrup_from_acid_hydrolysate");
        bottle("glucose_syrup", "glucose_syrup");
        // high-fructose syrup (§4.8): glucose syrup over the immobilized isomerase, decolourized, concentrated
        r(REACTING).fin("glucose_syrup", B).cat("catalysts/immobilized_glucose_isomerase", IMMOBILIZED_RUNS)
            .fout("high_fructose_syrup_isomerized", B).temp("heated").tier(2).add("high_fructose_syrup_isomerized");
        r(PURIFYING).fin("high_fructose_syrup_isomerized", B).cat("catalysts/activated_carbon", CARBON_RUNS)
            .fout("high_fructose_syrup_decolorized", B).tier(0).add("high_fructose_syrup_decolorized");
        r(BOILING).fin("high_fructose_syrup_decolorized", B).fout("high_fructose_syrup", 800).temp("heated").manual(STIRS).tier(0)
            .add("high_fructose_syrup");
        bottle("high_fructose_syrup", "high_fructose_syrup");
        // caramel syrup (§4.9): sugar melted dry over the fire, let down with water
        r(BOILING).in("chemicals/sucrose", 4).sout("caramel_syrup|molten_sugar", 4).temp("heated").method("open_flame")
            .manual(STIRS).tier(0).add("caramel_syrup_molten");
        r(MIXING).semi("caramel_syrup|molten_sugar", 4).fin("water", B).fout("caramel_syrup", B).mode("blending")
            .quality("food", "color", "taste:" + SWEET).add("caramel_syrup");
        bottle("caramel_syrup", "caramel_syrup");
        // tabletop sweetener (§4.10): sorbitol, sweeteners on the taste item, pressed into tablets
        r(MIXING).in("chemicals/sorbitol", 4).sout("tabletop_sweetener|powder", 4).mode("blending")
            .quality("food", "taste:sweetener").add("tabletop_sweetener_powder");
        r(FORMING).semi("tabletop_sweetener|powder", 1).cat(TABLET_DIE, 64).out("tabletop_sweetener", 1).mode("molding")
            .add("tabletop_sweetener");
    }

    // ---- the crafting table (T0 of R19, R20, R29) ----

    private static void workbench(Workbench w) {
        w.of(MIXING).in("chemicals/sorbitol", 4).sout("tabletop_sweetener|powder", 4).quality("food", "taste:sweetener")
            .add("tabletop_sweetener_powder");
        w.of(FORMING).semi("tabletop_sweetener|powder", 1).tool(TABLET_DIE).out("tabletop_sweetener", 1).add("tabletop_sweetener");
        // R29 by hand: a bucket of the bulk fluid fills four bottles or jars; a solid stage one container
        String[][] liquids = {
            {"maltose_syrup", "maltose_syrup"}, {"glucose_syrup", "glucose_syrup"}, {"high_fructose_syrup", "high_fructose_syrup"},
            {"caramel_syrup", "caramel_syrup"}};
        for (String[] liquid : liquids) {
            w.of(PACKAGING).in(NS + ":" + liquid[1] + "_bucket", 1).in(GLASS_BOTTLE, 4).out(liquid[0], 4).add(liquid[0] + "_packaging");
        }
    }
}

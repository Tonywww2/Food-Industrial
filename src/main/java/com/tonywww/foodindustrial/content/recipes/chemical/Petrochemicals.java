package com.tonywww.foodindustrial.content.recipes.chemical;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PRESSING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * The petrochemical start (additives/13, P57): crude oil cut and cracked, ethylene, ketene, ethyl acetate, fatty acids
 * and soybean oil the later routes share; the naphtha cracked gas and its C4 cut (additives/17 新增中间体) with the
 * piperylene of δ-damascone (additives/19 S0987).
 */
public final class Petrochemicals extends Batch {
    private Petrochemicals(RecipeGen.Output out) {
        super(out, "chemical");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Petrochemicals(out).generate());
    }

    private void generate() {
        petrochemicals();
        cracking();
        packagingPolymers();
    }

    /** Packaging for the meat and beverage lines (foods/17 §1.6, foods/21 §1.3). */
    private void packagingPolymers() {
        // The vinyl chloride feed comes from the T3 cracking recipe (ST30).
        m14cold().method("corrosion_resistant").in("vinyl_chloride").in("chlorine").cat("materials/iron", 64)
            .out("trichloroethane").add("trichloroethane");
        m14().mode("reaction").in("trichloroethane", 2).in("slaked_lime")
            .out("vinylidene_chloride", 2).out("calcium_chloride").add("vinylidene_chloride");
        x(REACTING).mode("polymerization").in("vinylidene_chloride", 3).in("vinyl_chloride")
            .out("pvdc", 4).tier(2).add("pvdc");

        m27("gas_catalysis").tier(3).in("toluene", 2).out("p_xylene").out("benzene").add("p_xylene");
        // M23 has one catalyst slot. Cobalt acetate represents the cobalt/manganese system.
        m23("pressure_oxidation").tier(3).in("p_xylene").in("oxygen", 3).inMb("acetic_acid", 500).cat("catalysts/cobalt", 64)
            .out("terephthalic_acid").outMb("acetic_acid", 450).add("terephthalic_acid");
        m23("polymerization").tier(3).in("terephthalic_acid").in("ethylene_glycol").out("pet").out("water", 2).add("pet");
    }

    // ---- shared: petrochemicals (P57), solvents, catalysts ----

    private void petrochemicals() {
        // crude oil: the mod's from oil shale dry-distilled like coal (2026-12-17, user; a mixture, no purity), or other mods';
        // cut and cracked; ethylene also from ethanol over alumina
        r(KILN).in("materials/oil_shale", 4).fout("crude_oil", B).mode("dry_distillation").add("oil_shale_dry_distillation");
        // I31 (11 问题 38): propane and light naphtha come off the top of the same cut (428, 432, 433)
        r(DISTILLING).fin("crude_oil", B).fout("n_hexane", 200).src(80).fout("benzene", 100).src(70).fout("toluene", 100).src(70)
            .fout("butane", 100).src().fout("propane", 100).src().fout("light_naphtha", 200).method("multi_fraction")
            .add("crude_oil_distillation");
        r(GAS_REACTING).fin("crude_oil", B).fout("ethylene", 400).src().fout("propene", 200).src().fout("butane", 100).src()
            .mode("cracking").add("crude_oil_cracking");
        r(GAS_REACTING).fin("ethanol", B).fout("ethylene", B).mode("gas_catalysis").temp("high").cat("catalysts/alumina", 64)
            .add("ethanol_dehydration");
        // ketene: acetic acid cracked at 700 °C (31, 48): C2H4O2 → C2H2O + H2O
        r(GAS_REACTING).fin("acetic_acid", B).fout("ketene", B).mode("cracking").add("ketene");
        // ethyl acetate (59): esterification
        r(REACTING).fin("ethanol", B).fin("acetic_acid", B).fin("sulfuric_acid", 100).fout("ethyl_acetate", B).temp("heated")
            .add("ethyl_acetate");
        // fatty acids: animal fat split under pressure, the olein pressed out (71, 72)
        r(REACTING).in("animal_fats", 1).fin("water", 3 * B).out("tallow_fatty_acids", 3).fout("glycerol", B).src()
            .pressure("high").temp("high").add("fat_splitting");
        r(PRESSING).in("chemicals/tallow_fatty_acids", 2).out("stearic_acid", 1).src().fout("oleic_acid", B).src().add("olein_pressing");
        // soybean oil pressed (65, 69)
        r(PRESSING).in("materials/soybean", 4).fout("crude_soybean_oil", 250).out("okara", 1).add("crude_soybean_oil");
        r(PRESSING).in("materials/tomato", 4).out("tomato_pomace", 1).add("tomato_pomace");
    }

    // ---- C4 cut (569, 570) and C5 (S0987) ----

    private void cracking() {
        // light naphtha steam-cracked to the cracked gas, separated cold in one go: ethylene, propene, the C4 cut and the
        // piperylene of the C5 cut (11 问题 42; the methane and hydrogen not written)
        m27("cracking").in("light_naphtha").in("water").out("naphtha_cracked_gas").add("naphtha_cracked_gas");
        column().mode("cryogenic_separation").in("naphtha_cracked_gas").outMb("ethylene", 300).outMb("propene", 150)
            .outMb("c4_fraction", 100).outMb("piperylene", 10).add("naphtha_cracked_gas_separation");
        // butadiene drawn off the C4 cut by extractive distillation with dimethylformamide (P99, a little solvent lost)
        column().mode("atmospheric_distillation").in("c4_fraction").inMb("dimethylformamide", 50).outMb("butadiene", 450).outMb("c4_raffinate", 500)
            .add("butadiene");
    }
}

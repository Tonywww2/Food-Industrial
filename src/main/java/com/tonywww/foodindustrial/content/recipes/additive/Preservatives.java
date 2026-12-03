package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Preservatives (GB 2760 D.17 防腐剂): additives/03 #23 sodium benzoate with the coal tar cut it starts from,
 * additives/13 #31–35 and additives/15 §E 334–349. Routes the earlier batches already make (332 benzoic acid, 333
 * sorbic acid, 341 propionic acid) are not written again.
 */
public final class Preservatives extends Batch {
    private Preservatives(RecipeGen.Output out) {
        super(out, "additive/preservative");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Preservatives(out).generate());
    }

    private void generate() {
        sodiumBenzoate();
        preservatives31to35();
        preservatives334to349();
    }

    // ---- 23 sodium benzoate ----

    private void sodiumBenzoate() {
        // 23: coal tar cut into fractions (T3), toluene oxidized by air over cobalt, sublimed, neutralized
        // I31: the wash oil (1-methylnaphthalene, S0676) and quinoline bases (S0771 B) cut from the same column
        r(DISTILLING).fin("coal_tar", B).fout("benzene", 300).src(70).fout("toluene", 200).src(70).fout("m_cresol", 100).src(60)
            .fout("methylnaphthalene_1", 100).src().fout("quinoline", 50).src()
            .out("naphthalene", 1).src(70).chance(0.25).method("multi_fraction").add("coal_tar_rectifying");
        r(DISTILLING).fin("coal_tar", B).fout("benzene", 300).src(50).mode("distillation").add("crude_benzene");
        r(REACTING).fin("toluene", 2 * B).fin("oxygen", 3 * B).out("benzoic_acid", 2).mode("pressure_oxidation").pressure("pressurized")
            .temp("heated").cat("catalysts/cobalt", 64).add("benzoic_acid");
        r(DISTILLING).in("chemicals/benzoic_acid", 2).out("benzoic_acid", 1).mode("sublimation").add("benzoic_acid_sublimation");
        r(REACTING).in("chemicals/benzoic_acid", 2).in("chemicals/soda_ash", 1).fin("water", B).out("sodium_benzoate", 2)
            .fout("carbon_dioxide", B).add("sodium_benzoate");
        recrystallizing("sodium_benzoate");
    }

    // ---- 31–35 preservatives ----

    private void preservatives31to35() {
        // 31 A: ketene and crotonaldehyde (T3): 2 C2H4O → C4H6O + H2O; C2H2O + C4H6O → C6H8O2
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("acetaldehyde", 2 * B).fout("crotonaldehyde", B).add("crotonaldehyde");
        r(REACTING).fin("ketene", B).fin("crotonaldehyde", B).fin("hydrochloric_acid", 200).cat("catalysts/zinc_chloride", 64)
            .out("sorbic_acid", 1).add("sorbic_acid");
        r(REACTING).in("chemicals/sorbic_acid", 1).in("chemicals/potassium_hydroxide", 1).fin("water", B).out("potassium_sorbate", 1)
            .add("potassium_sorbate");
        recrystallizing("sorbic_acid");
        recrystallizing("potassium_sorbate");
        // 32 A: propionibacterium (T2): 3 C6H12O6 → 4 C3H6O2 + 2 C2H4O2 + 2 CO2 + 2 H2O; limed
        r(FERMENTING).in("chemicals/glucose", 3).fin("water", B).cat("cultures/propionibacterium", CULTURE_RUNS)
            .fout("propionic_acid", 4 * B).src(5).fout("carbon_dioxide", 2 * B).src().airtight().add("propionic_acid_fermentation");
        r(FERMENTING).fin("whey", 4 * B).cat("cultures/propionibacterium", CULTURE_RUNS).fout("propionic_acid", 2 * B).src(4)
            .airtight().add("propionic_acid_from_whey");
        // 32 B: ethylene carbonylation (T3): C2H4 + CO + H2O → C3H6O2
        r(REACTING).fin("ethylene", B).fin("carbon_monoxide", B).fin("water", B).fout("propionic_acid", B).mode("carbonylation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("propionic_acid_carbonylation");
        r(DISTILLING).fin("propionic_acid", 2 * B).fout("propionic_acid", B).add("propionic_acid_distilling");
        r(REACTING).in("chemicals/slaked_lime", 1).fin("propionic_acid", 2 * B).out("calcium_propionate", 1).add("calcium_propionate");
        recrystallizing("calcium_propionate");
        // 33 A: sodium acetate (1) taken up in glacial acetic acid, cooled (T2, 11 问题 41): C2H3NaO2 + C2H4O2 → C4H7NaO4
        r(REACTING).in("chemicals/sodium_acetate", 1).fin("acetic_acid", B, "90").out("sodium_diacetate", 1).temp("cooling")
            .add("sodium_diacetate");
        // 34 A: Lactococcus fermentation (T4), salted out, spray dried on salt
        r(FERMENTING).in("chemicals/glucose", 2).fin("water", 2 * B).cat("cultures/lactococcus", CULTURE_RUNS, PURE).out("nisin", 1)
            .src(30).sterile().airtight().add("nisin_fermentation");
        r(REACTING).in("chemicals/nisin", 2).in("chemicals/salt", 1).fin("water", B).out("nisin", 1).rm(75).tier(2).add("nisin_salting_out");
        r(DRYING).in("chemicals/nisin", 2).out("nisin", 1).heat("sensitive").add("nisin_spray_drying");
        // 35 A: Streptomyces fermentation (T4), methanol extraction, crystallized
        r(FERMENTING).in("chemicals/glucose", 2).fin("water", 2 * B).cat("cultures/streptomyces_gilvosporeus", CULTURE_RUNS, PURE)
            .out("natamycin", 1).src(30).sterile().mode("aerated").add("natamycin_fermentation");
        r(EXTRACTING).in("chemicals/natamycin", 2).fin("methanol", B).out("natamycin", 1).fout("methanol", 800).src()
            .mode("solvent_extraction").add("natamycin_extraction");
        recrystallizing("natamycin");
    }

    // ---- 334–349 preservatives ----

    private void preservatives334to349() {
        // 334: propionic acid neutralized
        r(REACTING).in("chemicals/soda_ash", 1).fin("propionic_acid", 2 * B).out("sodium_propionate", 2).fout("carbon_dioxide", B)
            .tier(2).add("sodium_propionate");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("propionic_acid", B).out("sodium_propionate", 1).tier(2)
            .add("sodium_propionate_by_caustic_soda");
        recrystallizing("sodium_propionate");
        // 335, 343, 347: cumene, Hock phenol; Kolbe–Schmitt on potassium phenoxide (P47) to p-hydroxybenzoic acid; the esters
        // and their sodium salts
        r(REACTING).fin("benzene", B).fin("propene", B).fout("cumene", B).cat("catalysts/aluminium_chloride", 64).add("cumene");
        r(REACTING).fin("cumene", B).fin("oxygen", B).fin("sulfuric_acid", 50).out("phenol", 1).fout("acetone", B).src()
            .mode("pressure_oxidation").pressure("pressurized").temp("heated").add("phenol_by_hock");
        r(REACTING).in("chemicals/phenol", 2).in("chemicals/potassium_hydroxide", 2).fin("carbon_dioxide", 2 * B).fin("sulfuric_acid", B)
            .out("p_hydroxybenzoic_acid", 2).out("potassium_sulfate", 1).pressure("high").temp("heated").add("p_hydroxybenzoic_acid");
        recrystallizing("p_hydroxybenzoic_acid");
        r(REACTING).in("chemicals/p_hydroxybenzoic_acid", 1).fin("ethanol", B).fin("sulfuric_acid", 50).out("ethyl_paraben", 1)
            .temp("heated").add("ethyl_paraben");
        r(REACTING).in("chemicals/p_hydroxybenzoic_acid", 1).fin("methanol", B).fin("sulfuric_acid", 50).out("methyl_paraben", 1)
            .temp("heated").add("methyl_paraben");
        recrystallizing("ethyl_paraben");
        recrystallizing("methyl_paraben");
        r(REACTING).in("chemicals/methyl_paraben", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B).out("sodium_methyl_paraben", 1)
            .tier(2).add("sodium_methyl_paraben");
        r(REACTING).in("chemicals/ethyl_paraben", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B).out("sodium_ethyl_paraben", 1)
            .tier(2).add("sodium_ethyl_paraben");
        // 336: diketene dimerized cold on soda ash (game simplification), the sodium salt crystallized cold
        r(REACTING).in("chemicals/soda_ash", 1).fin("diketene", 4 * B).out("dehydroacetic_acid", 2).temp("cooling").add("dehydroacetic_acid");
        recrystallizing("dehydroacetic_acid");
        r(REACTING).in("chemicals/dehydroacetic_acid", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B)
            .out("sodium_dehydroacetate", 1).temp("cooling").add("sodium_dehydroacetate");
        // 337: chlorobenzene nitrated (para isomer), ethoxylated, hydrogenated, condensed with acetone on cation resin
        r(REACTING).fin("chlorobenzene", B).fin("nitric_acid", B).fin("sulfuric_acid", 200).out("p_nitrochlorobenzene", 1).temp("cooling")
            .method("corrosion_resistant").add("p_nitrochlorobenzene");
        r(REACTING).in("chemicals/p_nitrochlorobenzene", 1).in("chemicals/sodium_hydroxide", 1).fin("ethanol", B).out("p_nitrophenetole", 1)
            .out("salt", 1).temp("heated").add("p_nitrophenetole");
        r(REACTING).in("chemicals/p_nitrophenetole", 1).fin("hydrogen", 3 * B).fout("p_phenetidine", B).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("p_phenetidine");
        r(REACTING).fin("p_phenetidine", B).fin("acetone", 2 * B).cat("catalysts/ion_exchange_resin", ENZYME_RUNS).fout("ethoxyquin", B)
            .temp("heated").add("ethoxyquin");
        r(DISTILLING).fin("ethoxyquin", B).fout("ethoxyquin", 900).mode("vacuum_distillation").add("ethoxyquin_rectifying");
        // 338 B: kiln and fermenter gas washed in the tower
        r(ABSORBING).fin("carbon_dioxide", 2 * B).fin("water", B).fout("carbon_dioxide", 2 * B).add("carbon_dioxide_washing");
        // 339: Ullmann ether synthesis on copper at 200 °C
        r(REACTING).in("chemicals/phenol", 1).in("chemicals/sodium_hydroxide", 1).fin("chlorobenzene", B).cat("catalysts/copper", 64)
            .out("diphenyl_ether", 1).out("salt", 1).temp("heated").add("diphenyl_ether");
        recrystallizing("diphenyl_ether");
        // 340: sodium chlorate (undivided cell), chlorine dioxide from chlorate and hydrochloric acid, taken up in soda ash
        // and hydrogen peroxide as chlorite
        r(ELECTROLYZING).in("chemicals/salt", 1).fin("water", 3 * B).out("sodium_chlorate", 1).fout("hydrogen", 3 * B)
            .mode("electrooxidation").cat("catalysts/electrode", 64).add("sodium_chlorate");
        r(REACTING).in("chemicals/sodium_chlorate", 2).fin("hydrochloric_acid", 4 * B).fout("chlorine_dioxide", 2 * B).fout("chlorine", B)
            .out("salt", 2).method("corrosion_resistant").add("chlorine_dioxide");
        r(ABSORBING).in("chemicals/soda_ash", 1).fin("chlorine_dioxide", 2 * B).fin("hydrogen_peroxide", B)
            .fout("stabilized_chlorine_dioxide", 2 * B).fout("carbon_dioxide", B).add("stabilized_chlorine_dioxide");
        // 342: caprylic acid and glycerol, acid or lipase, under nitrogen (molecular distillation in group C)
        r(REACTING).fin("caprylic_acid", B).fin("glycerol", 2 * B).fin("sulfuric_acid", 50).out("glyceryl_monocaprylate", 1).src(45)
            .inert().temp("heated").add("glyceryl_monocaprylate");
        r(REACTING).fin("caprylic_acid", B).fin("glycerol", 2 * B).cat("enzymes/lipase", ENZYME_RUNS).out("glyceryl_monocaprylate", 1)
            .src(55).inert().temp("heated").add("glyceryl_monocaprylate_enzymatic");
        // 344 (optional route, phosgene): phosgene on activated carbon (P82), methyl chloroformate, dicarbonate in toluene
        r(GAS_REACTING).fin("carbon_monoxide", B).fin("chlorine", B).fout("phosgene", B).mode("gas_catalysis")
            .cat("catalysts/activated_carbon", 64).add("phosgene");
        r(REACTING).fin("phosgene", B).fin("methanol", B).fout("methyl_chloroformate", B).fout("hydrogen_chloride", B).temp("cooling")
            .add("methyl_chloroformate");
        r(REACTING).in("chemicals/sodium_hydroxide", 2).fin("methyl_chloroformate", 2 * B).fin("toluene", 100).fout("dimethyl_dicarbonate", B)
            .out("salt", 2).temp("cooling").add("dimethyl_dicarbonate");
        r(DISTILLING).fin("dimethyl_dicarbonate", B).fout("dimethyl_dicarbonate", 900).mode("vacuum_distillation")
            .add("dimethyl_dicarbonate_rectifying");
        // 345: water gas shifted on iron (P82), taken up in hot potash and boiled out, rectified
        r(GAS_REACTING).fin("carbon_monoxide", B).fin("water", B).fout("carbon_dioxide", B).fout("hydrogen", B).mode("gas_catalysis")
            .temp("heated").cat("catalysts/iron", 64).add("carbon_monoxide_shift");
        r(BOILING).in("chemicals/potassium_bicarbonate", 2).out("potassium_carbonate", 1).fout("carbon_dioxide", B).temp("heated")
            .add("carbon_dioxide_desorption");
        r(DISTILLING).fin("carbon_dioxide", B).fout("carbon_dioxide", 950).mode("cryogenic_separation").add("carbon_dioxide_rectifying");
        // 346 A: egg white with salt at pH 9.5, seeded and cooled; B: on cation resin, eluted with salt
        r(REACTING).in("materials/egg_white", 8).in("chemicals/salt", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B)
            .out("lysozyme", 1).temp("cooling").tier(2).add("lysozyme");
        r(REACTING).in("materials/egg_white", 8).in("chemicals/salt", 1).fin("water", B).cat("catalysts/ion_exchange_resin", ENZYME_RUNS)
            .out("lysozyme", 2).tier(2).add("lysozyme_ion_exchange");
        // 348, 349: Streptomyces albulus at pH 4 on glucose and ammonium sulfate, cation resin eluted with ammonia or acid
        r(FERMENTING).in("chemicals/glucose", 2).in("chemicals/ammonium_sulfate", 1).fin("water", 2 * B)
            .cat("cultures/streptomyces_albulus", CULTURE_RUNS, PURE).out("epsilon_polylysine", 1).src(40).sterile().mode("aerated")
            .add("epsilon_polylysine");
        r(REACTING).in("chemicals/epsilon_polylysine", 4).fin("ammonia", B).cat("catalysts/ion_exchange_resin", ENZYME_RUNS)
            .out("epsilon_polylysine", 3).rm(90).tier(2).add("epsilon_polylysine_ion_exchange");
        r(REACTING).in("chemicals/epsilon_polylysine", 4).fin("hydrochloric_acid", B).cat("catalysts/ion_exchange_resin", ENZYME_RUNS)
            .out("epsilon_polylysine_hydrochloride", 3).tier(2).add("epsilon_polylysine_hydrochloride");
        decolouring("epsilon_polylysine");
        sprayDrying("epsilon_polylysine");
        sprayDrying("epsilon_polylysine_hydrochloride");
    }
}

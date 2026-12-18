package com.tonywww.foodindustrial.content.recipes.chemical;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Basic inorganic chemicals the additive routes share (additives/04 §共用中间体与基础化学品): lime and salt, the
 * alkalis and mineral acids, nitrogen and sulfur chemistry, and the gases (water gas, methanol, ammonia, methane).
 */
public final class Inorganics extends Batch {
    private Inorganics(RecipeGen.Output out) {
        super(out, "chemical");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Inorganics(out).generate());
    }

    private void generate() {
        calcium();
        alkaliAndAcids();
        gases();
    }

    // ---- shared intermediates (04 §共用中间体与基础化学品) ----

    private void calcium() {
        r(GRINDING).in("materials/limestone", 1).out("calcium_carbonate", 1).src().add("calcium_carbonate");
        r(KILN).in("chemicals/calcium_carbonate", 1).out("quicklime", 1).fout("carbon_dioxide", B).mode("calcining").add("quicklime");
        r(KILN).in("materials/limestone", 1).out("quicklime", 1).src().fout("carbon_dioxide", B).src().mode("calcining")
            .add("quicklime_from_limestone");
        r(REACTING).in("chemicals/quicklime", 1).fin("water", B).out("slaked_lime", 1).add("slaked_lime");
        r(GRINDING).in("materials/rock_salt", 1).out("salt", 1).src().add("salt_from_rock_salt");
    }

    private void alkaliAndAcids() {
        // sodium hydroxide: causticizing (T1), chlor-alkali (T3)
        r(REACTING).in("chemicals/soda_ash", 1).in("chemicals/slaked_lime", 1).fin("water", B).out("sodium_hydroxide", 2)
            .out("calcium_carbonate", 1).add("sodium_hydroxide_causticizing");
        r(ELECTROLYZING).fin("brine", 2 * B).out("sodium_hydroxide", 2).fout("hydrogen", B).fout("chlorine", B).mode("chlor_alkali")
            .cat("catalysts/electrode", 64).add("chlor_alkali");
        // hydrochloric acid: absorbing hydrogen chloride (Leblanc byproduct, or burnt from H2 + Cl2)
        r(ABSORBING).fin("hydrogen_chloride", B).fin("water", B).fout("hydrochloric_acid", B).add("hydrochloric_acid");
        r(GAS_REACTING).fin("hydrogen", B).fin("chlorine", B).fout("hydrogen_chloride", 2 * B).mode("burning").add("hydrogen_chloride");
        // sulfuric acid: sulfur burnt (M10 at T1, M27 at T3); Ward (T1), lead chamber (T2), contact (T3)
        r(GAS_REACTING).in("chemicals/sulfur", 1).fout("sulfur_dioxide", B).add("sulfur_dioxide");
        r(GAS_REACTING).in("chemicals/sulfur", 2).in("chemicals/potassium_nitrate", 2).out("potassium_sulfate", 1)
            .fout("sulfur_trioxide", B).add("ward_process");
        r(ABSORBING).fin("sulfur_trioxide", B).fin("water", B).fout("sulfuric_acid", B).add("sulfuric_acid");
        r(ABSORBING).fin("sulfur_dioxide", B).fin("water", B).fout("sulfuric_acid", B).method("lead_chamber").add("lead_chamber_process");
        r(GAS_REACTING).fin("sulfur_dioxide", 2 * B).fout("sulfur_trioxide", 2 * B).mode("gas_catalysis").air()
            .cat("catalysts/vanadium", 64).add("contact_process");
        // nitric acid: saltpetre and sulfuric acid in the still (T1); ammonia oxidation (T3)
        r(DISTILLING).in("chemicals/potassium_nitrate", 1).fin("sulfuric_acid", B).fout("nitric_acid", B).out("potassium_bisulfate", 1)
            .add("nitric_acid_from_saltpetre");
        r(GAS_REACTING).fin("ammonia", B).fout("nitric_oxide", B).mode("gas_catalysis").air().cat("catalysts/platinum_gauze", 64)
            .add("ammonia_oxidation");
        r(GAS_REACTING).fin("nitric_oxide", B).fout("nitrogen_dioxide", B).mode("burning").air().add("nitrogen_dioxide");
        r(ABSORBING).fin("nitrogen_dioxide", 3 * B).fin("water", B).fout("nitric_acid", 2 * B).fout("nitric_oxide", B).add("nitric_acid");
        // sodium nitrate: nitratine (T1), nitric acid and soda (T2)
        r(CRYSTALLIZING).in("materials/nitratine", 1).fin("water", B).out("sodium_nitrate", 1).src().add("sodium_nitrate_from_nitratine");
        r(REACTING).in("chemicals/soda_ash", 1).fin("nitric_acid", 2 * B).out("sodium_nitrate", 2).fout("carbon_dioxide", B)
            .add("sodium_nitrate");
        // sodium hypochlorite (T3, cooled)
        r(REACTING).in("chemicals/sodium_hydroxide", 2).fin("chlorine", B).fin("water", B).fout("sodium_hypochlorite", B).out("salt", 1)
            .temp("cooling").add("sodium_hypochlorite");
        // acetaldehyde: ethanol dehydrogenated over copper (T3)
        r(REACTING).fin("ethanol", B).fout("acetaldehyde", B).fout("hydrogen", B).temp("high").cat("catalysts/copper", 64)
            .add("acetaldehyde");
        // glyoxylic acid: sucrose oxidized by nitric acid to oxalic acid, reduced at the cathode (T3);
        // a sixth of the nitric acid of the equation, the nitrogen dioxide goes back to the absorber
        r(REACTING).in("chemicals/sucrose", 1).fin("nitric_acid", 6 * B).out("oxalic_acid", 6).fout("nitrogen_dioxide", 6 * B)
            .temp("heated").method("corrosion_resistant").add("oxalic_acid");
        r(ELECTROLYZING).in("chemicals/oxalic_acid", 1).fin("water", B).fout("glyoxylic_acid", B).fout("oxygen", 500)
            .mode("electroreduction").cat("catalysts/electrode", 64).add("glyoxylic_acid");
    }

    private void gases() {
        // nitrogen: air through glowing charcoal, the carbon dioxide taken out by lime water (T2, M19 combustion)
        r(ABSORBING).in("materials/coal", 1).fout("nitrogen", 2 * B).src().fout("carbon_dioxide", B).src().mode("combustion")
            .add("nitrogen_by_combustion");
        // hydrogen and oxygen by electrolysis (T3)
        r(ELECTROLYZING).fin("water", 2 * B).fout("hydrogen", 2 * B).src().fout("oxygen", B).src().mode("water_electrolysis")
            .cat("catalysts/electrode", 64).add("water_electrolysis");
        // water gas (T3), methanol and ammonia synthesis (T3)
        r(GAS_REACTING).in("materials/coal", 1).fin("water", B).fout("carbon_monoxide", B).src().fout("hydrogen", B).src()
            .temp("high").add("water_gas");
        r(REACTING).fin("carbon_monoxide", B).fin("hydrogen", 2 * B).fout("methanol", B).pressure("high").temp("high")
            .cat("catalysts/copper", 64).add("methanol_synthesis");
        r(REACTING).fin("nitrogen", B).fin("hydrogen", 3 * B).fout("ammonia", 2 * B).mode("ammonia_synthesis").pressure("high")
            .temp("high").cat("catalysts/iron", 64).add("ammonia_synthesis");
        // methane: anaerobic digestion (M05) or coal coking, which leaves coke (2026-12-17, user; the earthen kiln's three item
        // outputs take it); hydrogen cyanide by the Andrussow process (optional route)
        r(FERMENTING).in("chemicals/glucose", 1).fin("water", B).fout("methane", 3 * B).src().fout("carbon_dioxide", 3 * B).src()
            .mode("anaerobic").add("biogas");
        r(KILN).in("materials/coal", 4).fout("coal_tar", B).fout("methane", B).src().out("coke", 3)
            .mode("dry_distillation").add("coal_coking");
        r(GAS_REACTING).fin("methane", 2 * B).fin("ammonia", 2 * B).fout("hydrogen_cyanide", 2 * B).mode("gas_catalysis").air()
            .cat("catalysts/platinum_gauze", 64).add("andrussow_process");
    }
}

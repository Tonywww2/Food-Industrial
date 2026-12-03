package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Glazing agents (GB 2760 D.14 被膜剂): additives/15 §C 271–280.
 */
public final class Glazing extends Batch {
    private Glazing(RecipeGen.Output out) {
        super(out, "additive/glazing");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Glazing(out).generate());
    }

    private void generate() {
        glazingAgents();
    }

    // ---- 271–280 glazing agents ----

    private void glazingAgents() {
        // 271 A: seedlac melted in a cloth bag over the stove; B: in ethanol, filtered, the ethanol recovered;
        // bleached: soda ash, hypochlorite, thrown down with acid
        r(BOILING).in("chemicals/seedlac", 2).out("shellac", 1).src().temp("heated").add("shellac");
        r(EXTRACTING).in("chemicals/seedlac", 2).fin("ethanol", B).out("shellac", 1).src(60).fout("ethanol", 900).src()
            .mode("solvent_extraction").add("shellac_by_ethanol");
        r(REACTING).in("chemicals/shellac", 4).in("chemicals/soda_ash", 1).fin("sodium_hypochlorite", B).fin("sulfuric_acid", B)
            .out("shellac", 3).rm(75).tier(2).add("shellac_bleaching");
        // 272: the vacuum distillate dewaxed in solvent (P12 + P07); A oleum and clay, B hydrotreated and stripped
        r(CRYSTALLIZING).fin("vacuum_gas_oil", B).fin("acetone", 500).out("paraffin_wax", 1).fout("dewaxed_oil", 600)
            .fout("acetone", 450).src().temp("freezing").add("solvent_dewaxing");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("dewaxed_oil", B).fin("sulfur_trioxide", 200).fout("liquid_paraffin", 800).src()
            .method("corrosion_resistant").add("liquid_paraffin_acid_refining");
        adsorbing("liquid_paraffin", "catalysts/diatomite", null);
        r(REACTING).fin("dewaxed_oil", B).fin("hydrogen", 2 * B).fout("liquid_paraffin", B).src().mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("liquid_paraffin_hydrotreating");
        r(DISTILLING).fin("liquid_paraffin", B).fout("liquid_paraffin", 950).mode("stripping").add("liquid_paraffin_stripping");
        // 273: diethanolamine (P60), dehydrated to morpholine, rectified; wax melted with oleic acid and morpholine,
        // emulsified in hot water
        r(REACTING).fin("ethylene_oxide", 2 * B).fin("ammonia", B).fout("diethanolamine", B).pressure("pressurized").temp("heated")
            .add("diethanolamine");
        r(REACTING).in("chemicals/sodium_hydroxide", 2).fin("diethanolamine", B).fin("sulfuric_acid", B).fout("morpholine", B)
            .out("sodium_sulfate", 1).temp("heated").method("corrosion_resistant").add("morpholine");
        r(DISTILLING).fin("morpholine", B).fout("morpholine", 900).add("morpholine_rectifying");
        r(REACTING).in("chemicals/carnauba_wax", 1, "food").fin("oleic_acid", 200, "food").fin("morpholine", 100, "food").fin("water", B)
            .fout("morpholine_fruit_wax", B).temp("heated").add("morpholine_fruit_wax");
        r(REACTING).in("chemicals/shellac", 1, "food").fin("oleic_acid", 200, "food").fin("morpholine", 100, "food").fin("water", B)
            .fout("morpholine_fruit_wax", B).temp("heated").add("morpholine_fruit_wax_from_shellac");
        // 274: pentaerythritol (P58, sodium formate in the mother liquor); esterified with rosin under nitrogen
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("acetaldehyde", B).fin("formaldehyde", 4 * B).out("pentaerythritol", 1)
            .out("sodium_formate", 1).add("pentaerythritol");
        recrystallizing("pentaerythritol");
        r(REACTING).in("chemicals/rosin", 4).in("chemicals/pentaerythritol", 1).out("rosin_pentaerythritol_ester", 1).inert()
            .temp("heated").add("rosin_pentaerythritol_ester");
        // 275 B: melted, filtered, decoloured; 280 is I20's beeswax
        decolouring("carnauba_wax");
        // 277: polyvinyl acetate alcoholysed in ethanol with caustic soda (P42), the ethyl acetate recovered
        r(REACTING).in("chemicals/polyvinyl_acetate", 4).in("chemicals/sodium_hydroxide", 1).fin("ethanol", 4 * B)
            .out("polyvinyl_alcohol", 4).fout("ethyl_acetate", 4 * B).src().add("polyvinyl_alcohol");
        // 278: Aureobasidium on saccharified starch (P55), decoloured, thrown down with ethanol
        r(FERMENTING).fin("liquefied_starch", 2 * B).fin("water", B).cat("cultures/aureobasidium", CULTURE_RUNS, PURE).out("pullulan", 1)
            .src(40).sterile().mode("aerated").add("pullulan");
        decolouring("pullulan");
        r(REACTING).in("chemicals/pullulan", 2).fin("ethanol", B).out("pullulan", 1).fout("ethanol", 800).src().tier(2)
            .add("pullulan_precipitating");
        // 279: ethylene glycol by hydrating ethylene oxide, rectified; ethoxylated to PEG 400 (P60)
        r(REACTING).fin("ethylene_oxide", B).fin("water", B).fout("ethylene_glycol", B).pressure("pressurized").temp("heated")
            .add("ethylene_glycol");
        r(DISTILLING).fin("ethylene_glycol", B).fout("ethylene_glycol", 900).add("ethylene_glycol_rectifying");
        r(REACTING).fin("ethylene_glycol", B).fin("ethylene_oxide", 8 * B).out("polyethylene_glycol", 1).mode("ethoxylation")
            .pressure("high").temp("heated").add("polyethylene_glycol");
        // 163 emulsion (P83, 2026-11-11, user): silicone oil, Span 60 and water under the high-shear head; the mixer takes two
        // fluids, so Tween 80 is left out (pending review)
        r(MIXING).in("chemicals/sorbitan_monostearate", 1, "food").fin("polydimethylsiloxane", B, "food").fin("water", 2 * B)
            .fout("polydimethylsiloxane_emulsion", 3 * B).mode("blending").method("emulsifying")
            .add("polydimethylsiloxane_emulsion");
    }
}

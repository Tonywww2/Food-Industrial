package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Antifoaming agents (GB 2760 D.3 消泡剂): additives/15 §A 163 polydimethylsiloxane.
 */
public final class Antifoaming extends Batch {
    private Antifoaming(RecipeGen.Output out) {
        super(out, "additive/antifoaming");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Antifoaming(out).generate());
    }

    private void generate() {
        antifoaming();
    }

    // ---- 163 polydimethylsiloxane ----

    private void antifoaming() {
        // silicon by carbothermal reduction in the arc furnace (P34): SiO2 + 2 C → Si + 2 CO
        r(KILN).in("materials/quartz", 1).in("materials/coke", 2).out("silicon", 1).fout("carbon_monoxide", 2 * B)
            .cat("catalysts/electrode", 16).temp("extreme").add("silicon");
        // methyl chloride by hydrochlorination of methanol over alumina (P82): CH4O + HCl → CH3Cl + H2O
        r(GAS_REACTING).fin("methanol", B).fin("hydrogen_chloride", B).fout("methyl_chloride", B).mode("gas_catalysis")
            .temp("heated").cat("catalysts/alumina", 64).add("methyl_chloride");
        // direct process in the fluidized bed on copper (P82): 2 CH3Cl + Si → C2H6Cl2Si; the crude silanes split as they leave
        r(GAS_REACTING).in("chemicals/silicon", 1).fin("methyl_chloride", 2 * B).fout("dimethyldichlorosilane", 800)
            .fout("methyltrichlorosilane", 100).fout("trimethylchlorosilane", 100).mode("fluidized_bed").temp("heated")
            .cat("catalysts/copper", 64).add("methylchlorosilanes");
        r(DISTILLING).fin("dimethyldichlorosilane", B).fout("dimethyldichlorosilane", 900).fout("methyltrichlorosilane", 100)
            .add("dimethyldichlorosilane_rectifying");
        // hydrolysis (lined reactor): 4 C2H6Cl2Si + 4 H2O → C8H24O4Si4 + 8 HCl; end-capper 2 C3H9ClSi + H2O → C6H18OSi2 + 2 HCl
        r(REACTING).fin("dimethyldichlorosilane", B).fin("water", B).fout("octamethylcyclotetrasiloxane", 250)
            .fout("hydrogen_chloride", 2 * B).method("corrosion_resistant").add("octamethylcyclotetrasiloxane");
        r(REACTING).fin("trimethylchlorosilane", 2 * B).fin("water", B).fout("hexamethyldisiloxane", B).fout("hydrogen_chloride", 2 * B)
            .method("corrosion_resistant").add("hexamethyldisiloxane");
        // base-catalysed ring-opening polymerization, end-capped; light ends stripped under vacuum
        r(REACTING).in("chemicals/potassium_hydroxide", 1).fin("octamethylcyclotetrasiloxane", 4 * B).fin("hexamethyldisiloxane", 100)
            .fout("polydimethylsiloxane", 4 * B).mode("polymerization").temp("heated").add("polydimethylsiloxane");
        r(DISTILLING).fin("polydimethylsiloxane", B).fout("polydimethylsiloxane", 900).fout("octamethylcyclotetrasiloxane", 100)
            .mode("vacuum_distillation").add("polydimethylsiloxane_stripping");
    }
}

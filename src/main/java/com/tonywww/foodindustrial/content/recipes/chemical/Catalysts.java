package com.tonywww.foodindustrial.content.recipes.chemical;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PURIFYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * The catalysts, adsorbents and ion-exchange resins the routes use, and the regeneration of the adsorbents (M25).
 */
public final class Catalysts extends Batch {
    private Catalysts(RecipeGen.Output out) {
        super(out, "chemical");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Catalysts(out).generate());
    }

    private void generate() {
        catalysts();
        purification();
        resinsAndCatalysts();
    }

    private void catalysts() {
        // activated carbon: charcoal or bone char activated in the rotary kiln (T2)
        r(KILN).in("materials/coal", 2).out("activated_carbon", 1).fout("carbon_dioxide", B).mode("activation").add("activated_carbon");
        r(REACTING).in("materials/nickel", 1).in("catalysts/diatomite", 1).in("chemicals/sodium_hydroxide", 1).out("nickel_catalyst", 2)
            .tier(2).add("nickel_catalyst");
        r(KILN).in("materials/iron", 4).in("chemicals/potassium_carbonate", 1).in("chemicals/alumina", 1).out("iron_catalyst", 4)
            .mode("melting").add("iron_catalyst");
        // cobalt acetate (11 问题 43): other mods' cobalt dissolved in glacial acetic acid with air in the stirred reactor, the
        // crystallization merged (no solution registered): 2 Co + 4 C2H4O2 + O2 → 2 Co(C2H3O2)2 + 2 H2O
        r(REACTING).in("materials/cobalt", 1).fin("acetic_acid", 2 * B, "90").out("cobalt_acetate", 1).fout("minecraft:water", B)
            .temp("heated").air().tier(2).add("cobalt_acetate");
        r(REACTING).in("materials/rhodium", 1).in("chemicals/iodine", 2).out("rhodium_iodide_catalyst", 2).temp("heated").tier(2)
            .add("rhodium_iodide_catalyst");
        r(KILN).in("materials/platinum", 2).in("materials/rhodium", 1).out("platinum_gauze", 2).mode("melting").add("platinum_gauze");
        // sodium tungstate (additives/08 §C 催化剂与助剂: other mods' tungsten, 11 问题 4): the metal dissolved in caustic soda with air
        // in the stirred reactor, as the cobalt acetate (2026-12-16 reading): 2 W + 4 NaOH + 3 O2 → 2 Na2WO4 + 2 H2O
        r(REACTING).in("materials/tungsten", 1).in("chemicals/sodium_hydroxide", 2).out("sodium_tungstate", 1).fout("minecraft:water", B)
            .temp("heated").air().tier(2).add("sodium_tungstate");
        // the contact catalyst: vanadium roasted on a diatomite carrier like the other metal catalysts (D6, 2026-12-15, user; 2 + 1 → 2
        // as the copper catalyst)
        r(KILN).in("materials/vanadium", 2).in("catalysts/diatomite", 1).out("vanadium_pentoxide", 2).mode("roasting").add("vanadium_pentoxide");
        r(KILN).in("materials/gold", 1).in("catalysts/diatomite", 1).out("noble_metal_catalyst", 2).mode("melting")
            .add("noble_metal_catalyst_from_gold");
        r(KILN).in("materials/palladium", 1).in("catalysts/diatomite", 1).out("noble_metal_catalyst", 2).mode("melting")
            .add("noble_metal_catalyst_from_palladium");
        r(REACTING).in("materials/copper", 2).in("catalysts/diatomite", 1).out("copper_catalyst", 2).temp("heated").tier(2)
            .add("copper_catalyst");
        // copper sulfate: 2 Cu + 2 H2SO4 + O2 → 2 CuSO4 + 2 H2O (22)
        r(REACTING).in("materials/copper", 1).fin("sulfuric_acid", B).out("copper_sulfate", 1).temp("heated").air().add("copper_sulfate");
    }

    /** Regeneration of the adsorbents (M25) and the decolouring that later steps share. */
    private void purification() {
        r(PURIFYING).fin("water", B).fout("minecraft:water", 800).mode("regeneration").cat("catalysts/activated_carbon", 4)
            .add("activated_carbon_regeneration");
        r(PURIFYING).fin("hydrochloric_acid", 500).fout("brine", 500).mode("regeneration").cat("catalysts/ion_exchange_resin", 4)
            .add("ion_exchange_resin_regeneration");
    }

    private void resinsAndCatalysts() {
        r(REACTING).in("chemicals/vanadium_pentoxide", 1).fin("phosphoric_acid", B).out("vpo_catalyst", 2).temp("heated").tier(2)
            .add("vpo_catalyst");
        r(REACTING).in("materials/silver", 1).in("chemicals/alumina", 1).out("silver_catalyst", 2).temp("heated").tier(2)
            .add("silver_catalyst");
        // the metathesis catalyst (08 §C 催化剂与助剂, 2026-12-17 user): the tungsten carbene of industrial ethenolysis,
        // made like the silver catalyst (W on alumina) and used up by count
        r(REACTING).in("materials/tungsten", 1).in("chemicals/alumina", 1).out("metathesis", 2).temp("heated").tier(2)
            .add("metathesis_catalyst");
        r(REACTING).in("materials/zinc", 1).fin("hydrochloric_acid", 2 * B).out("zinc_chloride", 1).fout("hydrogen", B)
            .add("zinc_chloride");
        // the resins (36, 62) from styrene (11 问题 43): suspension polymerization with toluene as porogen, the toluene stripped
        // off (merged; divinylbenzene left out, game simplification); polystyrene (441) sulfonated for ion exchange
        r(REACTING).fin("styrene", B).fin("toluene", 500).fin("water", B).out("macroporous_resin", 4).fout("toluene", 450)
            .mode("polymerization").temp("heated").add("macroporous_resin");
        r(REACTING).in("chemicals/polystyrene", 4).fin("sulfuric_acid", B).out("ion_exchange_resin", 4).temp("heated")
            .method("corrosion_resistant").add("ion_exchange_resin");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("methanol", B).out("sodium_methoxide", 1).add("sodium_methoxide");
    }
}

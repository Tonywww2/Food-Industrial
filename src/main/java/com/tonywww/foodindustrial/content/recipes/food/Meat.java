package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;

/** Meat products and shared cuts (foods/17). The curing mix is evaluated before marinating. */
final class Meat extends FoodSteps {
    private static final String PORK = "materials/raw_pork";
    private static final String BEEF = "materials/raw_beef";
    private static final String MINCE = "materials/minced_pork";
    private static final String DUCK = "materials/duck";
    private static final String RAW_SALTED = "materials/raw_salted_pork";
    private static final String EDIBLE = "casings/edible";
    private static final String RETENTION = "color:color_retention";
    private static final String TEXTURE = "state:humectant,thickener";
    private static final String ANTIOXIDANT = "preservation:antioxidant";
    private static final String LIGHT_SOY = "light_soy_sauce";
    private static final String WINE = "cooking_wine";

    private Meat(RecipeGen.Output out) {
        super(out, "food/meat");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Meat(out).generate());
    }

    private void generate() {
        cuts();
        curedMeat();
        hamAndSausages();
        roastsAndBraisedMeat();
        homeCooking();
        driedMeat();
        logMachineOnly();
    }

    private Step blend() {
        return step(MIXING, "blending");
    }

    private void stuff(String id, String input, String casing) {
        step(CUTTING, "stuffing").semi(id + "|" + input, 4).in(casing, 1).tool("molds/stuffing_nozzle")
            .sout(id + "|stuffed", 4).add(id + "_stuffed");
    }

    private void chop(String id, String stage) {
        step(CUTTING, "chopping").semi(id + "|meat_mix", 4).tool(KNIFE).sout(id + "|" + stage, 4).add(id + "_" + stage);
    }

    private void cuts() {
        step(CUTTING, "chopping").in(BEEF, 1).tool(KNIFE).out("minced_beef", 1).add("minced_beef");
        step(CUTTING, "slicing").in("materials/small_intestine", 1).tool(KNIFE)
            .sout("natural_casing|scraped", 1).add("natural_casing_scraped");
        blend().semi("natural_casing|scraped", 1).in(SALT, 1).out("natural_casing", 4).add("natural_casing");
        blend().in(PORK, 4).in(SALT, 1).sout("raw_salted_pork|salted", 4).quality(RETENTION).add("raw_salted_pork_salted");
        marinate().semi("raw_salted_pork|salted", 4).out("raw_salted_pork", 4).add("raw_salted_pork");
    }

    /** §3. Raw stages stay in the production chain until boiled or steamed. */
    private void curedMeat() {
        dry().in(RAW_SALTED, 4).sout("la_rou|air_dried", 4).add("la_rou_air_dried");
        smoke(false).semi("la_rou|air_dried", 4).sout("la_rou|raw", 4).add("la_rou_raw");
        boil().semi("la_rou|raw", 4).fin(WATER, BOTTLE).out("la_rou", 4).add("la_rou");
        boil().in(RAW_SALTED, 4).fin(WATER, BOTTLE).out("salted_pork", 4).add("salted_pork");

        blend().in(PORK, 4).in(SALT, 1).in(SUGAR, 1).fin(LIGHT_SOY, BOTTLE)
            .sout("lap_cheong|meat_mix", 4).quality(RETENTION).add("lap_cheong_meat_mix");
        stuff("lap_cheong", "meat_mix", EDIBLE);
        dry().semi("lap_cheong|stuffed", 4).sout("lap_cheong|raw", 4).add("lap_cheong_raw");
        steam().semi("lap_cheong|raw", 4).out("lap_cheong", 4).add("lap_cheong");

        blend().in(DUCK, 1).in(SALT, 1).sout("salted_duck|salted", 1).quality().add("salted_duck_salted");
        marinate().semi("salted_duck|salted", 1).fin("brine", BOTTLE).sout("salted_duck|brined", 1).add("salted_duck_brined");
        dry().semi("salted_duck|brined", 1).sout("salted_duck|raw", 1).add("salted_duck_raw");
        boil().semi("salted_duck|raw", 1).fin(WATER, BOTTLE).out("salted_duck", 4).add("salted_duck");

        blend().in("materials/pork_hind_leg", 1).in(SALT, 2).sout("jinhua_ham|salted", 1).quality().add("jinhua_ham_salted");
        marinate().semi("jinhua_ham|salted", 1).sout("jinhua_ham|cured", 1).add("jinhua_ham_cured");
        r(CURING).mode("aging").tier(0).semi("jinhua_ham|cured", 1).sout("jinhua_ham|raw", 1).add("jinhua_ham_raw");
        steam().semi("jinhua_ham|raw", 1).out("jinhua_ham", 8).add("jinhua_ham");
    }

    /** §4. Only the PVDC casing is discarded. The other sausages take either edible casing. */
    private void hamAndSausages() {
        blend().in(PORK, 4).in(SALT, 1).in(SUGAR, 1).fin(WATER, BOTTLE).sout("western_ham|curing_mix", 4)
            .quality(RETENTION, TEXTURE, ANTIOXIDANT).add("western_ham_curing_mix");
        marinate().semi("western_ham|curing_mix", 4).sout("western_ham|cured", 4).add("western_ham_cured");
        boil().semi("western_ham|cured", 4).fin(WATER, BOTTLE).cat("molds/ham_mold", MOLD).out("western_ham", 4).add("western_ham");

        blend().in(PORK, 4).in(SALT, 1).in(SUGAR, 1).sout("bacon|salted", 4).quality(RETENTION).add("bacon_salted");
        marinate().semi("bacon|salted", 4).sout("bacon|cured", 4).add("bacon_cured");
        smoke(true).semi("bacon|cured", 4).out("bacon", 4).add("bacon");

        blend().in(MINCE, 2).in("materials/minced_beef", 2).in("materials/ice", 1).in(SALT, 1).sout("frankfurter|meat_mix", 4)
            .quality(RETENTION, "state:humectant", "taste:savory_flavoring,smoky_flavoring", ANTIOXIDANT).add("frankfurter_meat_mix");
        chop("frankfurter", "meat_paste");
        stuff("frankfurter", "meat_paste", EDIBLE);
        smoke(true).semi("frankfurter|stuffed", 4).sout("frankfurter|smoked", 4).add("frankfurter_smoked");
        boil().semi("frankfurter|smoked", 4).fin(WATER, BOTTLE).out("frankfurter", 4).add("frankfurter");

        blend().in(MINCE, 4).in(STARCH, 1).in(SALT, 1).in("materials/ice", 1).sout("luncheon_meat|meat_mix", 4)
            .quality(RETENTION, TEXTURE).add("luncheon_meat_meat_mix");
        chop("luncheon_meat", "meat_paste");
        step(PACKAGING, null).semi("luncheon_meat|meat_paste", 4).in(TIN_CAN, 1).sout("luncheon_meat|canned", 1)
            .add("luncheon_meat_canned");
        retort("luncheon_meat");

        blend().in(MINCE, 4).in(STARCH, 1).in(SALT, 1).in(SUGAR, 1).in("materials/ice", 1).sout("ham_sausage|meat_mix", 4)
            .quality("color:color_retention,colorant", TEXTURE, "taste:flavor_enhancer,savory_flavoring").add("ham_sausage_meat_mix");
        chop("ham_sausage", "meat_paste");
        stuff("ham_sausage", "meat_paste", "containers/plastic_casing");
        boil().semi("ham_sausage|stuffed", 4).fin(WATER, BOTTLE).out("ham_sausage", 4).add("ham_sausage");
    }

    private void roastsAndBraisedMeat() {
        blend().in(PORK, 4).in(SUGAR, 1).in(SALT, 1).fin(LIGHT_SOY, BOTTLE).fin("maltose_syrup", BOTTLE)
            .sout("char_siu|curing_mix", 4).quality("color:colorant").add("char_siu_curing_mix");
        marinate().semi("char_siu|curing_mix", 4).sout("char_siu|cured", 4).add("char_siu_cured");
        oven("char_siu|cured", "char_siu", 1);

        boil().in(DUCK, 1).fin(WATER, BOTTLE).sout("roast_duck|scalded", 1).add("roast_duck_scalded");
        blend().semi("roast_duck|scalded", 1).in(SALT, 1).fin("maltose_syrup", BOTTLE)
            .sout("roast_duck|glazed", 1).quality().add("roast_duck_glazed");
        marinate().semi("roast_duck|glazed", 1).sout("roast_duck|air_dried", 1).add("roast_duck_air_dried");
        bake().semi("roast_duck|air_dried", 1).out("roast_duck", 4).add("roast_duck");

        braise().in(BEEF, 4).fin("master_stock", B).out("braised_beef_shank", 4).add("braised_beef_shank");
        braise().in(DUCK, 1).fin(SOY_SAUCE, BOTTLE).in(SUGAR, 1).fin(WATER, 750).out("soy_braised_duck", 4).add("soy_braised_duck");
        boil().in("materials/raw_chicken", 4).in("materials/ginger", 1).fin(WATER, B)
            .sout("white_cut_chicken|cooked_chicken", 4).add("white_cut_chicken_cooked");
        chill().semi("white_cut_chicken|cooked_chicken", 4).in("materials/ice", 1).out("white_cut_chicken", 4).add("white_cut_chicken");
        braise().in("materials/chicken_feet", 4).fin("master_stock", B).out("braised_chicken_feet", 4).add("braised_chicken_feet");
    }

    private void homeCooking() {
        simmer().in(PORK, 4).in(SUGAR, 1).fin(COOKING_OIL, BOTTLE).sout("red_braised_pork|browned", 4).add("red_braised_pork_browned");
        braise().semi("red_braised_pork|browned", 4).fin(WINE, BOTTLE).fin(SOY_SAUCE, BOTTLE).fin(WATER, 500)
            .out("red_braised_pork", 4).add("red_braised_pork");
        braise().in(PORK, 4).fin(WINE, 500).fin(SOY_SAUCE, BOTTLE).in(SUGAR, 1).sout("dongpo_pork|braised", 4).add("dongpo_pork_braised");
        steam().semi("dongpo_pork|braised", 4).out("dongpo_pork", 4).add("dongpo_pork");

        blend().in(MINCE, 4).in(EGG, 1).in(STARCH, 1).fin(WINE, BOTTLE).fin(LIGHT_SOY, BOTTLE)
            .sout("lions_head|meat_mix", 4).quality().add("lions_head_meat_mix");
        step(FORMING, "molding").semi("lions_head|meat_mix", 4).sout("lions_head|raw_balls", 4).add("lions_head_raw_balls");
        fry().semi("lions_head|raw_balls", 4).fin(COOKING_OIL, BOTTLE).sout("lions_head|fried_balls", 4).add("lions_head_fried_balls");
        braise().semi("lions_head|fried_balls", 4).fin(SOY_SAUCE, BOTTLE).in(SUGAR, 1).fin(WATER, 500).out("lions_head", 4).add("lions_head");

        blend().in(MINCE, 4).in(STARCH, 1).in(SALT, 1).in(SUGAR, 1).sout("pork_balls|meat_mix", 4).quality().add("pork_balls_meat_mix");
        chop("pork_balls", "meat_emulsion");
        step(FORMING, "molding").semi("pork_balls|meat_emulsion", 4).sout("pork_balls|raw_balls", 4).add("pork_balls_raw_balls");
        boil().semi("pork_balls|raw_balls", 4).fin(WATER, BOTTLE).out("pork_balls", 8).add("pork_balls");

        boil().in("materials/pork_skin", 4).in(SALT, 1).fin(WATER, B).sout("pork_skin_jelly|skin_broth", 4).add("pork_skin_jelly_broth");
        chill().semi("pork_skin_jelly|skin_broth", 4).out("pork_skin_jelly", 4).add("pork_skin_jelly");
    }

    private void driedMeat() {
        boil().in(PORK, 4).fin(WINE, BOTTLE).fin(WATER, B).sout("pork_floss|cooked_meat", 4).add("pork_floss_cooked");
        step(CUTTING, "slicing").semi("pork_floss|cooked_meat", 4).tool(KNIFE).sout("pork_floss|shredded", 4).add("pork_floss_shredded");
        simmer().semi("pork_floss|shredded", 4).fin(LIGHT_SOY, BOTTLE).fin(COOKING_OIL, BOTTLE)
            .sout("pork_floss|bulk", 2).add("pork_floss_bulk");
        pack("pork_floss", "pork_floss|bulk", 2, PLASTIC_BAG);

        fry().in(BEEF, 4).fin(COOKING_OIL, BOTTLE).sout("beef_jerky|fried_strips", 4).add("beef_jerky_fried_strips");
        braise().semi("beef_jerky|fried_strips", 4).fin("master_stock", B).sout("beef_jerky|braised_strips", 4).add("beef_jerky_braised");
        jerky("beef_jerky", "braised_strips");

        blend().in(MINCE, 4).in(SUGAR, 1).fin("fish_sauce", BOTTLE).sout("pork_jerky|meat_mix", 4).quality().add("pork_jerky_meat_mix");
        step(FORMING, "sheeting").semi("pork_jerky|meat_mix", 4).sout("pork_jerky|meat_sheet", 4).add("pork_jerky_meat_sheet");
        jerky("pork_jerky", "meat_sheet");
    }

    private void jerky(String id, String stage) {
        bake().semi(id + "|" + stage, 1).sout(id + "|bulk", 1).vanilla("campfire", "furnace", "smoker").tier(0).add(id + "_bulk");
        pack(id, id + "|bulk", 4, PLASTIC_BAG);
    }
}

package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.FoodCrafting;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.ContentRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;

import java.util.ArrayList;
import java.util.List;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BAKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.COOKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FUMIGATING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.STERILIZING;

/**
 * What the finished-product recipes share (foods/08 §2): the amounts, containers, molds and ingredient tags of the
 * cards, the bottling and packing of a product (R29), and the steps written both for a machine and, when the grid can
 * hold them, for the crafting table ({@code foodindustrial:food_crafting}; T0 of R19, R20, R26, R27 and R29).
 * <p>
 * Steps the T0 hand devices can do carry stirs (the pots) or need no more than the crock, rack, tray, mortar or leaching
 * barrel offer, and start at T0; the others at T1 (or where their device is). The T0 ways: the pots boil, steam, fry and
 * pasteurize with stirs; the crock proofs, marinates, steeps, settles and chills; the drying rack dries and, in the
 * cold, freezes; campfire, furnace and smoker bake what goes in one and comes out one; the crafting table does the rest
 * that it can hold (nine slots; knives and molds stay in the grid, brewer's yeast is used up, 2026-11-19 user). Amounts
 * are the cards'; what the cards leave open is a game setting: water to boil in a bottle (250 mB), 50 mB of oil to a
 * frying, 64 runs of a mold or knife in a machine, 8 of the yeast (foods/09 opening, I47, I49).
 */
abstract class FoodSteps extends Batch {
    static final String NS = ModInfo.MOD_ID;
    /** One bottle or jar of a liquid product (foods/09 §1). */
    static final int BOTTLE = 250;
    /** Stirs of a pot step (as the T0 chains of I12). */
    static final int STIRS = 8;
    /** Actions of the mortar. */
    static final int GRIND = 8;
    /** Runs of activated carbon in the leaching barrel or the adsorption column (game setting). */
    static final int CARBON_RUNS = 16;
    static final String SALT = "salt_position";
    static final String GLASS_BOTTLE = "containers/glass_bottle";
    static final String GLASS_JAR = "containers/glass_jar";
    static final String PAPER_BAG = "containers/paper_bag";
    static final String TABLET_DIE = "molds/tablet_die";
    static final String GRANULATING_SCREEN = "molds/granulating_screen";
    /** Flavourings of the second batch (I48, foods/11 §4): the taste item of a card that names a flavouring type. */
    static final String DAIRY = "dairy_flavoring";
    static final String SAVORY = "savory_flavoring";
    /** Runs of a mold or knife in a machine (as the tablet die, I47). */
    static final int MOLD = 64;
    /** Oil one frying takes (game setting; the cards name the oil only). */
    static final int FRY_OIL = 50;
    static final String WATER = "water";
    static final String MILK = "milk";
    /** 食用油（植物油标签）, foods/13 §3.6. */
    static final String OIL = "vegetable_oil";
    /** 枧水: soda lye or potash lye (foods/08 §5). */
    static final String KANSUI = "kansui";
    /** 蓬灰 (plant ash) or potassium carbonate (foods/13 §3.3). */
    static final String LAMIAN_ALKALI = "lamian_alkali";
    static final String YEAST = "cultures/yeast";
    static final String KNIFE = "knives";
    static final String FLOUR = "materials/wheat_flour";
    static final String SUGAR = "chemicals/sucrose";
    static final String EGG = "materials/egg";
    /** 鸭蛋或鸡蛋 (foods/16 §1.1): duck eggs, this mod's and other mods', or hen eggs. */
    static final String POULTRY_EGGS = "poultry_eggs";
    static final String STARCH = "chemicals/starch";
    static final String SODA = "chemicals/sodium_bicarbonate";
    static final String BUTTER = "foods/butter";
    static final String LARD = "foods/lard";
    static final String SHORTENING = "foods/shortening";
    static final String FILLING_MOLD = "molds/filling_mold";
    static final String STRETCHING_MOLD = "molds/stretching_mold";
    static final String EXTRUSION_DIE = "molds/extrusion_die";
    static final String SCREEN = "molds/granulating_screen";
    static final String CAKE_MOLD = "molds/cake_mold";
    static final String LOAF_PAN = "molds/loaf_pan";
    static final String TART_PAN = "molds/tart_pan";
    static final String BAKING_IRON = "molds/baking_iron";
    static final String MOONCAKE_MOLD = "molds/mooncake_mold";
    static final String PLASTIC_BAG = "containers/plastic_bag";
    static final String COOKING_OIL = "foods/cooking_oil";
    static final String SOY_SAUCE = "foods/soy_sauce";
    static final String TIN_CAN = "containers/tin_can";
    /** Batch 4's mold and container (foods/15 §1.2, foods/16 §1.2, §1.3; registered by I40). */
    static final String CHEESE_MOLD = "molds/cheese_mold";
    static final String POPSICLE_MOLD = "molds/popsicle_mold";
    static final String PAPER_CUP = "containers/paper_cup";
    /** One stick to a popsicle or ice cream bar, an ordinary input (machines/05 §7 #6): vanilla sticks, other mods' wooden rods. */
    static final String STICK = "materials/stick";
    /** Batch 6's molds (foods/19 §1.3, foods/20 §1; registered by I40). */
    static final String TOFU_MOLD = "molds/tofu_mold";
    static final String CHOCOLATE_MOLD = "molds/chocolate_mold";
    static final String HARD_CANDY_MOLD = "molds/hard_candy_mold";
    static final String LOLLIPOP_MOLD = "molds/lollipop_mold";
    static final String STARCH_MOGUL = "molds/starch_mogul";
    static final String PANNING_DRUM = "molds/panning_drum";
    /** 蘑菇（棕色或红色）, foods/19 §6.6: the brown mushroom tag and vanilla red mushrooms (I52). */
    static final String PICKLING_MUSHROOMS = "pickling_mushrooms";
    /** The gypsum of douhua: gypsum or plaster of Paris (foods/19 §5.4, 2026-12-15 user). */
    static final String GYPSUM_COAGULANTS = "gypsum_coagulants";
    static final String VINEGAR = "foods/vinegar";
    /** 玉米糖浆 is the glucose syrup of batch 1 (foods/09 §4.7). */
    static final String CORN_SYRUP = "glucose_syrup";
    /** 乳酸菌: the lactic culture (老卤) of the T0 chains (foods/19 §4.1). */
    static final String LACTIC_CULTURE = "cultures/lactobacillus";
    /** The cards' quality items (foods/04 §2): the classes each card names, so that no other step's input passes as an additive. */
    static final String LEAVENED = "state:leavening,sodium_acid_pyrophosphate";
    static final String FRUITY = "taste:fruity_flavoring";
    /** Batch 7's containers and mold (foods/21 §1.2, foods/22 §1.2; registered by I40). */
    static final String ALUMINUM_CAN = "containers/aluminum_can";
    static final String PET_BOTTLE = "containers/pet_bottle";
    static final String TEA_BAG = "containers/tea_bag";
    static final String OAK_BARREL = "molds/oak_barrel";
    /** The one pomace and the one residue of the batch-7 by-products (2026-12-15 user, I53; names to review). */
    static final String POMACE = "pomace";
    static final String RESIDUE = "residue";
    /** The semi-finished stage of a bottle sealed before it is sterilized, and of a can or jar. */
    static final String SEALED = "sealed";
    static final String CANNED = "canned";

    /** The crafting-table steps of this class, written beside its machine steps. */
    final Workbench bench;
    /** Steps the crafting table cannot take (more than nine slots), for the record. */
    private final List<String> machineOnly = new ArrayList<>();

    FoodSteps(RecipeGen.Output out, String prefix) {
        super(out, prefix);
        bench = new Workbench(out.sink(), prefix, FoodCrafting.CODEC);
    }

    /** Logs the steps the crafting table cannot take. */
    void logMachineOnly() {
        ModInfo.LOGGER.debug("{}: crafting table cannot take {}", getClass().getSimpleName(), machineOnly);
    }

    /** R29: a bottle of a liquid product from its bulk fluid. */
    void bottle(String product, String fluid) {
        bottle(product, fluid, GLASS_BOTTLE);
    }

    void bottle(String product, String fluid, String container) {
        r(PACKAGING).fin(fluid, BOTTLE).in(container, 1).out(product, 1).add(product + "_packaging");
    }

    /**
     * R29 of a liquid product both ways: {@link #BOTTLE} mB of the bulk fluid into a container in a machine; a bucket of it
     * into four containers on the crafting table, the bucket coming back.
     */
    void fill(String product, String container) {
        bottle(product, product, container);
        bench.of(PACKAGING).in(NS + ":" + product + "_bucket", 1).in(container, 4).out(product, 4).add(product + "_packaging");
    }

    /**
     * R29 of a liquid product sterilized after filling: {@link #BOTTLE} mB of the bulk fluid into a container, sealed as
     * {@code product|stage}, in a machine; a bucket into four on the crafting table, the bucket coming back.
     */
    void seal(String product, String container, String stage) {
        r(PACKAGING).fin(product, BOTTLE).in(container, 1).sout(product + "|" + stage, 1).add(product + "_" + stage);
        bench.of(PACKAGING).in(NS + ":" + product + "_bucket", 1).in(container, 4).sout(product + "|" + stage, 4)
            .add(product + "_" + stage);
    }

    /** R29 and R21: a liquid product bottled or canned, then pasteurized (the pots from T0). */
    void sealAndPasteurize(String product, String container) {
        String stage = container.equals(GLASS_BOTTLE) || container.equals(PET_BOTTLE) ? SEALED : CANNED;
        seal(product, container, stage);
        pasteurize().semi(product + "|" + stage, 1).out(product, 1).add(product);
    }

    /** R29 and R21: a low-acid liquid product canned or jarred, then retorted under pressure (M53, T2). */
    void sealAndRetort(String product, String container) {
        seal(product, container, CANNED);
        retort(product);
    }

    /** R19 blending into a fluid: the hand-cranked churn and the mixer (machines only; the crafting table gives no fluids). */
    ContentRecipe blendFluid() {
        return r(MIXING).mode("blending");
    }

    /** R12 carbonation under pressure: the absorption tower (T2; no atmospheric carbonation in the steeping vat, 2026-12-15 user). */
    ContentRecipe carbonate() {
        return r(ABSORBING).mode("carbonation").pressure("pressurized");
    }

    /** R29: a solid product packed from its last semi-finished stage. */
    void jar(String product, String semi, String container) {
        r(PACKAGING).semi(semi, 1).in(container, 1).out(product, 1).add(product + "_packaging");
    }

    // ---- the devices of each step ----

    /** R22 steaming: the pots with stirs from T0, the boiling stove, the cooker-fryer. */
    ContentRecipe steam() {
        return r(COOKING).mode("steaming").temp("heated").manual(STIRS).tier(0);
    }

    /** R22 boiling in water. */
    ContentRecipe boil() {
        return r(COOKING).mode("water_boiling").temp("heated").manual(STIRS).tier(0);
    }

    /** R24 frying: the pots from T0, the boiling stove, the cooker-fryer. */
    ContentRecipe fry() {
        return r(FRYING).temp("heated").manual(STIRS).tier(0);
    }

    /** R21: low-acid cans need the pressurized retort of M53 (foods/07 §7). */
    void retort(String product) {
        r(STERILIZING).mode("retorting").temp("heated").pressure("pressurized").tier(2)
            .semi(product + "|canned", 1).out(product, 1).add(product);
    }

    /** R08 in the T1 drying room. Only hot smoking requires heat. */
    ContentRecipe smoke(boolean hot) {
        ContentRecipe recipe = r(FUMIGATING).tier(1);
        return hot ? recipe.temp("heated") : recipe;
    }

    /** R25 proofing: the crock from T0, the fermentation vat, the aging cellar. */
    ContentRecipe proof() {
        return r(CURING).mode("proofing").tier(0);
    }

    /** R07 drying: the drying rack from T0, the drying room and the dryer. */
    ContentRecipe dry() {
        return r(DRYING).tier(0);
    }

    /** R28 quick freezing: the drying rack out in a cold biome (T0), the ice-salt freezer, the freezing unit. */
    ContentRecipe freeze() {
        return r(CHILLING).mode("quick_freezing").temp("freezing").tier(0);
    }

    /** R22 braising in a liquid: the pots with stirs from T0, the boiling stove, the cooker-fryer. */
    ContentRecipe braise() {
        return r(COOKING).mode("braising").temp("heated").manual(STIRS).tier(0);
    }

    /** R21 pasteurizing: the pots with stirs from T0, the boiling stove, the homogenizer-sterilizer. */
    ContentRecipe pasteurize() {
        return r(STERILIZING).mode("pasteurizing").temp("heated").manual(STIRS).tier(0);
    }

    /** R11 curdling over heat: the pots with stirs from T0, the boiling stove, the stirred reactor. */
    ContentRecipe curdle() {
        return r(REACTING).mode("curdling").temp("heated").manual(STIRS).tier(0);
    }

    /** R11 coagulating over heat (tofu, foods/19 §5): the pots with stirs from T0, the boiling stove, the stirred reactor. */
    ContentRecipe coagulate() {
        return r(REACTING).mode("coagulating").temp("heated").manual(STIRS).tier(0);
    }

    /** R21 boiling-water bath of a sealed high-acid can or jar ({@code product|canned}): the pots from T0 (foods/19 opening). */
    void waterBath(String product) {
        r(STERILIZING).mode("retorting").temp("heated").manual(STIRS).tier(0).semi(product + "|canned", 1).out(product, 1).add(product);
    }

    /** R23 pan roasting: the iron pot with stirs from T0, the boiling stove, the ovens. */
    ContentRecipe panRoast() {
        return r(BAKING).mode("pan_roasting").temp("heated").manual(STIRS).tier(0);
    }

    /** R25 aging: the crock from T0, the fermentation vat, the aging cellar. */
    ContentRecipe age() {
        return r(CURING).mode("aging").tier(0);
    }

    /** R05 boiling down: the pots with stirs from T0, the boiling stove, the evaporating crystallizer. */
    ContentRecipe simmer() {
        return r(BOILING).temp("heated").manual(STIRS).tier(0);
    }

    /** R16 fermenting: the crock from T0, the fermentation vat, the aging cellar. */
    ContentRecipe ferment() {
        return r(FERMENTING).tier(0);
    }

    /** R25 marinating: the crock from T0, the fermentation vat, the aging cellar. */
    ContentRecipe marinate() {
        return r(CURING).mode("marinating").tier(0);
    }

    /** R28 chilling: the crock in a cold biome or next to ice (T0), the ice-salt freezer on ice, the freezing unit. */
    ContentRecipe chill() {
        return r(CHILLING).mode("chilling").temp("cooling").tier(0);
    }

    /** R28 churn freezing: the ice-salt freezer on ice and salt (T1), the freezing unit. */
    ContentRecipe churnFreeze() {
        return r(CHILLING).mode("churn_freezing").temp("freezing");
    }

    /** R07 spray drying of a heat-sensitive liquid: the spray drying tower (T3). */
    ContentRecipe sprayDry() {
        return r(DRYING).temp("heated").heat("sensitive").tier(3);
    }

    /** R23 baking: the brick oven and the baking line (T1). */
    ContentRecipe bake() {
        return r(BAKING).mode("baking").temp("heated");
    }

    /** R23 baking of one item into one item: campfire, furnace and smoker as well (T0, machines/05 §2.3). */
    void oven(String semi, String product, int count) {
        bake().semi(semi, 1).out(product, count).vanilla("campfire", "furnace", "smoker").tier(0).add(product);
    }

    /** R29: one packed product from {@code count} of a semi-finished stage and a container (machine and crafting table). */
    void pack(String product, String semi, int count, String container) {
        step(PACKAGING, null).semi(semi, count).in(container, 1).out(product, 1).add(product + "_packaging");
    }

    /** A step of R19, R20, R26, R27 or R29: the machine recipe and, when the grid can hold it, the crafting-table one. */
    Step step(ProcessType type, String mode) {
        ContentRecipe machine = r(type);
        if (mode != null) {
            machine.mode(mode);
        }
        return new Step(machine, bench.of(type));
    }

    /** Writes one step both ways: catalysts become tools in the grid, yeast an ingredient (2026-11-19 user). */
    final class Step {
        private final ContentRecipe machine;
        private final Workbench.Recipe hand;
        private int units;

        private Step(ContentRecipe machine, Workbench.Recipe hand) {
            this.machine = machine;
            this.hand = hand;
        }

        Step in(String tag, int count) {
            machine.in(tag, count);
            hand.in(tag, count);
            units += count;
            return this;
        }

        Step fin(String tag, int amount) {
            machine.fin(tag, amount);
            hand.fin(tag, amount);
            units++;
            return this;
        }

        Step semi(String key, int count) {
            machine.semi(key, count);
            hand.semi(key, count);
            units += count;
            return this;
        }

        /** A mold or knife: a catalyst used {@link #MOLD} times in a machine, a tool kept in the grid. */
        Step tool(String tag) {
            machine.cat(tag, MOLD);
            hand.tool(tag);
            units++;
            return this;
        }

        /** Brewer's yeast: a catalyst in a machine, used up on the crafting table. */
        Step yeast() {
            machine.cat(YEAST, CULTURE_RUNS);
            hand.in(YEAST, 1);
            units++;
            return this;
        }

        Step out(String item, int count) {
            machine.out(item, count);
            hand.out(item, count);
            return this;
        }

        Step sout(String key, int count) {
            machine.sout(key, count);
            hand.sout(key, count);
            return this;
        }

        Step byproduct(String item) {
            machine.out(item, 1);
            hand.byproduct(item);
            return this;
        }

        /** The ingredient step: its quality items (food grade required of the inputs). */
        Step quality(String... items) {
            machine.quality("food", items);
            hand.quality("food", items);
            return this;
        }

        Step when(String tag) {
            machine.whenTag(tag);
            hand.whenTag(tag);
            return this;
        }

        void add(String name) {
            machine.add(name);
            if (units <= 9) {
                hand.add(name);
            } else {
                machineOnly.add(name);
            }
        }
    }
}

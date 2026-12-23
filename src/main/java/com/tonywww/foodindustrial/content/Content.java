package com.tonywww.foodindustrial.content;

import com.tonywww.foodindustrial.content.food.Foods;
import com.tonywww.foodindustrial.content.food.data.FlavoringData;
import com.tonywww.foodindustrial.content.food.data.FoodData;
import com.tonywww.foodindustrial.content.food.data.FoodToolData;
import com.tonywww.foodindustrial.content.food.data.MetabolismData;
import com.tonywww.foodindustrial.content.food.data.NutritionGen;
import com.tonywww.foodindustrial.content.food.data.ProductNutrition;
import com.tonywww.foodindustrial.content.handcraft.Handcraft;
import com.tonywww.foodindustrial.content.handcraft.data.ManualData;
import com.tonywww.foodindustrial.content.logistics.Logistics;
import com.tonywww.foodindustrial.content.logistics.data.LogisticsData;
import com.tonywww.foodindustrial.content.machine.bio.BioMachines;
import com.tonywww.foodindustrial.content.machine.bio.data.BioData;
import com.tonywww.foodindustrial.content.machine.chemical.ChemicalMachines;
import com.tonywww.foodindustrial.content.machine.chemical.data.ChemicalData;
import com.tonywww.foodindustrial.content.machine.kitchen.KitchenMachines;
import com.tonywww.foodindustrial.content.machine.kitchen.data.KitchenData;
import com.tonywww.foodindustrial.content.machine.mechanical.MechanicalMachines;
import com.tonywww.foodindustrial.content.machine.mechanical.data.MechanicalData;
import com.tonywww.foodindustrial.content.machine.workshop.WorkshopMachines;
import com.tonywww.foodindustrial.content.machine.workshop.data.WorkshopData;
import com.tonywww.foodindustrial.content.material.Materials;
import com.tonywww.foodindustrial.content.material.data.MaterialData;
import com.tonywww.foodindustrial.content.material.data.TagData;
import com.tonywww.foodindustrial.content.recipes.Recipes;
import com.tonywww.foodindustrial.content.world.World;
import com.tonywww.foodindustrial.content.world.data.AnimalData;
import com.tonywww.foodindustrial.content.world.data.ModWorldData;
import com.tonywww.foodindustrial.content.world.data.ModWorldgen;
import com.tonywww.foodindustrial.content.world.data.SourceData;
import com.tonywww.foodindustrial.content.world.data.SourceWorldgen;
import com.tonywww.foodindustrial.content.world.data.WorldInteractionData;
import com.tonywww.foodindustrial.core.datagen.Generators;
import com.tonywww.foodindustrial.core.gui.ModMenus;
import com.tonywww.foodindustrial.core.machine.ModMachines;
import com.tonywww.foodindustrial.core.machine.data.MachineData;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import com.tonywww.foodindustrial.platform.item.PlatformBlocks;
import com.tonywww.foodindustrial.platform.item.PlatformCompost;
import com.tonywww.foodindustrial.platform.item.PlatformFuel;
import com.tonywww.foodindustrial.platform.world.PlatformPlants;

/**
 * The content catalogue: the entry of every content module, one line each (the world module's in two parts, its
 * interactions registering after the recipes). The order is the registration order:
 * of every registry (blocks, items, fluids, block entities, recipe types, menus), of the creative tab entries, the
 * network channels, the configuration options and the shared tags, so it must not change without checking
 * {@code versions/<node>/src/generated/registry-order.txt} and the data runs. The content's data generators are listed
 * in {@link #generators()}.
 * <p>
 * The framework parts that register among the content start here at their place in that order: the recipe types
 * ({@code ProcessTypes}), the multiblock ports and machine tools before the machine groups and what covers all machines
 * after them ({@code ModMachines}), and the machine menus ({@code ModMenus}). The framework modules that start before any
 * content are in the framework's catalogue {@code core.Core}.
 */
public final class Content {
    private Content() {
    }

    /** Called once by {@code FoodIndustrial.init()} during mod construction, after the framework's catalogue. */
    public static void bootstrap() {
        Materials.bootstrap();
        World.bootstrap();
        ProcessTypes.bootstrap();
        ModMachines.bootstrap();
        WorkshopMachines.bootstrap();
        MechanicalMachines.bootstrap();
        ChemicalMachines.bootstrap();
        BioMachines.bootstrap();
        KitchenMachines.bootstrap();
        ModMachines.afterMachineGroups();
        ModMenus.bootstrap();
        Logistics.bootstrap();
        Handcraft.bootstrap();
        Foods.bootstrap();
        Recipes.bootstrap();
        World.afterRecipes();
        generators();
    }

    /**
     * The content's data generators ({@link Generators}), one line each, in the order of the data run: the generators of
     * the modules' data packages, with the framework's process recipes and machines and, on the nodes that read such things
     * from data, what the platform writes (movement in fluids and against blocks, composting, fuels, stripping) at their place. The
     * framework's catalogue adds its generators before these.
     */
    private static void generators() {
        Generators.add("materials", MaterialData::generate);
        Generators.add("tags", TagData::generate);
        PlatformFluids.movementTags().ifPresent(generator -> Generators.add("fluid movement", generator));
        PlatformBlocks.motionTags().ifPresent(generator -> Generators.add("block motion", generator));
        PlatformCompost.generator().ifPresent(generator -> Generators.add("compostables", generator));
        PlatformFuel.generator().ifPresent(generator -> Generators.add("furnace fuels", generator));
        PlatformPlants.strippingGenerator().ifPresent(generator -> Generators.add("stripping", generator));
        Generators.add("world blocks", ModWorldData::generate);
        Generators.add("worldgen", ModWorldgen::generate);
        Generators.add("animals", AnimalData::generate);
        Generators.add("world sources", SourceData::generate);
        Generators.add("world source features", SourceWorldgen::generate);
        Generators.add("process recipes", RecipeGen::generate);
        Generators.add("workshop", WorkshopData::generate);
        Generators.add("mechanical", MechanicalData::generate);
        Generators.add("chemical", ChemicalData::generate);
        Generators.add("bio", BioData::generate);
        Generators.add("kitchen", KitchenData::generate);
        Generators.add("machines", MachineData::generate);
        Generators.add("logistics", LogisticsData::generate);
        Generators.add("manual", ManualData::generate);
        Generators.add("product fluids", FoodData::productFluids);
        Generators.add("foods", FoodData::generate);
        Generators.add("food_nutrition", ProductNutrition::check);
        Generators.add("food_tools", FoodToolData::generate);
        Generators.add("flavorings", FlavoringData::generate);
        NutritionGen.addProducts(ProductNutrition::entries);
        Generators.add("nutrition", NutritionGen::generate);
        Generators.check(PlatformDatagen.Kind.DATA, NutritionGen::checkFile);
        Generators.add("metabolism", MetabolismData::generate);
        Generators.add("world interactions", WorldInteractionData::generate);
    }
}

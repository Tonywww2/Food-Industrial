package com.tonywww.foodindustrial.platform;

import com.tonywww.foodindustrial.FoodIndustrial;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.client.PlatformClient;
import com.tonywww.foodindustrial.platform.client.PlatformHud;
import com.tonywww.foodindustrial.platform.compat.apothic_attributes.ApothicAttributesCompat;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.platform.dev.PlatformGameTests;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import com.tonywww.foodindustrial.platform.fluid.PlatformPackagedFluids;
import com.tonywww.foodindustrial.platform.fluid.PlatformTankItem;
import com.tonywww.foodindustrial.platform.item.PlatformFoodData;
import com.tonywww.foodindustrial.platform.machine.PlatformKinetics;
import com.tonywww.foodindustrial.platform.machine.PlatformMachineCapabilities;
import com.tonywww.foodindustrial.platform.network.PlatformNetwork;
import com.tonywww.foodindustrial.platform.player.PlatformAttributes;
import com.tonywww.foodindustrial.platform.player.PlatformPlayerData;
import com.tonywww.foodindustrial.platform.player.PlatformPlayerEvents;
import com.tonywww.foodindustrial.platform.item.PlatformPurity;
import com.tonywww.foodindustrial.platform.purity.PlatformIngredients;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipeConditions;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipes;
import com.tonywww.foodindustrial.platform.world.PlatformAnimals;
import com.tonywww.foodindustrial.platform.world.PlatformWorldgen;
import com.tonywww.foodindustrial.platform.world.client.PlatformAnimalRenderers;
//? if forge {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
*///?}
//? if <26.1 {
import com.tonywww.foodindustrial.platform.compat.create.CreateTransmission;
//?}

/**
 * Loader entrypoint. Owns the {@code @Mod} annotation and the mod event bus; business code starts in
 * {@link FoodIndustrial#init()} and never touches loader types directly.
 * <p>
 * With {@link FoodIndustrial} it is the entry wiring of the outer layer (module {@code entry} of
 * {@code src/test/resources/architecture/layers.txt}): it binds the platform halves of every layer, so it may use all
 * of them, and nothing below the outer layer may use it.
 */
@Mod(ModInfo.MOD_ID)
public final class ModEntrypoint {
    //? if forge {
    public ModEntrypoint(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
    //?} else {
    /*public ModEntrypoint(IEventBus modBus, ModContainer container) {
    *///?}
        PlatformEvents.bind(modBus);
        PlatformAnimals.bind(modBus);
        PlatformPlayerData.bind();
        PlatformPlayerEvents.bind();
        PlatformAttributes.bind(modBus);
        PlatformMachineCapabilities.bind(modBus);
        PlatformNetwork.bind(modBus);
        PlatformDatagen.bind(modBus);
        PlatformGameTests.bind(modBus);
        if (Platform.isPhysicalClient()) {
            PlatformClient.bind(modBus);
            PlatformAnimalRenderers.bind(modBus);
            //? if forge {
            boolean apothicAttributes = Platform.isModLoaded("attributeslib");
            //?} else {
            /*boolean apothicAttributes = Platform.isModLoaded("apothic_attributes");
            *///?}
            if (apothicAttributes) {
                PlatformHud.setModifierIconPanel(ApothicAttributesCompat::register);
            }
        }
        PlatformPurity.bootstrap();
        PlatformFoodData.bootstrap();
        PlatformIngredients.bind(modBus);
        PlatformRecipeConditions.bind();
        PlatformKinetics.bind(modBus);
        //? if <26.1 {
        if (Platform.isModLoaded("create")) {
            PlatformKinetics.setTransmission(CreateTransmission::register, CreateTransmission::speedAt);
        }
        //?}
        PlatformRecipes.bindSync();
        PlatformFluids.bind(modBus);
        PlatformTankItem.bind(modBus);
        PlatformPackagedFluids.bind(modBus);
        PlatformWorldgen.bind();
        FoodIndustrial.init();
        //? if forge {
        PlatformConfig.register(context);
        //?} else {
        /*PlatformConfig.register(container);
        *///?}
        PlatformRegistry.bind(modBus);
    }
}

package com.tonywww.foodindustrial.platform.compat.jei;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.gui.RecipeInfo;
import com.tonywww.foodindustrial.core.gui.client.MachineScreen;
import com.tonywww.foodindustrial.core.gui.RecipeDevices;
import com.tonywww.foodindustrial.core.gui.client.recipe.RecipePage;
import com.tonywww.foodindustrial.content.world.client.WorldPage;
import com.tonywww.foodindustrial.content.food.FoodCrafting;
import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.content.handcraft.Handcraft;
import com.tonywww.foodindustrial.content.machine.workshop.WorkshopMachines;
import com.tonywww.foodindustrial.core.quality.DosageForm;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.quality.Flavors;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.platform.PlatformEvents;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.recipe.PlatformCrafting;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipes;
import com.tonywww.foodindustrial.platform.recipe.PlatformVanillaCooking;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.content.world.interaction.BlockTransformRecipe;
import com.tonywww.foodindustrial.content.world.interaction.HarvestRecipe;
import com.tonywww.foodindustrial.content.world.interaction.PumpingRecipe;
import com.tonywww.foodindustrial.content.machine.chemical.AirSeparationRecipe;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import com.tonywww.foodindustrial.content.world.interaction.WorldInteractions;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
//? if >=26.1 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/**
 * JEI integration (I22, additives/10 §5): one category per recipe type, the three world
 * interactions (W03 pumping, I43) and the multiblock structures; every device that runs a type is its catalyst; machine
 * screens get the transfer button, the arrow click area, extra areas and drop-to-lock; information
 * pages say where raw materials come from; the bridge recipes on vanilla blocks are hidden from the
 * vanilla categories (they show in R07–R09 with the vanilla blocks as catalysts). The food line's crafting-table
 * steps show on JEI's crafting page ({@link WorkbenchExtension}); semi-finished products and flavourings have subtypes
 * (by stage and by dosage form), and every semi-finished stage a recipe names is in the ingredient list (2026-11-20).
 */
@JeiPlugin
public final class FoodIndustrialJeiPlugin implements IModPlugin {
    /*
     * JEI 15 on Forge 1.20.1 starts when the recipes arrive, before the tags; the mod's recipes name
     * tags, so they are added at run time once the tags are in (I22, 2026-11-11). From 1.20.2 on tags
     * come first and registration adds them directly.
     */
    private static volatile IJeiRuntime runtime;
    private static volatile FoodIndustrialJeiPlugin pending;

    static {
        PlatformEvents.onClientTagsReceived(() -> {
            FoodIndustrialJeiPlugin plugin = pending;
            IJeiRuntime current = runtime;
            if (plugin != null && current != null) {
                pending = null;
                Minecraft.getInstance().execute(() -> plugin.addRecipes(current.getRecipeManager()));
            }
            if (current != null) {
                Minecraft.getInstance().execute(() -> ensureWorkbenchSteps(current.getRecipeManager()));
            }
        });
    }

    private final Map<ProcessType, ProcessCategory> categories = new LinkedHashMap<>();
    private WorldCategory transforms;
    private WorldCategory harvests;
    private WorldCategory pumps;

    //? if >=26.1 {
    /*@Override
    public Identifier getPluginUid() {
        return PlatformIdentifier.id("jei");
    }
    *///?} else {
    @Override
    public ResourceLocation getPluginUid() {
        return PlatformIdentifier.id("jei");
    }
    //?}

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /** The JEI runtime, or {@code null} before it is available. */
    static IJeiRuntime runtime() {
        return runtime;
    }

    /** Whether the client has bound tags: the mod's chemicals tag is never empty once tags are in. */
    private static boolean tagsBound() {
        return !PlatformTags.itemsIn(
            PlatformTags.itemTag(ModInfo.MOD_ID + ":chemicals")).isEmpty();
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        categories.clear();
        for (ProcessType type : ProcessTypes.recipeTypes()) {
            ProcessCategory category = new ProcessCategory(type, gui);
            categories.put(type, category);
            registration.addRecipeCategories(category);
        }
        transforms = new WorldCategory("block_transform", new ItemStack(Items.DIRT), gui);
        harvests = new WorldCategory("harvesting", new ItemStack(WorldInteractions.FLINT_KNIFE.get()), gui);
        pumps = new WorldCategory("pumping", new ItemStack(Handcraft.HAND_PUMP.get()), gui);
        registration.addRecipeCategories(transforms, harvests, pumps);
        MachineDefinition icon = null;
        for (MachineDefinition machine : MachineDefinition.all()) {
            if (machine.isMultiblock() && !machine.development()) {
                icon = machine;
                break;
            }
        }
        registration.addRecipeCategories(new StructureCategory(gui, icon == null ? new ItemStack(Items.BRICKS) : new ItemStack(icon.item())));
    }

    /** The mod's recipes by JEI recipe type (empty without a level). */
    private Map<RecipeType<?>, List<?>> recipes() {
        Map<RecipeType<?>, List<?>> result = new LinkedHashMap<>();
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return result;
        }
        List<String> incomplete = new ArrayList<>();
        for (Map.Entry<ProcessType, ProcessCategory> entry : categories.entrySet()) {
            List<ProcessCategory.Entry> recipes = new ArrayList<>();
            for (PlatformRecipes.Loaded<ProcessRecipe> loaded : PlatformRecipes.loaded(level, entry.getKey().kind())) {
                if (RecipePage.of(loaded.id(), loaded.data()).complete()) {
                    recipes.add(new ProcessCategory.Entry(loaded.id(), loaded.data()));
                } else {
                    incomplete.add(loaded.id());
                }
            }
            if (entry.getKey() == ProcessTypes.DISTILLING) {
                // M22's air separation (I56): a kind of its own without inputs, shown among the distilling recipes
                for (PlatformRecipes.Loaded<AirSeparationRecipe> loaded : PlatformRecipes.loaded(level, AirSeparationRecipe.KIND)) {
                    recipes.add(new ProcessCategory.Entry(loaded.id(), loaded.data().page()));
                }
            }
            recipes.sort((a, b) -> a.id().compareTo(b.id()));
            result.put(entry.getValue().getRecipeType(), recipes);
        }
        List<WorldPage> transformPages = new ArrayList<>();
        for (BlockTransformRecipe recipe : PlatformRecipes.all(level, WorldInteractions.BLOCK_TRANSFORM)) {
            transformPages.add(WorldPage.of(recipe));
        }
        result.put(transforms.getRecipeType(), transformPages);
        List<WorldPage> harvestPages = new ArrayList<>();
        for (HarvestRecipe recipe : PlatformRecipes.all(level, WorldInteractions.HARVESTING)) {
            harvestPages.add(WorldPage.of(recipe));
        }
        result.put(harvests.getRecipeType(), harvestPages);
        List<WorldPage> pumpingPages = new ArrayList<>();
        for (PumpingRecipe recipe : PlatformRecipes.all(level, PumpingRecipe.KIND)) {
            pumpingPages.add(WorldPage.of(recipe));
        }
        result.put(pumps.getRecipeType(), pumpingPages);
        ModInfo.LOGGER.debug("JEI: left out {} recipes with an input no item or fluid fills: {}", incomplete.size(), incomplete);
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addRecipes(IRecipeManager manager) {
        recipes().forEach((type, list) -> manager.addRecipes((RecipeType) type, (List) list));
        ModInfo.LOGGER.info("JEI: added the mod's recipes after the tags arrived");
    }

    /**
     * Puts the crafting-table steps on JEI's crafting page when JEI's own collection left them out: with EMI installed JEI
     * collects no crafting recipes (EMI reads the page from JEI and has its own), and on 1.20.1 JEI may collect them
     * before the tags arrive. Needs bound tags; does nothing if the page already has them (2026-11-25).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void ensureWorkbenchSteps(IRecipeManager manager) {
        Level level = Minecraft.getInstance().level;
        if (level == null || !tagsBound()) {
            return;
        }
        //? if <1.21 {
        if (manager.createRecipeLookup(RecipeTypes.CRAFTING).includeHidden().get().anyMatch(recipe -> recipe instanceof PlatformCrafting.GridRecipe<?>)) {
            return;
        }
        //?} else {
        /*if (manager.createRecipeLookup(RecipeTypes.CRAFTING).includeHidden().get()
            .anyMatch(holder -> holder.value() instanceof PlatformCrafting.GridRecipe<?>)) {
            return;
        }
        *///?}
        List steps = new ArrayList<>();
        for (Object recipe : PlatformCrafting.recipeObjects(level, FoodCrafting.class)) {
            if (WorkbenchExtension.handles(recipe)) {
                steps.add(recipe);
            }
        }
        if (!steps.isEmpty()) {
            manager.addRecipes(RecipeTypes.CRAFTING, steps);
            ModInfo.LOGGER.info("JEI: put {} crafting-table steps on the crafting page", steps.size());
        }
    }

    /**
     * The food line's crafting-table steps on JEI's crafting page (2026-11-25). On 1.20.1 JEI collects crafting recipes
     * before the tags arrive, so the extension takes them only once tags are bound; {@link #addRecipes} adds them then.
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void registerVanillaCategoryExtensions(mezz.jei.api.registration.IVanillaCategoryExtensionRegistration registration) {
        //? if <1.21 {
        registration.getCraftingCategory().addCategoryExtension(PlatformCrafting.GridRecipe.class,
            recipe -> WorkbenchExtension.handles((PlatformCrafting.GridRecipe<?>) recipe, FoodIndustrialJeiPlugin::tagsBound),
            recipe -> new WorkbenchExtension((PlatformCrafting.GridRecipe<?>) recipe));
        //?} else {
        /*registration.getCraftingCategory().addExtension((Class<PlatformCrafting.GridRecipe<?>>) (Class<?>) PlatformCrafting.GridRecipe.class,
            new WorkbenchExtension(() -> true));
        *///?}
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void registerRecipes(IRecipeRegistration registration) {
        if (tagsBound()) {
            pending = null;
            recipes().forEach((type, list) -> registration.addRecipes((RecipeType) type, (List) list));
        } else {
            pending = this;
        }
        List<MachineDefinition> structures = new ArrayList<>();
        for (MachineDefinition machine : MachineDefinition.all()) {
            if (machine.isMultiblock() && !machine.development()) {
                structures.add(machine);
            }
        }
        registration.addRecipes(StructureCategory.TYPE, structures);
        for (Map.Entry<ItemStack, String> page : RecipeInfo.pages()) {
            registration.addItemStackInfo(page.getKey(), Component.translatable(page.getValue()));
        }
        for (Map.Entry<FluidAmount, String> page : RecipeInfo.fluidPages()) {
            registration.addIngredientInfo(PlatformFluids.toStack(page.getKey()), JeiSupport.fluidType(), Component.translatable(page.getValue()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Map.Entry<ProcessType, ProcessCategory> entry : categories.entrySet()) {
            for (DeviceSpec device : RecipeDevices.of(entry.getKey())) {
                for (ItemStack icon : RecipeDevices.icons(device)) {
                    registration.addRecipeCatalyst(icon, entry.getValue().getRecipeType());
                }
            }
        }
        registration.addRecipeCatalyst(new ItemStack(WorldInteractions.FLINT_KNIFE.get()), harvests.getRecipeType());
        registration.addRecipeCatalyst(new ItemStack(Handcraft.HAND_PUMP.get()), pumps.getRecipeType());
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.SEAWATER_PUMP.item()),
            pumps.getRecipeType());
        for (MachineDefinition machine : MachineDefinition.all()) {
            if (machine.isMultiblock() && !machine.development()) {
                registration.addRecipeCatalyst(new ItemStack(machine.item()), StructureCategory.TYPE);
            }
        }
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        for (ProcessCategory category : categories.values()) {
            registration.addRecipeTransferHandler(new MachineTransfer(category, registration.getTransferHelper()), category.getRecipeType());
        }
    }

    /** Semi-finished products by stage, flavourings by dosage form. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        JeiSupport.subtypes(registration, FoodStacks.semiFinishedItem(), FoodStacks::semiFinishedKey);
        for (FlavorType type : FlavorType.values()) {
            JeiSupport.subtypes(registration, Flavors.item(type), stack -> {
                DosageForm form = Flavors.form(stack);
                return form == null ? "" : form.id();
            });
        }
    }

    /** Every semi-finished stage the loaded recipes make or take, so the list finds each one. */
    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        TreeSet<String> keys = new TreeSet<>();
        for (ProcessType type : ProcessTypes.recipeTypes()) {
            for (ProcessRecipe recipe : PlatformRecipes.all(level, type.kind())) {
                semiKeys(recipe.inputs(), recipe.outputs(), keys);
            }
        }
        for (PlatformRecipes.Loaded<FoodCrafting> loaded : PlatformCrafting.loaded(level, FoodCrafting.class)) {
            FoodCrafting recipe = loaded.data();
            List<ProcessOutput> outputs = new ArrayList<>();
            outputs.add(recipe.result());
            recipe.byproduct().ifPresent(outputs::add);
            semiKeys(recipe.ingredients(), outputs, keys);
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (String key : keys) {
            stacks.add(FoodStacks.semiFinished(key, 1));
        }
        registration.addExtraItemStacks(stacks);
    }

    private static void semiKeys(List<ProcessInput> inputs, List<ProcessOutput> outputs,
                                 TreeSet<String> keys) {
        for (ProcessInput input : inputs) {
            if (input instanceof ProcessInput.ItemInput item && item.isSemi()) {
                keys.add(item.semi());
            }
        }
        for (ProcessOutput output : outputs) {
            if (output.isSemi()) {
                keys.add(output.semi());
            }
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        MachineScreenHandler handler = new MachineScreenHandler(categories);
        registration.addGuiContainerHandler(MachineScreen.class, handler);
        registration.addGhostIngredientHandler(MachineScreen.class, handler);
        registration.addGuiContainerHandler(net.minecraft.client.gui.screens.inventory.InventoryScreen.class, new InventoryPanelHandler());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        IRecipeManager manager = jeiRuntime.getRecipeManager();
        if (pending == this && tagsBound()) {
            pending = null;
            addRecipes(manager);
        }
        ensureWorkbenchSteps(manager);
        hideBridges(manager, RecipeTypes.SMELTING);
        hideBridges(manager, RecipeTypes.SMOKING);
        hideBridges(manager, RecipeTypes.BLASTING);
        hideBridges(manager, RecipeTypes.CAMPFIRE_COOKING);
    }

    /** Hides the recipes the bridge put into a vanilla cooking type (machines/01 §5 rule 5). */
    //? if >=26.1 {
    /*private static <T> void hideBridges(IRecipeManager manager, mezz.jei.api.recipe.types.IRecipeType<T> type) {
    *///?} else {
    private static <T> void hideBridges(IRecipeManager manager, RecipeType<T> type) {
    //?}
        List<T> bridges = new ArrayList<>();
        manager.createRecipeLookup(type).includeHidden().get().forEach(recipe -> {
            if (PlatformVanillaCooking.isBridge(recipe)) {
                bridges.add(recipe);
            }
        });
        if (!bridges.isEmpty()) {
            manager.hideRecipes(type, bridges);
        }
        ModInfo.LOGGER.debug("JEI: hid {} bridge recipes of {}", bridges.size(), type);
    }
}

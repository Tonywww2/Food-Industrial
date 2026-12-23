package com.tonywww.foodindustrial.platform.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;
//? if forge {
import net.minecraftforge.fml.loading.LoadingModList;
//?} else {
/*import net.neoforged.fml.loading.LoadingModList;
*///?}
//? if >=26.4 {
/*import net.neoforged.fml.loading.FMLEnvironment;
*///?}

/**
 * The configuration plugin of {@code foodindustrial.mixins.json} (I56, additives/11 问题 87): the Farmer's Delight mixins
 * (pie, stove, handheld skillet) apply only when Farmer's Delight is loaded. Without it (from 26.1 on) Mixin would try to load
 * their {@code @Pseudo} targets and log one "Error loading class" warning each; the plugin is asked before the targets are
 * read, so they are left out quietly. The mod list is the loader's early one, built before the mixin configurations are
 * read; when it is not there yet the mixins apply as before.
 */
public final class MixinPlugin implements IMixinConfigPlugin {
    private static final String FARMERS_DELIGHT = "farmersdelight";
    private static final String FARMERS_DELIGHT_MIXIN = MixinPlugin.class.getPackageName() + ".FarmersDelight";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !mixinClassName.startsWith(FARMERS_DELIGHT_MIXIN) || modLoaded(FARMERS_DELIGHT);
    }

    /** Whether the loader found mod {@code id}; {@code true} while its early mod list is not there. */
    private static boolean modLoaded(String id) {
        LoadingModList mods = LoadingModList.get();
        return mods == null || mods.getModFileById(id) != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    /**
     * The mixins of this node only, whose targets the other nodes do not have (the client's only on the client);
     * {@code foodindustrial.mixins.json} lists the rest.
     */
    @Override
    public List<String> getMixins() {
        //? if >=26.4 {
        /*return FMLEnvironment.getDist().isClient() ? List.of("BlockTransformerMixin", "client.GuiGraphicsExtractorMixin")
            : List.of("BlockTransformerMixin");
        *///?} else {
        return null;
        //?}
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

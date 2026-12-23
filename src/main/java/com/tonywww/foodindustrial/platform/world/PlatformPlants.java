package com.tonywww.foodindustrial.platform.world;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
//? if forge {
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
//?}
//? if neoforge && <26.1 {
/*import net.minecraft.world.level.block.LeavesBlock;
*///?}
//? if neoforge {
/*import net.minecraft.world.level.block.grower.TreeGrower;
*///?}
//? if <26.4 {
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
//?}
//? if >=26.1 {
/*import net.minecraft.world.level.block.TintedParticleLeavesBlock;
*///?}
//? if >=26.4 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.datamaps.builtin.Transformable;
*///?}

/**
 * Plant, crop and tree blocks whose vanilla base classes or constructors differ between versions.
 * Each method returns a block factory for {@code PlatformRegistry.block}; the properties are usually
 * a copy of the matching vanilla block ({@code PlatformBlocks.copy}).
 */
public final class PlatformPlants {
    private PlatformPlants() {
    }

    /** A farmland crop (age 0–7) planted with its own produce, like carrots. */
    public static Function<BlockBehaviour.Properties, Block> crop(Supplier<? extends ItemLike> produce) {
        return properties -> new ModCropBlock(properties, produce);
    }

    /** A wild plant growing on grass or dirt; drops come from its loot table. */
    public static Function<BlockBehaviour.Properties, Block> wildPlant() {
        return WildPlantBlock::new;
    }

    /** A shrub like the sweet berry bush that gives {@code fruit} when picked and does not hurt. */
    public static Function<BlockBehaviour.Properties, Block> fruitBush(Supplier<? extends ItemLike> fruit) {
        return properties -> new FruitBushBlock(properties, fruit);
    }

    /** A pod growing on the side of jungle logs, like cocoa (vanilla {@code CocoaBlock}). */
    public static Function<BlockBehaviour.Properties, Block> podOnJungleLog() {
        return CocoaBlock::new;
    }

    /** An underwater plant like seagrass that bone meal spreads to nearby water. */
    public static Function<BlockBehaviour.Properties, Block> seaPlant() {
        return SeaPlantBlock::new;
    }

    /** A sapling growing the configured feature {@code foodindustrial:<treeFeature>}. */
    public static Function<BlockBehaviour.Properties, Block> sapling(String treeFeature) {
        return sapling(treeFeature, false);
    }

    /** I44: a sapling that may also stand on sand ({@code #minecraft:sand}) when {@code sand}: palms on beaches, desert trees. */
    public static Function<BlockBehaviour.Properties, Block> sapling(String treeFeature, boolean sand) {
        //? if >=26.4 {
        /*ResourceKey<Feature> key = PlatformIdentifier.key(Registries.FEATURE, treeFeature);
        TreeGrower grower = new TreeGrower(WeightedList.of(key), WeightedList.of(), WeightedList.of(), key);
        *///?} else {
        ResourceKey<ConfiguredFeature<?, ?>> key = PlatformIdentifier.key(Registries.CONFIGURED_FEATURE, treeFeature);
        //?}
        //? if forge {
        AbstractTreeGrower grower = new AbstractTreeGrower() {
            @Override
            protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
                return key;
            }
        };
        //?}
        //? if neoforge && <26.4 {
        /*TreeGrower grower = new TreeGrower(ModInfo.MOD_ID + ":" + treeFeature, Optional.empty(), Optional.of(key), Optional.empty());
        *///?}
        if (sand) {
            return properties -> new SaplingBlock(grower, properties) {
                @Override
                public boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level,
                                          net.minecraft.core.BlockPos pos) {
                    return super.mayPlaceOn(state, level, pos) || state.is(net.minecraft.tags.BlockTags.SAND);
                }
            };
        }
        return properties -> new SaplingBlock(grower, properties);
    }

    /** Leaves (untinted textures; 26.1 leaf particles take the biome foliage colour). */
    public static Function<BlockBehaviour.Properties, Block> leaves() {
        //? if >=26.1 {
        /*return properties -> new TintedParticleLeavesBlock(0.01F, properties);
        *///?} else {
        return LeavesBlock::new;
        //?}
    }

    /** I44: a shrub (bush shape) or wild herb (small shape) picked as {@code harvest} says; {@code sand}: also grows on sand. */
    public static Function<BlockBehaviour.Properties, Block> harvestPlant(PlantHarvest harvest, boolean herb, boolean sand) {
        return properties -> new HarvestPlantBlock(properties, harvest, herb, sand);
    }

    /** I44: leaves that ripen (age 0–3) and are picked as {@code harvest} says. */
    public static Function<BlockBehaviour.Properties, Block> fruitLeaves(PlantHarvest harvest) {
        return properties -> new FruitLeavesBlock(properties, harvest);
    }

    /** A plain log (axis property), not strippable. */
    public static Function<BlockBehaviour.Properties, Block> log() {
        return net.minecraft.world.level.block.RotatedPillarBlock::new;
    }

    /** A log or wood block that an axe strips into {@code stripped}. */
    public static Function<BlockBehaviour.Properties, Block> strippableLog(Supplier<? extends Block> stripped) {
        return properties -> new StrippableLogBlock(properties, stripped);
    }

    /**
     * The data generator of what axes strip where the node reads it from data, the data map
     * {@code neoforge:transformables} (26.4 on); none before, where the block answers. The content catalogue adds it
     * to its generators ({@code stripping}).
     */
    public static Optional<Consumer<PlatformDatagen.Sink>> strippingGenerator() {
        //? if >=26.4 {
        /*return Optional.of(PlatformPlants::strippings);
        *///?} else {
        return Optional.empty();
        //?}
    }

    //? if >=26.4 {
    /*private static void strippings(PlatformDatagen.Sink sink) {
        JsonObject values = new JsonObject();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof StrippableLogBlock log) {
                JsonElement stripping = Transformable.CODEC.encodeStart(sink.ops(), Transformable.stripping(log, log.stripped())).getOrThrow();
                values.add(BuiltInRegistries.BLOCK.getKey(block).toString(), stripping);
            }
        }
        JsonObject json = new JsonObject();
        json.add("values", values);
        sink.json(PlatformDatagen.Kind.DATA, "neoforge", "data_maps/block/transformables", json);
    }
    *///?}
}

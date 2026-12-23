package com.tonywww.foodindustrial.platform.item;

import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
//? if >=26.4 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?} else {
import net.minecraft.world.level.block.SoundType;
//?}

/**
 * Block property helpers whose vanilla names differ between versions.
 */
public final class PlatformBlocks {
    private PlatformBlocks() {
    }

    /** What a block sounds like when it is stepped on, hit, placed and broken: the vanilla sounds of a material. */
    public enum Sound {
        WOOD,
        BAMBOO_WOOD,
        METAL,
        COPPER,
        DECORATED_POT
    }

    /** New block properties with the sounds of {@code sound}. */
    public static BlockBehaviour.Properties of(Sound sound) {
        return BlockBehaviour.Properties.of().sound(vanilla(sound));
    }

    //? if >=26.4 {
    /*private static ResourceKey<BlockSoundSet> vanilla(Sound sound) {
        return switch (sound) {
            case WOOD -> BlockSoundSets.WOOD;
            case BAMBOO_WOOD -> BlockSoundSets.BAMBOO_WOOD;
            case METAL -> BlockSoundSets.METAL;
            case COPPER -> BlockSoundSets.COPPER;
            case DECORATED_POT -> BlockSoundSets.DECORATED_POT;
        };
    }
    *///?} else {
    private static SoundType vanilla(Sound sound) {
        return switch (sound) {
            case WOOD -> SoundType.WOOD;
            case BAMBOO_WOOD -> SoundType.BAMBOO_WOOD;
            case METAL -> SoundType.METAL;
            case COPPER -> SoundType.COPPER;
            case DECORATED_POT -> SoundType.DECORATED_POT;
        };
    }
    //?}

    /** The sound of hitting wood. */
    public static SoundEvent woodHit() {
        //? if >=26.4 {
        /*return SoundEvents.WOOD.hitSound().orElseThrow().value();
        *///?} else {
        return SoundEvents.WOOD_HIT;
        //?}
    }

    /**
     * A full copy of a vanilla block's properties ({@code copy} on 1.20.1, {@code ofFullCopy} from
     * 1.20.5 on), for blocks that behave like it.
     */
    public static BlockBehaviour.Properties copy(BlockBehaviour block) {
        //? if forge {
        return BlockBehaviour.Properties.copy(block);
        //?} else {
        /*return BlockBehaviour.Properties.ofFullCopy(block);
        *///?}
    }

    /** A block that drops experience ({@code min}–{@code max}) when mined without Silk Touch, like ores. */
    public static Function<BlockBehaviour.Properties, Block> experienceDropping(int min, int max) {
        //? if forge {
        return properties -> new DropExperienceBlock(properties, UniformInt.of(min, max));
        //?} else {
        /*return properties -> new DropExperienceBlock(UniformInt.of(min, max), properties);
        *///?}
    }

    /**
     * The data generator of what stands in the way of movement and what fluids wash away: two vanilla block tags from 26.4
     * on, none before, where vanilla asks each block's shape. The tags are written by that same rule, so the mod's blocks
     * behave alike on every node; its leaves are in vanilla's {@code #minecraft:leaves} already.
     */
    public static Optional<Consumer<PlatformDatagen.Sink>> motionTags() {
        //? if >=26.4 {
        /*return Optional.of(sink -> {
            JsonArray blocksMotion = new JsonArray();
            JsonArray washedAway = new JsonArray();
            for (Block block : BuiltInRegistries.BLOCK) {
                Identifier id = BuiltInRegistries.BLOCK.getKey(block);
                if (!id.getNamespace().equals(ModInfo.MOD_ID) || block instanceof LeavesBlock) {
                    continue;
                }
                if (block.defaultBlockState().isSolid()) {
                    blocksMotion.add(PlatformDatagen.optionalTagEntry(id.toString()));
                } else if (!(block instanceof LiquidBlockContainer)) {
                    washedAway.add(PlatformDatagen.optionalTagEntry(id.toString()));
                }
            }
            tag(sink, "blocks_motion_no_leaves", blocksMotion);
            tag(sink, "washed_away_by_fluids", washedAway);
        });
        *///?} else {
        return Optional.empty();
        //?}
    }

    //? if >=26.4 {
    /*private static void tag(PlatformDatagen.Sink sink, String name, JsonArray values) {
        JsonObject tag = new JsonObject();
        tag.add("values", values);
        sink.json(PlatformDatagen.Kind.BLOCK_TAG, "minecraft", name, tag);
    }
    *///?}

    /** {@code noCollission()} before 26.1, {@code noCollision()} from 26.1 on. */
    public static BlockBehaviour.Properties noCollision(BlockBehaviour.Properties properties) {
        //? if >=26.1 {
        /*return properties.noCollision();
        *///?} else {
        return properties.noCollission();
        //?}
    }
}

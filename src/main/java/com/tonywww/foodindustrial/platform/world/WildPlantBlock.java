package com.tonywww.foodindustrial.platform.world;

import net.minecraft.world.level.block.state.BlockBehaviour;
//? if >=26.1 {
/*import net.minecraft.world.level.block.VegetationBlock;
*///?} else {
import net.minecraft.world.level.block.BushBlock;
//?}
//? if >=1.21 && <26.4 {
/*import com.mojang.serialization.MapCodec;
*///?}

/** A wild plant on grass or dirt (vanilla plant placement rules); its drops come from the loot table. */
//? if >=26.1 {
/*final class WildPlantBlock extends VegetationBlock {
*///?} else {
final class WildPlantBlock extends BushBlock {
//?}
    //? if >=1.21 && <26.4 {
    /*private static final MapCodec<WildPlantBlock> CODEC = simpleCodec(WildPlantBlock::new);
    *///?}

    WildPlantBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //? if >=1.21 && <26.4 {
    /*@Override
    protected MapCodec<WildPlantBlock> codec() {
        return CODEC;
    }
    *///?}
}

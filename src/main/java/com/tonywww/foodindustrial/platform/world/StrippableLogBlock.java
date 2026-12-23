package com.tonywww.foodindustrial.platform.world;

import com.tonywww.foodindustrial.platform.PlatformEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;
//? if forge {
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
//?}
//? if neoforge && <26.4 {
/*import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
*///?}
//? if <26.4 {
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
//?}

/**
 * A log or wood block that an axe strips into {@code stripped}, keeping the axis. From 26.4 on the axe reads that from
 * the data map {@link PlatformPlants#strippingGenerator} writes.
 */
final class StrippableLogBlock extends RotatedPillarBlock implements PlatformEvents.AxeStrippable {
    private final Supplier<? extends Block> stripped;

    StrippableLogBlock(BlockBehaviour.Properties properties, Supplier<? extends Block> stripped) {
        super(properties);
        this.stripped = stripped;
    }

    Block stripped() {
        return stripped.get();
    }

    //? if forge {
    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        if (action == ToolActions.AXE_STRIP) {
            return stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
        }
        return super.getToolModifiedState(state, context, action, simulate);
    }
    //?}
    //? if neoforge && <26.4 {
    /*@Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        if (ability == ItemAbilities.AXE_STRIP) {
            return stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
        }
        return super.getToolModifiedState(state, context, ability, simulate);
    }
    *///?}
}

package com.tonywww.foodindustrial.core.machine.block;

import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.text.Tooltips;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.platform.item.PlatformBlockItem;
import com.tonywww.foodindustrial.platform.item.PlatformItemData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Item of a machine: the Shift description (text standard §3.2) and whether it carries settings from a
 * dismantled machine (machines/04 §4).
 */
public class MachineBlockItem extends PlatformBlockItem {
    public MachineBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> lines, boolean shiftDown) {
        if (getBlock() instanceof MachineBlock machine && machine.definition().described()) {
            Tooltips.machine(Lang.description(machine.definition().id()), lines, shiftDown);
        }
        if (PlatformItemData.has(stack, MachineBlockEntity.CONFIG_ITEM_KEY)) {
            lines.add(Component.translatable(Lang.gui("machine", "configured")).withStyle(ChatFormatting.GRAY));
        }
    }
}

package com.tonywww.foodindustrial.core.machine;

import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.machine.block.PortBlock;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.machine.display.MachineDisplay;
import com.tonywww.foodindustrial.core.machine.entity.PortBlockEntity;
import com.tonywww.foodindustrial.core.machine.tool.DeviceWrenchItem;
import com.tonywww.foodindustrial.core.machine.tool.RedprintItem;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.machine.PlatformMachineCapabilities;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The machine framework's own blocks and items: the shared multiblock ports (I09) and the machine tools. The machines
 * themselves are content ({@code content.machine}: the T1 workshop, the T2 mechanical, the T3 chemical, the T4 bio and
 * the kitchen groups); the content catalogue ({@code content.Content}) starts them between {@link #bootstrap()} and
 * {@link #afterMachineGroups()}.
 */
public final class ModMachines {
    private static final String NS = ModInfo.MOD_ID;

    /** A registered port: block, item and block entity type. */
    public record Port(PortBlockEntity.Kind kind, Supplier<PortBlock> block, Supplier<BlockItem> item,
                       Supplier<BlockEntityType<PortBlockEntity>> type) {
        /** The port's block id, {@code <kind>_port}. */
        public String id() {
            return kind.name().toLowerCase(Locale.ROOT) + "_port";
        }
    }

    public static final Port ITEM_PORT = port("item_port", PortBlockEntity.Kind.ITEM, "物品仓", "Item Port");
    public static final Port FLUID_PORT = port("fluid_port", PortBlockEntity.Kind.FLUID, "流体仓", "Fluid Port");
    public static final Port ENERGY_PORT = port("energy_port", PortBlockEntity.Kind.ENERGY, "能量仓", "Energy Port");

    /** Device wrench and redprint (machines/04 §4, 2026-11-05; English names pending review). */
    public static final Supplier<DeviceWrenchItem> DEVICE_WRENCH = tool(DeviceWrenchItem.ID, DeviceWrenchItem::new,
        "设备扳手", "Device Wrench", "右键旋转机器，按住 Shift 再右键可拆下机器并保留设置", "Rotates machines; Shift + right-click dismantles");
    public static final Supplier<RedprintItem> REDPRINT = tool(RedprintItem.ID, RedprintItem::new,
        "红图", "Redprint", "用 Shift + 右键复制设置，再右键单击同类机器粘贴", "Shift + right-click copies settings; right-click pastes");

    private ModMachines() {
    }

    private static <I extends Item> Supplier<I> tool(String id, Function<Item.Properties, I> factory, String zh, String en, String descZh, String descEn) {
        Supplier<I> item = PlatformRegistry.item(id, factory, new Item.Properties().stacksTo(1));
        Lang.add(Lang.item(id), zh, en);
        Lang.add(Lang.description(id), descZh, descEn);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return item;
    }

    /** Ids of the tool items (generated item models and recipes). */
    public static List<String> tools() {
        return List.of(DeviceWrenchItem.ID, RedprintItem.ID);
    }

    private static Port port(String id, PortBlockEntity.Kind kind, String zh, String en) {
        @SuppressWarnings("unchecked")
        Supplier<BlockEntityType<PortBlockEntity>>[] type = new Supplier[1];
        Supplier<PortBlock> block = PlatformRegistry.block(id, properties -> new PortBlock(properties, () -> type[0].get()),
            BlockBehaviour.Properties.of().strength(3.5F).requiresCorrectToolForDrops());
        type[0] = PlatformRegistry.blockEntity(id, (pos, state) -> new PortBlockEntity(type[0].get(), kind, pos, state), block);
        Supplier<BlockItem> item = PlatformRegistry.blockItem(id, block, new Item.Properties());
        PlatformMachineCapabilities.register(type[0]);
        Lang.add(Lang.block(id), zh, en);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return new Port(kind, block, item, type[0]);
    }

    public static List<Port> ports() {
        return List.of(ITEM_PORT, FLUID_PORT, ENERGY_PORT);
    }

    /**
     * Loads the class (the ports and tools register in the static fields) and adds the texts of the machine items and
     * the redprint (keys {@code gui.foodindustrial.machine.*}, {@code gui.foodindustrial.redprint.*}). Called during mod
     * construction, before the machine groups.
     */
    public static void bootstrap() {
        Lang.add(Lang.gui("machine", "configured"), "已保存机器设置", "Has saved settings");
        Lang.add(Lang.gui("redprint", "recorded"), "已记录：%s", "Recorded: %s");
        Lang.add(Lang.gui("redprint", "copied"), "已复制设置", "Settings copied");
        Lang.add(Lang.gui("redprint", "pasted"), "已粘贴设置", "Settings pasted");
        Lang.add(Lang.gui("redprint", "mismatch"), "机器类型不符，无法粘贴", "Different machine");
        Lang.add(Lang.gui("redprint", "empty"), "红图尚未记录设置", "Redprint is empty");
        Lang.add(Lang.gui("redprint", "cleared"), "红图已清空", "Redprint cleared");
        ToxicGas.bootstrap();
    }

    /**
     * What covers every machine: their mining tags (their other generated data is {@code MachineData}'s) and the immersive
     * display (options, channels and, on the client, the panels). Called during mod construction, once the machine
     * groups are declared.
     */
    public static void afterMachineGroups() {
        sharedTags();
        MachineDisplay.bootstrap();
    }

    /**
     * The mining tags of every machine (but the development ones) and port, in the shared vanilla tags
     * ({@link SharedTags}) that the world blocks' data writes, in the order declared here.
     */
    private static void sharedTags() {
        for (MachineDefinition definition : MachineDefinition.all()) {
            if (definition.development()) {
                continue;
            }
            SharedTags.block("minecraft:mineable/pickaxe", NS + ":" + definition.id());
        }
        for (Port port : ports()) {
            SharedTags.block("minecraft:mineable/pickaxe", NS + ":" + port.id());
        }
    }
}

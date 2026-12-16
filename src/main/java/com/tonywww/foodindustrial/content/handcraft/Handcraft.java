package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.content.food.FoodNutrition;
import com.tonywww.foodindustrial.content.handcraft.client.ManualClient;
import com.tonywww.foodindustrial.core.text.ConditionVocabulary;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineReadout;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.item.PlatformItems;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.machine.PlatformMachineCapabilities;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * T0 hand tools and placed devices (I12, additives/07 §操作与实现规格): registration, the heat sources
 * of the pots and the shared helpers. The entry of the module {@code content.handcraft}: the content catalogue
 * starts it with {@link #bootstrap()}.
 */
public final class Handcraft {
    private static final String NS = ModInfo.MOD_ID;

    /** Blocks that heat a pot placed right above them when lit (lit campfires by default). */
    public static final String HEAT_SOURCES = "foodindustrial:pot_heat_sources";

    /** A registered device: block, item and block entity type. */
    public record Device(T0Kind kind, Supplier<T0DeviceBlock> block, Supplier<T0BlockItem> item,
                         Supplier<BlockEntityType<T0DeviceBlockEntity>> type) {
    }

    private static final Map<HandTool, Supplier<HandToolItem>> TOOLS = new EnumMap<>(HandTool.class);
    private static final Map<T0Kind, Device> DEVICES = new EnumMap<>(T0Kind.class);

    /**
     * Dried fruit from the drying rack, the food of the fumigation box (07 #25). Finished products of
     * I21, registered early so the chain can be made; food values are game settings (2026-11-10).
     */
    public static final Supplier<Item> DRIED_APPLE = food("dried_apple", "苹果干", "Dried Apple", 4, 0.6F);
    public static final Supplier<Item> DRIED_BERRIES = food("dried_berries", "浆果干", "Dried Berries", 4, 0.4F);

    /** H16 hand seawater pump (I43, additives/07 §H16): its own block, not a {@link T0Kind}, since it takes no recipe input. */
    @SuppressWarnings("unchecked")
    private static final Supplier<BlockEntityType<HandPumpBlockEntity>>[] HAND_PUMP_TYPE = new Supplier[1];
    public static final Supplier<HandPumpBlock> HAND_PUMP = PlatformRegistry.block("hand_seawater_pump",
        props -> new HandPumpBlock(props, () -> HAND_PUMP_TYPE[0].get()),
        // stands beside water: solid, so flowing water does not wash it away
        BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion().forceSolidOn());

    static {
        HAND_PUMP_TYPE[0] = PlatformRegistry.blockEntity("hand_seawater_pump",
            (pos, state) -> new HandPumpBlockEntity(HAND_PUMP_TYPE[0].get(), pos, state), HAND_PUMP);
        Supplier<T0BlockItem> item = PlatformRegistry.blockItem("hand_seawater_pump", HAND_PUMP,
            (b, props) -> new T0BlockItem(b, props, "hand_seawater_pump"), new Item.Properties());
        PlatformMachineCapabilities.register(HAND_PUMP_TYPE[0]);
        Lang.add(Lang.block("hand_seawater_pump"), "手摇海水泵", "Hand Seawater Pump");
        Lang.add(Lang.description("hand_seawater_pump"), "将泵放在海边的水旁，空手右键抽水后用桶或瓶取水",
            "Set by the sea; right-click to pump, take with a bucket");
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
    }

    static {
        for (HandTool tool : HandTool.values()) {
            Supplier<HandToolItem> item = PlatformRegistry.item(tool.id(), props -> new HandToolItem(props, tool), new Item.Properties().stacksTo(1));
            TOOLS.put(tool, item);
            Lang.add(Lang.item(tool.id()), tool.zh(), tool.en());
            Lang.add(Lang.description(tool.id()), tool.descriptionZh(), tool.descriptionEn());
            ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        }
        for (T0Kind kind : T0Kind.values()) {
            DEVICES.put(kind, device(kind));
        }
    }

    private Handcraft() {
    }

    private static Supplier<Item> food(String id, String zh, String en, int nutrition, float saturation) {
        // finished products (dried fruit, foods/19) take their food values from the products' nutrition (I45)
        Item.Properties properties = FoodNutrition.of(id) != null
            ? FoodNutrition.properties(id)
            : PlatformItems.food(new Item.Properties(), nutrition, saturation);
        Supplier<Item> item = PlatformRegistry.item(id, properties);
        Lang.add(Lang.item(id), zh, en);
        ModCreativeTabs.add(ModCreativeTabs.Tab.PRODUCTS, output -> output.accept(new ItemStack(item.get())));
        return item;
    }

    private static Device device(T0Kind kind) {
        @SuppressWarnings("unchecked")
        Supplier<BlockEntityType<T0DeviceBlockEntity>>[] type = new Supplier[1];
        Supplier<T0DeviceBlock> block = PlatformRegistry.block(kind.id(), props -> T0DeviceBlock.create(props, kind, () -> type[0].get()),
            properties(kind));
        type[0] = PlatformRegistry.blockEntity(kind.id(), (pos, state) -> new T0DeviceBlockEntity(type[0].get(), kind, pos, state), block);
        Supplier<T0BlockItem> item = PlatformRegistry.blockItem(kind.id(), block, (b, props) -> new T0BlockItem(b, props, kind.id()),
            new Item.Properties());
        PlatformMachineCapabilities.register(type[0]);
        Lang.add(Lang.block(kind.id()), kind.zh(), kind.en());
        Lang.add(Lang.description(kind.id()), kind.descriptionZh(), kind.descriptionEn());
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return new Device(kind, block, item, type[0]);
    }

    private static BlockBehaviour.Properties properties(T0Kind kind) {
        return switch (kind) {
            case IRON_POT -> BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL).noOcclusion();
            case CLAY_POT, CROCK, SALT_PAN -> BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.DECORATED_POT).noOcclusion();
            case KOJI_TRAY -> BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.BAMBOO_WOOD).noOcclusion();
            default -> BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion();
        };
    }

    public static Supplier<HandToolItem> tool(HandTool tool) {
        return TOOLS.get(tool);
    }

    public static Map<T0Kind, Device> devices() {
        return DEVICES;
    }

    /** Whether {@code state} heats a pot above it: in {@link #HEAT_SOURCES} and lit if it can be lit. */
    public static boolean isHeatSource(BlockState state) {
        if (!state.is(PlatformTags.blockTag(HEAT_SOURCES))) {
            return false;
        }
        return !state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT);
    }

    /** Condition words joined for the action bar ({@code 露天、晴天}). */
    public static Component conditionNames(Set<String> keys) {
        MutableComponent names = Component.empty();
        boolean first = true;
        for (String key : keys) {
            int dot = key.indexOf('.');
            String category = dot < 0 ? key : key.substring(0, dot);
            String value = dot < 0 ? "" : key.substring(dot + 1);
            if (!first) {
                names.append(Component.translatable(GuiText.key("manual", "separator")));
            }
            names.append(ConditionVocabulary.find(category, value).map(word -> Component.translatable(word.translationKey()))
                .orElse(Component.literal(key)));
            first = false;
        }
        return names;
    }

    /** Registers the device specs, the mining tags, the T0 recipes and the client parts. Called during mod construction. */
    public static void bootstrap() {
        HandTool.registerSpecs();
        T0Kind.registerSpecs();
        sharedTags();
        ManualRecipes.bootstrap();
        MachineReadout.register(new DeviceReadout());
        if (Platform.isPhysicalClient()) {
            ManualClient.bootstrap();
        }
    }

    /**
     * The mining tags of the T0 devices and the hand pump, in the shared vanilla tags ({@link SharedTags}) that the world
     * blocks' data writes, in the order declared here. Called during mod construction.
     */
    private static void sharedTags() {
        for (T0Kind kind : T0Kind.values()) {
            SharedTags.block(kind == T0Kind.IRON_POT || kind.isPot() || kind == T0Kind.CROCK || kind == T0Kind.SALT_PAN
                ? "minecraft:mineable/pickaxe" : "minecraft:mineable/axe", NS + ":" + kind.id());
        }
        SharedTags.block("minecraft:mineable/axe", NS + ":hand_seawater_pump");
    }
}

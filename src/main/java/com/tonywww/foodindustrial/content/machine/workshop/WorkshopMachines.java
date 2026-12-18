package com.tonywww.foodindustrial.content.machine.workshop;

import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.machine.block.CasingBlock;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.Climate;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.MachineModule;
import com.tonywww.foodindustrial.core.machine.definition.MachineRequirement;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.definition.StructurePattern;
import com.tonywww.foodindustrial.core.machine.definition.TickPhase;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.machine.PlatformKinetics;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

/**
 * The ten T1 workshop machines M01–M10 (I14, additives/06 §T1 作坊：操作与实现规格, machines/03 §3)
 * with their casings, the hand crank, the condenser and the essential oil separator module. Slots,
 * phases, modes and capabilities follow the design tables; numbers and recipes are game settings.
 */
public final class WorkshopMachines {
    private static final String NS = ModInfo.MOD_ID;

    // ---- members and attachments ----

    public static final Supplier<CasingBlock> KOJI_ROOM_WALL = casing("koji_room_wall", "曲房墙", "Koji Room Wall",
        BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD));
    public static final Supplier<CasingBlock> KILN_BRICK = casing("kiln_brick", "窑砖", "Kiln Bricks",
        BlockBehaviour.Properties.of().strength(2.0F, 6.0F).requiresCorrectToolForDrops());
    public static final Supplier<CasingBlock> DRYING_ROOM_WALL = casing("drying_room_wall", "烘房墙", "Drying Room Wall",
        BlockBehaviour.Properties.of().strength(2.0F, 6.0F).requiresCorrectToolForDrops());

    public static final Supplier<HandCrankBlock> HAND_CRANK = PlatformRegistry.block(HandCrankBlock.ID, HandCrankBlock::new,
        BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.WOOD).noOcclusion());
    public static final Supplier<Block> CONDENSER = PlatformRegistry.block("condenser", Block::new,
        BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops());

    public static final Supplier<Item> ESSENTIAL_OIL_SEPARATOR = PlatformRegistry.item("essential_oil_separator",
        props -> new DescribedItem(props, "essential_oil_separator"), new Item.Properties().stacksTo(1));
    /** M08 module: separates the essential oil layer in steam distillation (machines/01 §4.3). */
    public static final MachineModule OIL_SEPARATOR = MachineModule.register(
        new MachineModule("essential_oil_separator", Capabilities.of("method.oil_separation"), 1000), ESSENTIAL_OIL_SEPARATOR);

    static {
        describedBlockItem(HandCrankBlock.ID, HAND_CRANK, "手摇柄", "Hand Crank",
            "装在人力机器顶部，空手右键转动手摇柄", "Goes on a hand-cranked machine; right-click to turn");
        // Create's transmission interface (I25, 2026-11-11): registered only with Create; texts and assets always.
        PlatformKinetics.registerInterface();
        Lang.add(Lang.block(PlatformKinetics.INTERFACE_ID), "传动接口", "Transmission Interface");
        Lang.add(Lang.description(PlatformKinetics.INTERFACE_ID), "装在人力机器顶部，连接机械动力的传动轴",
            "Goes on a hand-cranked machine; takes a Create shaft");
        PlatformKinetics.onSpeedChanged((level, pos) -> {
            if (level.getBlockEntity(pos.below()) instanceof MachineBlockEntity machine) {
                machine.wake();
            }
        });
        describedBlockItem("condenser", CONDENSER, "冷凝器", "Condenser",
            "装在蒸馏甑或萃取罐顶部，使蒸气凝结成液体", "Goes on top of a pot still to condense the vapour");
        Lang.add(Lang.item("essential_oil_separator"), "精油分层器", "Essential Oil Separator");
        Lang.add(Lang.description("essential_oil_separator"), "装入蒸馏甑后，可在水蒸气蒸馏时分离精油",
            "Pot still module: separates oil in steam distillation");
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(ESSENTIAL_OIL_SEPARATOR.get())));
    }

    // ---- machines ----

    /** M01 (machines/03 §3: I 2 from I47.5, O 2, FI 1, FO 1; hand crank; phase 0). */
    public static final MachineDefinition STONE_MILL = MachineDefinition.builder("stone_mill")
        .name("石磨", "Stone Mill")
        .description("转动手摇柄即可干磨或加水湿磨", "Hand-cranked grinding, dry or wet with water")
        .tier(Tier.T1)
        .types(ProcessTypes.GRINDING)
        .layout(IoLayout.of(2, 2, 1, 1))
        .modes(MachineMode.of("dry_grinding", Capabilities.NONE), MachineMode.of("wet_grinding", Capabilities.NONE))
        .power(PowerKind.MANUAL)
        .phase(TickPhase.MECHANICAL)
        .properties(BlockBehaviour.Properties.of().strength(2.0F, 6.0F).requiresCorrectToolForDrops())
        .shaped()
        .register();

    /** M02 (I 1, O 1, FI 1 from I47.5 for fluid mashes, FO 1; hand crank; phase 0). */
    public static final MachineDefinition SCREW_PRESS = MachineDefinition.builder("screw_press")
        .name("螺旋压榨机", "Screw Press")
        .description("转动手摇柄可榨汁、榨油或为凝胶脱水", "Hand-cranked pressing: juice, oil, gel dewatering")
        .tier(Tier.T1)
        .types(ProcessTypes.PRESSING)
        .layout(IoLayout.of(1, 1, 1, 1))
        .power(PowerKind.MANUAL)
        .phase(TickPhase.MECHANICAL)
        .properties(wood())
        .shaped()
        .register();

    /**
     * M03 (I 4, O 2, FI 3, FO 1, F 1, C 1; fuel; phase 1); also heated extraction and crystallization (2026-11-10); two input
     * tanks from I31 (2026-11-12); four inputs, three input tanks and a catalyst slot from I47.5 (2026-11-19).
     */
    public static final MachineDefinition BOILING_STOVE = MachineDefinition.builder("boiling_stove")
        .name("熬煮灶", "Boiling Stove")
        .description("用燃料加热，可熬煮、蒸发、热浸提或重结晶", "Fuel-fired boiling, hot extraction and recrystallizing")
        .tier(Tier.T1)
        .types(ProcessTypes.BOILING, ProcessTypes.REACTING, ProcessTypes.EXTRACTING, ProcessTypes.CRYSTALLIZING,
            ProcessTypes.STERILIZING, ProcessTypes.COOKING, ProcessTypes.BAKING, ProcessTypes.FRYING)
        .layout(IoLayout.of(4, 2, 3, 1).withCatalyst(1).withFuel(1))
        .capabilities(Capabilities.of("temperature.heated", "method.open_flame"))
        // finished-food line (I41, machines/05 §2.3): the old recipes stay in simmering
        .modes(MachineMode.of("simmering", Capabilities.of("mode.coagulating", "mode.curdling", "mode.enzymolysis"),
                ProcessTypes.BOILING, ProcessTypes.REACTING, ProcessTypes.EXTRACTING, ProcessTypes.CRYSTALLIZING),
            MachineMode.of("cooking", Capabilities.of("mode.water_boiling", "mode.steaming", "mode.braising"), ProcessTypes.COOKING),
            MachineMode.of("frying", Capabilities.NONE, ProcessTypes.FRYING),
            MachineMode.of("pan_roasting", Capabilities.NONE, ProcessTypes.BAKING),
            MachineMode.of("sterilizing", Capabilities.of("mode.pasteurizing", "mode.retorting"), ProcessTypes.STERILIZING))
        .power(PowerKind.FUEL)
        .phase(TickPhase.HEATING)
        .shaped()
        .register();

    /** M04 (I 2, O 2, FI 2 — water or solvent, the gas let in —, FO 1; no power; phase 0); settling and filtration (2026-11-10). */
    public static final MachineDefinition STEEPING_VAT = MachineDefinition.builder("steeping_vat")
        .name("浸提桶", "Steeping Vat")
        .description("可浸泡、淋洗、过滤、澄清或浸提原料，也可通入气体", "Soaking, leaching, filtering, extracting; takes gases")
        .tier(Tier.T1)
        .types(ProcessTypes.SEPARATING, ProcessTypes.EXTRACTING, ProcessTypes.ABSORBING)
        .layout(IoLayout.of(2, 2, 2, 1))
        .capabilities(Capabilities.of("method.settling", "method.filtration"))
        .phase(TickPhase.MECHANICAL)
        .properties(wood())
        .shaped()
        .register();

    /** M05 (I 6, O 1, FI 2, FO 2 — broth, CO2 or biogas —, C 2 — a culture and a second catalyst —; no power; phase 3; I 6, FI 2, C 2 from I47.5). */
    public static final MachineDefinition FERMENTATION_VAT = MachineDefinition.builder("fermentation_vat")
        .name("发酵缸", "Fermentation Vat")
        .description("可开口或密闭发酵，也可用于厌氧消化", "Liquid fermentation: open, sealed or anaerobic")
        .tier(Tier.T1)
        .types(ProcessTypes.FERMENTING, ProcessTypes.CURING)
        .layout(IoLayout.of(6, 1, 2, 2).withCatalyst(2))
        .slotNames(SlotRole.CATALYST, "culture")
        .modes(MachineMode.of("open", Capabilities.of("atmosphere.air"), ProcessTypes.FERMENTING),
            MachineMode.of("sealed", Capabilities.of("atmosphere.airtight"), ProcessTypes.FERMENTING),
            MachineMode.of("anaerobic", Capabilities.of("atmosphere.airtight"), ProcessTypes.FERMENTING),
            // finished-food line (I41): R25 proofing, marinating, aging (the oak barrel in the catalyst slot)
            MachineMode.of("proofing", Capabilities.NONE, ProcessTypes.CURING),
            MachineMode.of("marinating", Capabilities.NONE, ProcessTypes.CURING),
            MachineMode.of("aging", Capabilities.NONE, ProcessTypes.CURING))
        .phase(TickPhase.REACTION)
        .shaped()
        .register();

    /**
     * M06 (I 2, O 2, FI 1 water, C 2 — a culture and a second catalyst —, F 1 brazier; optional fuel; phase 3; multiblock); the
     * second catalyst slot from I53 (2026-12-15 user: the sweet rice mash takes rice mould and brewer's yeast).
     */
    public static final MachineDefinition KOJI_ROOM = MachineDefinition.builder("koji_room")
        .name("曲房", "Koji Room")
        .description("固态发酵或制曲时，可用燃料和水调节温湿度", "Solid fermentation; fuel and water set the climate")
        .tier(Tier.T1)
        .types(ProcessTypes.SOLID_FERMENTING)
        .layout(IoLayout.of(2, 2, 1, 0).withCatalyst(2).withFuel(1))
        .slotNames(SlotRole.CATALYST, "culture")
        .modes(MachineMode.of("koji_tray", Capabilities.NONE), MachineMode.of("shallow_tray", Capabilities.NONE))
        .climate(new Climate(10, 40))
        .phase(TickPhase.REACTION)
        .structure(room(KOJI_ROOM_WALL, "koji_room_wall"))
        .properties(wood())
        .shaped()
        .register();

    /** M07 (I 2, O 3 — product, ash, charcoal —, FO 2 — condensate, gas —, F 1; fuel; phase 1; multiblock). */
    public static final MachineDefinition EARTH_KILN = MachineDefinition.builder("earth_kiln")
        .name("土窑", "Earthen Kiln")
        .description("用燃料加热原料，可煅烧、烧灰或干馏", "Calcining, ashing and dry distillation")
        .tier(Tier.T1)
        .types(ProcessTypes.KILN)
        .layout(IoLayout.of(2, 3, 0, 2).withFuel(1))
        .capabilities(Capabilities.of("temperature.heated", "temperature.high"))
        .modes(MachineMode.of("calcining", Capabilities.of("atmosphere.air")),
            MachineMode.of("ashing", Capabilities.of("atmosphere.air")),
            MachineMode.of("dry_distillation", Capabilities.of("atmosphere.airtight")))
        .power(PowerKind.FUEL)
        .phase(TickPhase.HEATING)
        .structure(room(KILN_BRICK, "kiln_brick"))
        .shaped()
        .register();

    /** M08 (I 1, O 1 residue, FI 1, FO 2 — distillate, residual liquid —, F 1, X 1; fuel; phase 1). */
    public static final MachineDefinition POT_STILL = MachineDefinition.builder("pot_still")
        .name("蒸馏甑", "Pot Still")
        .description("顶部装上冷凝器后，可用于蒸馏、水蒸气蒸馏或升华", "Distilling and subliming; needs a condenser on top")
        .tier(Tier.T1)
        .types(ProcessTypes.DISTILLING)
        .layout(IoLayout.of(1, 1, 1, 2).withFuel(1).withModules(1))
        .capabilities(Capabilities.of("temperature.heated"))
        .modes(MachineMode.of("distillation", Capabilities.NONE), MachineMode.of("steam_distillation", Capabilities.NONE),
            MachineMode.of("sublimation", Capabilities.NONE))
        .modules(OIL_SEPARATOR)
        .requires(MachineRequirement.blockAbove(CONDENSER, Lang.block("condenser")))
        .power(PowerKind.FUEL)
        .phase(TickPhase.HEATING)
        .shaped()
        .register();

    /** M09 (I 1 seed or modifier, O 1, FI 1, FO 1 mother liquor; no power; phase 2). */
    public static final MachineDefinition CRYSTALLIZING_TANK = MachineDefinition.builder("crystallizing_tank")
        .name("结晶槽", "Crystallizing Tank")
        .description("通过冷却或露天晾晒使溶液结晶，并保留母液", "Cooling or sun crystallizing; leaves mother liquor")
        .tier(Tier.T1)
        .types(ProcessTypes.CRYSTALLIZING)
        .layout(IoLayout.of(1, 1, 1, 1))
        .modes(MachineMode.of("cooling_crystallization", Capabilities.of("temperature.cooling")),
            MachineMode.outdoors("sun_crystallization"))
        .phase(TickPhase.REFINING)
        .shaped()
        .register();

    /** M10 (I 4, O 4, FO 1 flue gas, F 1; fuel; phase 1; multiblock). */
    public static final MachineDefinition DRYING_ROOM = MachineDefinition.builder("drying_room")
        .name("烘房", "Drying Room")
        .description("可烘干或烟熏原料，也可燃硫制取烟气", "Drying, smoking and sulfur burning")
        .tier(Tier.T1)
        .types(ProcessTypes.DRYING, ProcessTypes.FUMIGATING, ProcessTypes.GAS_REACTING)
        .layout(IoLayout.of(4, 4, 0, 1).withFuel(1))
        .capabilities(Capabilities.of("temperature.heated"))
        .modes(MachineMode.of("drying", Capabilities.NONE, ProcessTypes.DRYING),
            MachineMode.of("smoking", Capabilities.NONE, ProcessTypes.FUMIGATING),
            MachineMode.of("sulfur_burning", Capabilities.NONE, ProcessTypes.GAS_REACTING))
        .power(PowerKind.FUEL)
        .phase(TickPhase.HEATING)
        .structure(room(DRYING_ROOM_WALL, "drying_room_wall"))
        .shaped()
        .register();

    private WorkshopMachines() {
    }

    /** The ten machines in M01–M10 order. */
    /** M54 (I43, additives/07 §M54: FO 1 of 4,000 mB, 10 FE/t; W03 every 40 ticks on the coast). */
    public static final MachineDefinition SEAWATER_PUMP = MachineDefinition.builder("seawater_pump")
        .name("电动海水泵", "Seawater Pump")
        .description("在海洋或沙滩群系，紧挨水放置并通电后即可抽取海水", "Set by the sea; pumps seawater on power")
        .tier(Tier.T1)
        .types(ProcessTypes.PUMPING)
        .layout(IoLayout.of(0, 0, 0, 1))
        .tankCapacity(4000)
        // T1 machines have no FE buffer by default; 4,000 FE is 400 ticks of pumping (I43)
        .energyCapacity(4_000)
        .mayHave(Capabilities.of("environment.coastal"))
        .power(PowerKind.ENERGY)
        .phase(TickPhase.MECHANICAL)
        .entity(SeawaterPumpBlockEntity::new)
        .shaped()
        .register();

    public static List<MachineDefinition> machines() {
        return List.of(STONE_MILL, SCREW_PRESS, BOILING_STOVE, STEEPING_VAT, FERMENTATION_VAT, KOJI_ROOM, EARTH_KILN, POT_STILL,
            CRYSTALLIZING_TANK, DRYING_ROOM, SEAWATER_PUMP);
    }

    /** Casing block ids. */
    public static List<String> casings() {
        return List.of("koji_room_wall", "kiln_brick", "drying_room_wall");
    }

    /** Machines built of wood (also mined with an axe). */
    static List<MachineDefinition> wooden() {
        return List.of(SCREW_PRESS, STEEPING_VAT, KOJI_ROOM);
    }

    /** Loads the class (registration happens in the static fields). Called during mod construction. */
    public static void bootstrap() {
        machines();
        sharedTags();
    }

    /**
     * The mining tags of this group's blocks, in the shared vanilla tags ({@link SharedTags}) that the world blocks' data
     * writes, in the order declared here. Called during mod construction.
     */
    private static void sharedTags() {
        SharedTags.block("minecraft:mineable/axe", NS + ":koji_room_wall");
        SharedTags.block("minecraft:mineable/pickaxe", NS + ":kiln_brick");
        SharedTags.block("minecraft:mineable/pickaxe", NS + ":drying_room_wall");
        SharedTags.block("minecraft:mineable/pickaxe", NS + ":condenser");
        SharedTags.block("minecraft:mineable/axe", NS + ":" + HandCrankBlock.ID);
        for (MachineDefinition machine : wooden()) {
            SharedTags.block("minecraft:mineable/axe", NS + ":" + machine.id());
        }
    }

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD);
    }

    /**
     * Fixed 3 × 3 × 3 room (2026-11-10): casing or ports all round, the centre left free, the controller
     * in the middle of the front face.
     */
    private static StructurePattern room(Supplier<? extends Block> casing, String casingId) {
        return StructurePattern.builder()
            .layer("###", "###", "###")
            .layer("###", "# #", "#C#")
            .layer("###", "###", "###")
            .where('#', Lang.block(casingId), true, casing)
            .build();
    }

    private static Supplier<CasingBlock> casing(String id, String zh, String en, BlockBehaviour.Properties properties) {
        Supplier<CasingBlock> block = PlatformRegistry.block(id, CasingBlock::new, properties);
        Supplier<BlockItem> item = PlatformRegistry.blockItem(id, block, new Item.Properties());
        Lang.add(Lang.block(id), zh, en);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return block;
    }

    private static void describedBlockItem(String id, Supplier<? extends Block> block, String zh, String en, String descZh, String descEn) {
        Supplier<DescribedBlockItem> item = PlatformRegistry.blockItem(id, block, (b, props) -> new DescribedBlockItem(b, props, id),
            new Item.Properties());
        Lang.add(Lang.block(id), zh, en);
        Lang.add(Lang.description(id), descZh, descEn);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
    }
}

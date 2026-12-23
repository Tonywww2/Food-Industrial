package com.tonywww.foodindustrial.content.machine.mechanical;

import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.machine.block.AirIntakeBlock;
import com.tonywww.foodindustrial.core.machine.block.CasingBlock;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.GasSupply;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.MachineModule;
import com.tonywww.foodindustrial.core.machine.definition.MachineRequirement;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.definition.StructurePattern;
import com.tonywww.foodindustrial.core.machine.definition.TickPhase;
import com.tonywww.foodindustrial.core.machine.definition.Upgrade;
import com.tonywww.foodindustrial.content.machine.workshop.DescribedBlockItem;
import com.tonywww.foodindustrial.content.machine.workshop.DescribedItem;
import com.tonywww.foodindustrial.content.machine.workshop.WorkshopMachines;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import com.tonywww.foodindustrial.platform.item.PlatformBlocks;
import com.tonywww.foodindustrial.platform.item.PlatformBlocks.Sound;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

/**
 * The nine T2 machines M11, M12, M14, M15, M17–M21 (I15, additives/06 §T2 机械化：操作与实现规格,
 * machines/03 §3) with the upgrades, the modules, the machine frame, the two casings and the air
 * intake. Every machine runs on FE; slots, phases, modes and capabilities follow the design tables;
 * numbers, names and recipes are game settings (pending review).
 */
public final class MechanicalMachines {
    private static final String NS = ModInfo.MOD_ID;

    private static final String AIR = MachineDefinition.AIR;

    // ---- members ----

    public static final Supplier<CasingBlock> TOWER_WALL = casing("tower_wall", "塔壁", "Tower Wall");
    public static final Supplier<CasingBlock> KILN_SHELL = casing("kiln_shell", "窑筒壳", "Kiln Shell");
    public static final Supplier<AirIntakeBlock> AIR_INTAKE = PlatformRegistry.block("air_intake", AirIntakeBlock::new, metal());

    public static final Supplier<Item> MACHINE_FRAME = described("machine_frame", 64, "机械框架", "Machine Frame",
        "用于合成 T2 机器", "Shared frame of the T2 machines");

    // ---- upgrades (machines/01 §1 rule 4, §1.2; 2026-11-11) ----

    public static final Supplier<Item> SPEED_UPGRADE = upgrade("speed_upgrade", new Upgrade(1500, 2000, 0), "速率升级", "Speed Upgrade",
        "每装 1 个，运行速率提高 50%，能耗翻倍", "Each: speed ×1.5, energy use ×2");
    public static final Supplier<Item> EFFICIENCY_UPGRADE = upgrade("efficiency_upgrade", new Upgrade(1000, 700, 0), "能效升级",
        "Efficiency Upgrade", "每装 1 个，能耗降低 30%", "Each: energy use ×0.7");
    public static final Supplier<Item> PARALLEL_UPGRADE = upgrade("parallel_upgrade", new Upgrade(1000, 1000, 1), "并行升级", "Parallel Upgrade",
        "原料充足时，每装 1 个就能同时多加工 1 份", "Each runs one more copy when the inputs allow");
    public static final Supplier<Item> STANDARDIZATION_MODULE = upgrade("standardization_module", Upgrade.standardisation(), "规范化模块",
        "Standardization Module", "将产物的纯度降至当前档位的下限", "Lowers products to their grade's lower bound");

    // ---- modules (machines/01 §4.3) ----

    public static final MachineModule FILTER_PLATES = module("filter_plates", 1000, "滤板组", "Filter Plates",
        "装入固液分离机后可过滤物料", "Separator module: filtration", "method.filtration");
    public static final MachineModule CENTRIFUGE_DRUM = module("centrifuge_drum", 1000, "离心转鼓", "Centrifuge Drum",
        "装入固液分离机后可进行离心分离", "Separator module: centrifugation", "method.centrifuge");
    public static final MachineModule CORROSION_LINING = module("corrosion_lining", 1000, "耐腐蚀内衬", "Corrosion-Resistant Lining",
        "使搅拌反应罐能处理腐蚀性物料", "Reactor module: corrosion resistant", "method.corrosion_resistant");
    /** One item for M14 and M15 (2026-11-05); gives both vacuum words of the vocabulary. */
    public static final MachineModule VACUUM_PUMP = module("vacuum_pump", 1000, "真空泵", "Vacuum Pump",
        "为搅拌反应罐或蒸发结晶器抽真空", "Reactor and evaporator module: vacuum", "pressure.vacuum", "method.vacuum");
    public static final MachineModule CRYO_JACKET = module("cryo_jacket", Tier.T3, 1000, "低温夹套", "Cryogenic Jacket",
        "用于冷冻搅拌反应罐内的物料", "Reactor module: freezing", "temperature.freezing");
    public static final MachineModule UV_LAMP = module("uv_lamp", Tier.T4, 1000, "紫外灯", "UV Lamp",
        "为搅拌反应罐提供紫外光", "Reactor module: ultraviolet", "method.ultraviolet");
    public static final MachineModule MULTI_EFFECT = module("multi_effect", Tier.T3, 500, "多效蒸发器", "Multiple-Effect Evaporator",
        "装入蒸发结晶器后，机器能耗减半", "Evaporator module: half energy use");
    public static final MachineModule CHILL_ROLL = module("chill_roll", 1000, "冷却辊", "Chill Roll",
        "装入干燥机后，可将熔体迅速冷却成片", "Dryer module: cooling, flakes melts", "temperature.cooling");
    public static final MachineModule FREEZE_DRYER = module("freeze_dryer", Tier.T4, 1000, "冷冻干燥单元", "Freeze-Drying Unit",
        "装入干燥机后，可在真空下冷冻干燥热敏物料", "Dryer module: freezing and vacuum for heat-sensitive goods",
        "temperature.freezing", "pressure.vacuum", "method.vacuum", "heat_sensitivity.sensitive", "heat_sensitivity.very_sensitive");
    public static final MachineModule SUPERCRITICAL_UNIT = module("supercritical_unit", Tier.T4, 1000, "超临界单元", "Supercritical Unit",
        "使萃取罐能在高压下进行超临界萃取", "Extraction tank module: supercritical, high pressure", "method.supercritical", "pressure.high");
    public static final MachineModule LEAD_CHAMBER = module("lead_chamber", 1000, "铅室衬里", "Lead Chamber Lining",
        "装入吸收塔后可用铅室法制取硫酸", "Absorption tower module: lead chamber process", "method.lead_chamber");
    public static final MachineModule EMULSIFYING_HEAD = module("emulsifying_head", 1000, "高剪切乳化头", "High-Shear Emulsifying Head",
        "装入调配机后可乳化物料", "Mixer module: emulsifying", "method.emulsifying");
    public static final MachineModule INTERNAL_MIXER = module("internal_mixer", Tier.T3, 1000, "密炼转子", "Internal Mixer Rotors",
        "装入调配机后可密炼物料", "Mixer module: internal mixing", "method.internal_mixing");
    /**
     * T3 module of M19 (I52, 2026-12-15 user): the high pressure of popping candy's carbonation (600 psi, foods/20 §4.18); the
     * carbonation mode alone is pressurized (soft drinks, T2). Shares M19's one module slot with the lead chamber lining.
     */
    public static final MachineModule HIGH_PRESSURE_UNIT = module("high_pressure_unit", Tier.T3, 1000, "高压单元", "High-Pressure Unit",
        "装入吸收塔后可在高压下碳化", "Absorption tower module: high-pressure carbonation", "pressure.high");

    static {
        describedBlockItem("air_intake", AIR_INTAKE, "进气口", "Air Intake",
            "替换多方块机器的外壳，外侧必须留空才能进气", "Replaces casing; lets air in through an open outer side");
    }

    // ---- machines ----

    /** M11 (machines/03 §3: I 2 from I47.5, O 2, U 2; phase 0); the I09 sample made a real machine. */
    public static final MachineDefinition CRUSHER = MachineDefinition.builder("crusher")
        .name("粉碎机", "Crusher")
        .description("通电后自动研磨，基础速率是石磨的 2 倍", "Electric grinding, faster and richer than the stone mill")
        .tier(Tier.T2)
        .types(ProcessTypes.GRINDING)
        .layout(IoLayout.of(2, 2, 0, 0).withUpgrades(2))
        .power(PowerKind.ENERGY)
        .phase(TickPhase.MECHANICAL)
        .shaped()
        .register();

    /** M12 (I 1, O 2, FI 1, FO 2, U 2, X 2; phase 0): pressing and separation; filtering and spinning by module. */
    public static final MachineDefinition SOLID_LIQUID_SEPARATOR = MachineDefinition.builder("solid_liquid_separator")
        .name("固液分离机", "Solid-Liquid Separator")
        .description("可压榨物料，装入相应模块后可过滤或离心分离", "Pressing and separating; modules add filters and spinning")
        .tier(Tier.T2)
        .types(ProcessTypes.PRESSING, ProcessTypes.SEPARATING)
        .layout(IoLayout.of(1, 2, 1, 2).withUpgrades(2).withModules(2))
        .modules(FILTER_PLATES, CENTRIFUGE_DRUM)
        .power(PowerKind.ENERGY)
        .phase(TickPhase.MECHANICAL)
        .shaped()
        .register();

    /**
     * M14 (I 3, O 2, FI 6, FO 3, C 1, U 2, X 3; phase 3; six input tanks from I31, 2026-11-11; three output tanks, 2026-11-12): heated or cooled, air from the back, inert while
     * an input tank holds nitrogen (10 mB per 40 running ticks).
     */
    public static final MachineDefinition STIRRED_REACTOR = MachineDefinition.builder("stirred_reactor")
        .name("搅拌反应罐", "Stirred Reactor")
        .description("液相反应时可加热、冷却或通氮，空气从背面进入", "Liquid reactions; heats, cools, takes nitrogen and air")
        .tier(Tier.T2)
        .types(ProcessTypes.REACTING)
        .layout(IoLayout.of(3, 2, 6, 3).withCatalyst(1).withUpgrades(2).withModules(3))
        .capabilities(Capabilities.of("temperature.heated", "temperature.cooling"))
        .modes(MachineMode.of("reaction", Capabilities.NONE),
            MachineMode.of("polymerization", Capabilities.of("method.polymerization")),
            // finished-food line (I41, I42): R11 coagulating, curdling and enzymolysis (machines/05 §2.1)
            MachineMode.of("coagulating", Capabilities.NONE), MachineMode.of("curdling", Capabilities.NONE),
            MachineMode.of("enzymolysis", Capabilities.NONE))
        .modules(CORROSION_LINING, VACUUM_PUMP, CRYO_JACKET, UV_LAMP)
        .airIntake()
        .gas(new GasSupply("atmosphere.inert", "foodindustrial:nitrogen", 10, 40))
        .power(PowerKind.ENERGY)
        .phase(TickPhase.REACTION)
        .shaped()
        .register();

    /** M15 (I 3, O 2, FI 2, FO 2, C 1, U 2, X 2; phase 2; I 3 and C 1 from I47.5): five modes over boiling (R05) and crystallizing (R06). */
    public static final MachineDefinition EVAPORATING_CRYSTALLIZER = MachineDefinition.builder("evaporating_crystallizer")
        .name("蒸发结晶器", "Evaporating Crystallizer")
        .description("可浓缩溶液或使其结晶，支持真空泵和多效蒸发器", "Concentrating and crystallizing; vacuum and multi-effect")
        .tier(Tier.T2)
        .types(ProcessTypes.BOILING, ProcessTypes.CRYSTALLIZING)
        .layout(IoLayout.of(3, 2, 2, 2).withCatalyst(1).withUpgrades(2).withModules(2))
        .modes(MachineMode.of("concentration", Capabilities.of("temperature.heated"), ProcessTypes.BOILING),
            MachineMode.of("evaporative_crystallization", Capabilities.of("temperature.heated"), ProcessTypes.CRYSTALLIZING),
            MachineMode.of("cooling_crystallization", Capabilities.of("temperature.cooling"), ProcessTypes.CRYSTALLIZING),
            MachineMode.of("isoelectric", Capabilities.NONE, ProcessTypes.CRYSTALLIZING),
            MachineMode.of("freezing", Capabilities.of("temperature.freezing"), ProcessTypes.CRYSTALLIZING))
        .modules(VACUUM_PUMP, MULTI_EFFECT)
        .power(PowerKind.ENERGY)
        .phase(TickPhase.REFINING)
        .shaped()
        .register();

    /** M17 (I 2, O 2, FI 1, U 2, X 2; phase 2): drum or flash drying; flash drying breathes through the back. */
    public static final MachineDefinition DRYER = MachineDefinition.builder("dryer")
        .name("干燥机", "Dryer")
        .description("可用滚筒或气流干燥物料，气流模式需从背面进气", "Drum or flash drying; flash drying needs air from behind")
        .tier(Tier.T2)
        .types(ProcessTypes.DRYING)
        .layout(IoLayout.of(2, 2, 1, 0).withUpgrades(2).withModules(2))
        .capabilities(Capabilities.of("temperature.heated"))
        .modes(MachineMode.of("drum_drying", Capabilities.NONE),
            MachineMode.of("flash_drying", Capabilities.NONE).needing(AIR))
        .modules(CHILL_ROLL, FREEZE_DRYER)
        .airIntake()
        .power(PowerKind.ENERGY)
        .phase(TickPhase.REFINING)
        .shaped()
        .register();

    /** M18 (I 2, O 2, FI 2, FO 2, U 2, X 1; phase 0): solvent recovery needs a condenser on top. */
    public static final MachineDefinition EXTRACTION_TANK = MachineDefinition.builder("extraction_tank")
        .name("萃取罐", "Extraction Tank")
        .description("顶部装上冷凝器后，可在浸提或萃取时回收溶剂", "Solvent extraction; a condenser on top recovers solvent")
        .tier(Tier.T2)
        .types(ProcessTypes.EXTRACTING)
        .layout(IoLayout.of(2, 2, 2, 2).withUpgrades(2).withModules(1))
        .capabilities(Capabilities.of("method.solvent_recovery", "temperature.heated"))
        .modes(MachineMode.of("solvent_extraction", Capabilities.NONE), MachineMode.of("liquid_extraction", Capabilities.NONE))
        .modules(SUPERCRITICAL_UNIT)
        .requires(MachineRequirement.blockAbove(WorkshopMachines.CONDENSER, Lang.block("condenser")))
        .power(PowerKind.ENERGY)
        .phase(TickPhase.MECHANICAL)
        .shaped()
        .register();

    /**
     * M19 (I 1, O 1, FI 2, FO 2, U 2, X 1; phase 0; multiblock): a 3 × 3 tower of 4–8 layers, the
     * controller in the middle of the bottom front; every layer above four adds 25% speed (2026-11-11).
     */
    public static final MachineDefinition ABSORPTION_TOWER = MachineDefinition.builder("absorption_tower")
        .name("吸收塔", "Absorption Tower")
        .description("塔高 4–8 层，加高塔身可加快气体吸收和碳化", "Gas absorption and carbonation; 4–8 layers, taller is faster")
        .tier(Tier.T2)
        .types(ProcessTypes.ABSORBING)
        .layout(IoLayout.of(1, 1, 2, 2).withUpgrades(2).withModules(1))
        // carbonation runs under pressure (I41: soft drinks); popping candy's 600 psi takes the T3 high-pressure unit (I52)
        .modes(MachineMode.of("absorption", Capabilities.NONE), MachineMode.of("carbonation", Capabilities.of("pressure.pressurized")),
            MachineMode.of("combustion", Capabilities.NONE).needing(AIR))
        .modules(LEAD_CHAMBER, HIGH_PRESSURE_UNIT)
        .airIntake()
        .heightBonus(4, 250)
        .power(PowerKind.ENERGY)
        .phase(TickPhase.MECHANICAL)
        .structure(StructurePattern.builder()
            .layer("###", "###", "#C#")
            .layer("###", "# #", "###").repeat(2, 6)
            .layer("###", "###", "###")
            .where('#', Lang.block("tower_wall"), true, TOWER_WALL, AIR_INTAKE)
            .build())
        .shaped()
        .register();

    /**
     * M20 (I 3, O 3, FO 1, U 2, X 1; phase 1; multiblock): a 3 × 3 tube five blocks long with a hollow
     * centre line, the controller in the middle of its front end.
     */
    public static final MachineDefinition ROTARY_KILN = MachineDefinition.builder("rotary_kiln")
        .name("回转窑", "Rotary Kiln")
        .description("可在高温下煅烧、焙烧、熔融或活化物料", "Calcining, roasting, melting, activation and more")
        .tier(Tier.T2)
        .types(ProcessTypes.KILN)
        .layout(IoLayout.of(3, 3, 0, 1).withUpgrades(2).withModules(1))
        .capabilities(Capabilities.of("temperature.heated", "temperature.high"))
        .modes(MachineMode.of("calcining", Capabilities.NONE).needing(AIR),
            MachineMode.of("roasting", Capabilities.NONE).needing(AIR),
            MachineMode.of("condensation", Capabilities.NONE),
            MachineMode.of("melting", Capabilities.NONE),
            MachineMode.of("alkali_fusion", Capabilities.NONE),
            MachineMode.of("activation", Capabilities.NONE))
        // chlorination went to the gas-phase reactor's fluidized bed (I56, 11 问题 82); kilns saved in it come back calcining
        .retiredMode("chlorination")
        // I31 (P104): oxides reduced by coke below their melting point, air kept out
        .modes(MachineMode.of("reduction", Capabilities.NONE))
        .airIntake()
        .power(PowerKind.ENERGY)
        .phase(TickPhase.HEATING)
        .structure(StructurePattern.builder()
            .layer("###", "###", "###", "###", "###")
            .layer("# #", "# #", "# #", "# #", "#C#")
            .layer("###", "###", "###", "###", "###")
            .where('#', Lang.block("kiln_shell"), true, KILN_SHELL, AIR_INTAKE)
            .build())
        .shaped()
        .register();

    /**
     * M21 (I 9, O 2, FI 3, FO 1, A 8, U 2, X 1; phase 0; three input tanks from I31; nine inputs, level with the crafting table,
     * from I47.5): blending recipes, homogenizing and normalizing jobs.
     */
    public static final MachineDefinition MIXER = MachineDefinition.builder("mixer")
        .name("调配机", "Mixer")
        .description("可配料、调匀物料纯度或转换其他模组的同类物品", "Blending; evens out purity; converts other mods' items")
        .tier(Tier.T2)
        .types(ProcessTypes.MIXING)
        // C 1 from I49: the brewer's yeast of a leavened batter (fagao, foods/13 §6.7)
        .layout(IoLayout.of(9, 2, 3, 1).withCatalyst(1).withUpgrades(2).withModules(1).withAdditives(8))
        .slotNames(SlotRole.CATALYST, "culture")
        .modes(MachineMode.of("blending", Capabilities.NONE),
            MachineMode.of(MixerBlockEntity.HOMOGENIZING, Capabilities.NONE),
            MachineMode.of(MixerBlockEntity.NORMALIZING, Capabilities.NONE),
            // finished-food line (I41, machines/05 §2.3)
            MachineMode.of("whipping", Capabilities.NONE), MachineMode.of("churning", Capabilities.NONE),
            MachineMode.of("high_pressure_homogenizing", Capabilities.NONE))
        .modules(EMULSIFYING_HEAD, INTERNAL_MIXER)
        .entity(MixerBlockEntity::new)
        .power(PowerKind.ENERGY)
        .phase(TickPhase.MECHANICAL)
        .shaped()
        .register();

    private MechanicalMachines() {
    }

    /** The nine machines in M11–M21 order. */
    public static List<MachineDefinition> machines() {
        return List.of(CRUSHER, SOLID_LIQUID_SEPARATOR, STIRRED_REACTOR, EVAPORATING_CRYSTALLIZER, DRYER, EXTRACTION_TANK,
            ABSORPTION_TOWER, ROTARY_KILN, MIXER);
    }

    /** Ids of the upgrade items. */
    public static List<String> upgrades() {
        return List.of("speed_upgrade", "efficiency_upgrade", "parallel_upgrade", "standardization_module");
    }

    /** Ids of the module items, T2 first. */
    public static List<String> modules() {
        return List.of("filter_plates", "centrifuge_drum", "corrosion_lining", "vacuum_pump", "chill_roll", "lead_chamber",
            "emulsifying_head", "cryo_jacket", "uv_lamp", "multi_effect", "freeze_dryer", "supercritical_unit", "internal_mixer",
            "high_pressure_unit");
    }

    /** Casing block ids. */
    public static List<String> casings() {
        return List.of("tower_wall", "kiln_shell");
    }

    /** Loads the class (registration happens in the static fields). Called during mod construction. */
    public static void bootstrap() {
        machines();
        sharedTags();
        ModCreativeTabs.icon(ModCreativeTabs.Tab.MACHINES, () -> new ItemStack(STIRRED_REACTOR.item()));
    }

    /**
     * The mining tags of this group's blocks, in the shared vanilla tags ({@link SharedTags}) that the world blocks' data
     * writes, in the order declared here. Called during mod construction.
     */
    private static void sharedTags() {
        for (String casing : casings()) {
            SharedTags.block("minecraft:mineable/pickaxe", NS + ":" + casing);
        }
        SharedTags.block("minecraft:mineable/pickaxe", NS + ":air_intake");
    }

    private static BlockBehaviour.Properties metal() {
        return PlatformBlocks.of(Sound.METAL).strength(3.5F, 6.0F).requiresCorrectToolForDrops();
    }

    private static Supplier<CasingBlock> casing(String id, String zh, String en) {
        Supplier<CasingBlock> block = PlatformRegistry.block(id, CasingBlock::new, metal());
        Supplier<BlockItem> item = PlatformRegistry.blockItem(id, block, new Item.Properties());
        Lang.add(Lang.block(id), zh, en);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return block;
    }

    private static Supplier<Item> described(String id, int stack, String zh, String en, String descZh, String descEn) {
        Supplier<Item> item = PlatformRegistry.item(id, props -> new DescribedItem(props, id), new Item.Properties().stacksTo(stack));
        Lang.add(Lang.item(id), zh, en);
        Lang.add(Lang.description(id), descZh, descEn);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return item;
    }

    private static Supplier<Item> upgrade(String id, Upgrade effect, String zh, String en, String descZh, String descEn) {
        Supplier<Item> item = described(id, 16, zh, en, descZh, descEn);
        Upgrade.register(item, effect);
        return item;
    }

    private static MachineModule module(String id, int energyPermille, String zh, String en, String descZh, String descEn, String... capabilities) {
        return module(id, null, energyPermille, zh, en, descZh, descEn, capabilities);
    }

    /** A module whose item is of a higher tier than the machine it fits ({@code null}: the machine's own). */
    private static MachineModule module(String id, Tier tier, int energyPermille, String zh, String en, String descZh, String descEn,
                                        String... capabilities) {
        Supplier<Item> item = described(id, 1, zh, en, descZh, descEn);
        return MachineModule.register(new MachineModule(id, capabilities.length == 0 ? Capabilities.NONE : Capabilities.of(capabilities),
            energyPermille, tier), item);
    }

    private static void describedBlockItem(String id, Supplier<? extends Block> block, String zh, String en, String descZh, String descEn) {
        Supplier<DescribedBlockItem> item = PlatformRegistry.blockItem(id, block, (b, props) -> new DescribedBlockItem(b, props, id),
            new Item.Properties());
        Lang.add(Lang.block(id), zh, en);
        Lang.add(Lang.description(id), descZh, descEn);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
    }
}

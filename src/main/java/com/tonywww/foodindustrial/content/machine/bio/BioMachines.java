package com.tonywww.foodindustrial.content.machine.bio;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.gui.MachineAddons;
import com.tonywww.foodindustrial.core.gui.client.ClientGui;
import com.tonywww.foodindustrial.core.machine.block.CasingBlock;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.definition.StructurePattern;
import com.tonywww.foodindustrial.core.machine.definition.TickPhase;
import com.tonywww.foodindustrial.content.machine.bio.client.PlateWidget;
import com.tonywww.foodindustrial.content.machine.mechanical.MechanicalMachines;
import com.tonywww.foodindustrial.content.machine.workshop.DescribedItem;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

/**
 * The three T4 machines M29–M31 (I17, additives/06 §T4 生物 / 精细：操作与实现规格, machines/03 §3) with
 * the clean frame, the sterile vessel wall and the membrane module. Numbers, names and recipes are game
 * settings (pending review).
 */
public final class BioMachines {
    private static final String NS = ModInfo.MOD_ID;
    private static final String AIR = MachineDefinition.AIR;

    // ---- members and items ----

    public static final Supplier<CasingBlock> STERILE_VESSEL_WALL = PlatformRegistry.block("sterile_vessel_wall", CasingBlock::new,
        BlockBehaviour.Properties.of().strength(4.0F, 8.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final Supplier<Item> CLEAN_FRAME = described("clean_frame", 64, "洁净框架", "Clean Frame",
        "用于合成 T4 机器", "Shared frame of the T4 machines");
    /** Consumable of M31 in its catalyst slot (tag {@code foodindustrial:catalysts/membrane}). */
    public static final Supplier<Item> MEMBRANE_MODULE = described("membrane_module", 64, "膜组件", "Membrane Module",
        "膜分离机的耗材，需放入膜组件槽", "Consumable of the membrane separator");

    static {
        Supplier<BlockItem> wall = PlatformRegistry.blockItem("sterile_vessel_wall", STERILE_VESSEL_WALL, new Item.Properties());
        Lang.add(Lang.block("sterile_vessel_wall"), "无菌罐壁", "Sterile Vessel Wall");
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(wall.get())));
        SharedTags.item(NS + ":catalysts/membrane", NS + ":membrane_module");
    }

    // ---- machines ----

    /**
     * M29 (I 2, O 1, FI 3, FO 2, C 2 cultures, U 4; phase 3; multiblock 3 × 3, 1–4 vessel layers): sterile,
     * aerated through air intakes or sealed; one parallel copy per vessel layer.
     */
    public static final MachineDefinition STERILE_FERMENTER = MachineDefinition.builder("sterile_fermenter")
        .name("无菌发酵罐", "Aseptic Fermenter")
        .description("加高罐体可提高每批无菌发酵的产量", "Aseptic fermentation; a taller vessel makes more")
        .tier(Tier.T4)
        .types(ProcessTypes.FERMENTING, ProcessTypes.REACTING)
        .layout(IoLayout.of(2, 1, 3, 2).withCatalyst(2).withUpgrades(4))
        .slotNames(SlotRole.CATALYST, "culture", "culture")
        .capabilities(Capabilities.of("sterile.sterile"))
        .modes(MachineMode.of("aerated", Capabilities.NONE, ProcessTypes.FERMENTING).needing(AIR),
            MachineMode.of("sealed", Capabilities.of("atmosphere.airtight"), ProcessTypes.FERMENTING),
            // finished-food line (I41): R11 enzymolysis (saccharifying wort), aseptic
            MachineMode.of("enzymolysis", Capabilities.NONE, ProcessTypes.REACTING))
        .airIntake()
        .power(PowerKind.ENERGY)
        .phase(TickPhase.REACTION)
        .structure(StructurePattern.builder()
            .layer("###", "###", "#C#")
            .layer("###", "# #", "###").repeat(1, 4)
            .layer("###", "###", "###")
            .where('#', Lang.block("sterile_vessel_wall"), true, STERILE_VESSEL_WALL, MechanicalMachines.AIR_INTAKE)
            .build())
        .entity(SterileFermenterBlockEntity::new)
        .shaped()
        .register();

    /** M30 (I 4, O 2, U 4; phase 3): its own window with a culture plate (2026-11-11). */
    public static final MachineDefinition CULTURE_BENCH = MachineDefinition.builder(CultureBenchBlockEntity.ID)
        .name("菌种工作台", "Culture Bench")
        .description("可分离、纯化和扩培菌种，也可用于诱变和基因重组", "Isolates, purifies, mutates, engineers and grows cultures")
        .tier(Tier.T4)
        .types(ProcessTypes.CULTURING)
        .layout(IoLayout.of(4, 2, 0, 0).withUpgrades(4))
        .slotNames(SlotRole.INPUT, "sample", "medium", "donor", "vector")
        .slotFilters(SlotRole.INPUT, CultureBenchSlots.SAMPLES, CultureBenchSlots.MEDIA, CultureBenchSlots.DONORS, CultureBenchSlots.VECTORS)
        .capabilities(Capabilities.of("sterile.sterile"))
        .modes(MachineMode.of("isolation", Capabilities.NONE), MachineMode.of("purification", Capabilities.NONE),
            MachineMode.of("mutagenesis", Capabilities.NONE), MachineMode.of("recombination", Capabilities.NONE),
            MachineMode.of(CultureBenchBlockEntity.EXPANSION, Capabilities.NONE))
        .power(PowerKind.ENERGY)
        .phase(TickPhase.REACTION)
        .entity(CultureBenchBlockEntity::new)
        .shaped()
        .register();

    /** M31 (FI 2, FO 2, C 1 membrane, U 4; phase 2). */
    public static final MachineDefinition MEMBRANE_SEPARATOR = MachineDefinition.builder("membrane_separator")
        .name("膜分离机", "Membrane Separator")
        .description("用膜组件进行超滤、纳滤、反渗透或双极膜电渗析", "Ultrafiltration, nanofiltration, RO and electrodialysis")
        .tier(Tier.T4)
        .types(ProcessTypes.PURIFYING)
        .layout(IoLayout.of(0, 0, 2, 2).withCatalyst(1).withUpgrades(4))
        .slotNames(SlotRole.CATALYST, "membrane")
        .modes(MachineMode.of("ultrafiltration", Capabilities.of("method.membrane")),
            MachineMode.of("nanofiltration", Capabilities.of("method.membrane")),
            MachineMode.of("reverse_osmosis", Capabilities.of("method.membrane")),
            MachineMode.of("bipolar_electrodialysis", Capabilities.of("method.membrane", "method.electrodialysis")))
        .power(PowerKind.ENERGY)
        .phase(TickPhase.REFINING)
        .shaped()
        .register();

    private BioMachines() {
    }

    /** The three machines in M29–M31 order. */
    public static List<MachineDefinition> machines() {
        return List.of(STERILE_FERMENTER, CULTURE_BENCH, MEMBRANE_SEPARATOR);
    }

    /**
     * Loads the class (registration happens in the static fields) and adds the bio machines' parts of the machine window
     * ({@link BioWindow}; on the client the culture plate). Called during mod construction.
     */
    public static void bootstrap() {
        machines();
        sharedTags();
        CultureBenchSlots.bootstrap();
        MachineAddons.register(new BioWindow());
        if (Platform.isPhysicalClient()) {
            ClientGui.processingWidget(CultureBenchBlockEntity.ID, PlateWidget::new);
        }
    }

    /**
     * The mining tags of this group's blocks, in the shared vanilla tags ({@link SharedTags}) that the world blocks' data
     * writes, in the order declared here. Called during mod construction.
     */
    private static void sharedTags() {
        SharedTags.block("minecraft:mineable/pickaxe", NS + ":sterile_vessel_wall");
    }

    private static Supplier<Item> described(String id, int stack, String zh, String en, String descZh, String descEn) {
        Supplier<Item> item = PlatformRegistry.item(id, props -> new DescribedItem(props, id), new Item.Properties().stacksTo(stack));
        Lang.add(Lang.item(id), zh, en);
        Lang.add(Lang.description(id), descZh, descEn);
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(item.get())));
        return item;
    }
}

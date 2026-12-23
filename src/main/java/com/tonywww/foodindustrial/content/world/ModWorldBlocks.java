package com.tonywww.foodindustrial.content.world;

import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.content.world.source.SourceBlocks;
import com.tonywww.foodindustrial.platform.item.PlatformBlocks;
import com.tonywww.foodindustrial.platform.item.PlatformCompost;
import com.tonywww.foodindustrial.platform.item.PlatformFuel;
import com.tonywww.foodindustrial.platform.PlatformEvents;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.world.PlatformPlants;
import com.tonywww.foodindustrial.platform.world.PlatformWood;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The I07 world blocks (additives/08 §C): mineral ores and crusts, crops with their wild plants, the
 * gardenia bush, vanilla pods, sea plants, nitre soil and the rubber wood set, plus the fallback
 * sulfur and apatite ores, the metal ores of {@link OreMetal} with their raw metals and ingots, oil shale and coke.
 */
public final class ModWorldBlocks {
    /** How a block looks and drops; data generation keys off it. */
    public enum Kind {
        ORE, CRUST, SOIL, DEPOSIT, CLAY_DEPOSIT, CROP, WILD_PLANT, BUSH, POD, SEA_PLANT, REEF,
        LOG, WOOD, PLANKS, STAIRS, SLAB, FENCE, FENCE_GATE, DOOR, TRAPDOOR, PRESSURE_PLATE, BUTTON, LEAVES, SAPLING
    }

    /**
     * A registered block. {@code item} is the block's own item (null for crops, wild plants and the
     * bush and pod, which are placed with their produce); {@code produce} is what they drop.
     */
    public record Entry(String id, Kind kind, Supplier<Block> block, @Nullable Supplier<? extends Item> item,
                        @Nullable Supplier<? extends Item> produce, String nameZh, String nameEn) {
    }

    /** A metal of {@link OreMetal}: its ore, raw metal and ingot. */
    public record Metal(OreMetal metal, Entry ore, Supplier<Item> raw, Supplier<Item> ingot) {
    }

    /** A crop: produce item, crop block and wild plant. */
    public record Crop(String id, Supplier<Item> produce, Entry crop, Entry wild) {
    }

    /** Configured feature of the rubber tree, grown by the sapling (written by the world generation's data, {@code ModWorldgen}). */
    public static final String RUBBER_TREE = "rubber_tree";

    private static final Map<String, Entry> BY_ID = new LinkedHashMap<>();
    private static final List<Crop> CROPS = new ArrayList<>();

    public static final Entry GYPSUM_ORE = block("gypsum_ore", Kind.ORE, "石膏矿石", "Gypsum Ore", Block::new, Blocks.COAL_ORE);
    public static final Entry ALUNITE_ORE = block("alunite_ore", Kind.ORE, "明矾石矿石", "Alunite Ore", Block::new, Blocks.COAL_ORE);
    public static final Entry MAGNESITE_ORE = block("magnesite_ore", Kind.ORE, "菱镁矿石", "Magnesite Ore", Block::new, Blocks.COAL_ORE);
    public static final Entry ROCK_SALT = block("rock_salt", Kind.ORE, "岩盐", "Rock Salt", Block::new, Blocks.STONE);
    public static final Entry APATITE_ORE = block("apatite_ore", Kind.ORE, "磷灰石矿石", "Apatite Ore", Block::new, Blocks.COAL_ORE);
    public static final Entry SULFUR_ORE = block("sulfur_ore", Kind.ORE, "硫矿石", "Sulfur Ore", PlatformBlocks.experienceDropping(0, 2), Blocks.COAL_ORE);
    /** I31 (additives/08 世界生成表, values to review): sources of 509 B and of the chromium salts. */
    public static final Entry SELENIUM_ORE = block("selenium_ore", Kind.ORE, "硒矿石", "Selenium Ore", Block::new, Blocks.COAL_ORE);
    public static final Entry CHROMITE_ORE = block("chromite_ore", Kind.ORE, "铬铁矿石", "Chromite Ore", Block::new, Blocks.IRON_ORE);
    /**
     * The metal ores of {@link OreMetal} (silver 2026-12-16, the other eleven 2026-12-17), each followed by its raw metal and
     * ingot: the ore drops the raw metal like vanilla gold ore, either smelts into the ingot; vanilla gold ore's
     * properties, an iron pickaxe.
     */
    private static final Map<OreMetal, Metal> METALS = new EnumMap<>(OreMetal.class);

    static {
        for (OreMetal metal : OreMetal.values()) {
            Supplier<Item>[] raw = holder();
            Entry ore = ore(metal.oreId(), metal.nameZh() + "矿石", metal.nameEn() + " Ore", Blocks.GOLD_ORE, raw);
            Supplier<Item> rawItem = item(metal.rawId(), "粗" + metal.nameZh(), "Raw " + metal.nameEn(), raw);
            Supplier<Item> ingot = item(metal.ingotId(), metal.nameZh() + "锭", metal.nameEn() + " Ingot", null);
            METALS.put(metal, new Metal(metal, ore, rawItem, ingot));
        }
    }

    public static final Entry SILVER_ORE = METALS.get(OreMetal.SILVER).ore();
    public static final Supplier<Item> RAW_SILVER = METALS.get(OreMetal.SILVER).raw();
    public static final Supplier<Item> SILVER_INGOT = METALS.get(OreMetal.SILVER).ingot();
    /**
     * Oil shale (2026-12-17, user: the source of the mod's crude oil, dry-distilled in the earthen kiln): a fallback rock like
     * the silver ore that drops itself; coal ore's properties, a stone pickaxe.
     */
    public static final Entry OIL_SHALE = block("oil_shale", Kind.ORE, "油页岩", "Oil Shale", Block::new, Blocks.COAL_ORE);
    /** Coke (2026-12-17, user): a byproduct of the coal coking in the earthen kiln; furnace fuel like other mods' coal coke. */
    public static final Supplier<Item> COKE = item("coke", "焦炭", "Coke", null);
    /** Coke's burn time in ticks, the usual value of other mods' coal coke (twice coal's). */
    private static final int COKE_BURN_TIME = 3200;
    /** I44 (08 §C): titanium and manganese ores, and rock and clay deposits that drop their lumps. */
    public static final Entry ILMENITE = block("ilmenite", Kind.ORE, "钛铁矿石", "Ilmenite Ore", Block::new, Blocks.IRON_ORE);
    public static final Entry PYROLUSITE = block("pyrolusite", Kind.ORE, "软锰矿石", "Pyrolusite Ore", Block::new, Blocks.IRON_ORE);
    public static final Entry ATTAPULGITE_DEPOSIT = deposit("attapulgite_deposit", Kind.CLAY_DEPOSIT, "凹凸棒石黏土矿层", "Attapulgite Deposit",
        Blocks.CLAY, "attapulgite");
    public static final Entry BENTONITE_DEPOSIT = deposit("bentonite_deposit", Kind.CLAY_DEPOSIT, "膨润土矿层", "Bentonite Deposit", Blocks.CLAY,
        "bentonite_ore");
    public static final Entry DIATOMITE_DEPOSIT = deposit("diatomite_deposit", Kind.CLAY_DEPOSIT, "硅藻土矿层", "Diatomite Deposit", Blocks.CLAY,
        "diatomite");
    public static final Entry PERLITE_DEPOSIT = deposit("perlite_deposit", Kind.DEPOSIT, "珍珠岩矿层", "Perlite Deposit", Blocks.STONE, "perlite_ore");
    public static final Entry TALC_DEPOSIT = deposit("talc_deposit", Kind.DEPOSIT, "滑石矿层", "Talc Deposit", Blocks.STONE, "talc_ore");
    public static final Entry TRONA_ORE = block("trona_ore", Kind.CRUST, "天然碱矿", "Trona Ore", Block::new, Blocks.SAND);
    public static final Entry NITRATINE = block("nitratine", Kind.CRUST, "钠硝石矿", "Nitratine Ore", Block::new, Blocks.SAND);
    public static final Entry NITRE_SOIL = block("nitre_soil", Kind.SOIL, "硝土", "Nitre Soil", Block::new, Blocks.DIRT);

    public static final Crop STEVIA = crop("stevia", "甜菊", "Stevia");
    /** I12 (2026-11-10): sources of 07 chains 60 and 61. */
    public static final Crop TURMERIC = crop("turmeric_rhizome", "姜黄根茎", "Turmeric Rhizome");
    public static final Crop CHILI = crop("chili_pepper", "辣椒", "Chili Pepper");
    public static final Crop MINT = crop("mint", "薄荷", "Mint");
    public static final Crop ROSEMARY = crop("rosemary", "迷迭香", "Rosemary");
    public static final Crop INDIGO_PLANT = crop("indigo_plant", "蓼蓝", "Indigo Plant");
    /** Paddy, apart from the milled rice ({@code materials/rice}) since 2026-11-12 (11 问题 43); grows wild on every node. */
    public static final Crop PADDY = crop("paddy", "稻谷", "Paddy");

    private static final Supplier<Item>[] GARDENIA_FRUIT = holder();
    public static final Entry GARDENIA_BUSH = plant("gardenia_bush", Kind.BUSH, "栀子丛", "Gardenia Bush",
        PlatformPlants.harvestPlant(SourceBlocks.gardenia(() -> new ItemStack(GARDENIA_FRUIT[0].get())),
            false, false), Blocks.SWEET_BERRY_BUSH, "gardenia_fruit", "栀子果", "Gardenia Fruit", GARDENIA_FRUIT);
    private static final Supplier<Item>[] VANILLA_POD = holder();
    public static final Entry VANILLA = plant("vanilla", Kind.POD, "香荚兰", "Vanilla",
        PlatformPlants.podOnJungleLog(), Blocks.COCOA, "vanilla_pod", "香荚兰豆", "Vanilla Pod", VANILLA_POD);

    public static final Entry GELIDIUM = block("gelidium", Kind.SEA_PLANT, "石花菜", "Gelidium", PlatformPlants.seaPlant(), Blocks.SEAGRASS);
    public static final Entry EUCHEUMA = block("eucheuma", Kind.SEA_PLANT, "麒麟菜", "Eucheuma", PlatformPlants.seaPlant(), Blocks.SEAGRASS);
    /** Laver, the own fallback of {@code materials/laver} (foods/23 §5, 2026-11-25). */
    public static final Entry LAVER = block("laver", Kind.SEA_PLANT, "紫菜", "Laver", PlatformPlants.seaPlant(), Blocks.SEAGRASS);
    /** Oyster reef (foods/23 §5, 2026-11-25): breaking it gives oysters; Silk Touch or shears keep the block. */
    public static final Entry OYSTER_REEF = reef("oyster_reef", "蚝礁", "Oyster Reef", "oyster");

    public static final Entry STRIPPED_RUBBER_LOG = block("stripped_rubber_log", Kind.LOG, "去皮橡胶木原木", "Stripped Rubber Log", RotatedPillarBlock::new, Blocks.STRIPPED_OAK_LOG);
    public static final Entry STRIPPED_RUBBER_WOOD = block("stripped_rubber_wood", Kind.WOOD, "去皮橡胶木", "Stripped Rubber Wood", RotatedPillarBlock::new, Blocks.STRIPPED_OAK_WOOD);
    public static final Entry RUBBER_LOG = block("rubber_log", Kind.LOG, "橡胶木原木", "Rubber Log", PlatformPlants.strippableLog(STRIPPED_RUBBER_LOG.block()), Blocks.OAK_LOG);
    public static final Entry RUBBER_WOOD = block("rubber_wood", Kind.WOOD, "橡胶木", "Rubber Wood", PlatformPlants.strippableLog(STRIPPED_RUBBER_WOOD.block()), Blocks.OAK_WOOD);
    public static final Entry RUBBER_PLANKS = block("rubber_planks", Kind.PLANKS, "橡胶木木板", "Rubber Planks", Block::new, Blocks.OAK_PLANKS);
    public static final Entry RUBBER_STAIRS = block("rubber_stairs", Kind.STAIRS, "橡胶木楼梯", "Rubber Stairs", PlatformWood.stairs(RUBBER_PLANKS.block()), Blocks.OAK_STAIRS);
    public static final Entry RUBBER_SLAB = block("rubber_slab", Kind.SLAB, "橡胶木台阶", "Rubber Slab", SlabBlock::new, Blocks.OAK_SLAB);
    public static final Entry RUBBER_FENCE = block("rubber_fence", Kind.FENCE, "橡胶木栅栏", "Rubber Fence", FenceBlock::new, Blocks.OAK_FENCE);
    public static final Entry RUBBER_FENCE_GATE = block("rubber_fence_gate", Kind.FENCE_GATE, "橡胶木栅栏门", "Rubber Fence Gate", PlatformWood.fenceGate(), Blocks.OAK_FENCE_GATE);
    public static final Entry RUBBER_DOOR = block("rubber_door", Kind.DOOR, "橡胶木门", "Rubber Door", PlatformWood.door(), Blocks.OAK_DOOR);
    public static final Entry RUBBER_TRAPDOOR = block("rubber_trapdoor", Kind.TRAPDOOR, "橡胶木活板门", "Rubber Trapdoor", PlatformWood.trapdoor(), Blocks.OAK_TRAPDOOR);
    public static final Entry RUBBER_PRESSURE_PLATE = block("rubber_pressure_plate", Kind.PRESSURE_PLATE, "橡胶木压力板", "Rubber Pressure Plate", PlatformWood.pressurePlate(), Blocks.OAK_PRESSURE_PLATE);
    public static final Entry RUBBER_BUTTON = block("rubber_button", Kind.BUTTON, "橡胶木按钮", "Rubber Button", PlatformWood.button(), Blocks.OAK_BUTTON);
    public static final Entry RUBBER_LEAVES = block("rubber_leaves", Kind.LEAVES, "橡胶树树叶", "Rubber Leaves", PlatformPlants.leaves(), Blocks.OAK_LEAVES);
    public static final Entry RUBBER_SAPLING = block("rubber_sapling", Kind.SAPLING, "橡胶树树苗", "Rubber Sapling", PlatformPlants.sapling(RUBBER_TREE), Blocks.OAK_SAPLING);

    private ModWorldBlocks() {
    }

    @SuppressWarnings("unchecked")
    private static Supplier<Item>[] holder() {
        return new Supplier[1];
    }

    private static Entry block(String id, Kind kind, String zh, String en, Function<BlockBehaviour.Properties, ? extends Block> factory, Block like) {
        Supplier<Block> block = PlatformRegistry.block(id, factory, PlatformBlocks.copy(like));
        Supplier<? extends Item> item = kind == Kind.DOOR
            ? PlatformRegistry.doubleHighBlockItem(id, block, new Item.Properties())
            : PlatformRegistry.blockItem(id, block, new Item.Properties());
        return put(new Entry(id, kind, block, item, null, zh, en));
    }

    /** An ore that drops a separate item {@code produce[0]}, registered after it (Silk Touch keeps the ore). */
    private static Entry ore(String id, String zh, String en, Block like, Supplier<Item>[] produce) {
        Supplier<Block> block = PlatformRegistry.block(id, Block::new, PlatformBlocks.copy(like));
        Supplier<? extends Item> item = PlatformRegistry.blockItem(id, block, new Item.Properties());
        return put(new Entry(id, Kind.ORE, block, item, () -> produce[0].get(), zh, en));
    }

    /** A plain item of the world blocks (raw and smelted metal), named here; {@code holder} receives it when given. */
    private static Supplier<Item> item(String id, String zh, String en, @Nullable Supplier<Item>[] holder) {
        Supplier<Item> item = PlatformRegistry.item(id, new Item.Properties());
        if (holder != null) {
            holder[0] = item;
        }
        Lang.add(Lang.item(id), zh, en);
        return item;
    }

    /** A rock or clay block that drops the lump material {@code lump} (Silk Touch keeps the block). */
    private static Entry deposit(String id, Kind kind, String zh, String en, Block like, String lump) {
        Supplier<Block> block = PlatformRegistry.block(id, Block::new, PlatformBlocks.copy(like));
        Supplier<? extends Item> item = PlatformRegistry.blockItem(id, block, new Item.Properties());
        Supplier<Item> produce = () -> ModMaterials.get(lump).item().get();
        return put(new Entry(id, kind, block, item, produce, zh, en));
    }

    /** A plant placed with a separate, separately named item (bush fruit, vanilla pod). */
    private static Entry plant(String id, Kind kind, String zh, String en, Function<BlockBehaviour.Properties, ? extends Block> factory, Block like,
                               String itemId, String itemZh, String itemEn, Supplier<Item>[] itemHolder) {
        Supplier<Block> block = PlatformRegistry.block(id, factory, PlatformBlocks.copy(like));
        Supplier<Item> item = PlatformRegistry.placingItem(itemId, block, new Item.Properties());
        itemHolder[0] = item;
        Lang.add(Lang.item(itemId), itemZh, itemEn);
        return put(new Entry(id, kind, block, null, item, zh, en));
    }

    /** A sea-floor block like seagrass that drops {@code produce} (an I44 raw item) ×1–3. */
    private static Entry reef(String id, String zh, String en, String produce) {
        Supplier<Block> block = PlatformRegistry.block(id, PlatformPlants.seaPlant(), PlatformBlocks.copy(Blocks.SEAGRASS));
        Supplier<? extends Item> item = PlatformRegistry.blockItem(id, block, new Item.Properties());
        Supplier<Item> drop = () -> SourceBlocks.item(produce);
        return put(new Entry(id, Kind.REEF, block, item, drop, zh, en));
    }

    private static Crop crop(String id, String zh, String en) {
        Supplier<Item>[] produce = holder();
        Supplier<Block> cropBlock = PlatformRegistry.block(id + "_crop", PlatformPlants.crop(() -> produce[0].get()), PlatformBlocks.copy(Blocks.WHEAT));
        produce[0] = PlatformRegistry.placingItem(id, cropBlock, new Item.Properties());
        Supplier<Block> wildBlock = PlatformRegistry.block("wild_" + id, PlatformPlants.wildPlant(), PlatformBlocks.copy(Blocks.DANDELION));
        Lang.add(Lang.item(id), zh, en);
        Entry crop = put(new Entry(id + "_crop", Kind.CROP, cropBlock, null, produce[0], zh, en));
        Entry wild = put(new Entry("wild_" + id, Kind.WILD_PLANT, wildBlock, null, produce[0], "野生" + zh, "Wild " + en));
        Crop result = new Crop(id, produce[0], crop, wild);
        CROPS.add(result);
        return result;
    }

    /**
     * The vanilla composter takes the crops and plants (I07, 2026-11-12, chances set by the implementer after
     * the vanilla table): harvests as wheat, carrots and cocoa beans (0.65), the gardenia fruit as sweet
     * berries, the seaweeds as seagrass and kelp, the rubber sapling and leaves as other saplings and leaves (0.3).
     */
    private static void registerCompostables() {
        for (Crop crop : CROPS) {
            PlatformCompost.register(crop.produce(), 0.65F);
        }
        PlatformCompost.register(VANILLA_POD[0], 0.65F);
        PlatformCompost.register(GARDENIA_FRUIT[0], 0.3F);
        for (Entry entry : List.of(GELIDIUM, EUCHEUMA, LAVER, RUBBER_SAPLING, RUBBER_LEAVES)) {
            PlatformCompost.register(entry.item(), 0.3F);
        }
    }

    /** Coke, and the rubber wood as vanilla's. */
    private static void registerFuels() {
        PlatformFuel.register(COKE, COKE_BURN_TIME);
        for (Entry entry : BY_ID.values()) {
            switch (entry.kind()) {
                case LOG, WOOD, PLANKS, STAIRS, FENCE, FENCE_GATE, TRAPDOOR, PRESSURE_PLATE ->
                    PlatformFuel.registerTagged(entry.item(), PlatformFuel.WOOD_BLOCK);
                case SLAB -> PlatformFuel.registerTagged(entry.item(), PlatformFuel.WOOD_SLAB);
                case DOOR -> PlatformFuel.registerTagged(entry.item(), PlatformFuel.WOOD_DOOR);
                case BUTTON -> PlatformFuel.registerTagged(entry.item(), PlatformFuel.WOOD_BUTTON);
                case SAPLING -> PlatformFuel.registerTagged(entry.item(), PlatformFuel.SAPLING);
                default -> {
                }
            }
        }
    }

    private static Entry put(Entry entry) {
        BY_ID.put(entry.id(), entry);
        return entry;
    }

    public static List<Entry> all() {
        return List.copyOf(BY_ID.values());
    }

    /** The metals of {@link OreMetal}, in its order. */
    public static List<Metal> metals() {
        return List.copyOf(METALS.values());
    }

    /** The metal whose ore {@code entry} is, or {@code null}. */
    @Nullable
    public static Metal metal(Entry entry) {
        for (Metal metal : METALS.values()) {
            if (metal.ore() == entry) {
                return metal;
            }
        }
        return null;
    }

    public static List<Crop> crops() {
        return Collections.unmodifiableList(CROPS);
    }

    /**
     * Texts, creative tab entries, fire odds, fallback bark, the plants and animals of the world sources and the JEI
     * information pages.
     */
    public static void bootstrap() {
        Fallbacks.bootstrap();
        for (Entry entry : BY_ID.values()) {
            Lang.add(Lang.block(entry.id()), entry.nameZh(), entry.nameEn());
        }
        ModCreativeTabs.add(ModCreativeTabs.Tab.RAW_MATERIALS, output -> {
            for (Entry entry : BY_ID.values()) {
                if (entry.item() != null) {
                    output.accept(new ItemStack(entry.item().get()));
                    Metal metal = metal(entry);
                    if (metal != null) {
                        output.accept(new ItemStack(metal.raw().get()));
                        output.accept(new ItemStack(metal.ingot().get()));
                    }
                } else if (entry.kind() != Kind.WILD_PLANT && entry.produce() != null) {
                    output.accept(new ItemStack(entry.produce().get()));
                }
            }
            output.accept(new ItemStack(COKE.get()));
        });
        PlatformEvents.onCommonSetup(ModWorldBlocks::setFlammability);
        registerCompostables();
        registerFuels();
        PlatformEvents.onAxeStrip((level, pos, original) -> {
            if (Fallbacks.TREE_BARK.enabled()) {
                Block.popResource(level, pos, new ItemStack(ModMaterials.get("tree_bark").item().get()));
            }
        });
        SourceBlocks.bootstrap();
        WorldInfo.bootstrap();
    }

    /** Vanilla's oak odds ({@code FireBlock.bootStrap}). */
    private static void setFlammability() {
        for (Entry entry : BY_ID.values()) {
            switch (entry.kind()) {
                case PLANKS, STAIRS, SLAB, FENCE, FENCE_GATE -> PlatformWood.setFlammable(entry.block().get(), 5, 20);
                case LOG, WOOD -> PlatformWood.setFlammable(entry.block().get(), 5, 5);
                case LEAVES -> PlatformWood.setFlammable(entry.block().get(), 30, 60);
                default -> {
                }
            }
        }
    }
}

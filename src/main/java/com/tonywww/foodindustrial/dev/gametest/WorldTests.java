package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.dev.GameTestContext;
import com.tonywww.foodindustrial.platform.dev.PlatformGameTests;
import com.tonywww.foodindustrial.platform.fluid.PlatformWorldFluids;
import com.tonywww.foodindustrial.platform.item.PlatformFuel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * GameTests of what vanilla does with the mod's blocks, items and fluids (2026-12-22, written for the 26.4.1 node): each
 * node says it in its own way (code, loader events, data maps, item components, tags, the format of loot tables and
 * features), and the same outcome is expected on all of them.
 */
final class WorldTests {
    /** Burn times in ticks: the mod's own fuels, and its wood by vanilla's values. */
    private static final Map<String, Integer> FUELS = new TreeMap<>(Map.of("lignin", 1600, "coke", 3200, "rubber_log", 300,
        "rubber_planks", 300, "rubber_slab", 150, "rubber_door", 200, "rubber_button", 100, "hickory_log", 300, "hickory_sapling", 100));
    /** A liquid of the mod that stands in the world. */
    private static final String LIQUID = "seawater";

    private WorldTests() {
    }

    static void register() {
        PlatformGameTests.register("world/fuels", 60, WorldTests::fuels);
        PlatformGameTests.register("world/composting", 700, WorldTests::composting);
        PlatformGameTests.register("world/stripping", 20, WorldTests::stripping);
        PlatformGameTests.register("world/swimming", 100, WorldTests::swimming);
        PlatformGameTests.register("world/liquid_flow", 700, WorldTests::liquidFlow);
        PlatformGameTests.register("world/washed_away", 100, WorldTests::washedAway);
        PlatformGameTests.register("world/bucket_from_dispenser", 60, WorldTests::dispenser);
        PlatformGameTests.register("world/heightmap", 20, WorldTests::heightmap);
        PlatformGameTests.register("world/block_loot", 20, WorldTests::blockLoot);
        PlatformGameTests.register("world/sapling_grows", 20, WorldTests::sapling);
    }

    private static Item item(GameTestContext context, String id) {
        return PlatformTags.item(id.contains(":") ? id : Rig.NS + ":" + id).orElseThrow(() -> context.fail("no item " + id));
    }

    private static Fluid liquid(GameTestContext context) {
        return PlatformTags.fluid(Rig.NS + ":" + LIQUID).orElseThrow(() -> context.fail("no fluid " + LIQUID));
    }

    /** The fuels' burn times, and a vanilla furnace lit by one of them. */
    private static void fuels(GameTestContext context) {
        BlockPos pos = context.pos(4, 0, 4);
        Rig.set(context, pos, Blocks.FURNACE.defaultBlockState());
        BlockEntity furnace = context.level().getBlockEntity(pos);
        FUELS.forEach((id, ticks) -> {
            ItemStack fuel = new ItemStack(item(context, id));
            int burns = PlatformFuel.burnTime(furnace, fuel);
            context.check(burns == ticks, id + " burns for " + burns + " ticks instead of " + ticks);
            context.check(PlatformFuel.isFuel(context.level(), fuel), id + " is no fuel");
        });
        ItemStack ore = new ItemStack(item(context, "gypsum_ore"));
        context.check(PlatformFuel.burnTime(furnace, ore) == 0 && !PlatformFuel.isFuel(context.level(), ore), "gypsum ore burns");
        Container slots = (Container) furnace;
        slots.setItem(0, new ItemStack(Items.POTATO));
        slots.setItem(1, new ItemStack(item(context, "lignin")));
        new Steps(context).waitUntil("lignin lights the furnace", 20,
            () -> context.level().getBlockState(pos).getValue(AbstractFurnaceBlock.LIT)).start();
    }

    /** A hopper feeds a composter with a crop. */
    private static void composting(GameTestContext context) {
        BlockPos pos = context.pos(4, 0, 4);
        Rig.set(context, pos, Blocks.COMPOSTER.defaultBlockState());
        Rig.set(context, pos.above(), Blocks.HOPPER.defaultBlockState());
        ((Container) context.level().getBlockEntity(pos.above())).setItem(0, new ItemStack(item(context, "chili_pepper"), 64));
        new Steps(context).waitUntil("the composter fills", 600,
            () -> context.level().getBlockState(pos).getValue(ComposterBlock.LEVEL) >= 3).start();
    }

    /** An axe strips the mod's logs, keeping their axis; an own log gives its bark. */
    private static void stripping(GameTestContext context) {
        strip(context, context.pos(2, 1, 4), "rubber_log", Rig.NS + ":stripped_rubber_log");
        BlockPos hickory = context.pos(6, 1, 4);
        strip(context, hickory, "hickory_log", "minecraft:stripped_");
        Item bark = item(context, "hickory_bark");
        List<ItemEntity> dropped = context.level().getEntitiesOfClass(ItemEntity.class, new AABB(hickory).inflate(2),
            drop -> drop.getItem().is(bark));
        context.check(!dropped.isEmpty(), "stripping the hickory log gave no bark");
        context.succeed();
    }

    private static void strip(GameTestContext context, BlockPos pos, String log, String stripped) {
        Rig.set(context, pos, Rig.block(context, log).defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        Player player = context.mockPlayer();
        ItemStack axe = new ItemStack(Items.IRON_AXE);
        player.setItemInHand(InteractionHand.MAIN_HAND, axe);
        axe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false)));
        BlockState now = context.level().getBlockState(pos);
        context.check(PlatformTags.blockId(now.getBlock()).startsWith(stripped), "the axe left " + now + " of " + log);
        context.check(now.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.X, log + " lost its axis: " + now);
    }

    /** A stone basin from (1, 0, 2) to (7, 1, 6) whose inside, 5 × 3 blocks and 2 deep, is filled with {@code LIQUID}. */
    private static void basin(GameTestContext context) {
        for (int x = 1; x <= 7; x++) {
            for (int z = 2; z <= 6; z++) {
                for (int y = 0; y <= 1; y++) {
                    if (x == 1 || x == 7 || z == 2 || z == 6) {
                        Rig.set(context, context.pos(x, y, z), Blocks.STONE.defaultBlockState());
                    }
                }
            }
        }
        for (int y = 0; y <= 1; y++) {
            for (int x = 2; x <= 6; x++) {
                for (int z = 3; z <= 5; z++) {
                    context.check(PlatformWorldFluids.place(context.level(), context.pos(x, y, z), liquid(context)), "no " + LIQUID + " placed");
                }
            }
        }
    }

    /** In a liquid of the mod a pushed animal glides on, as in water, and a dropped item rises. */
    private static void swimming(GameTestContext context) {
        basin(context);
        LivingEntity pig = context.spawnStill(2, 0, 4);
        BlockPos bottom = context.pos(5, 0, 4);
        ItemEntity stick = new ItemEntity(context.level(), bottom.getX() + 0.5, bottom.getY() + 0.1, bottom.getZ() + 0.5,
            new ItemStack(Items.STICK), 0, 0, 0);
        context.level().addFreshEntity(stick);
        double height = stick.getY();
        double[] start = {0};
        new Steps(context).idle(5).run(() -> {
            start[0] = pig.getX();
            pig.setDeltaMovement(0.4, 0, 0);
        }).idle(20).run(() -> {
            double moved = pig.getX() - start[0];
            context.check(moved > 0.5, "the pig moved " + moved + " blocks in " + LIQUID);
        }).idle(20).run(() -> {
            double risen = stick.getY() - height;
            context.check(risen > 0.1, "the item rose " + risen + " blocks in " + LIQUID);
        }).start();
    }

    /** A source of a liquid of the mod runs along a channel, and the channel dries when the source is gone. */
    private static void liquidFlow(GameTestContext context) {
        for (int x = 1; x <= 7; x++) {
            Rig.set(context, context.pos(x, 0, 3), Blocks.STONE.defaultBlockState());
            Rig.set(context, context.pos(x, 0, 5), Blocks.STONE.defaultBlockState());
        }
        Rig.set(context, context.pos(1, 0, 4), Blocks.STONE.defaultBlockState());
        Rig.set(context, context.pos(7, 0, 4), Blocks.STONE.defaultBlockState());
        BlockPos source = context.pos(2, 0, 4);
        BlockPos end = context.pos(6, 0, 4);
        context.check(PlatformWorldFluids.place(context.level(), source, liquid(context)), "no " + LIQUID + " placed");
        new Steps(context)
            .waitUntil(LIQUID + " reaches the end of the channel", 300, () -> !context.level().getFluidState(end).isEmpty())
            .run(() -> Rig.set(context, source, Blocks.AIR.defaultBlockState()))
            .waitUntil("the channel dries", 300, () -> {
                for (int x = 2; x <= 6; x++) {
                    if (!context.level().getFluidState(context.pos(x, 0, 4)).isEmpty()) {
                        return false;
                    }
                }
                return true;
            }).start();
    }

    /** Running water washes a crop away, but not a machine or a casing. */
    private static void washedAway(GameTestContext context) {
        for (int x = 2; x <= 6; x++) {
            for (int z = 2; z <= 6; z++) {
                boolean wall = x == 2 || x == 6 || z == 2 || z == 6;
                Rig.set(context, context.pos(x, 0, z), Blocks.STONE.defaultBlockState());
                if (wall) {
                    Rig.set(context, context.pos(x, 1, z), Blocks.STONE.defaultBlockState());
                }
            }
        }
        BlockPos crop = context.pos(3, 1, 4);
        BlockPos machine = context.pos(5, 1, 4);
        BlockPos casing = context.pos(4, 1, 3);
        Rig.set(context, crop.below(), Blocks.FARMLAND.defaultBlockState());
        Rig.set(context, crop, Rig.block(context, "rape_crop").defaultBlockState());
        Rig.set(context, machine, Rig.block(context, "mixer").defaultBlockState());
        Rig.set(context, casing, Rig.block(context, "kiln_brick").defaultBlockState());
        Rig.set(context, context.pos(4, 1, 4), Blocks.WATER.defaultBlockState());
        new Steps(context).waitUntil("water takes the crop's place", 40, () -> context.level().getBlockState(crop).is(Blocks.WATER))
            .idle(20).run(() -> {
                context.check(context.level().getBlockState(machine).is(Rig.block(context, "mixer")), "water washed the mixer away");
                context.check(context.level().getBlockState(casing).is(Rig.block(context, "kiln_brick")), "water washed the kiln brick away");
            }).start();
    }

    /** A dispenser with an empty bucket takes up a source of the mod's liquid. */
    private static void dispenser(GameTestContext context) {
        BlockPos pos = context.pos(3, 0, 4);
        BlockPos source = pos.east();
        for (BlockPos wall : List.of(source.east(), source.north(), source.south())) {
            Rig.set(context, wall, Blocks.STONE.defaultBlockState());
        }
        Rig.set(context, pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        Container slots = (Container) context.level().getBlockEntity(pos);
        slots.setItem(0, new ItemStack(Items.BUCKET));
        context.check(PlatformWorldFluids.place(context.level(), source, liquid(context)), "no " + LIQUID + " placed");
        Item bucket = item(context, LIQUID + "_bucket");
        new Steps(context).idle(2).run(() -> Rig.set(context, pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState()))
            .waitUntil("the dispenser fills its bucket", 20, () -> slots.countItem(bucket) == 1,
                () -> "it holds " + slots.getItem(0) + " before " + context.level().getBlockState(source)).start();
    }

    /** Solid blocks of the mod count for the height of the terrain; its plants do not. */
    private static void heightmap(GameTestContext context) {
        Predicate<BlockState> counted = Heightmap.Types.MOTION_BLOCKING.isOpaque();
        Predicate<BlockState> withoutLeaves = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES.isOpaque();
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            String id = PlatformTags.blockId(block);
            if (!id.startsWith(Rig.NS + ":")) {
                continue;
            }
            boolean expected = solid(state) || !state.getFluidState().isEmpty();
            context.check(counted.test(state) == expected, id + (expected ? " does not count" : " counts") + " for the terrain's height");
            boolean leaves = block instanceof LeavesBlock;
            context.check(withoutLeaves.test(state) == (expected && !leaves), id + " with the heightmap that leaves leaves out");
        }
        context.succeed();
    }

    @SuppressWarnings("deprecation")
    private static boolean solid(BlockState state) {
        return state.isSolid();
    }

    /** What the mod's blocks drop, by state and tool. */
    private static void blockLoot(GameTestContext context) {
        Drops drops = new Drops(context);
        BlockState crop = Rig.block(context, "safflower_crop").defaultBlockState();
        drops.expect(crop, Items.AIR, seedOf(context, crop), 1, 1);
        drops.expect(crop.setValue(BlockStateProperties.AGE_7, 7), Items.AIR, item(context, "safflower"), 1, 3);
        BlockState wild = Rig.block(context, "wild_coreopsis").defaultBlockState().setValue(BlockStateProperties.AGE_3, 3);
        drops.expect(wild, Items.AIR, item(context, "coreopsis"), 1, 2);
        drops.expect(wild, Items.SHEARS, item(context, "wild_coreopsis"), 1, 1);
        BlockState leaves = Rig.block(context, "rubber_leaves").defaultBlockState();
        drops.expect(leaves, Items.SHEARS, item(context, "rubber_leaves"), 1, 1);
        drops.expect(Rig.block(context, "silver_ore").defaultBlockState(), Items.IRON_PICKAXE, item(context, "raw_silver"), 1, 1);
        drops.expect(Rig.block(context, "oyster_reef").defaultBlockState(), Items.AIR, item(context, "oyster"), 1, 3);
        BlockState slab = Rig.block(context, "rubber_slab").defaultBlockState();
        drops.expect(slab.setValue(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE), Items.AIR, item(context, "rubber_slab"), 2, 2);
        BlockState door = Rig.block(context, "rubber_door").defaultBlockState();
        drops.expect(door, Items.AIR, item(context, "rubber_door"), 1, 1);
        drops.expectNothing(door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        drops.expect(Rig.block(context, "mixer").defaultBlockState(), Items.AIR, item(context, "mixer"), 1, 1);
        context.succeed();
    }

    private static Item seedOf(GameTestContext context, BlockState crop) {
        return crop.getBlock().asItem() == Items.AIR ? item(context, "safflower") : crop.getBlock().asItem();
    }

    private record Drops(GameTestContext context) {
        private List<ItemStack> of(BlockState state, Item tool) {
            return Block.getDrops(state, context.level(), context.pos(4, 1, 4), null, context.mockPlayer(), new ItemStack(tool));
        }

        /** {@code state} broken with {@code tool} drops only {@code item}, between {@code min} and {@code max} of it. */
        void expect(BlockState state, Item tool, Item item, int min, int max) {
            List<ItemStack> found = of(state, tool);
            int count = found.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
            boolean only = found.stream().allMatch(stack -> stack.is(item));
            context.check(only && count >= min && count <= max, state + " broken with " + tool + " drops " + found + " instead of " + min + " to "
                + max + " " + item);
        }

        void expectNothing(BlockState state) {
            List<ItemStack> found = of(state, Items.AIR);
            context.check(found.isEmpty(), state + " drops " + found);
        }
    }

    /** A sapling grows into the mod's tree. */
    private static void sapling(GameTestContext context) {
        BlockPos pos = context.pos(4, 0, 4);
        SaplingBlock sapling = (SaplingBlock) Rig.block(context, "hickory_sapling");
        Rig.set(context, pos.below(), Blocks.DIRT.defaultBlockState());
        BlockState state = sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        // the tallest of its trees do not fit under the area's roof: a sapling tries again, as it does in play
        for (int tries = 0; tries < 50 && !context.level().getBlockState(pos).is(Rig.block(context, "hickory_log")); tries++) {
            Rig.set(context, pos, state);
            sapling.advanceTree(context.level(), pos, state, context.level().getRandom());
        }
        context.check(context.level().getBlockState(pos).is(Rig.block(context, "hickory_log")), "the sapling grew into " + context.level().getBlockState(pos));
        int leaves = 0;
        for (BlockPos at : BlockPos.betweenClosed(context.pos(0, 0, 0), context.pos(8, 7, 8))) {
            if (context.level().getBlockState(at).is(Rig.block(context, "hickory_leaves"))) {
                leaves++;
            }
        }
        context.check(leaves > 20, "the tree has " + leaves + " leaves");
        context.succeed();
    }
}

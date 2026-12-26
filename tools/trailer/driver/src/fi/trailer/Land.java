package fi.trailer;

import java.io.DataOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;

/** Fits a building site into natural ground: small level pads whose edges run out into the slope around them. Server thread. */
final class Land {
    private static final int FLAGS = 2 | 16;
    private static final String[] PLANTS = {"grass", "grass", "grass", "grass", "grass", "grass", "fern", "dandelion", "oxeye_daisy", "cornflower", "azure_bluet", "poppy"};

    private Land() {
    }

    private static boolean tree(BlockState state) {
        return state.m_204336_(BlockTags.f_13106_) || state.m_204336_(BlockTags.f_13035_);
    }

    private static boolean ground(BlockState state) {
        return state.m_280555_() && state.m_60819_().m_76178_() && !tree(state);
    }

    private static BlockState at(ServerLevel level, int x, int y, int z) {
        return level.m_8055_(new BlockPos(x, y, z));
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.m_7731_(new BlockPos(x, y, z), state, FLAGS);
    }

    private static BlockState block(String id) {
        return ((Block) BuiltInRegistries.f_256975_.m_7745_(id.contains(":") ? new ResourceLocation(id) : new ResourceLocation("minecraft", id))).m_49966_();
    }

    /** Height of the highest ground block of a column: no plant, tree or water. */
    static int height(ServerLevel level, int x, int z) {
        for (int y = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z); y > level.m_141937_(); y--) {
            if (ground(at(level, x, y, z))) {
                return y;
            }
        }
        return level.m_141937_();
    }

    private static boolean water(ServerLevel level, int x, int y, int z) {
        return !at(level, x, y + 1, z).m_60819_().m_76178_();
    }

    /** min, median and max ground height of an area and how much of it is under water. */
    static String heights(ServerLevel level, int x0, int z0, int x1, int z1) {
        List<Integer> all = new ArrayList<>();
        int wet = 0;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int y = height(level, x, z);
                all.add(y);
                wet += water(level, x, y, z) ? 1 : 0;
            }
        }
        Collections.sort(all);
        return "ground " + all.get(0) + " / " + all.get(all.size() / 2) + " / " + all.get(all.size() - 1) + ", water " + wet * 100 / all.size() + "%";
    }

    /** Heights (short), then 1 for water, 2 for a tree, 0 otherwise (byte): x0, z0, width, depth first, rows along z. */
    static String dump(ServerLevel level, int x0, int z0, int x1, int z1, Path file) throws Exception {
        Files.createDirectories(file.getParent());
        int w = x1 - x0 + 1;
        int d = z1 - z0 + 1;
        byte[] kinds = new byte[w * d];
        try (DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(Files.newOutputStream(file)))) {
            for (int value : new int[] {x0, z0, w, d}) {
                out.writeInt(value);
            }
            for (int z = 0; z < d; z++) {
                for (int x = 0; x < w; x++) {
                    int y = height(level, x0 + x, z0 + z);
                    out.writeShort(y);
                    int top = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x0 + x, z0 + z) - 1;
                    kinds[z * w + x] = (byte) (water(level, x0 + x, y, z0 + z) ? 1 : tree(at(level, x0 + x, top, z0 + z)) ? 2 : 0);
                }
            }
            out.write(kinds);
        }
        return "dumped " + w + "x" + d;
    }

    /** Takes out every tree with a trunk in the area, whole: its connected logs and the leaves that no other trunk holds. */
    static int fell(ServerLevel level, int x0, int z0, int x1, int z1) {
        Set<BlockPos> logs = new HashSet<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int from = height(level, x, z);
                int to = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z);
                for (int y = from - 1; y <= to; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.m_8055_(pos).m_204336_(BlockTags.f_13106_) && logs.add(pos)) {
                        open.add(pos);
                    }
                }
            }
        }
        while (!open.isEmpty() && logs.size() < 60000) {
            BlockPos pos = open.poll();
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    for (int k = -1; k <= 1; k++) {
                        BlockPos next = pos.m_7918_(i, j, k);
                        if (!logs.contains(next) && level.m_8055_(next).m_204336_(BlockTags.f_13106_)) {
                            logs.add(next);
                            open.add(next);
                        }
                    }
                }
            }
        }
        Set<BlockPos> leaves = new HashSet<>();
        for (BlockPos log : logs) {
            for (int i = -4; i <= 4; i++) {
                for (int j = -3; j <= 5; j++) {
                    for (int k = -4; k <= 4; k++) {
                        BlockPos pos = log.m_7918_(i, j, k);
                        if (!leaves.contains(pos) && level.m_8055_(pos).m_204336_(BlockTags.f_13035_) && !held(level, pos, logs)) {
                            leaves.add(pos);
                        }
                    }
                }
            }
        }
        BlockState air = Blocks.f_50016_.m_49966_();
        logs.forEach(pos -> level.m_7731_(pos, air, FLAGS));
        leaves.forEach(pos -> level.m_7731_(pos, air, FLAGS));
        return logs.size();
    }

    /** Whether a trunk that stays is close enough to hold the leaf. */
    private static boolean held(ServerLevel level, BlockPos leaf, Set<BlockPos> felled) {
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) {
                for (int k = -3; k <= 3; k++) {
                    if (Math.abs(i) + Math.abs(j) + Math.abs(k) <= 4) {
                        BlockPos pos = leaf.m_7918_(i, j, k);
                        if (!felled.contains(pos) && level.m_8055_(pos).m_204336_(BlockTags.f_13106_)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /** Levels the area to ground height {@code y}; over {@code margin} blocks around it the ground runs back to its own height. */
    static String pad(ServerLevel level, int x0, int z0, int x1, int z1, int y, int margin, long seed) {
        int felled = fell(level, x0 - margin, z0 - margin, x1 + margin, z1 + margin);
        Random random = new Random(seed);
        BlockState grass = Blocks.f_50440_.m_49966_();
        BlockState dirt = Blocks.f_50493_.m_49966_();
        BlockState air = Blocks.f_50016_.m_49966_();
        int moved = 0;
        for (int x = x0 - margin; x <= x1 + margin; x++) {
            for (int z = z0 - margin; z <= z1 + margin; z++) {
                int dx = Math.max(0, Math.max(x0 - x, x - x1));
                int dz = Math.max(0, Math.max(z0 - z, z - z1));
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > margin + 0.5) {
                    continue;
                }
                int own = height(level, x, z);
                boolean wet = water(level, x, own, z);
                double t = distance / (margin + 1);
                double s = t * t * (3 - 2 * t);
                int want = distance == 0 ? y : (int) Math.round(y * (1 - s) + own * s);
                if (distance > 0 && (wet && want <= own || want == own)) {
                    continue;
                }
                int top = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z);
                for (int h = Math.min(want, own) + 1; h <= Math.max(top, want) + 1; h++) {
                    if (h < want) {
                        set(level, x, h, z, dirt);
                    } else if (h > want) {
                        set(level, x, h, z, air);
                    }
                }
                if (want > own && ground(at(level, x, own, z))) {
                    set(level, x, own, z, dirt);
                }
                for (int h = want - 3; h < want; h++) {
                    if (!ground(at(level, x, h, z))) {
                        set(level, x, h, z, dirt);
                    }
                }
                set(level, x, want, z, grass);
                moved += Math.abs(want - own);
                if (distance > 0 && random.nextInt(100) < 45) {
                    set(level, x, want + 1, z, block(PLANTS[random.nextInt(PLANTS.length)]));
                }
            }
        }
        return "pad at " + y + ", moved " + moved + " blocks, felled " + felled + " logs";
    }

    /** Plants scattered over grass that is still free. */
    static String scatter(ServerLevel level, int x0, int z0, int x1, int z1, int percent, String[] ids, long seed) {
        Random random = new Random(seed);
        int planted = 0;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (random.nextInt(1000) >= percent * 10) {
                    continue;
                }
                int y = height(level, x, z);
                if (at(level, x, y, z).m_60713_(Blocks.f_50440_) && at(level, x, y + 1, z).m_60795_()) {
                    set(level, x, y + 1, z, block(ids[random.nextInt(ids.length)]));
                    planted++;
                }
            }
        }
        return "planted " + planted;
    }

    /** A trodden path from point to point, its edges uneven. */
    static String trail(ServerLevel level, double[] points, double width, String id, long seed) {
        Random random = new Random(seed);
        BlockState path = block(id);
        BlockState air = Blocks.f_50016_.m_49966_();
        int laid = 0;
        for (int i = 0; i + 3 < points.length; i += 2) {
            double ax = points[i];
            double az = points[i + 1];
            double bx = points[i + 2];
            double bz = points[i + 3];
            int steps = (int) Math.ceil(Math.hypot(bx - ax, bz - az) * 2);
            for (int n = 0; n <= steps; n++) {
                double px = ax + (bx - ax) * n / steps;
                double pz = az + (bz - az) * n / steps;
                int r = (int) Math.ceil(width / 2);
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        int x = (int) Math.floor(px + dx);
                        int z = (int) Math.floor(pz + dz);
                        double off = Math.hypot(x + 0.5 - px, z + 0.5 - pz);
                        if (off > width / 2 || off > width / 2 - 0.6 && random.nextInt(4) == 0) {
                            continue;
                        }
                        int y = height(level, x, z);
                        BlockState top = at(level, x, y, z);
                        if (top.m_204336_(BlockTags.f_144274_) && !water(level, x, y, z)) {
                            if (!at(level, x, y + 1, z).m_60795_() && !tree(at(level, x, y + 1, z))) {
                                set(level, x, y + 1, z, air);
                                if (!at(level, x, y + 2, z).m_60795_() && !tree(at(level, x, y + 2, z))) {
                                    set(level, x, y + 2, z, air);
                                }
                            }
                            set(level, x, y, z, path);
                            laid++;
                        }
                    }
                }
            }
        }
        return "trail of " + laid;
    }

    /** Full-grown: the highest "age" of every crop and fruit leaf in the box. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static String ripen(ServerLevel level, int x0, int y0, int z0, int x1, int y1, int z1, int percent, long seed) {
        Random random = new Random(seed);
        int ripe = 0;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    BlockState state = at(level, x, y, z);
                    for (Property<?> property : (Collection<Property<?>>) (Collection) state.m_61147_()) {
                        if (property instanceof IntegerProperty age && age.m_61708_().equals("age")) {
                            int most = Collections.max(age.m_6908_());
                            int value = random.nextInt(100) < percent ? most : 0;
                            if ((Integer) state.m_61143_(age) != value) {
                                set(level, x, y, z, (BlockState) state.m_61124_(age, value));
                                ripe++;
                            }
                        }
                    }
                }
            }
        }
        return "ripened " + ripe;
    }
}

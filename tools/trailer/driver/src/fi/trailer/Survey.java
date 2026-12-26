package fi.trailer;

import java.io.DataOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Ground heights and biomes of the normal overworld for any seed, from its noise alone: no chunk is generated. */
final class Survey {
    private static final int THREADS = 10;

    private Survey() {
    }

    /**
     * Writes {@code <seed>.bin}: cx, cz, radius, step, n, the biome names, then n × n heights (short, first free block
     * above the ground or sea bed) and n × n biome numbers (byte), rows along z.
     */
    static String scan(ServerLevel level, Path dir, int cx, int cz, int radius, int step, List<Long> seeds) throws Exception {
        RegistryAccess registries = level.m_9598_();
        ChunkGenerator generator = WorldPresets.m_246552_(registries).m_246737_();
        int n = radius * 2 / step + 1;
        long start = System.currentTimeMillis();
        Files.createDirectories(dir);
        ForkJoinPool pool = new ForkJoinPool(THREADS);
        try {
            for (long seed : seeds) {
                RandomState random = RandomState.m_255077_(registries.m_255325_(), NoiseGeneratorSettings.f_64432_, seed);
                short[] heights = new short[n * n];
                String[] names = new String[n * n];
                Map<String, String> pooled = new ConcurrentHashMap<>();
                pool.submit(() -> IntStream.range(0, n * n).parallel().forEach(i -> {
                    int x = cx - radius + i % n * step;
                    int z = cz - radius + i / n * step;
                    int y = generator.m_214096_(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                    heights[i] = (short) y;
                    String name = generator.m_62218_().m_203407_(x >> 2, y >> 2, z >> 2, random.m_224579_()).m_203543_()
                        .map(key -> key.m_135782_().toString()).orElse("?");
                    names[i] = pooled.computeIfAbsent(name, k -> k);
                })).get();
                Map<String, Integer> numbers = new TreeMap<>();
                pooled.keySet().stream().sorted().forEach(name -> numbers.put(name, numbers.size()));
                try (DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(Files.newOutputStream(dir.resolve(seed + ".bin"))))) {
                    for (int value : new int[] {cx, cz, radius, step, n, numbers.size()}) {
                        out.writeInt(value);
                    }
                    for (String name : numbers.keySet()) {
                        out.writeUTF(name);
                    }
                    for (short height : heights) {
                        out.writeShort(height);
                    }
                    for (String name : names) {
                        out.writeByte(numbers.get(name));
                    }
                }
            }
        } finally {
            pool.shutdown();
        }
        return "surveyed " + seeds.size() + " seeds, " + n + "x" + n + " each, in " + (System.currentTimeMillis() - start) + " ms";
    }
}

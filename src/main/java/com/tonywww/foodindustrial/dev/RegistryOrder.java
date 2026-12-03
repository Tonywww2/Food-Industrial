package com.tonywww.foodindustrial.dev;

import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.List;
import java.util.Map;

/**
 * Writes the order in which this mod's entries sit in each registry, and the contents of its creative tabs, to
 * {@code src/generated/registry-order.txt} of each node. That order decides the creative tabs and JEI's list, so
 * restructuring the code must not change it: after such a change the data run has to leave the file as it was.
 * The file names only registry IDs, never classes, so it reads the same before and after a package move.
 */
public final class RegistryOrder {
    static final String FILE = "registry-order.txt";

    private RegistryOrder() {
    }

    static void bootstrap() {
        PlatformDatagen.registerSnapshot(FILE, RegistryOrder::text);
    }

    static String text() {
        StringBuilder out = new StringBuilder();
        out.append("# Registration order of foodindustrial (development data run): every registry with entries of the mod,\n")
            .append("# its IDs in registry order, then each creative tab of the mod in display order. Written by RegistryOrder;\n")
            .append("# a change to the code that is not meant to change the order must leave this file unchanged.\n");
        section(out, "registry", PlatformRegistry.registeredIds());
        PlatformRegistry.creativeTabContents().ifPresentOrElse(tabs -> section(out, "creative tab", tabs),
            () -> out.append("\n# The creative tabs cannot be built in this node's data run (no item stacks before a world loads).\n"));
        return out.toString();
    }

    private static void section(StringBuilder out, String kind, Map<String, List<String>> lists) {
        lists.forEach((id, entries) -> {
            out.append('\n').append("[").append(kind).append(' ').append(id).append("] ").append(entries.size()).append('\n');
            entries.forEach(entry -> out.append(entry).append('\n'));
        });
    }
}

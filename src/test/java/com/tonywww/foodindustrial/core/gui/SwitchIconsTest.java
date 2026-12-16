package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.text.ConditionVocabulary;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SwitchIconsTest {
    @Test
    void everySelectableModeHasDistinctArtwork() throws IOException {
        // Regeneration is automatic. Retorting is a capability of the sterilising mode.
        Set<String> recipeOnly = Set.of("regeneration", "retorting");
        Set<String> seen = new HashSet<>();
        for (var word : ConditionVocabulary.category("mode")) {
            if (!recipeOnly.contains(word.value())) {
                checkIcon("mode/" + word.value(), seen);
            }
        }
    }

    @Test
    void everyFlavorAndAutoHaveDistinctArtwork() throws IOException {
        Set<String> seen = new HashSet<>();
        checkIcon("flavor/auto", seen);
        for (FlavorType flavor : FlavorType.values()) {
            checkIcon("flavor/" + flavor.id(), seen);
        }
    }

    private static void checkIcon(String name, Set<String> seen) throws IOException {
        String path = "/assets/" + ModInfo.MOD_ID + "/textures/gui/" + name + ".png";
        try (var in = SwitchIconsTest.class.getResourceAsStream(path)) {
            assertNotNull(in, path);
            var image = ImageIO.read(in);
            assertNotNull(image, name);
            assertEquals(12, image.getWidth(), name);
            assertEquals(12, image.getHeight(), name);
            int[] pixels = image.getRGB(0, 0, 12, 12, null, 0, 12);
            assertTrue(Arrays.stream(pixels).anyMatch(p -> p >>> 24 == 255), "Empty " + name);
            assertTrue(Arrays.stream(pixels).allMatch(p -> p >>> 24 == 0 || p >>> 24 == 255), "Soft edge on " + name);
            assertTrue(seen.add(Arrays.toString(pixels)), "Duplicate icon for " + name);
        }
    }
}

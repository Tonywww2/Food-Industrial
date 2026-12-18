package com.tonywww.foodindustrial.core.machine.definition;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SavedModesTest {
    /** The rotary kiln after I56: chlorination (saved number 6) retired between activation and reduction. */
    private static final SavedModes KILN = new SavedModes(
        List.of("calcining", "roasting", "condensation", "melting", "alkali_fusion", "activation", "chlorination", "reduction"),
        List.of("calcining", "roasting", "condensation", "melting", "alkali_fusion", "activation", "reduction"));

    @Test
    void retiredModeReadsBackAsTheFirst() {
        assertEquals(0, KILN.load(6));
    }

    @Test
    void modesAfterTheRetiredOneKeepTheirSavedNumbers() {
        assertEquals(6, KILN.load(7));
        assertEquals(7, KILN.save(6));
        for (int i = 0; i < 6; i++) {
            assertEquals(i, KILN.load(i));
            assertEquals(i, KILN.save(i));
        }
    }

    @Test
    void withoutRetiredModesNumbersAreIndicesAndWrapAsBefore() {
        SavedModes plain = new SavedModes(List.of("a", "b", "c"), List.of("a", "b", "c"));
        assertEquals(2, plain.save(2));
        assertEquals(1, plain.load(1));
        assertEquals(1, plain.load(4));
        assertEquals(0, new SavedModes(List.of(), List.of()).load(3));
    }
}

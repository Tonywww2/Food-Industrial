package com.tonywww.foodindustrial.core.quality;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlavorsTest {
    /** foods/12: the groups in the table's order; an aux-only material has none. */
    @Test
    void groupsFollowTheTable() {
        assertEquals(List.of(FlavorType.SPICY, FlavorType.SMOKY, FlavorType.SAVORY), Flavors.groups("clove_leaf_oil"));
        assertTrue(Flavors.groups("patchouli_oil").isEmpty());
        assertTrue(Flavors.isNote("patchouli_oil"));
        // "78 号" stands for both: propylene glycol and glycerol are secondary notes
        assertTrue(Flavors.isNote("propylene_glycol") && Flavors.isNote("glycerol"));
        assertEquals(List.of(FlavorType.COOLING), Flavors.groups("menthol"));
    }

    /** The crafting table and "automatic": the first group of the first material that has one (I48, 2026-11-19). */
    @Test
    void automaticTypeIsTheFirstGroupOfTheFirstNote() {
        assertEquals(FlavorType.SPICY, Flavors.autoType(List.of("patchouli_oil", "clove_leaf_oil", "menthol")));
        assertEquals(FlavorType.COOLING, Flavors.autoType(List.of("menthol", "clove_leaf_oil")));
        assertNull(Flavors.autoType(List.of("patchouli_oil", "sucrose")));
    }

    @Test
    void idsOfTheFlavourings() {
        assertEquals(FlavorType.NUTTY_ROASTED, Flavors.typeOfId("foodindustrial:nutty_roasted_flavoring"));
        assertEquals(FlavorType.FRUITY, Flavors.typeOfId("fruity_flavoring"));
        assertNull(Flavors.typeOfId("hawthorn_kernel_smoke_flavoring_1"));
        assertEquals("cooling_flavoring_premix", FlavorType.COOLING.premixId());
    }
}

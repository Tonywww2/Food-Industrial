package com.tonywww.foodindustrial.core.material;

import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.text.TextChecksAccess;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaterialTableTest {
    private static final List<MaterialDef> MATERIALS = MaterialTable.load();

    @Test
    void masterTableIsComplete() {
        Set<String> ids = new HashSet<>();
        for (MaterialDef def : MATERIALS) {
            assertTrue(ids.add(def.id()), "duplicate " + def.id());
            assertTrue(def.id().matches("[a-z0-9_]+"), def.id());
            if (def.category().equals("food")) {
                assertEquals((def.isFluid() ? "" : "materials/") + def.id(), def.tag());
            }
            if (def.isFluid()) {
                assertNotEquals(0, def.color(), "fluid colour of " + def.id());
            }
            // additives/10 §1.1, §1.4 (2026-11-05): cultures are K11 and only cultures; enzymes and consumables carry no purity
            if (def.category().equals("culture")) {
                assertEquals("foodindustrial:k11_culture", def.purity().get("category").getAsString(), "cultures are K11: " + def.id());
            }
            boolean k11 = def.purity() != null && def.purity().get("category").getAsString().equals("foodindustrial:k11_culture");
            assertEquals(def.category().equals("culture"), k11, "K11 holds only cultures: " + def.id());
            if (!Set.of("chemical", "culture", "flavor").contains(def.category())) {
                assertNull(def.purity(), "only chemicals, flavours and cultures have a purity category: " + def.id());
            }
            boolean k0 = def.purity() != null && def.purity().get("category").getAsString().equals("foodindustrial:k0_raw");
            assertEquals(def.purity() != null && (!k0 || def.purity().has("source_purity")), def.bearer(), "bearer of " + def.id());
        }
        assertFalse(ids.contains("water"), "water maps to vanilla");
        assertFalse(ids.isEmpty());
    }

    @Test
    void everyNamePassesTheTextStandard() {
        List<String> problems = new ArrayList<>();
        for (MaterialDef def : MATERIALS) {
            TextChecksAccess.checkName(Lang.item(def.id()), def.nameZh(), def.nameEn(), problems);
            TextChecksAccess.checkName(Lang.description(def.id()), def.professionalZh(), def.professionalEn(), problems);
        }
        assertEquals(List.of(), problems);
    }
}

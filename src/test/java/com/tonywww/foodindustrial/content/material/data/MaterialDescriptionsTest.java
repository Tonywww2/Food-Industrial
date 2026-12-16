package com.tonywww.foodindustrial.content.material.data;

import com.tonywww.foodindustrial.core.material.MaterialDef;
import com.tonywww.foodindustrial.core.material.MaterialTable;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.text.TextChecksAccess;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaterialDescriptionsTest {
    @Test
    void everyMaterialHasOneShortDescriptionInBothLanguages() {
        var materials = MaterialTable.load();
        var descriptions = MaterialDescriptions.load(materials);
        assertEquals(materials.size(), descriptions.size());
        List<String> problems = new ArrayList<>();
        for (MaterialDef material : materials) {
            String id = material.id();
            var text = descriptions.get(id);
            assertNotEquals(material.professionalZh(), text.zh(), id);
            assertNotEquals(material.nameZh(), text.zh(), id);
            assertNotEquals(material.professionalEn(), text.en(), id);
            assertNotEquals(material.nameEn(), text.en(), id);
            TextChecksAccess.check(Lang.description(id), text.zh(), text.en(), problems);
        }
        assertEquals(List.of(), problems);
    }

    @Test
    void notesRespectAutomaticOrderAndAuxiliaryOnlyMaterials() {
        var descriptions = MaterialDescriptions.load(MaterialTable.load());
        assertTrue(descriptions.get("clove_leaf_oil").zh().contains("辛香、烟熏"));
        assertTrue(descriptions.get("patchouli_oil").zh().contains("只能用作辅香"));
        assertTrue(descriptions.get("patchouli_oil").en().contains("secondary note"));
    }
}

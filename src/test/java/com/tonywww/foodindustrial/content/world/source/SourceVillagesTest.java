package com.tonywww.foodindustrial.content.world.source;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SourceVillagesTest {
    @Test
    void onlyLevelTwoOffersMoveToLevelThree() {
        for (SourceTable.Crop crop : SourceTable.get().crops()) {
            int expected = switch (crop.level()) {
                case 1, 2 -> 3;
                case 3 -> 4;
                case 4, 5 -> 5;
                default -> throw new AssertionError("Unknown crop level for " + crop.plant());
            };
            assertEquals(expected, SourceVillages.villagerLevel(crop), crop.plant());
        }
    }
}

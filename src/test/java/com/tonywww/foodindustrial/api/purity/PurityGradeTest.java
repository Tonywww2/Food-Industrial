package com.tonywww.foodindustrial.api.purity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PurityGradeTest {
    @Test
    void byId() {
        for (PurityGrade grade : PurityGrade.values()) {
            assertSame(grade, PurityGrade.byId(grade.id()));
        }
        assertSame(PurityGrade.FOOD, PurityGrade.byId(" Food "));
        assertNull(PurityGrade.byId("pure"));
    }
}

package com.tonywww.foodindustrial.core.text;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConditionVocabularyTest {
    @Test
    void everyWordPassesTheTextChecks() {
        List<String> problems = new ArrayList<>();
        for (ConditionVocabulary.Word word : ConditionVocabulary.all().values()) {
            TextChecks.checkZh(word.translationKey(), word.zh(), problems);
            TextChecks.checkEn(word.translationKey(), word.en(), problems);
        }
        assertEquals(List.of(), problems);
    }
}

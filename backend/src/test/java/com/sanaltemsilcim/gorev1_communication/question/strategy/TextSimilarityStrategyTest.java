package com.sanaltemsilcim.gorev1_communication.question.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextSimilarityStrategyTest {

    private final TextSimilarityStrategy strategy = new TextSimilarityStrategy();

    @Test
    void ayniMetinlerinBenzerligiBirOlmali() {
        assertEquals(1.0, strategy.calculateSimilarity("vize ne zaman", "Vize ne zaman?"));
    }

    @Test
    void farkliMetinlerinBenzerligiDusukOlmali() {
        assertTrue(strategy.calculateSimilarity("vize ne zaman", "proje teslim tarihi") < 0.2);
    }

    @Test
    void bosMetinSifirDonmeli() {
        assertEquals(0.0, strategy.calculateSimilarity("", "vize"));
        assertEquals(0.0, strategy.calculateSimilarity(null, "vize"));
    }
}

package com.localagent.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemoryCommandTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Ghi nhớ: tôi thích Java | tôi thích Java",
            "hãy nhớ rằng tôi tên Nam | tôi tên Nam",
            "Nhớ giúp mình là mình dị ứng tôm | mình dị ứng tôm",
            "Remember that I use Windows | I use Windows"})
    void capturesExplicitCommands(String message, String fact) {
        assertEquals(fact, MemoryCommandParser.extractMemoryCommand(message).orElseThrow());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Nhớ nhà quá", "Bạn nhớ tôi tên gì không?", "Hãy nhớ lại xem tôi vừa nói gì",
            "Làm sao để ghi nhớ từ vựng nhanh", "Ghi nhớ là gì?"})
    void ignoresOrdinaryMessages(String message) {
        assertTrue(MemoryCommandParser.extractMemoryCommand(message).isEmpty());
    }

    @Test
    void offersTheMemoryToolOnlyWhenTheUserMentionsRemembering() {
        assertTrue(MemoryCommandParser.mentionsRemembering("Tôi tên là Nam, hãy NHỚ điều đó nhé"));
        assertTrue(MemoryCommandParser.mentionsRemembering("Please remember this."));
        assertFalse(MemoryCommandParser.mentionsRemembering("Giá vàng hôm nay là bao nhiêu?"));
        assertFalse(MemoryCommandParser.mentionsRemembering("Remembering is hard"));
    }

    @Test
    void acceptsDecomposedVietnamese() {
        String decomposed = java.text.Normalizer.normalize("ghi nhớ tôi ở Huế", java.text.Normalizer.Form.NFD);
        assertEquals("tôi ở Huế", MemoryCommandParser.extractMemoryCommand(decomposed).orElseThrow());
    }
}

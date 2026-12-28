package dev.nokros.better_quenya.client;

import static org.junit.jupiter.api.Assertions.*;

import dev.nokros.better_quenya.InlineFont;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TengwarTest {
    @Test
    void matchesComposerCalma() {
        // aEjt# from TengwarHelp.pdf, encoded with the two precomposed vowels.
        assertEquals("\ue09ej\ue53f", Tengwar.word("calma"));
        assertEquals(Tengwar.word("calma"), Tengwar.word("KALMA"));
    }

    @Test
    void digitsKeepDecimalOrder() {
        assertEquals("ðñòóôõö÷øù", Tengwar.word("0123456789"));
    }

    @Test
    void longVowelsAndCarriers() {
        assertEquals(Tengwar.word("á"), Tengwar.word("aa"));
        assertNotEquals(Tengwar.word("a"), Tengwar.word("á"));
        assertEquals(Tengwar.word("Námarië"), Tengwar.word("Na\u0301marie\u0308"));
        assertEquals(2, Tengwar.word("Arda").length());
        assertEquals(2, Tengwar.word("Quenya").length());
        assertEquals("6", Tengwar.word("r"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"qu", "ng", "nd", "mb", "nt", "mp", "rd", "ld", "ai", "oi", "ui", "au", "eu",
                         "iu", "ngw", "nqu", "tya", "ya", "nn", "lla", "tta"})
    void compoundGlyphs(String word) {
        assertEquals(1, Tengwar.word(word).length());
    }

    @Test
    void mixedUnicode() {
        StringBuilder plain = new StringBuilder(), glyphs = new StringBuilder();
        Transliteration.convert(InlineFont.QUENYA, "Arda 42! Мир 漢字 한글 عربي 👨‍👩‍👧 1️⃣",
                (converted, run) -> (converted != null ? glyphs : plain).append(run));
        assertEquals(" ! Мир 漢字 한글 عربي 👨‍👩‍👧 1️⃣", plain.toString());
        assertEquals(Tengwar.word("Arda") + "ôò", glyphs.toString());
    }

    @Test
    void longTextIsStackSafe() {
        Transliteration.convert(InlineFont.QUENYA, "calma".repeat(10000), (converted, run) -> assertEquals(30000, run.length()));
    }
}

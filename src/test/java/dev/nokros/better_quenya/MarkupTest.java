package dev.nokros.better_quenya;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MarkupTest {
    @ParameterizedTest
    @ValueSource(
            strings = {"", "tw{}", "tw{unfinished", "tw{outer tw{inner}}", "tw{{}}", "TW{Arda}", "plain 🐉"})
    void invalidOrUnmarkedIsLiteral(String source) {
        var markup = Markup.parse(source);
        assertEquals(source, markup.plain());
        assertTrue(markup.spans().isEmpty());
    }

    @Test
    void plainTextAndOffsetsRoundTrip() {
        String source = "🐉 tw{Arda}tw{123} + \\tw{literal} tw{猫 Мир}";
        var markup = Markup.parse(source);
        assertEquals("🐉 Arda123 + tw{literal} 猫 Мир", markup.plain());
        assertEquals(4, markup.spans().size());
        assertEquals(source, markup.source());
        assertEquals(markup, Markup.restore(markup.plain(), markup.positions(), 256));
    }

    @Test
    void badRangesCannotChangeText() {
        for (int[] invalid :
                new int[][] {{0, 1}, {0, 8}, {2, 2}, {2, 3, 2, 4}, {1}, {-1, 4}, {0, Integer.MAX_VALUE}}) {
            var result = Markup.restore("🐉ab", invalid, 256);
            assertEquals("🐉ab", result.source());
            assertTrue(result.spans().isEmpty());
        }
    }

    @Test
    void escapedAndNestedStayLiteral() {
        var markup = Markup.parse("tw{a tw{b}} tw{calma} \\tw{123}");
        assertEquals("tw{a tw{b}} calma tw{123}", markup.plain());
        assertTrue(markup.spans().getLast().escaped());
    }
}

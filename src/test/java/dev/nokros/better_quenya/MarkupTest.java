package dev.nokros.better_quenya;

import static org.junit.jupiter.api.Assertions.*;

import net.minecraft.network.chat.Component;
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

    @Test
    void mixedMarkersSurviveChatAndBookStorage() {
        String source = "🐉 tw{Arda}km{Moria} mr{calma} \\mr{123} \\km{literal}";
        Markup markup = Markup.parse(source);
        assertEquals("🐉 ArdaMoria calma mr{123} km{literal}", markup.plain());
        assertEquals(5, markup.spans().size());
        assertEquals(source, Markup.restore(markup.plain(), markup.positions(), 256).source());
        assertEquals(InlineFont.MORIA, markup.spans().get(1).font());
        assertEquals(InlineFont.ANNATAR, markup.spans().get(2).font());
        assertTrue(Markup.restore(markup.plain(), markup.positions(), 32).spans().isEmpty());
    }

    @Test
    void oldOffsetsAndUnknownFonts() {
        var old = Markup.restore("Arda tw{a}", new int[] {0, 4, ~5, 10}, 256);
        assertEquals("tw{Arda} \\tw{a}", old.source());
        assertArrayEquals(new int[] {0, 4, ~5, 10}, old.positions());
        assertTrue(Markup.restore("abc", new int[] {0, (4 << 16) | 3}, 256).spans().isEmpty());
        assertTrue(Markup.restore("km{a}", new int[] {~0, 5}, 256).spans().isEmpty());
    }

    @Test
    void retiredMarkerIsLiteralAndOldSpansKeepTheirText() {
        assertFalse(Markup.hasMarker("ke{abc}"));
        assertEquals("ke{abc} Moria", Markup.parse("ke{abc} km{Moria}").plain());
        var restored = Markup.restore("A B C", new int[] {0, (1 << 16) | 1, 2, (2 << 16) | 3,
                4, (3 << 16) | 5}, 256);
        assertEquals("km{A} B mr{C}", restored.source());
        assertTrue(Markup.restore("A B", new int[] {0, (1 << 16) | 1, 0, (2 << 16) | 3}, 256)
                .spans().isEmpty());
    }

    @Test
    void removedComponentFormattingFallsBackToPlainTextOnEdit() {
        var text = Component.translatableWithFallback("better_quenya.run.ke", "%s", "Old")
                .append(" ").append(Component.translatableWithFallback(InlineText.ESCAPE, "%s", "ke{abc}"))
                .append(" ").append(InlineText.store("km{Thorin}"));
        assertEquals("Old ke{abc} km{Thorin}", InlineText.edit(text));
    }

    @Test
    void nestedAndMalformedMixedMarkers() {
        var markup = Markup.parse("km{mr{a}} km{} MR{x} foo{a} mr{b} km{c");
        assertEquals("km{mr{a}} km{} MR{x} foo{a} b km{c", markup.plain());
        assertEquals(1, markup.spans().size());
        assertFalse(Markup.hasMarker("abc{123} MR{a}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"tw", "km", "mr"})
    void namesAndSignComponentsPreserveSource(String code) {
        String source = "Sword " + code + "{A 42} \\" + code + "{B}";
        assertTrue(Markup.hasMarker(source));
        var stored = InlineText.store(source);
        assertEquals("Sword A 42 " + code + "{B}", stored.getString());
        assertEquals(source, InlineText.edit(stored));
    }
}

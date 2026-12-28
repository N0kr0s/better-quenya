package dev.nokros.better_quenya.client;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import dev.nokros.better_quenya.InlineFont;
import dev.nokros.better_quenya.Markup;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class InlineFontTest {
    @Test
    void moriaUsesSmallCapsAndSpecialRunes() {
        assertEquals("Þorin", Moria.word("Thorin"));
        assertEquals("þðçÞÐÇ", Moria.word("thdhshTHDHSH"));
        assertEquals("MORIA", Moria.word("MORIA"));
        assertEquals("dum", Moria.word("dûm"));
    }

    @Test
    void moriaKeepsDigitsWithTheRunes() {
        Transliteration.convert(InlineFont.MORIA, "Thorin42", (font, s) -> {
            assertEquals(InlineFont.MORIA, font);
            assertEquals("Þorin42", s);
        });
    }

    @Test
    void annatarUsesItsOwnAtlasWithQuenyaVowels() {
        var output = new StringBuilder();
        Transliteration.convert(InlineFont.ANNATAR, "calma42", (font, s) -> {
            assertEquals(InlineFont.ANNATAR, font);
            output.append(s);
        });
        assertEquals("\ue09ej\ue53fô\uf80eò", output.toString());
        assertNotEquals(InlineFont.QUENYA.resource, InlineFont.ANNATAR.resource);
    }

    @Test
    void annatarMatchesKeyboardSpacing() {
        // The stems of 1, q and a share space with the previous letter.
        assertEquals("1\uf808q\uf80ca", Annatar.word("tpk"));
        // The tail of 1 extends one pixel to the left of the initial 8.
        assertEquals("\uf8118\uf8071", Annatar.word("st"));
        assertEquals("ðñòóô\uf80eõö\uf809÷\uf805ø\uf808ù", Annatar.word("0123456789"));
        assertEquals("81", Tengwar.word("st"));
    }

    @Test
    void annatarHandlesCircumflexWithoutChangingStoredText() {
        String source = "mr{durbatulu\u0302k}";
        var markup = Markup.parse(source);
        var output = new StringBuilder();
        Transliteration.convert(InlineFont.ANNATAR, markup.plain(), (font, s) -> {
            assertEquals(InlineFont.ANNATAR, font);
            output.append(s);
        });
        assertEquals(Annatar.word("durbatulúk"), output.toString());
        assertEquals(source, markup.source());
    }

    @ParameterizedTest
    @EnumSource(InlineFont.class)
    void mixedTextPreservesGraphemes(InlineFont font) {
        var plain = new StringBuilder();
        Transliteration.convert(font, "A42! Мир 漢字 🐉 1️⃣ a\u0301", (selected, s) -> {
            if (selected == null)
                plain.append(s);
        });
        assertEquals("! Мир 漢字 🐉 1️⃣ ", plain.toString());
    }

    @ParameterizedTest
    @EnumSource(InlineFont.class)
    void outputHasBundledGlyphs(InlineFont font) throws IOException {
        Set<Integer> glyphs = new HashSet<>();
        String name = "/assets/better_quenya/font/" + font.resource.getPath() + ".json";
        try (var reader = new InputStreamReader(getClass().getResourceAsStream(name), StandardCharsets.UTF_8)) {
            var providers = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("providers");
            for (var entry : providers) {
                var provider = entry.getAsJsonObject();
                if (provider.has("advances"))
                    provider.getAsJsonObject("advances").keySet().forEach(key -> glyphs.add(key.codePointAt(0)));
                if (!provider.has("chars"))
                    continue;
                String file = provider.get("file").getAsString().replace(":", "/textures/");
                assertNotNull(getClass().getResource("/assets/" + file));
                for (var row : provider.getAsJsonArray("chars"))
                    row.getAsString().codePoints().forEach(glyphs::add);
            }
        }
        String alphabet = "abcdefghijklmnopqrstuvwxyzáéíóúäëïöüñþðçâêîôû";
        String sample = alphabet + alphabet.toUpperCase(java.util.Locale.ROOT)
                + "0123456789 th dh sh ngw khw ghw ea oa ll aa ee ii oo uu calma Quenya Námarië";
        Transliteration.convert(font, sample, (selected, s) -> {
            if (selected == font)
                s.codePoints().forEach(c -> assertTrue(glyphs.contains(c), font + " missing " + c));
        });
    }
}

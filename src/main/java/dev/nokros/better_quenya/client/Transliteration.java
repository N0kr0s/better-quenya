package dev.nokros.better_quenya.client;

import dev.nokros.better_quenya.InlineFont;
import java.text.Normalizer;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

final class Transliteration {
    private static final Pattern UNITS = Pattern.compile("\\X");
    private static final String VOWELS = "áéíóúÁÉÍÓÚäëïöüÄËÏÖÜñÑ";
    private static final String RUNES = "þÞðÐçÇâêîôûÂÊÎÔÛ";

    // A null font keeps the original grapheme, including emoji and digit keycaps.
    static void convert(InlineFont font, String input, BiConsumer<InlineFont, String> emit) {
        var units = UNITS.matcher(input);
        var run = new StringBuilder();
        InlineFont current = null;
        while (units.find()) {
            String unit = units.group();
            String normalized = Normalizer.normalize(unit, Normalizer.Form.NFC);
            if (font == InlineFont.ANNATAR && normalized.length() == 1) {
                int circumflex = "âêîôûÂÊÎÔÛ".indexOf(normalized.charAt(0));
                if (circumflex >= 0)
                    normalized = "áéíóúÁÉÍÓÚ".substring(circumflex, circumflex + 1);
            }
            InlineFont next = normalized.length() == 1 ? select(font, normalized.charAt(0)) : null;
            if (next != current && !run.isEmpty()) {
                emit.accept(current, encode(current, run.toString()));
                run.setLength(0);
            }
            current = next;
            run.append(next == null ? unit : normalized);
        }
        if (!run.isEmpty())
            emit.accept(current, encode(current, run.toString()));
    }

    private static InlineFont select(InlineFont font, char c) {
        if (c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || VOWELS.indexOf(c) >= 0)
            return font;
        if (font == InlineFont.MORIA && RUNES.indexOf(c) >= 0)
            return font;
        return null;
    }

    private static String encode(InlineFont font, String raw) {
        if (font == null)
            return raw;
        return switch (font) {
            case QUENYA -> Tengwar.word(raw);
            case ANNATAR -> Annatar.word(raw);
            case MORIA -> Moria.word(raw);
        };
    }
}

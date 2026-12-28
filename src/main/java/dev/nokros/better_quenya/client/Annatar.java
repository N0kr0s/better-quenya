package dev.nokros.better_quenya.client;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Annatar 2 italic metrics from the bundled font's HTML keyboard. */
final class Annatar {
    private record Metrics(int bearing, int advance, int bitmap, String glyphs) {}
    private static final Map<Character, Metrics> METRICS = load();

    private static Map<Character, Metrics> load() {
        var stream = Annatar.class.getResourceAsStream("/assets/better_quenya/annatar_layout.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            var result = new HashMap<Character, Metrics>();
            for (var group : new Gson().fromJson(reader, Metrics[].class))
                for (int i = 0; i < group.glyphs.length(); i++)
                    result.put(group.glyphs.charAt(i), group);
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String word(String raw) {
        String glyphs = Tengwar.word(raw);
        // A later tail can reach farther left than the first letter.
        int left = 0, pen = 0;
        for (int i = 0; i < glyphs.length(); i++) {
            Metrics m = METRICS.get(glyphs.charAt(i));
            left = Math.min(left, pen + m.bearing);
            pen += m.advance;
        }

        // Minecraft advances by the entire bitmap, including the overhang.
        // Match the keyboard's gameText() only in the rendered copy.
        var out = new StringBuilder();
        pen = -left;
        int cursor = 0;
        for (int i = 0; i < glyphs.length(); i++) {
            char glyph = glyphs.charAt(i);
            Metrics m = METRICS.get(glyph);
            int x = pen + m.bearing;
            while (cursor != x) {
                int shift = Math.clamp(x - cursor, -16, 8);
                out.append((char) (0xf810 + shift));
                cursor += shift;
            }
            out.append(glyph);
            cursor += m.bitmap;
            pen += m.advance;
        }
        return out.toString();
    }
}

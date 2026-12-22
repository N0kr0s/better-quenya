package dev.nokros.better_quenya.client;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

/** Quenya spelling to Tengwar Pixel's key layout and precomposed atlas. */
public final class Tengwar {
    private static final String BASES = "1qaz2wsx3edc4rfv5tgb6yhn!QAZ@WSX7ujm8ik,9ol.]`~";
    private static final int COLUMNS = 79; // forms per base, in composer order
    private static final String SHORT = "aeiou", LONG = "áéíóú";
    private static final String DIGITS = "ðñòóôõö÷øù";
    private static final Pattern SUPPORTED = Pattern.compile("[a-zA-ZáéíóúÁÉÍÓÚäëïöüÄËÏÖÜñÑ0-9]");
    private static final Pattern UNITS = Pattern.compile("\\X");

    // Form indices are fixed by the order of the precomposed atlas in Tengwar Pixel.
    private enum Modifier {
        NONE(-1, 0),
        FOLLOWING_Y(20, 44),
        DOUBLE(28, 45);
        final int alone;
        final int withVowel;

        Modifier(int alone, int withVowel) {
            this.alone = alone;
            this.withVowel = withVowel;
        }

        int form(int vowel) {
            return this == NONE ? vowel : withVowel + 6 * vowel;
        }
    }

    private static final Map<String, String> CONS = Map.ofEntries(Map.entry("ngw", "x"),
            Map.entry("nqu", "v"), Map.entry("nkw", "v"), Map.entry("khw", "c"), Map.entry("qu", "z"),
            Map.entry("kw", "z"), Map.entry("nd", "2"), Map.entry("mb", "w"), Map.entry("ng", "s"),
            Map.entry("th", "3"), Map.entry("kh", "d"), Map.entry("hw", "c"), Map.entry("nt", "4"),
            Map.entry("mp", "r"), Map.entry("nk", "f"), Map.entry("nc", "f"), Map.entry("nw", "b"),
            Map.entry("rd", "u"), Map.entry("ld", "m"), Map.entry("ss", "k"), Map.entry("ht", "d1"),
            Map.entry("hl", "½j"), Map.entry("hr", "½7"), Map.entry("b", "w"), Map.entry("c", "a"),
            Map.entry("d", "2"), Map.entry("f", "e"), Map.entry("g", "s"), Map.entry("h", "9"),
            Map.entry("j", "h"), Map.entry("k", "a"), Map.entry("l", "j"), Map.entry("m", "t"),
            Map.entry("n", "5"), Map.entry("ñ", "g"), Map.entry("p", "q"), Map.entry("q", "z"),
            Map.entry("r", "6"), Map.entry("s", "8"), Map.entry("t", "1"), Map.entry("v", "y"),
            Map.entry("w", "n"), Map.entry("x", "a8"), Map.entry("y", "h"), Map.entry("z", "k"));

    public static void convert(String input, BiConsumer<Boolean, String> emit) {
        // Treat an emoji sequence (including digit keycaps) as a single unit.
        var units = UNITS.matcher(input);
        var run = new StringBuilder();
        boolean latin = false;
        while (units.find()) {
            String unit = units.group();
            String normalized = Normalizer.normalize(unit, Normalizer.Form.NFC);
            boolean supported = normalized.length() == 1 && SUPPORTED.matcher(normalized).matches();
            if (supported != latin && !run.isEmpty()) {
                emit.accept(latin, latin ? word(run.toString()) : run.toString());
                run.setLength(0);
            }
            latin = supported;
            run.append(supported ? normalized : unit);
        }
        if (!run.isEmpty())
            emit.accept(latin, latin ? word(run.toString()) : run.toString());
    }

    private static char glyph(char base, int form) {
        return (char) (0xe000 + BASES.indexOf(base) * COLUMNS + form);
    }

    static String word(String raw) {
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        var out = new StringBuilder();
        for (int i = 0; i < s.length();) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                out.append(DIGITS.charAt(c - '0'));
                i++;
                continue;
            }
            int v = vowel(c);
            if (v >= 0) {
                boolean doubled = i + 1 < s.length() && c == s.charAt(i + 1) && SHORT.indexOf(c) >= 0;
                char carrier = LONG.indexOf(c) >= 0 || doubled ? '~' : '`';
                if (doubled)
                    i++;
                else if (pair(s, i))
                    carrier = s.charAt(++i) == 'i' ? 'l' : '.';
                out.append(glyph(carrier, v));
                i++;
                continue;
            }
            int end = Math.min(s.length(), i + 3);
            while (end > i && !CONS.containsKey(s.substring(i, end))) end--;
            if (end == i) {
                out.append(c);
                i++;
                continue;
            }
            String keys = CONS.get(s.substring(i, end));
            out.append(keys, 0, keys.length() - 1);
            char base = keys.charAt(keys.length() - 1);
            boolean geminate =
                    end == i + 1 && end < s.length() && s.charAt(end) == c && "lmnptck".indexOf(c) >= 0;
            i = end;
            Modifier modifier = base == 'h' ? Modifier.FOLLOWING_Y : Modifier.NONE;
            if (geminate) {
                modifier = Modifier.DOUBLE;
                i++;
            } else if (modifier == Modifier.NONE && i < s.length() && s.charAt(i) == 'y') {
                modifier = Modifier.FOLLOWING_Y;
                i++;
            }
            char next = i < s.length() ? s.charAt(i) : 0;
            if (base == '6' && vowel(next) >= 0)
                base = '7';
            boolean doubled = i + 1 < s.length() && SHORT.indexOf(next) >= 0 && next == s.charAt(i + 1);
            int mark = vowel(next);
            if (mark >= 0 && !doubled && LONG.indexOf(next) < 0 && !pair(s, i)) {
                if (base == '8')
                    base = 'i';
                if (base == 'k')
                    base = ',';
                out.append(glyph(base, modifier.form(mark)));
                i++;
            } else
                out.append(modifier == Modifier.NONE ? base : glyph(base, modifier.alone));
        }
        return out.toString();
    }

    private static boolean pair(String s, int i) {
        return i + 1 < s.length() && switch (s.substring(i, i + 2)) {
            case "ai", "oi", "ui", "au", "eu", "iu" -> true;
            default -> false;
        };
    }

    private static int vowel(char c) {
        return "aeiouáéíóúäëïöü".indexOf(c) % 5;
    }
}

package dev.nokros.better_quenya;

import java.util.ArrayList;
import java.util.List;

/** Offsets address the plain UTF-16 string, as in Minecraft's text fields. */
public record Markup(String plain, List<Span> spans) {
    public record Span(int start, int end, boolean escaped, InlineFont font) {}

    public static boolean hasMarker(String source) {
        for (int brace = source.indexOf('{', 2); brace >= 0; brace = source.indexOf('{', brace + 1))
            if (InlineFont.at(source, brace) != null)
                return true;
        return false;
    }

    public static Markup parse(String source) {
        int brace = source.indexOf('{', 2);
        if (brace < 0)
            return new Markup(source, List.of());
        var out = new StringBuilder();
        var spans = new ArrayList<Span>();
        int from = 0;
        while (brace >= 0) {
            InlineFont font = InlineFont.at(source, brace);
            if (font == null) {
                brace = source.indexOf('{', brace + 1);
                continue;
            }
            int open = brace - 2;
            int depth = 1, i = brace + 1;
            boolean nested = false;
            while (i < source.length() && depth > 0) {
                char c = source.charAt(i++);
                if (c == '{') {
                    nested = true;
                    depth++;
                } else if (c == '}')
                    depth--;
            }
            if (depth != 0)
                break;
            if (!nested && i > brace + 2) {
                boolean escaped = open > from && source.charAt(open - 1) == '\\';
                out.append(source, from, escaped ? open - 1 : open);
                int start = out.length();
                if (escaped)
                    out.append(source, open, i);
                else
                    out.append(source, brace + 1, i - 1);
                spans.add(new Span(start, out.length(), escaped, font));
                from = i;
            }
            brace = source.indexOf('{', i);
        }
        return new Markup(out.append(source, from, source.length()).toString(), List.copyOf(spans));
    }

    public String source() {
        var out = new StringBuilder();
        int from = 0;
        for (var span : spans) {
            out.append(plain, from, span.start);
            out.append(span.escaped ? "\\" : span.font.opening).append(plain, span.start, span.end);
            if (!span.escaped)
                out.append('}');
            from = span.end;
        }
        return out.append(plain, from, plain.length()).toString();
    }

    // Negative starts represent escaped, literal markers. Never store unfiltered book text.
    // Book pages and chat fit in 16 bits. Font ID zero preserves the 1.1 offset format.
    public int[] positions() {
        int[] data = new int[2 * spans.size()];
        int i = 0;
        for (var span : spans) {
            data[i++] = span.escaped ? ~span.start : span.start;
            data[i++] = (span.font.id << 16) | span.end;
        }
        return data;
    }

    public static Markup restore(String plain, int[] data, int maxLength) {
        var fallback = new Markup(plain, List.of());
        if (data.length == 0 || data.length % 2 != 0 || data.length > maxLength)
            return fallback;
        var spans = new ArrayList<Span>();
        int last = 0;
        for (int i = 0; i < data.length; i += 2) {
            int fontId = data[i + 1] >>> 16;
            int a = data[i] < 0 ? ~data[i] : data[i], b = data[i + 1] & 0xffff;
            if (a < last || b <= a || b > plain.length()
                    || splitsPair(plain, a) || splitsPair(plain, b))
                return fallback;
            last = b;
            // Leave retired spans in plain text without losing the other fonts on the page.
            if (fontId == 2)
                continue;
            InlineFont font = InlineFont.byId(fontId);
            if (font == null)
                return fallback;
            spans.add(new Span(a, b, data[i] < 0, font));
        }
        var result = new Markup(plain, List.copyOf(spans));
        String source = result.source();
        return source.length() <= maxLength && result.equals(parse(source)) ? result : fallback;
    }

    private static boolean splitsPair(String s, int i) {
        return i > 0 && i < s.length() && Character.isSurrogatePair(s.charAt(i - 1), s.charAt(i));
    }
}

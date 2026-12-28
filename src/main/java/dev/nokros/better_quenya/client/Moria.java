package dev.nokros.better_quenya.client;

final class Moria {
    // Morten Bek's layout has separate full-height and small-cap runes.
    static String word(String raw) {
        var out = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (i + 1 < raw.length() && Character.toLowerCase(raw.charAt(i + 1)) == 'h') {
                int pair = "tTdDsS".indexOf(c);
                if (pair >= 0) {
                    out.append("þÞðÐçÇ".charAt(pair));
                    i++;
                    continue;
                }
            }
            int accent = "äëïíâêîôûÄËÏÍÂÊÎÔÛ".indexOf(c);
            out.append(accent < 0 ? c : "aeiiaeiouAEIIAEIOU".charAt(accent));
        }
        return out.toString();
    }
}

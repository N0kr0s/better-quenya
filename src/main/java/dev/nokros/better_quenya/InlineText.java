package dev.nokros.better_quenya;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class InlineText {
    public static final String ESCAPE = "better_quenya.literal";

    public static MutableComponent store(String source) {
        return component(Markup.parse(source));
    }

    // The empty literal root also keeps signs editable by vanilla players.
    public static MutableComponent component(Markup text) {
        if (text.spans().isEmpty())
            return Component.literal(text.plain());
        MutableComponent out = Component.empty();
        int last = 0;
        for (var span : text.spans()) {
            if (span.start() > last)
                out.append(text.plain().substring(last, span.start()));
            String key = span.escaped() ? ESCAPE : span.font().key;
            out.append(Component.translatableWithFallback(key, "%s",
                    text.plain().substring(span.start(), span.end())));
            last = span.end();
        }
        if (last < text.plain().length())
            out.append(text.plain().substring(last));
        return out;
    }

    public static String edit(Component component) {
        StringBuilder text = new StringBuilder();
        append(component, text);
        return text.toString();
    }

    private static void append(Component component, StringBuilder text) {
        var contents = component.getContents();
        String value = component.plainCopy().getString();
        if (contents instanceof TranslatableContents t && "%s".equals(t.getFallback())) {
            InlineFont font = InlineFont.byKey(t.getKey());
            if (font != null)
                value = font.opening + value + "}";
            else if (ESCAPE.equals(t.getKey()) && Markup.hasMarker(value))
                value = "\\" + value;
        }
        text.append(value);
        for (Component sibling : component.getSiblings()) append(sibling, text);
    }
}

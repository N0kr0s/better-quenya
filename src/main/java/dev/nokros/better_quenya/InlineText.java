package dev.nokros.better_quenya;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class InlineText {
    public static final String RUN = "better_quenya.run";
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
            out.append(Component.translatableWithFallback(
                    span.escaped() ? ESCAPE : RUN, "%s", text.plain().substring(span.start(), span.end())));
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
        if (contents instanceof TranslatableContents t && "%s".equals(t.getFallback())
                && (RUN.equals(t.getKey()) || ESCAPE.equals(t.getKey()))) {
            if (RUN.equals(t.getKey()))
                text.append("tw{").append(contentsText(component)).append('}');
            else
                text.append('\\').append(contentsText(component));
        } else
            text.append(contentsText(component));
        for (Component sibling : component.getSiblings()) append(sibling, text);
    }

    private static String contentsText(Component component) {
        return component.plainCopy().getString();
    }
}

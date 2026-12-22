package dev.nokros.better_quenya.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.nokros.better_quenya.BetterQuenya;
import dev.nokros.better_quenya.Markup;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = BetterQuenya.MOD_ID, value = Dist.CLIENT)
public final class InlineRender {
    public static final ResourceLocation PLAIN =
            ResourceLocation.fromNamespaceAndPath(BetterQuenya.MOD_ID, "plain");
    public static final ResourceLocation MARKED =
            ResourceLocation.fromNamespaceAndPath(BetterQuenya.MOD_ID, "marked");
    private record Run(String text, ResourceLocation font) {}
    private static final Cache<String, List<Run>> CACHE = CacheBuilder.newBuilder().maximumSize(512).build();

    private static final ThreadLocal<Boolean> EDIT = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> CACHE.invalidateAll());
    }

    public static void edit(Runnable action) {
        boolean old = EDIT.get();
        EDIT.set(true);
        try {
            action.run();
        } finally {
            EDIT.set(old);
        }
    }

    public static boolean editing() {
        Minecraft mc = Minecraft.getInstance();
        return EDIT.get()
                || mc != null
                && (mc.screen instanceof AbstractSignEditScreen || mc.screen instanceof BookEditScreen
                        || mc.screen instanceof LanguageSelectScreen);
    }

    private static List<Run> runs(String source) {
        var cached = CACHE.getIfPresent(source);
        if (cached != null)
            return cached;
        var parsed = Markup.parse(source);
        List<Run> result = new ArrayList<>();
        int from = 0;
        for (var span : parsed.spans()) {
            if (from < span.start())
                result.add(new Run(parsed.plain().substring(from, span.start()), null));
            String part = parsed.plain().substring(span.start(), span.end());
            if (span.escaped())
                result.add(new Run(part, PLAIN));
            else
                Tengwar.convert(part,
                        (converted, value)
                                -> result.add(new Run(value, converted ? BetterQuenya.TENGWAR : PLAIN)));
            from = span.end();
        }
        if (from < parsed.plain().length())
            result.add(new Run(parsed.plain().substring(from), null));
        if (source.length() <= 1024)
            CACHE.put(source, result);
        return result;
    }

    public static FormattedText prepare(FormattedText text) {
        return text instanceof Display || editing() ? text : new Display(text);
    }

    private record Display(FormattedText original) implements FormattedText {
        @Override
        public <T> Optional<T> visit(ContentConsumer<T> visitor) {
            return visit((style, s) -> visitor.accept(s), Style.EMPTY);
        }

        @Override
        public <T> Optional<T> visit(StyledContentConsumer<T> visitor, Style parent) {
            return original.visit((style, s) -> {
                ResourceLocation font = style.getFont();
                if (font.equals(PLAIN) || font.equals(BetterQuenya.TENGWAR))
                    return visitor.accept(style, s);
                if (font.equals(MARKED))
                    s = "tw{" + s + "}";
                if (!s.contains("tw{"))
                    return visitor.accept(style, s);
                for (var run : runs(s)) {
                    Optional<T> value =
                            visitor.accept(run.font == null ? style : style.withFont(run.font), run.text);
                    if (value.isPresent())
                        return value;
                }
                return Optional.empty();
            }, parent);
        }
    }
}

package dev.nokros.better_quenya;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;

public final class BookMarks {
    private static final String KEY = "better_quenya:book";

    private static String strip(String input, CompoundTag tag, String key) {
        Markup markup = Markup.parse(input);
        if (!markup.spans().isEmpty())
            tag.putIntArray(key, markup.positions());
        return markup.plain();
    }

    private static Filterable<String> strip(Filterable<String> input, CompoundTag tag, String key) {
        return new Filterable<>(
                strip(input.raw(), tag, key), input.filtered().map(s -> strip(s, tag, key + "f")));
    }

    private static void save(ItemStack stack, CompoundTag data) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (data.isEmpty())
                tag.remove(KEY);
            else
                tag.put(KEY, data);
        });
    }

    private static CompoundTag read(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(KEY);
    }

    public static void draft(ItemStack stack) {
        var book = stack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (book == null)
            return;
        var data = new CompoundTag();
        var pages = new ArrayList<Filterable<String>>();
        for (var page : book.pages()) pages.add(strip(page, data, "p" + pages.size()));
        stack.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(pages));
        save(stack, data);
    }

    public static List<String> edit(ItemStack stack, boolean filtered) {
        var pages = new ArrayList<String>();
        var data = read(stack);
        var book = stack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (book != null) {
            for (var page : book.pages()) {
                String key = "p" + pages.size() + (filtered && page.filtered().isPresent() ? "f" : "");
                pages.add(Markup.restore(page.get(filtered), data.getIntArray(key), 1024).source());
            }
        }
        return pages;
    }

    public static ItemStack publish(ItemStack stack) {
        var book = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (book == null)
            return stack;
        var data = new CompoundTag();
        var title = strip(book.title(), data, "title");
        var pages = book.pages()
                            .stream()
                            .map(p -> p.<Component>map(c -> InlineText.store(c.getString())))
                            .toList();
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(title, book.author(), book.generation(), pages, book.resolved()));
        save(stack, data);
        return stack;
    }

    public static Component title(ItemStack stack, Component original) {
        if (!stack.has(DataComponents.CUSTOM_DATA))
            return original;
        Markup text = Markup.restore(original.getString(), read(stack).getIntArray("title"), 32);
        return text.spans().isEmpty() ? original : InlineText.component(text);
    }
}

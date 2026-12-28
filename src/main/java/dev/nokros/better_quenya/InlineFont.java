package dev.nokros.better_quenya;

import net.minecraft.resources.ResourceLocation;

public enum InlineFont {
    QUENYA(0, "tw", "tengwar", "better_quenya.run"),
    MORIA(1, "km", "angerthas_moria", "better_quenya.run.km"),
    // ID 2 is retired. Existing books use 3 for Annatar.
    ANNATAR(3, "mr", "tengwar_annatar", "better_quenya.run.mr");

    private static final InlineFont[] ALL = values();

    // IDs and translation keys are persisted in books and item names.
    final int id;
    public final String opening;
    public final String key;
    public final ResourceLocation resource;
    public final ResourceLocation marked;

    InlineFont(int id, String code, String name, String key) {
        this.id = id;
        this.opening = code + "{";
        this.key = key;
        this.resource = ResourceLocation.fromNamespaceAndPath(BetterQuenya.MOD_ID, name);
        this.marked = ResourceLocation.fromNamespaceAndPath(BetterQuenya.MOD_ID, "marked/" + code);
    }

    static InlineFont byId(int id) {
        for (var candidate : ALL)
            if (candidate.id == id)
                return candidate;
        return null;
    }

    static InlineFont at(String source, int brace) {
        for (var candidate : ALL)
            if (source.startsWith(candidate.opening, brace - 2))
                return candidate;
        return null;
    }

    public static InlineFont byKey(String key) {
        for (var candidate : ALL)
            if (candidate.key.equals(key))
                return candidate;
        return null;
    }

    public static InlineFont byMark(ResourceLocation mark) {
        if (!BetterQuenya.MOD_ID.equals(mark.getNamespace()))
            return null;
        for (var candidate : ALL)
            if (candidate.marked.equals(mark))
                return candidate;
        return null;
    }

    public static boolean isFont(ResourceLocation font) {
        if (!BetterQuenya.MOD_ID.equals(font.getNamespace()))
            return false;
        for (var candidate : ALL)
            if (candidate.resource.equals(font))
                return true;
        return false;
    }
}

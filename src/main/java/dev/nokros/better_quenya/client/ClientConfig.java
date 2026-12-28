package dev.nokros.better_quenya.client;

import dev.nokros.better_quenya.BetterQuenya;
import dev.nokros.better_quenya.InlineFont;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

@Mod(value = BetterQuenya.MOD_ID, dist = Dist.CLIENT)
public final class ClientConfig {
    enum QuenyaFont implements TranslatableEnum {
        TW(InlineFont.QUENYA),
        MR(InlineFont.ANNATAR);

        final ResourceLocation resource;

        QuenyaFont(InlineFont font) {
            resource = font.resource;
        }

        @Override
        public Component getTranslatedName() {
            return Component.translatable("better_quenya.configuration.quenyaFont." + name())
                    .withStyle(style -> style.withFont(InlineRender.PLAIN));
        }
    }

    static final ModConfigSpec SPEC;
    static final ModConfigSpec.EnumValue<QuenyaFont> QUENYA_FONT;

    static {
        var builder = new ModConfigSpec.Builder();
        QUENYA_FONT = builder.comment(
                "Game-wide font when Quenya (Arda) is selected.",
                "TW uses Tengwar Quenya. MR uses Tengwar Annatar Italic.",
                "Inline markers always use their own fonts.")
                .defineEnum("quenyaFont", QuenyaFont.TW);
        SPEC = builder.build();
    }

    public ClientConfig(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    public static ResourceLocation quenyaFont() {
        // Font lookups can happen before NeoForge has loaded the client config.
        return (SPEC.isLoaded() ? QUENYA_FONT.get() : QUENYA_FONT.getDefault()).resource;
    }
}

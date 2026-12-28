package dev.nokros.better_quenya.client;

import static org.junit.jupiter.api.Assertions.*;

import com.electronwill.nightconfig.core.CommentedConfig;
import dev.nokros.better_quenya.InlineFont;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClientConfigTest {
    private ResourceLocation readFont(String name) {
        var config = CommentedConfig.inMemory();
        config.set("quenyaFont", name);
        ClientConfig.SPEC.correct(config);
        var setting = ClientConfig.QUENYA_FONT;
        return setting.getRaw(config, setting.getPath(), setting::getDefault).resource;
    }

    @Test
    void defaultsToQuenyaBeforeLoadingAndAfterAnInvalidSetting() {
        assertEquals(InlineFont.QUENYA.resource, ClientConfig.quenyaFont());
        assertEquals(InlineFont.QUENYA.resource, readFont("KM"));
        assertEquals(InlineFont.QUENYA.resource, readFont("TW"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MR", "mr"})
    void acceptsAnnatar(String value) {
        assertEquals(InlineFont.ANNATAR.resource, readFont(value));
    }
}

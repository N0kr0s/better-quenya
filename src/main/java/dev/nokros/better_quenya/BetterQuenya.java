package dev.nokros.better_quenya;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(BetterQuenya.MOD_ID)
public final class BetterQuenya {
    public static final String MOD_ID = "better_quenya";
    public static final ResourceLocation TENGWAR = ResourceLocation.fromNamespaceAndPath(MOD_ID, "tengwar");

    public BetterQuenya(IEventBus bus) {
        bus.addListener(BetterQuenya::register);
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playBidirectional(
                ChatMarks.TYPE, ChatMarks.CODEC, ChatMarks::receive);
    }
}

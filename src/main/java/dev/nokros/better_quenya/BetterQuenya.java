package dev.nokros.better_quenya;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = BetterQuenya.MOD_ID, dist = Dist.CLIENT)
public final class BetterQuenya {
    public static final String MOD_ID = "better_quenya";
    public static final ResourceLocation TENGWAR = ResourceLocation.fromNamespaceAndPath(MOD_ID, "tengwar");
}

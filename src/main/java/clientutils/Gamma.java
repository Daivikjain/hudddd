package clientutils;

import net.minecraft.client.Minecraft;

public final class Gamma {
    /** True only while the lightmap is being rebuilt, so the Brightness option is never touched elsewhere. */
    public static boolean inLightmap;

    private Gamma() {}

    /** Returns the gamma to use, or NaN when the vanilla value should be kept. */
    public static double override() {
        Config cfg = Config.get();
        return inLightmap && cfg.gammaEnabled ? cfg.gammaLevel : Double.NaN;
    }

    public static boolean isGammaOption(Object option) {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.options != null && option == mc.options.gamma();
    }
}

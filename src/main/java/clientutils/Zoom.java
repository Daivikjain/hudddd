package clientutils;

import net.minecraft.util.Mth;

public final class Zoom {
    private static boolean held;
    private static float target = 1.0F;   // factor the zoom is heading towards
    private static float current = 1.0F;  // factor actually applied this frame
    private static float runtimeFactor;   // user factor, adjustable with the scroll wheel
    private static long lastNanos;

    private Zoom() {}

    public static void setHeld(boolean value) {
        if (value && !held) runtimeFactor = Config.get().zoomFactor;
        held = value;
    }

    public static boolean isHeld() {
        return held;
    }

    /** Called every time the world FOV is computed; advances the smoothing by wall-clock time. */
    public static float factor() {
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0.0F : Math.min((now - lastNanos) / 1.0E9F, 0.1F);
        lastNanos = now;

        target = held ? runtimeFactor : 1.0F;
        if (Config.get().zoomSmooth) {
            current += (target - current) * (1.0F - (float) Math.exp(-dt * 14.0F));
            if (Math.abs(current - target) < 0.001F) current = target;
        } else {
            current = target;
        }
        return current;
    }

    /** Mouse movement multiplier while zoomed. */
    public static double sensitivityScale() {
        if (!Config.get().zoomSlowMouse || current <= 1.0F) return 1.0;
        return 1.0 / current;
    }

    public static boolean onScroll(double amount) {
        if (!held || !Config.get().zoomScroll || amount == 0) return false;
        runtimeFactor = Mth.clamp(runtimeFactor * (float) Math.pow(1.15, amount), 1.1F, Config.ZOOM_MAX * 2);
        return true;
    }
}

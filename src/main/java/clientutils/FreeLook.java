package clientutils;

import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Lets the camera turn independently of the player's body direction. */
public final class FreeLook {
    private static boolean active;
    private static float yaw, pitch;
    private static CameraType previous;

    private FreeLook() {}

    public static boolean isActive() {
        return active;
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }

    public static void tick(Minecraft mc, KeyMapping key) {
        Config cfg = Config.get();
        if (Freecam.isActive()) {
            if (active) stop(mc);
            while (key.consumeClick()) { /* swallow */ }
            return;
        }
        if (cfg.freelookToggle) {
            while (key.consumeClick()) {
                if (active) stop(mc);
                else start(mc);
            }
        } else {
            while (key.consumeClick()) { /* held state is read below */ }
            boolean down = key.isDown() && mc.screen == null;
            if (down && !active) start(mc);
            else if (!down && active) stop(mc);
        }
    }

    private static void start(Minecraft mc) {
        if (mc.player == null) return;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        previous = mc.options.getCameraType();
        if (Config.get().freelookThirdPerson && previous == CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else {
            previous = null;
        }
        active = true;
    }

    private static void stop(Minecraft mc) {
        if (previous != null) mc.options.setCameraType(previous);
        previous = null;
        active = false;
    }

    public static void reset() {
        Minecraft mc = Minecraft.getInstance();
        if (active) stop(mc);
    }

    /** Mouse input while active: turns the camera instead of the player. */
    public static void turn(double yRot, double xRot) {
        yaw += (float) yRot * 0.15F;
        pitch = Mth.clamp(pitch + (float) xRot * 0.15F, -90.0F, 90.0F);
    }
}

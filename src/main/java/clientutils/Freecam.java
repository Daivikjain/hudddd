package clientutils;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Detached camera. Has no settings by design: fixed speed, fixed key (O, hidden from Controls).
 * The real player stays where it is and receives no movement or interaction input meanwhile.
 */
public final class Freecam {
    private static final double SPEED = 0.8;         // blocks per tick
    private static final double SPRINT_MULT = 2.5;
    private static final double ACCEL = 0.4;

    private static boolean active;
    private static Vec3 prev = Vec3.ZERO, pos = Vec3.ZERO, vel = Vec3.ZERO;
    private static float yaw, pitch;
    private static CameraType previousType;

    private Freecam() {}

    public static boolean isActive() {
        return active;
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }

    public static Vec3 position(float partialTick) {
        return prev.add(pos.subtract(prev).scale(partialTick));
    }

    public static void toggle(Minecraft mc) {
        if (active) {
            disable(mc);
        } else if (mc.player != null && mc.screen == null) {
            enable(mc);
        }
        ClientUtils.message(mc, "clientutils.msg.freecam", active);
    }

    private static void enable(Minecraft mc) {
        pos = prev = new Vec3(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());
        vel = Vec3.ZERO;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        previousType = mc.options.getCameraType();
        // Third person render mode keeps the first-person hand from floating in the view.
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        active = true;
    }

    private static void disable(Minecraft mc) {
        if (previousType != null) mc.options.setCameraType(previousType);
        previousType = null;
        active = false;
    }

    public static void reset() {
        if (active) disable(Minecraft.getInstance());
    }

    public static void turn(double yRot, double xRot) {
        yaw += (float) yRot * 0.15F;
        pitch = Mth.clamp(pitch + (float) xRot * 0.15F, -90.0F, 90.0F);
    }

    public static void tick(Minecraft mc) {
        if (!active) return;
        if (mc.player == null) {
            disable(mc);
            return;
        }
        prev = pos;
        if (mc.screen != null) {
            vel = vel.scale(0.5);
            pos = pos.add(vel);
            return;
        }

        Options o = mc.options;
        double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double strafe = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        double vertical = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);

        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad), cos = Math.cos(rad);
        // MC yaw 0 faces +Z; "left" is +X at yaw 0.
        double dx = -sin * forward + cos * strafe;
        double dz = cos * forward + sin * strafe;

        Vec3 wish = new Vec3(dx, vertical, dz);
        if (wish.lengthSqr() > 1.0E-6) wish = wish.normalize();
        double speed = SPEED * (o.keySprint.isDown() ? SPRINT_MULT : 1.0);
        Vec3 target = wish.scale(speed);

        vel = vel.add(target.subtract(vel).scale(ACCEL));
        pos = pos.add(vel);
    }
}

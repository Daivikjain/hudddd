package clientutils.mixin;

import clientutils.Freecam;
import clientutils.FreeLook;
import clientutils.Zoom;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    private boolean clientutils$isLocalPlayer() {
        return (Object) this == Minecraft.getInstance().player;
    }

    /** Redirect mouse look to the freecam / free look camera instead of the player. */
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void clientutils$turn(double yRot, double xRot, CallbackInfo ci) {
        if (!clientutils$isLocalPlayer()) return;
        double s = Zoom.sensitivityScale();
        if (Freecam.isActive()) {
            Freecam.turn(yRot * s, xRot * s);
            ci.cancel();
        } else if (FreeLook.isActive()) {
            FreeLook.turn(yRot * s, xRot * s);
            ci.cancel();
        }
    }

    /** Lower mouse sensitivity while zooming (only on the normal path; the two above scale themselves). */
    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double clientutils$scaleYaw(double value) {
        return clientutils$scale(value);
    }

    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double clientutils$scalePitch(double value) {
        return clientutils$scale(value);
    }

    private double clientutils$scale(double value) {
        if (!clientutils$isLocalPlayer() || Freecam.isActive() || FreeLook.isActive()) return value;
        return value * Zoom.sensitivityScale();
    }
}

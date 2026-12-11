package clientutils.mixin;

import clientutils.Freecam;
import clientutils.FreeLook;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    /** Free look: replace the rotation right after vanilla sets it, before the third-person offset is applied. */
    @Inject(method = "setup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", shift = At.Shift.AFTER))
    private void clientutils$freeLook(Level level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        if (!FreeLook.isActive() || Freecam.isActive() || entity != Minecraft.getInstance().player) return;
        if (mirrored) setRotation(FreeLook.yaw() + 180.0F, -FreeLook.pitch());
        else setRotation(FreeLook.yaw(), FreeLook.pitch());
    }

    /** Freecam: override position and rotation once vanilla is done. */
    @Inject(method = "setup", at = @At("TAIL"))
    private void clientutils$freecam(Level level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        if (!Freecam.isActive()) return;
        Vec3 p = Freecam.position(partialTick);
        setRotation(Freecam.yaw(), Freecam.pitch());
        setPosition(p.x, p.y, p.z);
    }

    /** Makes the local player model render while the camera is detached. */
    @Inject(method = "isDetached", at = @At("HEAD"), cancellable = true)
    private void clientutils$detached(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.isActive()) cir.setReturnValue(true);
    }
}

package clientutils.mixin;

import clientutils.Zoom;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void clientutils$zoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        if (!useFovSetting) return; // leave the held-item FOV alone
        float factor = Zoom.factor();
        if (factor <= 1.0F) return;
        double half = Math.toRadians(cir.getReturnValueF()) / 2.0;
        cir.setReturnValue((float) Math.toDegrees(2.0 * Math.atan(Math.tan(half) / factor)));
    }
}

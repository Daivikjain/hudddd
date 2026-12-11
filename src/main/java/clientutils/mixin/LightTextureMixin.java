package clientutils.mixin;

import clientutils.Gamma;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Inject(method = "updateLightTexture", at = @At("HEAD"))
    private void clientutils$begin(float partialTick, CallbackInfo ci) {
        Gamma.inLightmap = true;
    }

    @Inject(method = "updateLightTexture", at = @At("RETURN"))
    private void clientutils$end(float partialTick, CallbackInfo ci) {
        Gamma.inLightmap = false;
    }
}

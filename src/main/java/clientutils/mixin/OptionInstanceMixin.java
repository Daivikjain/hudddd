package clientutils.mixin;

import clientutils.Gamma;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OptionInstance.class)
public abstract class OptionInstanceMixin<T> {
    /** While the lightmap is rebuilt, report our gamma instead of the (0..1) Brightness option. Nothing is saved. */
    @SuppressWarnings("unchecked")
    @Inject(method = "get", at = @At("RETURN"), cancellable = true)
    private void clientutils$gamma(CallbackInfoReturnable<T> cir) {
        if (!Gamma.inLightmap) return;
        double g = Gamma.override();
        if (!Double.isNaN(g) && Gamma.isGammaOption(this)) cir.setReturnValue((T) (Object) Double.valueOf(g));
    }
}

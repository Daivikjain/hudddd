package clientutils.mixin;

import clientutils.Zoom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    /** Scroll wheel adjusts zoom while the zoom key is held. */
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void clientutils$scroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (Minecraft.getInstance().screen == null && Zoom.onScroll(yOffset)) ci.cancel();
    }
}

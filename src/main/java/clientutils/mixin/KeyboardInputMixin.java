package clientutils.mixin;

import clientutils.Freecam;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
    /** The player gets no movement input while the freecam is active. */
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private boolean clientutils$noMovement(KeyMapping key) {
        return !Freecam.isActive() && key.isDown();
    }
}

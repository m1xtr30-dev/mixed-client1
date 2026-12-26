package mixed.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import mixed.Mixed;
import mixed.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void mixed$zoom(Camera camera, float partialTick, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (Mixed.zoomKey != null && Mixed.zoomKey.isDown()) {
            cir.setReturnValue(cir.getReturnValueF() / Settings.ZOOM.value);
        }
    }
}

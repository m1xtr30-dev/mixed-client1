package mixed.mixin;

import mixed.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void mixed$turnCamera(double yaw, double pitch, CallbackInfo ci) {
        if (Freecam.active && (Object) this == Minecraft.getInstance().player) {
            Freecam.yaw += (float) yaw * 0.15F;
            Freecam.pitch = Math.max(-90F, Math.min(90F, Freecam.pitch + (float) pitch * 0.15F));
            ci.cancel();
        }
    }
}

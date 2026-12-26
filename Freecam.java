package mixed;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Moves only the camera. Your character stays where it is. */
public final class Freecam {
    public static boolean active;
    public static Vec3 pos = Vec3.ZERO;
    public static Vec3 lastPos = Vec3.ZERO;
    public static float yaw;
    public static float pitch;
    private static LocalPlayer owner;

    public static void tick(Minecraft mc) {
        if (owner != null && owner != mc.player) {
            // respawned or changed world
            Module.FREECAM.on = false;
            stop(mc);
        }
        if (Module.FREECAM.on && !active) start(mc);
        else if (!Module.FREECAM.on && active) stop(mc);
        if (!active) return;

        lastPos = pos;
        if (mc.screen != null) return;
        double forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double left = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double up = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double rad = Math.toRadians(yaw);
        double speed = Settings.FREECAM_SPEED.value * 0.4;
        pos = pos.add((-Math.sin(rad) * forward + Math.cos(rad) * left) * speed,
                up * speed,
                (Math.cos(rad) * forward + Math.sin(rad) * left) * speed);
    }

    private static void start(Minecraft mc) {
        active = true;
        owner = mc.player;
        pos = lastPos = mc.player.getEyePosition();
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        mc.player.input = new ClientInput();
        mc.smartCull = false;
    }

    private static void stop(Minecraft mc) {
        active = false;
        owner = null;
        if (mc.player != null) mc.player.input = new KeyboardInput(mc.options);
        mc.smartCull = true;
    }
}

package mixed;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Esp {
    private static final int MAX_BOXES = 1500;

    public static void draw(Minecraft mc, Scanner scanner) {
        if (Module.PLAYER_ESP.on || Module.TRACERS.on) {
            Vec3 start = mc.player.getEyePosition().add(mc.player.getViewVector(1.0F));
            for (Player other : mc.level.players()) {
                if (other == mc.player) continue;
                if (Module.PLAYER_ESP.on) box(other.getBoundingBox(), 0xFFFF3333);
                if (Module.TRACERS.on) {
                    Gizmos.line(start, other.getBoundingBox().getCenter(), 0xFFFF3333).setAlwaysOnTop();
                }
            }
        }

        int blocks = 0;
        int storage = 0;
        for (Scanner.Result r : scanner.results.values()) {
            if (Module.BLOCK_ESP.on) {
                for (BlockPos p : r.blocks()) {
                    if (blocks++ < MAX_BOXES) box(new AABB(p), 0xFF33FFFF);
                }
            }
            if (Module.STORAGE_ESP.on) {
                for (BlockPos p : r.storage()) {
                    if (storage++ < MAX_BOXES) box(new AABB(p), 0xFFFFAA00);
                }
            }
            if (Module.SUS_CHUNKS.on && r.suspicious()) {
                double y = mc.player.getY() - 1;
                box(new AABB(r.pos().getMinBlockX(), y, r.pos().getMinBlockZ(),
                        r.pos().getMinBlockX() + 16, y + 0.1, r.pos().getMinBlockZ() + 16), 0xFFFF00FF);
            }
        }
    }

    private static void box(AABB area, int color) {
        Gizmos.cuboid(area, GizmoStyle.stroke(color)).setAlwaysOnTop();
    }
}

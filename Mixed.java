package mixed;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class Mixed implements ClientModInitializer {
    public static KeyMapping menuKey;
    public static KeyMapping zoomKey;
    private KeyMapping freecamKey;

    private final Scanner scanner = new Scanner();
    private boolean wasBright;
    private boolean wasFlying;

    @Override
    public void onInitializeClient() {
        menuKey = key("key.mixed.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = key("key.mixed.zoom", GLFW.GLFW_KEY_C);
        freecamKey = key("key.mixed.freecam", GLFW.GLFW_KEY_V);
        Settings.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("mixed", "hud"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (Settings.SHOW_LIST.value == 0) return;
            int y = 4;
            for (Module m : Module.values()) {
                if (!m.on) continue;
                graphics.drawString(mc.font, m.label, 4, y, 0xFF55FFFF);
                y += 10;
            }
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }

    private void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            scanner.clear();
            return;
        }
        while (menuKey.consumeClick()) mc.setScreen(new MenuScreen());
        while (freecamKey.consumeClick()) Module.FREECAM.on = !Module.FREECAM.on;
        Freecam.tick(mc);

        if (Module.FULLBRIGHT.on) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
            wasBright = true;
        } else if (wasBright) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            wasBright = false;
        }

        if (Module.FLY.on) {
            mc.player.getAbilities().mayfly = true;
            wasFlying = true;
        } else if (wasFlying) {
            if (!mc.player.isCreative() && !mc.player.isSpectator()) {
                mc.player.getAbilities().mayfly = false;
                mc.player.getAbilities().flying = false;
            }
            wasFlying = false;
        }

        if (Module.SPRINT.on && !Freecam.active && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
            mc.player.setSprinting(true);
        }

        scanner.tick(mc);
        Esp.draw(mc, scanner);
    }
}

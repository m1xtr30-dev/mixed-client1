package mixed;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("Mixed Client")); }

    @Override
    protected void init() {
        int y = height / 2 - Module.values().length * 11;
        for (Module m : Module.values()) {
            addRenderableWidget(Button.builder(text(m), button -> {
                m.on = !m.on;
                button.setMessage(text(m));
            }).bounds(width / 2 - 80, y, 160, 20).build());
            y += 22;
        }
    }

    private static Component text(Module m) {
        return Component.literal(m.label + ": " + (m.on ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

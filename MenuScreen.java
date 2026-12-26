package mixed;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private boolean settingsTab;

    public MenuScreen() { super(Component.literal("Mixed Client")); }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal(settingsTab ? "Mods" : "[ Mods ]"), b -> show(false))
                .bounds(width / 2 - 102, 10, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(settingsTab ? "[ Settings ]" : "Settings"), b -> show(true))
                .bounds(width / 2 + 2, 10, 100, 20).build());

        int i = 0;
        if (settingsTab) {
            for (Settings s : Settings.values()) {
                add(i++, Button.builder(Component.literal(s.text()), b -> {
                    s.next();
                    b.setMessage(Component.literal(s.text()));
                }));
            }
            add(i, Button.builder(Component.literal("Reload Block List"), b -> {
                Config.reload();
                b.setMessage(Component.literal("Block List Reloaded"));
            }));
        } else {
            for (Module m : Module.values()) {
                add(i++, Button.builder(text(m), b -> {
                    m.on = !m.on;
                    b.setMessage(text(m));
                }));
            }
        }
    }

    // two columns so it fits small windows
    private void add(int i, Button.Builder builder) {
        int x = width / 2 + (i % 2 == 0 ? -162 : 2);
        addRenderableWidget(builder.bounds(x, 40 + (i / 2) * 22, 160, 20).build());
    }

    private void show(boolean settings) {
        settingsTab = settings;
        rebuildWidgets();
    }

    private static Component text(Module m) {
        return Component.literal(m.label + ": " + (m.on ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

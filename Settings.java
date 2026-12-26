package mixed;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Saved to config/mixed-settings.properties. */
public enum Settings {
    ZOOM("Zoom", "x", 4, 2, 4, 6, 8),
    FREECAM_SPEED("Freecam Speed", "", 2, 1, 2, 3, 5),
    SCAN_RADIUS("Scan Radius", " chunks", 8, 4, 6, 8, 12),
    SUS_STORAGE("Sus Chunk Storage", " blocks", 12, 6, 12, 20, 30),
    SHOW_LIST("On-screen List (1=on)", "", 1, 0, 1);

    public final String label;
    private final String unit;
    private final int[] choices;
    public int value;

    Settings(String label, String unit, int value, int... choices) {
        this.label = label;
        this.unit = unit;
        this.value = value;
        this.choices = choices;
    }

    public String text() { return label + ": " + value + unit; }

    public void next() {
        int i = 0;
        while (i < choices.length && choices[i] != value) i++;
        value = choices[(i + 1) % choices.length];
        save();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mixed-settings.properties");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file())) {
            p.load(in);
            for (Settings s : values()) {
                s.value = Integer.parseInt(p.getProperty(s.name(), String.valueOf(s.value)).trim());
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[mixed] could not load settings: " + e);
        }
    }

    private static void save() {
        Properties p = new Properties();
        for (Settings s : values()) p.setProperty(s.name(), String.valueOf(s.value));
        try (Writer out = Files.newBufferedWriter(file())) {
            p.store(out, "Mixed Client");
        } catch (IOException e) {
            System.err.println("[mixed] could not save settings: " + e);
        }
    }
}

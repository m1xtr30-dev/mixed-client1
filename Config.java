package mixed;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/** Block ESP list: config/mixed-blocks.txt, one block id per line. */
public final class Config {
    private static Set<Block> blocks;

    public static void reload() { blocks = null; }

    public static Set<Block> blocks() {
        if (blocks != null) return blocks;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("mixed-blocks.txt");
        List<String> ids = List.of("minecraft:diamond_ore", "minecraft:deepslate_diamond_ore",
                "minecraft:ancient_debris", "minecraft:spawner");
        try {
            if (Files.exists(file)) ids = Files.readAllLines(file);
            else Files.write(file, ids);
        } catch (IOException e) {
            System.err.println("[mixed] could not use " + file + ": " + e);
        }
        blocks = new HashSet<>();
        for (String line : ids) {
            Identifier id = Identifier.tryParse(line.trim());
            if (id != null && !line.isBlank()) BuiltInRegistries.BLOCK.getOptional(id).ifPresent(blocks::add);
        }
        return blocks;
    }
}

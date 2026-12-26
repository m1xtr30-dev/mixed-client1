package mixed;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Scans a few loaded chunks per tick so the game does not freeze. */
public class Scanner {
    private static final int CHUNKS_PER_TICK = 3;

    public record Result(ChunkPos pos, List<BlockPos> blocks, List<BlockPos> storage, boolean suspicious) {}

    public final Map<Long, Result> results = new HashMap<>();
    private final ArrayDeque<ChunkPos> queue = new ArrayDeque<>();
    private ClientLevel level;

    public void clear() {
        results.clear();
        queue.clear();
        level = null;
    }

    public void tick(Minecraft mc) {
        if (level != mc.level) {
            clear();
            level = mc.level;
        }
        if (!Module.BLOCK_ESP.on && !Module.STORAGE_ESP.on && !Module.SUS_CHUNKS.on) return;

        if (queue.isEmpty()) {
            int radius = Settings.SCAN_RADIUS.value;
            ChunkPos here = mc.player.chunkPosition();
            results.values().removeIf(r -> Math.abs(r.pos().x - here.x) > radius
                    || Math.abs(r.pos().z - here.z) > radius);
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) queue.add(new ChunkPos(here.x + x, here.z + z));
            }
        }

        for (int i = 0; i < CHUNKS_PER_TICK && !queue.isEmpty(); i++) {
            ChunkPos pos = queue.poll();
            ChunkAccess chunk = level.getChunkSource().getChunk(pos.x, pos.z, ChunkStatus.FULL, false);
            if (chunk instanceof LevelChunk loaded) results.put(pos.toLong(), scan(loaded));
            else results.remove(pos.toLong());
        }
    }

    private Result scan(LevelChunk chunk) {
        List<BlockPos> found = new ArrayList<>();
        List<BlockPos> storage = new ArrayList<>();
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity
                    || be instanceof ShulkerBoxBlockEntity || be instanceof EnderChestBlockEntity
                    || be instanceof HopperBlockEntity || be instanceof AbstractFurnaceBlockEntity
                    || be instanceof DispenserBlockEntity) {
                storage.add(be.getBlockPos());
            }
        }

        Set<Block> wanted = Config.blocks();
        int rotatedDeepslate = 0;
        int amethyst = 0;
        LevelChunkSection[] sections = chunk.getSections();
        for (int s = 0; s < sections.length; s++) {
            LevelChunkSection section = sections[s];
            if (section.hasOnlyAir() || !section.maybeHas(state -> wanted.contains(state.getBlock())
                    || state.is(Blocks.DEEPSLATE) || state.is(Blocks.AMETHYST_CLUSTER))) continue;
            int baseY = SectionPos.sectionToBlockCoord(level.getSectionYFromSectionIndex(s));
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (wanted.contains(state.getBlock()) && found.size() < 256) {
                            found.add(new BlockPos(chunk.getPos().getMinBlockX() + x, baseY + y,
                                    chunk.getPos().getMinBlockZ() + z));
                        }
                        if (state.is(Blocks.DEEPSLATE)
                                && state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) rotatedDeepslate++;
                        if (state.is(Blocks.AMETHYST_CLUSTER)) amethyst++;
                    }
                }
            }
        }
        // Guesswork: sideways deepslate is normally player-placed; lots of storage
        // or grown amethyst can mean someone has been around.
        boolean suspicious = rotatedDeepslate > 0 || storage.size() >= Settings.SUS_STORAGE.value || amethyst >= 60;
        return new Result(chunk.getPos(), found, storage, suspicious);
    }
}

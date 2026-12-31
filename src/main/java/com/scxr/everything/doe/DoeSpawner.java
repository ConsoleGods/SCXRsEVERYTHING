package com.scxr.everything.doe;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModEntities;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Puts one Doe in every village the first time somebody comes near it. Working from the village itself instead of
 * from chunk generation means villages that were explored before this update get theirs too, and it works for every
 * village in the #minecraft:village tag, modded ones included.
 */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public final class DoeSpawner {
    private static final int CHUNKS = 4;

    private DoeSpawner() {}

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || (player.tickCount + player.getId()) % 40 != 0) return;
        ServerLevel level = player.serverLevel();
        if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) return;
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        ChunkPos here = player.chunkPosition();
        Visited visited = null;
        for (int dx = -CHUNKS; dx <= CHUNKS; dx++) {
            for (int dz = -CHUNKS; dz <= CHUNKS; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(here.x + dx, here.z + dz);
                if (chunk == null) continue;
                for (Map.Entry<Structure, LongSet> ref : chunk.getAllReferences().entrySet()) {
                    if (ref.getValue().isEmpty()) continue;
                    Holder<Structure> holder = registry.wrapAsHolder(ref.getKey());
                    if (!holder.is(StructureTags.VILLAGE)) continue;
                    if (visited == null) visited = Visited.get(level);
                    for (long start : ref.getValue()) if (!visited.villages.contains(start)) tryVillage(level, ref.getKey(), start, visited);
                }
            }
        }
    }

    private static void tryVillage(ServerLevel level, Structure structure, long key, Visited visited) {
        ChunkPos at = new ChunkPos(key);
        LevelChunk chunk = level.getChunkSource().getChunkNow(at.x, at.z);
        if (chunk == null) return;                              // the middle of the village isn't loaded yet
        StructureStart start = chunk.getStartForStructure(structure);
        if (start == null || !start.isValid() || start.getPieces().isEmpty()) return;
        BoundingBox square = start.getPieces().get(0).getBoundingBox();     // the first piece is the village square
        BlockPos spot = findSpot(level, square);
        if (spot == null) return;
        DoeEntity doe = ModEntities.DOE.get().create(level);
        if (doe == null) return;
        doe.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        doe.settle(spot);
        doe.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.STRUCTURE, null, null);
        if (level.addFreshEntity(doe)) {
            visited.villages.add(key);
            visited.setDirty();
        }
    }

    /** Dry, open ground on or near the village square. */
    private static BlockPos findSpot(ServerLevel level, BoundingBox square) {
        BlockPos middle = square.getCenter();
        for (int i = 0; i < 80; i++) {
            int reach = 3 + i / 4;
            int x = middle.getX() + level.random.nextInt(reach * 2 + 1) - reach, z = middle.getZ() + level.random.nextInt(reach * 2 + 1) - reach;
            if (!level.isPositionEntityTicking(new BlockPos(x, middle.getY(), z))) continue;
            BlockPos p = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            BlockState ground = level.getBlockState(p.below());
            if (Math.abs(p.getY() - square.minY()) > 8 || !ground.isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP) || !ground.getFluidState().isEmpty()) continue;
            if (level.noCollision(ModEntities.DOE.get().getAABB(p.getX() + 0.5, p.getY(), p.getZ() + 0.5)) && level.getFluidState(p).isEmpty()) return p;
        }
        return null;
    }

    /** Villages (by the chunk they start in) that already got their Doe. Saved per dimension. */
    public static class Visited extends SavedData {
        private final LongOpenHashSet villages = new LongOpenHashSet();

        static Visited get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(Visited::load, Visited::new, "scxrs_everything_doe"); }

        static Visited load(CompoundTag tag) {
            Visited v = new Visited();
            for (long l : tag.getLongArray("Villages")) v.villages.add(l);
            return v;
        }

        @Override
        public @NotNull CompoundTag save(CompoundTag tag) {
            tag.putLongArray("Villages", this.villages.toLongArray());
            return tag;
        }
    }
}

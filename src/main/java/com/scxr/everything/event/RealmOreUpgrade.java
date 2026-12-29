package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModBlocks;
import com.scxr.everything.registry.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

/** Realm chunks made before 1.3.1 still hold grey vanilla ores. Swaps them for the matching version when they load. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class RealmOreUpgrade {
    private static Map<Block, Block> inStone;
    private static Map<Block, Block> inDeepslate;

    private static void init() {
        inStone = new HashMap<>();
        inStone.put(Blocks.COAL_ORE, ModBlocks.SCXR_COAL_ORE.get());
        inStone.put(Blocks.IRON_ORE, ModBlocks.SCXR_IRON_ORE.get());
        inStone.put(Blocks.COPPER_ORE, ModBlocks.SCXR_COPPER_ORE.get());
        inStone.put(Blocks.GOLD_ORE, ModBlocks.SCXR_GOLD_ORE.get());
        inStone.put(Blocks.REDSTONE_ORE, ModBlocks.SCXR_REDSTONE_ORE.get());
        inStone.put(Blocks.LAPIS_ORE, ModBlocks.SCXR_LAPIS_ORE.get());
        inStone.put(Blocks.DIAMOND_ORE, ModBlocks.SCXR_DIAMOND_ORE.get());
        inDeepslate = new HashMap<>();
        inDeepslate.put(ModBlocks.SHOCKITE_ORE.get(), ModBlocks.DEEPSLATE_SHOCKITE_ORE.get());
        inDeepslate.put(ModBlocks.SCXRITY_OREITY.get(), ModBlocks.DEEPSLATE_SCXRITY_OREITY.get());
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != ModDimensions.SCXR_REALM
                || !(event.getChunk() instanceof LevelChunk chunk)) return;
        if (inStone == null) init();
        boolean changed = false;
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            int baseY = chunk.getSectionYFromSectionIndex(i) << 4;
            boolean low = baseY < 16;       // deepslate ends at y 8
            if (section.hasOnlyAir() || !section.maybeHas(s -> inStone.containsKey(s.getBlock()) || (low && inDeepslate.containsKey(s.getBlock())))) continue;
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                Block block = section.getBlockState(x, y, z).getBlock();
                Block to = inStone.get(block);
                if (to == null && low && inDeepslate.containsKey(block) && touchesDeepslate(chunk, x, baseY + y, z)) to = inDeepslate.get(block);
                if (to == null) continue;
                section.setBlockState(x, y, z, to.defaultBlockState(), false);
                changed = true;
            }
        }
        if (changed) chunk.setUnsaved(true);
    }

    private static boolean touchesDeepslate(LevelChunk chunk, int x, int y, int z) {
        int deepslate = 0, stone = 0;
        for (Direction d : Direction.values()) {
            int nx = x + d.getStepX(), nz = z + d.getStepZ();
            if (nx < 0 || nx > 15 || nz < 0 || nz > 15) continue;
            BlockState s = chunk.getBlockState(new BlockPos(chunk.getPos().getMinBlockX() + nx, y + d.getStepY(), chunk.getPos().getMinBlockZ() + nz));
            if (s.is(Blocks.DEEPSLATE)) deepslate++;
            else if (s.is(ModBlocks.SCXR_STONE.get())) stone++;
        }
        return deepslate > stone || (deepslate == stone && y < 0);
    }
}

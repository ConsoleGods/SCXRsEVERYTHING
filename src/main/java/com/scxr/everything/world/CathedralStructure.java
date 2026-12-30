package com.scxr.everything.world;

import com.mojang.serialization.Codec;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Arrays;
import java.util.Optional;

/**
 * The giant Scxr Cathedral. It is far bigger than a jigsaw piece should be, so it is stored as 32x32 tiles, and it
 * only starts where the ground is reasonably even. The foundation is carried down to solid ground.
 */
public class CathedralStructure extends Structure {
    public static final Codec<CathedralStructure> CODEC = simpleCodec(CathedralStructure::new);
    private static final int WIDTH = 89, LENGTH = 113, TILE = 32, FLOOR = 2;
    private static final int MAX_SLOPE = 34;

    public CathedralStructure(StructureSettings settings) { super(settings); }

    @Override public StructureType<?> type() { return ModStructures.CATHEDRAL.get(); }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        Rotation rotation = Rotation.getRandom(ctx.random());
        ChunkPos chunk = ctx.chunkPos();
        // the model's own corner, chosen so the middle of the cathedral is in the start chunk
        BlockPos middle = StructureTemplate.transform(new BlockPos(WIDTH / 2, 0, LENGTH / 2), Mirror.NONE, rotation, BlockPos.ZERO);
        int x0 = chunk.getMiddleBlockX() - middle.getX(), z0 = chunk.getMiddleBlockZ() - middle.getZ();
        int[] heights = new int[25];
        for (int i = 0; i < 25; i++) {
            BlockPos p = StructureTemplate.transform(new BlockPos((i % 5) * (WIDTH - 1) / 4, 0, (i / 5) * (LENGTH - 1) / 4), Mirror.NONE, rotation, BlockPos.ZERO);
            heights[i] = ctx.chunkGenerator().getFirstOccupiedHeight(x0 + p.getX(), z0 + p.getZ(), Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
        }
        Arrays.sort(heights);
        // ignore the two most extreme corners on each side
        if (heights[22] - heights[2] > MAX_SLOPE || heights[2] < 1 || heights[15] > 200) return Optional.empty();
        BlockPos origin = new BlockPos(x0, heights[15] - FLOOR + 1, z0);
        return Optional.of(new GenerationStub(new BlockPos(chunk.getMiddleBlockX(), origin.getY() + FLOOR, chunk.getMiddleBlockZ()), builder -> addTiles(ctx.structureTemplateManager(), origin, rotation, builder)));
    }

    private static void addTiles(StructureTemplateManager templates, BlockPos origin, Rotation rotation, StructurePiecesBuilder builder) {
        for (int tz = 0; tz * TILE < LENGTH; tz++) {
            for (int tx = 0; tx * TILE < WIDTH; tx++) {
                BlockPos at = origin.offset(StructureTemplate.transform(new BlockPos(tx * TILE, 0, tz * TILE), Mirror.NONE, rotation, BlockPos.ZERO));
                builder.addPiece(new Piece(templates, new ResourceLocation(ScxrsEverything.MODID, "cathedral/" + tx + "_" + tz), at, rotation));
            }
        }
    }

    public static class Piece extends TemplateStructurePiece {
        private static final BlockState FOUNDATION = Blocks.DEEPSLATE_BRICKS.defaultBlockState();

        public Piece(StructureTemplateManager templates, ResourceLocation id, BlockPos pos, Rotation rotation) {
            super(ModStructures.CATHEDRAL_PIECE.get(), 0, templates, id, id.toString(), settings(rotation), pos);
        }

        public Piece(StructurePieceSerializationContext ctx, CompoundTag tag) {
            super(ModStructures.CATHEDRAL_PIECE.get(), tag, ctx.structureTemplateManager(), id -> settings(Rotation.valueOf(tag.getString("Rot"))));
        }

        private static StructurePlaceSettings settings(Rotation rotation) {
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).setRotationPivot(BlockPos.ZERO).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
            super.addAdditionalSaveData(ctx, tag);
            tag.putString("Rot", this.placeSettings.getRotation().name());
        }

        @Override protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {}

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
            super.postProcess(level, manager, generator, random, box, chunk, pivot);
            // carry every foundation block down until it stands on something solid
            BoundingBox own = this.getBoundingBox();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int x = Math.max(own.minX(), box.minX()); x <= Math.min(own.maxX(), box.maxX()); x++) {
                for (int z = Math.max(own.minZ(), box.minZ()); z <= Math.min(own.maxZ(), box.maxZ()); z++) {
                    if (!level.getBlockState(p.set(x, own.minY(), z)).is(Blocks.COBBLED_DEEPSLATE)) continue;
                    for (int y = own.minY() - 1; y > level.getMinBuildHeight() + 1 && y > own.minY() - 90; y--) {
                        BlockState s = level.getBlockState(p.set(x, y, z));
                        if (!s.isAir() && s.getFluidState().isEmpty() && s.isSolidRender((LevelAccessor) level, p)) break;
                        level.setBlock(p, (x + y * 3 + z) % 5 == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : FOUNDATION, 2);
                    }
                }
            }
        }
    }
}

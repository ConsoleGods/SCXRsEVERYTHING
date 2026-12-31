package com.scxr.everything.world;

import com.mojang.serialization.Codec;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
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
    private static final int WIDTH = 89, LENGTH = 121, TILE = 32, FLOOR = 2;
    /** Hills and dips bigger than this across the whole site mean no cathedral there. */
    private static final int MAX_SLOPE = 10;

    public CathedralStructure(StructureSettings settings) { super(settings); }

    @Override public StructureType<?> type() { return ModStructures.CATHEDRAL.get(); }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        Rotation rotation = Rotation.getRandom(ctx.random());
        ChunkPos chunk = ctx.chunkPos();
        // the model's own corner, chosen so the middle of the cathedral is in the start chunk
        BlockPos middle = StructureTemplate.transform(new BlockPos(WIDTH / 2, 0, 56), Mirror.NONE, rotation, BlockPos.ZERO);
        int x0 = chunk.getMiddleBlockX() - middle.getX(), z0 = chunk.getMiddleBlockZ() - middle.getZ();
        int[] heights = new int[25];
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int i = 0; i < 25; i++) {
            heights[i] = this.groundAt(ctx, x0, z0, rotation, (i % 5) * (WIDTH - 1) / 4, (i / 5) * (LENGTH - 1) / 4);
            low = Math.min(low, heights[i]);
            high = Math.max(high, heights[i]);
            if (high - low > MAX_SLOPE || low < 1 || high > 200) return Optional.empty();
        }
        Arrays.sort(heights);
        int ground = heights[16];
        // the ground right in front of the gate has to meet the steps
        for (int x : new int[]{34, 44, 54}) {
            int h = this.groundAt(ctx, x0, z0, rotation, x, LENGTH + 2);
            if (h > ground + 1 || h < ground - 3) return Optional.empty();
        }
        BlockPos origin = new BlockPos(x0, ground - FLOOR + 1, z0);
        return Optional.of(new GenerationStub(new BlockPos(chunk.getMiddleBlockX(), origin.getY() + FLOOR, chunk.getMiddleBlockZ()), builder -> addTiles(ctx.structureTemplateManager(), origin, rotation, builder)));
    }

    private int groundAt(GenerationContext ctx, int x0, int z0, Rotation rotation, int x, int z) {
        BlockPos p = StructureTemplate.transform(new BlockPos(x, 0, z), Mirror.NONE, rotation, BlockPos.ZERO);
        return ctx.chunkGenerator().getFirstOccupiedHeight(x0 + p.getX(), z0 + p.getZ(), Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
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
            BoundingBox own = this.getBoundingBox();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            levelGround(level, own, box, p);
            super.postProcess(level, manager, generator, random, box, chunk, pivot);
            // a banner whose wall is in a chunk that isn't built yet gets dropped, so hang it again
            for (StructureTemplate.StructureBlockInfo info : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.RED_WALL_BANNER)) {
                if (!box.isInside(info.pos()) || !level.getBlockState(info.pos()).isAir()) continue;
                level.setBlock(info.pos(), info.state(), 18);
                BlockEntity banner = level.getBlockEntity(info.pos());
                if (banner != null && info.nbt() != null) banner.load(info.nbt());
            }
            // carry every foundation block down until it stands on something solid
            for (int x = Math.max(own.minX(), box.minX()); x <= Math.min(own.maxX(), box.maxX()); x++) {
                for (int z = Math.max(own.minZ(), box.minZ()); z <= Math.min(own.maxZ(), box.maxZ()); z++) {
                    if (!level.getBlockState(p.set(x, own.minY(), z)).is(Blocks.COBBLED_DEEPSLATE)) continue;
                    for (int y = own.minY() - 1; y > level.getMinBuildHeight() + 1 && y > own.minY() - 90; y--) {
                        BlockState s = level.getBlockState(p.set(x, y, z));
                        if (!s.isAir() && s.getFluidState().isEmpty() && s.isSolidRender(level, p)) break;
                        level.setBlock(p, (x + y * 3 + z) % 5 == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : FOUNDATION, 2);
                    }
                }
            }
        }

        /** Shaves off ground that is higher than the doorstep, so no window or door ends up buried. */
        private static void levelGround(WorldGenLevel level, BoundingBox own, BoundingBox box, BlockPos.MutableBlockPos p) {
            int ground = own.minY() + FLOOR - 1;
            for (int x = Math.max(own.minX(), box.minX()); x <= Math.min(own.maxX(), box.maxX()); x++) {
                for (int z = Math.max(own.minZ(), box.minZ()); z <= Math.min(own.maxZ(), box.maxZ()); z++) {
                    int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                    if (top <= ground) continue;
                    BlockState surface = level.getBlockState(p.set(x, top, z));
                    for (int y = top; y > ground; y--) level.setBlock(p.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                    if (surface.isSolidRender(level, p.set(x, ground, z))) level.setBlock(p, surface, 2);
                }
            }
        }
    }
}

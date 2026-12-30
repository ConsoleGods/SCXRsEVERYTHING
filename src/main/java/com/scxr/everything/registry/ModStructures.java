package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.world.CathedralStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModStructures {
    public static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, ScxrsEverything.MODID);
    public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, ScxrsEverything.MODID);

    public static final RegistryObject<StructureType<CathedralStructure>> CATHEDRAL = TYPES.register("cathedral", () -> () -> CathedralStructure.CODEC);
    public static final RegistryObject<StructurePieceType> CATHEDRAL_PIECE = PIECES.register("cathedral_tile", () -> CathedralStructure.Piece::new);
}

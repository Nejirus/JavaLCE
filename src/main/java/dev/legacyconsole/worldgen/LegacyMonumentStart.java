package dev.legacyconsole.worldgen;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonument;

/** A separate save ID preserves the room order of monuments created by older releases. */
public final class LegacyMonumentStart extends StructureOceanMonument.StartMonument {
  public LegacyMonumentStart() {}

  LegacyMonumentStart(World world, Random random, int x, int z) {
    super(world, random, x, z);
  }

  @Override
  public void generateStructure(World world, Random random, StructureBoundingBox clip) {
    // 1.11.2 rebuilds the room graph on the first population call after reading the start.
    LegacyStructureHooks.withMonumentRandom(random, () -> {
      super.generateStructure(world, random, clip);
      return null;
    });
  }
}

package dev.legacyconsole.worldgen;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;

/** A distinct saved start keeps the original igloo layout in existing Java-backed starts. */
public final class LegacyIglooStart extends MapGenScatteredFeature.Start {
  public LegacyIglooStart() {}

  LegacyIglooStart(World world, Random random, int x, int z) {
    super(world, random, x, z);
    // The common PS4 constructor first chooses the horizontal facing, as the native piece does.
    EnumFacing facing = components.get(0).getCoordBaseMode();
    components.clear();
    components.add(new LegacyIgloo(random, facing, x * 16, z * 16));
    updateBoundingBox();
  }
}

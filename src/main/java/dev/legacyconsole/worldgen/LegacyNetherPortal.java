package dev.legacyconsole.worldgen;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
public final class LegacyNetherPortal {
 private LegacyNetherPortal(){}
 public static double scale(DimensionType from,DimensionType to,ChunkGenerator fromGenerator,ChunkGenerator toGenerator){
  double a=fromGenerator instanceof LegacyNetherChunkGenerator nether?nether.size().netherScale:from.coordinateScale();
  double b=toGenerator instanceof LegacyNetherChunkGenerator nether?nether.size().netherScale:to.coordinateScale();
  return a/b;
 }
}

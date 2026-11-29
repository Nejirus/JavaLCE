package dev.legacyconsole.worldgen;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.*;

/** Native 1.11 structure-piece adapter with PS4's finite write boundary. */
final class LegacyStructurePopulation {
  private static final Method INIT =
      method("initializeStructureData", "func_143027_a", World.class);
  private static final Method SAVE =
      method("setStructureStart", "func_143026_a", int.class, int.class, StructureStart.class);
  private static final Field STARTS = startsField();

  private static Method method(String mcp, String srg, Class<?>... parameters) {
    for (String name : new String[] {mcp, srg})
      try {
        Method value = MapGenStructure.class.getDeclaredMethod(name, parameters);
        value.setAccessible(true);
        return value;
      } catch (NoSuchMethodException ignored) {
      }
    throw new IllegalStateException("Missing native structure method: " + mcp);
  }

  private static Field startsField() {
    for (String name : new String[] {"structureMap", "field_75053_d"})
      try {
        Field value = MapGenStructure.class.getDeclaredField(name);
        value.setAccessible(true);
        return value;
      } catch (NoSuchFieldException ignored) {
      }
    throw new IllegalStateException("Missing native structure map");
  }

  static StructureBoundingBox clip(Ps4WorldSize size, int cx, int cz) {
    int x = cx * 16 + 8, z = cz * 16 + 8, min = size.minBlock(), max = size.maxBlockExclusive() - 1;
    return new StructureBoundingBox(
        Math.max(x, min), 0, Math.max(z, min), Math.min(x + 15, max), 255, Math.min(z + 15, max));
  }

  static boolean place(
      MapGenStructure generator, World world, Random random, int cx, int cz, Ps4WorldSize size) {
    StructureBoundingBox box = clip(size, cx, cz);
    if (box.minX > box.maxX || box.minZ > box.maxZ) return false;
    synchronized (generator) {
      try {
        INIT.invoke(generator, world);
        boolean placed = false;
        ChunkPos chunk = new ChunkPos(cx, cz);
        Map<?, ?> starts = (Map<?, ?>) STARTS.get(generator);
        for (Object value : starts.values()) {
          StructureStart start = (StructureStart) value;
          if (start.isSizeableStructure()
              && start.isValidForPostProcess(chunk)
              && start.getBoundingBox().intersectsWith(box)) {
            start.generateStructure(world, random, box);
            start.notifyPostProcessAt(chunk);
            SAVE.invoke(generator, start.getChunkPosX(), start.getChunkPosZ(), start);
            placed = true;
          }
        }
        return placed;
      } catch (ReflectiveOperationException error) {
        throw new IllegalStateException("Cannot populate a finite Legacy structure", error);
      }
    }
  }
}

package dev.legacyconsole.worldgen;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.*;

/** NetherBridgeFeature::isFeatureChunk (0x426440) and PS4-specific piece construction. */
public final class LegacyNetherBridge extends MapGenNetherBridge {
  private final Ps4WorldSize size;
  private boolean initialized;
  private int forcedX, forcedZ;

  public LegacyNetherBridge(Ps4WorldSize size) {this.size = size;}

  @Override protected boolean canSpawnStructureAtCoords(int x, int z) {
    if (!initialized) {
      rand.setSeed(world.getSeed());rand.nextInt();int selected = rand.nextInt(49);
      forcedX = selected % 7;forcedZ = selected / 7;initialized = true;
    }
    if (x == forcedX && z == forcedZ) return true;
    if (size.netherChunks() < 31) return false;
    rand.setSeed((long) ((z & ~15) ^ (x >> 4)) ^ world.getSeed());rand.nextInt();
    return rand.nextInt(3) == 0 && x == (x >> 4) * 16 + 4 + rand.nextInt(8)
        && z == (z & ~15) + 4 + rand.nextInt(8);
  }

  @Override protected StructureStart getStructureStart(int x, int z) {
    return Ps4NetherStructures.build(size, () -> new MapGenNetherBridge.Start(world,rand,x,z));
  }
}

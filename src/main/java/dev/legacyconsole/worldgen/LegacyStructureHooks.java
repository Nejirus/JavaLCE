package dev.legacyconsole.worldgen;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.*;

/** World-specific PS4 piece rules called while Minecraft assembles a new structure start. */
public final class LegacyStructureHooks {
  private LegacyStructureHooks() {}

  private static final ThreadLocal<Random> MONUMENT_RANDOM = new ThreadLocal<>();

  static <T> T withMonumentRandom(Random random, Supplier<T> build) {
    Random previous = MONUMENT_RANDOM.get();
    MONUMENT_RANDOM.set(random);
    try {
      return build.get();
    } finally {
      if (previous == null) MONUMENT_RANDOM.remove();
      else MONUMENT_RANDOM.set(previous);
    }
  }

  static final class MansionRandom extends Random {
    final long chunkSeed;

    MansionRandom(long chunkSeed) {
      super(chunkSeed);
      this.chunkSeed = chunkSeed;
      nextInt(); // StructureFeature::addFeature consumes one draw before creating the start.
    }
  }

  public static Random mansionGridRandom(Random random) {
    if (!(random instanceof MansionRandom)) return random;
    // PS4 copies the post-rotation state separately into the grid and the template placer.
    Random copy = new MansionRandom(((MansionRandom) random).chunkSeed);
    copy.nextInt(4);
    return copy;
  }

  public static void shuffleRooms(List<?> rooms, Random random) {
    if (random != MONUMENT_RANDOM.get() && !(random instanceof MansionRandom)) {
      Collections.shuffle(rooms, random);
      return;
    }
    for (int i = rooms.size() - 1; i > 0; i--)
      Collections.swap(rooms, i, random.nextInt(i));
  }

  public static boolean allowVillagePiece(Object root, Object piece) {
    StructureVillagePieces.Start start = (StructureVillagePieces.Start) root;
    if (!(start.worldChunkMngr instanceof LegacyBiomeProvider)) return true;
    StructureBoundingBox box = ((StructureComponent) piece).getBoundingBox();
    int radius = Math.max(box.maxX - box.minX, box.maxZ - box.minZ) / 2 + 4;
    return Ps4StructurePlacement.villageArea(((LegacyBiomeProvider) start.worldChunkMngr).layers(),
        (box.minX + box.maxX) / 2, (box.minZ + box.maxZ) / 2, radius);
  }

  public static Object villageIntersection(Object pieces, Object bounds, Object root) {
    StructureVillagePieces.Start start = (StructureVillagePieces.Start) root;
    StructureBoundingBox box = (StructureBoundingBox) bounds;
    if (start.worldChunkMngr instanceof LegacyBiomeProvider
        && !villageBounds(box, ((LegacyBiomeProvider) start.worldChunkMngr).size.blocks / 2))
      return start; // A rejected candidate follows the factory's normal collision branch.
    @SuppressWarnings("unchecked")
    List<StructureComponent> components = (List<StructureComponent>) pieces;
    return StructureComponent.findIntersecting(components, box);
  }

  static boolean villageBounds(StructureBoundingBox box, int half) {
    // PS4 1.55 tests each candidate before accepting it or consuming constructor RNG.
    // Roads retry with a shorter length when this test fails.
    return box != null && box.minY > 10 && box.minX > 1 - half && box.minZ > 1 - half
        && box.maxX < half - 1 && box.maxZ < half - 1;
  }

  public static int mansionRotation(Random random, int rotations, Object world, int x, int z) {
    int first = random.nextInt(rotations);
    if (!(((World) world).getBiomeProvider() instanceof LegacyBiomeProvider)) return first;
    LegacyBiomeProvider source = (LegacyBiomeProvider) ((World) world).getBiomeProvider();
    return fitRotation(first, source.size.blocks / 32, x, z);
  }

  static int fitRotation(int first, int half, int x, int z) {
    for (int turn = 0; turn < 4; turn++) {
      int rotation = (first + turn) % 4;
      int minX, maxX, minZ, maxZ;
      switch (rotation) {
        case 0: minX = -7; maxX = 0; minZ = -3; maxZ = 3; break;
        case 1: minX = -3; maxX = 3; minZ = -7; maxZ = 0; break;
        case 2: minX = 0; maxX = 7; minZ = -3; maxZ = 3; break;
        default: minX = -3; maxX = 3; minZ = 0; maxZ = 7;
      }
      // AABB::contains in 1.55 uses strict comparisons on both faces.
      if (x + minX > -half && x + maxX < half && z + minZ > -half && z + maxZ < half)
        return rotation;
    }
    return first;
  }
}

package dev.legacyconsole.worldgen;

import static org.junit.Assert.*;
import java.util.*;
import net.minecraft.util.math.ChunkPos;
import org.junit.Test;

/** Expected results from running structure_vectors_155.py on the original 1.55 executable. */
public class Ps4StructurePlacementTest {
  @Test public void nativeFeatureCellSamples() {
    cell(0, 54, -32, -32, 27, 10387313, 7, new ChunkPos(-17, -7));
    cell(12345, 64, 0, 0, 26, 10387319, 13, new ChunkPos(20, 18));
    cell(-23456, 192, -80, 0, 74, 10387319, 7, new ChunkPos(-44, 14));
    cell(82705198, 320, -64, 64, 27, 10387313, 17, new ChunkPos(-44, 79));
    cell(19, 54, 0, -32, 27, 10387313, 10007, null);
  }

  private static void cell(long seed, int width, int ox, int oz, int range, int salt,
      int modulus, ChunkPos expected) {
    Random random = new Random(seed + ox * 341873128712L + oz * 132897987541L + salt);
    assertEquals(expected, Ps4StructurePlacement.firstViable(random, ox, oz, range,
        width < 128 ? 60 : 40, width / 2, (x, z) -> (x * 7 + z * 11) % modulus == 0));
  }

  @Test public void nativeRoomOrder() {
    shuffle(0, 2, 3, 6, 7, 11, 1, 5, 10, 9, 4, 8, 0);
    shuffle(-12345, 11, 8, 6, 2, 9, 1, 5, 10, 0, 7, 3, 4);
  }

  @Test public void mansionGridRetainsPs4ShuffleAndIndependentState() {
    LegacyStructureHooks.MansionRandom placer = new LegacyStructureHooks.MansionRandom(12345);
    placer.nextInt(4);
    Random grid = LegacyStructureHooks.mansionGridRandom(placer);
    assertNotSame(placer, grid);
    assertTrue(grid instanceof LegacyStructureHooks.MansionRandom);
    for (int i = 0; i < 12; i++) assertEquals(placer.nextInt(), grid.nextInt());
    Random original = new Random(0);
    assertSame(original, LegacyStructureHooks.mansionGridRandom(original));
  }

  @Test public void nativeIglooRotationBasementAndFootprintSurviveNbt() {
    net.minecraft.init.Bootstrap.register();
    for (long seed : new long[] {0, 12345, -23456}) {
      Random random = new Random(seed);
      net.minecraft.util.EnumFacing facing = net.minecraft.util.EnumFacing.Plane.HORIZONTAL.random(random);
      LegacyIgloo piece = new LegacyIgloo(random, facing, 64, -32);
      net.minecraft.nbt.NBTTagCompound saved = new net.minecraft.nbt.NBTTagCompound();
      piece.writeStructureToNBT(saved);
      assertEquals(2, saved.getInteger("Ps4Rotation"));
      assertEquals(seed != 12345, saved.getBoolean("Ps4Basement"));
      assertEquals(56, piece.getBoundingBox().minX);
      assertEquals(71, piece.getBoundingBox().maxX);
      assertEquals(-40, piece.getBoundingBox().minZ);
      assertEquals(-25, piece.getBoundingBox().maxZ);
      LegacyIgloo restored = new LegacyIgloo();
      restored.readStructureFromNBT(saved, null);
      net.minecraft.nbt.NBTTagCompound copy = new net.minecraft.nbt.NBTTagCompound();
      restored.writeStructureToNBT(copy);
      assertEquals(saved, copy);
    }
  }

  private static void shuffle(long seed, Integer... expected) {
    List<Integer> rooms = new ArrayList<>();
    for (int i = 0; i < expected.length; i++) rooms.add(i);
    Random random = new Random(seed);
    LegacyStructureHooks.withMonumentRandom(random, () -> {
      LegacyStructureHooks.shuffleRooms(rooms, random);
      return null;
    });
    assertEquals(Arrays.asList(expected), rooms);
  }
}

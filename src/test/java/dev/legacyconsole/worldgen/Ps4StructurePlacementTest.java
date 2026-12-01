package dev.legacyconsole.worldgen;

import static org.junit.Assert.*;
import java.util.*;
import net.minecraft.util.math.ChunkPos;
import org.junit.Test;

/** Expected results from running structure_vectors_155.py on the original 1.55 executable. */
public class Ps4StructurePlacementTest {
  @Test public void nonLegacyVillageFactoriesKeepNativeCollisionBehaviorOutsideConsoleBounds() {
    net.minecraft.init.Bootstrap.register();
    net.minecraft.world.gen.structure.StructureVillagePieces.Start root =
        new net.minecraft.world.gen.structure.StructureVillagePieces.Start();
    net.minecraft.world.gen.structure.StructureVillagePieces.Well well =
        new net.minecraft.world.gen.structure.StructureVillagePieces.Well(null,0,new Random(0),5000,5000);
    List<net.minecraft.world.gen.structure.StructureComponent> pieces = Collections.singletonList(well);
    assertSame(well, LegacyStructureHooks.villageIntersection(pieces,well.getBoundingBox(),root));
    assertNull(LegacyStructureHooks.villageIntersection(pieces,
        new net.minecraft.world.gen.structure.StructureBoundingBox(10000,64,10000,10005,78,10005),root));
  }

  @Test public void villageAndTempleCandidateCountsAndCoordinatesMatchNativeCompleteGrids() throws Exception {
    com.google.gson.JsonObject source;
    try (java.io.Reader reader = new java.io.InputStreamReader(getClass().getResourceAsStream(
        "/ps4-155-structure-candidates.json"), java.nio.charset.StandardCharsets.UTF_8)) {
      source = new com.google.gson.JsonParser().parse(reader).getAsJsonObject();
    }
    for (com.google.gson.JsonElement element : source.getAsJsonArray("cases")) {
      com.google.gson.JsonObject sample = element.getAsJsonObject();
      long seed = sample.get("seed").getAsLong();
      int half = sample.get("width").getAsInt() / 2, spacing = half < 64 ? 16 : 32;
      int salt = sample.get("kind").getAsString().equals("village") ? 10387312 : 14357617;
      List<String> actual = new ArrayList<>(), expected = new ArrayList<>();
      for (int x = Math.floorDiv(-half, spacing); x <= Math.floorDiv(half - 1, spacing); x++)
        for (int z = Math.floorDiv(-half, spacing); z <= Math.floorDiv(half - 1, spacing); z++) {
          ChunkPos c = Ps4StructurePlacement.singleCandidate(seed, x, z, spacing, salt);
          if (c.chunkXPos >= -half && c.chunkXPos < half && c.chunkZPos >= -half && c.chunkZPos < half)
            actual.add(c.chunkXPos + "," + c.chunkZPos);
        }
      for (com.google.gson.JsonElement hit : sample.getAsJsonArray("hits")) {
        com.google.gson.JsonArray pair = hit.getAsJsonArray();
        expected.add(pair.get(0).getAsInt() + "," + pair.get(1).getAsInt());
      }
      Collections.sort(actual); Collections.sort(expected);
      assertEquals(sample.toString(), expected, actual);
    }
  }

  @Test public void villageCandidatesRespectBothFacesOfThePs4InteriorMargin() {
    for (Ps4WorldSize size : Ps4WorldSize.values()) {
      int half = size.blocks / 2;
      assertTrue(LegacyStructureHooks.villageBounds(
          new net.minecraft.world.gen.structure.StructureBoundingBox(2-half,11,2-half,half-2,80,half-2),half));
      assertFalse(LegacyStructureHooks.villageBounds(
          new net.minecraft.world.gen.structure.StructureBoundingBox(1-half,11,0,0,80,1),half));
      assertFalse(LegacyStructureHooks.villageBounds(
          new net.minecraft.world.gen.structure.StructureBoundingBox(0,11,1-half,1,80,0),half));
      assertFalse(LegacyStructureHooks.villageBounds(
          new net.minecraft.world.gen.structure.StructureBoundingBox(0,11,0,half-1,80,1),half));
      assertFalse(LegacyStructureHooks.villageBounds(
          new net.minecraft.world.gen.structure.StructureBoundingBox(0,11,0,1,80,half-1),half));
      assertFalse(LegacyStructureHooks.villageBounds(
          new net.minecraft.world.gen.structure.StructureBoundingBox(0,10,0,1,80,1),half));
    }
  }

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

package dev.legacyconsole.worldgen;

import static org.junit.Assert.*;

import dev.legacyconsole.worldgen.ps4.Ps4PumpkinFeature;
import java.util.*;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.*;
import net.minecraft.util.EnumFacing;
import org.junit.*;

public class LegacyBlockStatesTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  @Test
  public void crashLogStateMapsToTheOlderNorthFacingPumpkin() {
    IBlockState state = LegacyBlockStates.decode(131329);
    assertSame(Blocks.PUMPKIN, state.getBlock());
    assertSame(EnumFacing.NORTH, state.getValue(BlockPumpkin.FACING));
  }

  @Test
  public void translatedPumpkinFeaturePlacesAllFourFacingsThroughTheNativePalette() {
    Set<EnumFacing> facings = EnumSet.noneOf(EnumFacing.class);
    int placed = 0;
    for (int seed = 0; seed < 32; seed++) {
      Ground world = new Ground();
      Ps4PumpkinFeature.place(world, new Random(seed), 8, 64, 8);
      for (IBlockState state : world.blocks.values()) {
        assertSame(Blocks.PUMPKIN, state.getBlock());
        facings.add(state.getValue(BlockPumpkin.FACING));
        placed++;
      }
    }
    assertEquals(
        EnumSet.of(EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST), facings);
    assertTrue(placed > 100);
  }

  @Test
  public void unavailableLaterBlocksStillFailInsteadOfBecomingAir() {
    for (int id : new int[] {258, 259, 270, 273, 319, 363}) {
      try {
        LegacyBlockStates.decode(id);
        fail("Accepted later PS4 block " + id);
      } catch (IllegalArgumentException expected) {
      }
    }
  }

  private static final class Ground implements Ps4PumpkinFeature.Access {
    final Map<net.minecraft.util.math.BlockPos, IBlockState> blocks = new HashMap<>();

    public int block(int x, int y, int z) {
      IBlockState state = blocks.get(new net.minecraft.util.math.BlockPos(x, y, z));
      return state == null ? (y < 63 ? 1 : y == 63 ? 2 : 0) : LegacyBlockStates.encode(state);
    }

    public void setBlock(int x, int y, int z, int raw, int flags) {
      blocks.put(new net.minecraft.util.math.BlockPos(x, y, z), LegacyBlockStates.decode(raw));
    }

    public boolean solid(int s) {
      return LegacyBlockStates.decode(s).getMaterial().isSolid();
    }

    public boolean liquid(int s) {
      return LegacyBlockStates.decode(s).getMaterial().isLiquid();
    }

    public boolean replaceable(int s) {
      return LegacyBlockStates.decode(s).getMaterial().isReplaceable();
    }

    public boolean airMaterial(int s) {
      return (s & 65535) == 0;
    }

    public boolean leavesMaterial(int s) {
      return (s & 65535) == 18 || (s & 65535) == 161;
    }

    public boolean waterMaterial(int s) {
      return (s & 65535) == 8 || (s & 65535) == 9;
    }

    public boolean lavaMaterial(int s) {
      return (s & 65535) == 10 || (s & 65535) == 11;
    }

    public boolean iceMaterial(int s) {
      return (s & 65535) == 79;
    }

    public boolean waterFluid(int x, int y, int z) {
      return waterMaterial(block(x, y, z));
    }

    public boolean supportsFace(int s, int direction, int type) {
      return LegacyBlockStates.decode(s).isFullCube();
    }

    public int height(int x, int z) {
      return 64;
    }

    public int seaLevel() {
      return 63;
    }
  }
}

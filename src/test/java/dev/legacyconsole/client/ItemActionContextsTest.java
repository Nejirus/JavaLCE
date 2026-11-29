package dev.legacyconsole.client;

import static org.junit.Assert.*;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.*;
import org.junit.*;

public class ItemActionContextsTest {
  @BeforeClass
  public static void init() {
    Bootstrap.register();
  }

  private static final class TestWorld extends World {
    boolean occupied;
    int writes;

    TestWorld() {
      super(
          new SaveHandlerMP(),
          new WorldInfo(
              new WorldSettings(1, GameType.CREATIVE, false, false, WorldType.FLAT), "prompts"),
          new WorldProviderSurface(),
          new Profiler(),
          false);
      provider.setWorld(this);
    }

    protected IChunkProvider createChunkProvider() {
      return null;
    }

    protected boolean isChunkLoaded(int x, int z, boolean empty) {
      return false;
    }

    @Override
    public IBlockState getBlockState(BlockPos p) {
      return p.getY() == 0 || occupied
          ? Blocks.STONE.getDefaultState()
          : Blocks.AIR.getDefaultState();
    }

    @Override
    public boolean setBlockState(BlockPos p, IBlockState s, int flags) {
      writes++;
      return true;
    }
  }

  private static final class Player extends EntityPlayer {
    Player(World world) {
      super(world, new GameProfile(UUID.randomUUID(), "ContextTest"));
    }

    public boolean isSpectator() {
      return false;
    }

    public boolean isCreative() {
      return capabilities.isCreativeMode;
    }
  }

  @Test
  public void flintRequiresAnEditableHitAndAnEmptyAdjacentCellWithoutMutatingAnything() {
    TestWorld w = new TestWorld();
    Player p = new Player(w);
    ItemStack tool = new ItemStack(Items.FLINT_AND_STEEL);
    assertNull(LceActionPrompts.placement(p, tool, w, BlockPos.ORIGIN, null));
    assertEquals("Use", LceActionPrompts.placement(p, tool, w, BlockPos.ORIGIN, EnumFacing.UP));
    w.occupied = true;
    assertNull(LceActionPrompts.placement(p, tool, w, BlockPos.ORIGIN, EnumFacing.UP));
    w.occupied = false;
    p.capabilities.allowEdit = false;
    assertNull(LceActionPrompts.placement(p, tool, w, BlockPos.ORIGIN, EnumFacing.UP));
    assertEquals(0, w.writes);
    assertEquals(0, tool.getItemDamage());
  }

  @Test
  public void spawnEggPromptNeedsAValidEntityAndEditableHitWithoutSpawningOrConsuming() {
    TestWorld w = new TestWorld();
    Player p = new Player(w);
    ItemStack egg = new ItemStack(Items.SPAWN_EGG, 3);
    assertFalse(LceActionPrompts.validSpawnEgg(egg));
    ItemMonsterPlacer.applyEntityIdToItemStack(
        egg, new net.minecraft.util.ResourceLocation("minecraft:pig"));
    assertTrue(LceActionPrompts.validSpawnEgg(egg));
    assertNull(LceActionPrompts.placement(p, egg, w, BlockPos.ORIGIN, null));
    assertEquals("Use", LceActionPrompts.placement(p, egg, w, BlockPos.ORIGIN, EnumFacing.UP));
    p.capabilities.allowEdit = false;
    assertNull(LceActionPrompts.placement(p, egg, w, BlockPos.ORIGIN, EnumFacing.UP));
    assertEquals(3, egg.getCount());
    assertEquals(0, w.writes);
    assertTrue(w.loadedEntityList.isEmpty());
  }
}

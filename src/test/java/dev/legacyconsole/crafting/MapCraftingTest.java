package dev.legacyconsole.crafting;

import static org.junit.Assert.*;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.*;
import org.junit.BeforeClass;
import org.junit.Test;

public class MapCraftingTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  private static final class MapWorld extends World {
    int nextId;

    MapWorld() {
      super(
          new SaveHandlerMP(),
          new WorldInfo(
              new WorldSettings(1, GameType.SURVIVAL, false, false, WorldType.FLAT), "maps"),
          new WorldProviderSurface(),
          new Profiler(),
          false);
      mapStorage = new MapStorage(null);
      provider.setWorld(this);
    }

    @Override
    protected IChunkProvider createChunkProvider() {
      return null;
    }

    @Override
    protected boolean isChunkLoaded(int x, int z, boolean empty) {
      return false;
    }

    @Override
    public IBlockState getBlockState(BlockPos pos) {
      return Blocks.CRAFTING_TABLE.getDefaultState();
    }

    @Override
    public int getUniqueDataId(String prefix) {
      return nextId++;
    }
  }

  private static final class Player extends EntityPlayer {
    Player() {
      super(new MapWorld(), new GameProfile(UUID.randomUUID(), "MapTest"));
      setPosition(.5, .5, .5);
    }

    @Override
    public boolean isSpectator() {
      return false;
    }

    @Override
    public boolean isCreative() {
      return false;
    }
  }

  private ItemStack map(Player p, int scale) {
    ItemStack map = ItemMap.setupNewMap(p.world, -250, 350, (byte) scale, true, false);
    map.setStackDisplayName("Survey");
    Items.FILLED_MAP.getMapData(map, p.world).colors[0] = 12;
    return map;
  }

  private List<ItemStack> zoom(ItemStack map) {
    List<ItemStack> cells = new ArrayList<>();
    for (int i = 0; i < 9; i++) cells.add(i == 4 ? map.copy() : new ItemStack(Items.PAPER));
    return cells;
  }

  private int count(Player p, Item item) {
    return p.inventory.mainInventory.stream()
        .filter(s -> s.getItem() == item)
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  private void assertGridAndPlayer(MapData map, Player p) {
    int width = 128 << map.scale, half = width / 2;
    assertEquals(0, Math.floorMod(map.xCenter + 64 - half, width));
    assertEquals(0, Math.floorMod(map.zCenter + 64 - half, width));
    assertTrue(p.posX >= map.xCenter - half && p.posX < map.xCenter + half);
    assertTrue(p.posZ >= map.zCenter - half && p.posZ < map.zCenter + half);
  }

  @Test
  public void aPlayerInsideTheOriginalMapStaysInsideAfterZooming() {
    Player p = new Player();
    p.setPosition(-250.5, 65, 350.5);
    ItemStack source = map(p, 0);
    p.inventory.mainInventory.set(0, source.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
    MapData before = Items.FILLED_MAP.getMapData(source, p.world);
    before.updateVisiblePlayers(p, source);
    assertEquals(MapDecoration.Type.PLAYER, before.mapDecorations.get(p.getName()).getType());

    ConsoleContainer c = new ConsoleContainer(p, true, new BlockPos(p));
    NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 1);
    assertEquals(NativeCrafting.OK, c.status);
    ItemStack result = p.inventory.mainInventory.get(0);
    MapData after = Items.FILLED_MAP.getMapData(result, p.world);
    after.updateVisiblePlayers(p, result);
    assertEquals(MapDecoration.Type.PLAYER, after.mapDecorations.get(p.getName()).getType());
    int radius = 64 << after.scale, oldRadius = 64 << before.scale;
    assertTrue(after.xCenter - radius <= before.xCenter - oldRadius);
    assertTrue(after.xCenter + radius >= before.xCenter + oldRadius);
    assertTrue(after.zCenter - radius <= before.zCenter - oldRadius);
    assertTrue(after.zCenter + radius >= before.zCenter + oldRadius);
  }

  @Test
  public void zoomUsesThePlayersGridTileForNativeAndLegacyCentersAtEveryScale() {
    for (int scale = 0; scale < 4; scale++) {
      int width = 128 << scale;
      for (int[] origin :
          new int[][] {{-250, 350}, {250, -350}, {0, 0}, {29990000, -29990000}, {128, -128}}) {
        for (boolean legacyCenter : new boolean[] {false, true}) {
          for (int sx : new int[] {-1, 1}) {
            for (int sz : new int[] {-1, 1}) {
              Player p = new Player();
              ItemStack source =
                  ItemMap.setupNewMap(p.world, origin[0], origin[1], (byte) scale, true, false);
              MapData before = Items.FILLED_MAP.getMapData(source, p.world);
              if (legacyCenter) {
                before.xCenter = origin[0] / width * width;
                before.zCenter = origin[1] / width * width;
              }
              int cx = before.xCenter, cz = before.zCenter;
              p.setPosition(cx + sx * (63 << scale), 65, cz + sz * (63 << scale));
              p.inventory.mainInventory.set(0, source.copy());
              p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
              before.updateVisiblePlayers(p, source);
              assertEquals(
                  MapDecoration.Type.PLAYER, before.mapDecorations.get(p.getName()).getType());
              ConsoleContainer c = new ConsoleContainer(p, true, new BlockPos(p));
              NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 1);
              assertEquals(NativeCrafting.OK, c.status);
              ItemStack result = p.inventory.mainInventory.get(0);
              MapData after = Items.FILLED_MAP.getMapData(result, p.world);
              assertGridAndPlayer(after, p);
              assertEquals(cx, before.xCenter);
              assertEquals(cz, before.zCenter);
              assertEquals(scale, before.scale);
              assertEquals(0, count(p, Items.PAPER));
              assertEquals(2, ((MapWorld) p.world).nextId);
            }
          }
        }
      }
    }
  }

  @Test
  public void repeatedZoomSavesTheFixedGridAndTrackingSettings() {
    for (boolean tracking : new boolean[] {false, true}) {
      Player p = new Player();
      ItemStack source = ItemMap.setupNewMap(p.world, 128, -128, (byte) 0, tracking, true);
      p.setPosition(79, 65, -79);
      p.inventory.mainInventory.set(0, source);
      p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 32));
      for (int scale = 1; scale <= 4; scale++) {
        ItemStack previous = p.inventory.mainInventory.get(0).copy();
        ConsoleContainer c = new ConsoleContainer(p, true, new BlockPos(p));
        NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(previous), p.world, true), 1);
        assertEquals(NativeCrafting.OK, c.status);
        ItemStack result = p.inventory.mainInventory.get(0);
        assertNotEquals(previous.getMetadata(), result.getMetadata());
        MapData data = Items.FILLED_MAP.getMapData(result, p.world);
        MapData saved = new MapData("reloaded");
        saved.readFromNBT(data.writeToNBT(new net.minecraft.nbt.NBTTagCompound()));
        assertEquals(scale, saved.scale);
        assertGridAndPlayer(saved, p);
        assertEquals((128 << scale) / 2 - 64, saved.xCenter);
        assertEquals(-(128 << scale) / 2 - 64, saved.zCenter);
        assertEquals(tracking, saved.trackingPosition);
        assertTrue(saved.unlimitedTracking);
        data.updateVisiblePlayers(p, result);
        MapTracking.correctEdges(data);
        assertEquals(tracking, data.mapDecorations.containsKey(p.getName()));
        if (tracking)
          assertEquals(MapDecoration.Type.PLAYER, data.mapDecorations.get(p.getName()).getType());
      }
      assertEquals(0, count(p, Items.PAPER));
      assertEquals(5, ((MapWorld) p.world).nextId);
    }
  }

  @Test
  public void anotherZoomSelectsThePlayersTileEvenWhenTheOldMapIsElsewhere() {
    for (int scale = 1; scale < 4; scale++) {
      for (int sign : new int[] {-1, 1}) {
        Player p = new Player();
        int width = 128 << scale, center = sign * width;
        ItemStack source = ItemMap.setupNewMap(p.world, center, center, (byte) scale, true, false);
        MapData before = Items.FILLED_MAP.getMapData(source, p.world);
        // Recreate the rounded center written by 1.6.0 after the previous zoom.
        before.xCenter = before.zCenter = center;
        p.setPosition(sign * (width / 4 + 1), 65, sign * (width / 4 + 1));
        p.inventory.mainInventory.set(0, source.copy());
        p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
        before.updateVisiblePlayers(p, source);
        assertEquals(
            MapDecoration.Type.PLAYER_OFF_MAP, before.mapDecorations.get(p.getName()).getType());
        ConsoleContainer c = new ConsoleContainer(p, true, new BlockPos(p));
        NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 1);
        assertEquals(NativeCrafting.OK, c.status);
        ItemStack result = p.inventory.mainInventory.get(0);
        MapData after = Items.FILLED_MAP.getMapData(result, p.world);
        assertGridAndPlayer(after, p);
        after.updateVisiblePlayers(p, result);
        MapTracking.correctEdges(after);
        assertEquals(MapDecoration.Type.PLAYER, after.mapDecorations.get(p.getName()).getType());
        assertEquals(center, before.xCenter);
        assertEquals(center, before.zCenter);
        assertEquals(scale, before.scale);
      }
    }
  }

  @Test
  public void zoomCommitsNewIdentityAndScaleBeforeInsertingTheResult() {
    Player p = new Player();
    ItemStack source = map(p, 0);
    MapData before = Items.FILLED_MAP.getMapData(source, p.world);
    p.inventory.mainInventory.set(0, source.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
    RecipeCatalog.Entry recipe = DynamicRecipes.entry(zoom(source), p.world, true);
    assertNotNull(recipe);
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    NativeCrafting.craft(p, c, recipe, 1);
    assertEquals(NativeCrafting.OK, c.status);
    assertEquals(0, count(p, Items.PAPER));
    assertEquals(1, count(p, Items.FILLED_MAP));
    ItemStack result =
        p.inventory.mainInventory.stream()
            .filter(s -> s.getItem() == Items.FILLED_MAP)
            .findFirst()
            .get();
    assertNotEquals(source.getMetadata(), result.getMetadata());
    assertEquals(1, Items.FILLED_MAP.getMapData(result, p.world).scale);
    assertGridAndPlayer(Items.FILLED_MAP.getMapData(result, p.world), p);
    assertEquals(64, Items.FILLED_MAP.getMapData(result, p.world).xCenter);
    assertEquals(64, Items.FILLED_MAP.getMapData(result, p.world).zCenter);
    assertFalse(result.getTagCompound().hasKey("map_scale_direction"));
    assertEquals("Survey", result.getDisplayName());
    assertEquals(0, before.scale);
    assertEquals(-256, before.xCenter);
    assertEquals(384, before.zCenter);
    assertEquals(12, before.colors[0]);
    assertEquals(2, ((MapWorld) p.world).nextId);
  }

  @Test
  public void copyingInPersonalCraftingKeepsIdentityNameAndPixels() {
    Player p = new Player();
    ItemStack source = map(p, 2);
    MapData data = Items.FILLED_MAP.getMapData(source, p.world);
    p.inventory.mainInventory.set(0, source.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.MAP));
    List<ItemStack> grid =
        Arrays.asList(source.copy(), new ItemStack(Items.MAP), ItemStack.EMPTY, ItemStack.EMPTY);
    RecipeCatalog.Entry recipe = DynamicRecipes.entry(grid, p.world, false);
    assertNotNull(recipe);
    ConsoleContainer c = new ConsoleContainer(p, false, BlockPos.ORIGIN);
    NativeCrafting.craft(p, c, recipe, 1);
    assertEquals(NativeCrafting.OK, c.status);
    assertEquals(2, count(p, Items.FILLED_MAP));
    assertEquals(0, count(p, Items.MAP));
    for (ItemStack s : p.inventory.mainInventory)
      if (s.getItem() == Items.FILLED_MAP) {
        assertEquals(source.getMetadata(), s.getMetadata());
        assertEquals("Survey", s.getDisplayName());
        assertSame(data, Items.FILLED_MAP.getMapData(s, p.world));
      }
    assertEquals(12, data.colors[0]);
    assertEquals(1, ((MapWorld) p.world).nextId);
  }

  @Test
  public void copyingFromTheMapsTabSupportsAllBlankMapCountsInBothGridSizes() {
    for (boolean table : new boolean[] {false, true})
      for (int blanks = 1; blanks < (table ? 9 : 4); blanks++) {
        Player p = new Player();
        ItemStack source = map(p, 2);
        MapData data = Items.FILLED_MAP.getMapData(source, p.world);
        p.inventory.mainInventory.set(0, source.copy());
        p.inventory.mainInventory.set(1, new ItemStack(Items.MAP, blanks));
        List<ItemStack> grid = new ArrayList<>(Collections.nCopies(table ? 9 : 4, ItemStack.EMPTY));
        grid.set(0, source.copy());
        for (int i = 1; i <= blanks; i++) grid.set(i, new ItemStack(Items.MAP));
        RecipeCatalog.Entry recipe = DynamicRecipes.entry(grid, p.world, table);
        assertNotNull(recipe);
        ConsoleContainer c = new ConsoleContainer(p, table, BlockPos.ORIGIN);
        NativeCrafting.craft(p, c, recipe, 1);
        assertEquals(NativeCrafting.OK, c.status);
        assertEquals(blanks + 1, count(p, Items.FILLED_MAP));
        assertEquals(0, count(p, Items.MAP));
        assertEquals(1, ((MapWorld) p.world).nextId);
        for (ItemStack map : p.inventory.mainInventory)
          if (map.getItem() == Items.FILLED_MAP) {
            assertEquals(source.getMetadata(), map.getMetadata());
            assertEquals("Survey", map.getDisplayName());
            assertSame(data, Items.FILLED_MAP.getMapData(map, p.world));
          }
      }
  }

  @Test
  public void aFullInventoryDoesNotAllocateAnIdOrConsumeIngredients() {
    Player p = new Player();
    ItemStack source = map(p, 0);
    source.setCount(2);
    for (int i = 0; i < 36; i++) p.inventory.mainInventory.set(i, new ItemStack(Blocks.STONE, 64));
    p.inventory.mainInventory.set(0, source.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 64));
    RecipeCatalog.Entry recipe = DynamicRecipes.entry(zoom(source), p.world, true);
    assertNotNull(recipe);
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    NativeCrafting.craft(p, c, recipe, 1);
    assertEquals(NativeCrafting.FULL, c.status);
    assertEquals(2, count(p, Items.FILLED_MAP));
    assertEquals(64, count(p, Items.PAPER));
    assertEquals(1, ((MapWorld) p.world).nextId);
  }

  @Test
  public void maximumSizeAndExplorerMapsRejectZoom() {
    Player p = new Player();
    ItemStack maximum = map(p, 4);
    assertNull(DynamicRecipes.entry(zoom(maximum), p.world, true));
    ItemStack explorer = map(p, 0);
    MapData data = Items.FILLED_MAP.getMapData(explorer, p.world);
    data.mapDecorations.put(
        "mansion", new MapDecoration(MapDecoration.Type.MANSION, (byte) 0, (byte) 0, (byte) 0));
    assertNull(DynamicRecipes.entry(zoom(explorer), p.world, true));
  }

  @Test
  public void aDifferentOwnedMapCannotSubstituteForTheSelectedMap() {
    Player p = new Player();
    ItemStack source = map(p, 0), other = map(p, 0);
    p.inventory.mainInventory.set(0, other.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 1);
    assertEquals(NativeCrafting.MISSING, c.status);
    assertEquals(8, count(p, Items.PAPER));
    assertEquals(other.getMetadata(), p.inventory.mainInventory.get(0).getMetadata());
    assertEquals(2, ((MapWorld) p.world).nextId);
  }

  @Test
  public void repeatedZoomOfSeparateOriginalsCreatesSeparateFinalizedMaps() {
    Player p = new Player();
    ItemStack source = map(p, 0);
    source.setCount(2);
    p.inventory.mainInventory.set(0, source.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 16));
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 64);
    assertEquals(NativeCrafting.OK, c.status);
    assertEquals(2, c.crafted);
    assertEquals(2, count(p, Items.FILLED_MAP));
    assertEquals(0, count(p, Items.PAPER));
    Set<Integer> ids = new HashSet<>();
    for (ItemStack s : p.inventory.mainInventory)
      if (s.getItem() == Items.FILLED_MAP) {
        ids.add(s.getMetadata());
        assertEquals(1, Items.FILLED_MAP.getMapData(s, p.world).scale);
        assertFalse(s.getTagCompound().hasKey("map_scale_direction"));
      }
    assertEquals(2, ids.size());
    assertEquals(3, ((MapWorld) p.world).nextId);
  }

  @Test
  public void exactTileBoundariesAndNegativeFractionsAlwaysContainThePlayer() {
    for (int scale = 1; scale <= 4; scale++) {
      int width = 128 << scale;
      for (int tile : new int[] {-14000, -2, -1, 0, 1, 2, 14000}) {
        double edge = (double) tile * width - 64;
        for (double delta : new double[] {-.01, 0, .01, width - .01, width}) {
          Player p = new Player();
          p.setPosition(edge + delta, 65, -edge - delta - .25);
          ItemStack source = map(p, scale - 1);
          p.inventory.mainInventory.set(0, source.copy());
          p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
          ConsoleContainer c = new ConsoleContainer(p, true, new BlockPos(p));
          NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 1);
          assertEquals(NativeCrafting.OK, c.status);
          MapData result = Items.FILLED_MAP.getMapData(p.inventory.mainInventory.get(0), p.world);
          assertEquals(scale, result.scale);
          assertGridAndPlayer(result, p);
        }
      }
    }
  }

  @Test
  public void neighboringUpgradedMapsMeetAtTheirEdgesWithoutOverlap() {
    for (int scale = 1; scale <= 4; scale++) {
      int width = 128 << scale;
      for (int tile : new int[] {-2, -1, 0, 1}) {
        int[] centers = new int[3];
        for (int adjacent = 0; adjacent < 3; adjacent++) {
          Player p = new Player();
          p.setPosition((double) tile * width + adjacent * width + .5, 65, .5);
          ItemStack source = map(p, scale - 1);
          p.inventory.mainInventory.set(0, source.copy());
          p.inventory.mainInventory.set(1, new ItemStack(Items.PAPER, 8));
          ConsoleContainer c = new ConsoleContainer(p, true, new BlockPos(p));
          NativeCrafting.craft(p, c, DynamicRecipes.entry(zoom(source), p.world, true), 1);
          assertEquals(NativeCrafting.OK, c.status);
          MapData result = Items.FILLED_MAP.getMapData(p.inventory.mainInventory.get(0), p.world);
          assertGridAndPlayer(result, p);
          centers[adjacent] = result.xCenter;
        }
        assertEquals(width, centers[1] - centers[0]);
        assertEquals(width, centers[2] - centers[1]);
        assertEquals(centers[0] + width / 2, centers[1] - width / 2);
        assertEquals(centers[1] + width / 2, centers[2] - width / 2);
      }
    }
  }

  @Test
  public void outermostPixelKeepsAnArrowUntilThePlayerCrossesTheActualEdge() {
    for (int scale = 0; scale <= 4; scale++) {
      Player p = new Player();
      ItemStack stack = ItemMap.setupNewMap(p.world, 0, 0, (byte) scale, true, false);
      MapData map = Items.FILLED_MAP.getMapData(stack, p.world);
      p.inventory.offHandInventory.set(0, stack);
      p.rotationYaw = 90;
      int half = 64 << scale;
      for (int axis = 0; axis < 2; axis++) {
        int center = axis == 0 ? map.xCenter : map.zCenter;
        for (double point :
            new double[] {
              center - half,
              center - half + .01,
              center + half - .01,
              center - half - .01,
              center + half
            }) {
          p.setPosition(axis == 0 ? point : map.xCenter, 65, axis == 1 ? point : map.zCenter);
          map.updateVisiblePlayers(p, stack);
          assertEquals(
              MapDecoration.Type.PLAYER_OFF_MAP, map.mapDecorations.get(p.getName()).getType());
          new MapTracking()
              .playerTick(
                  new net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent(
                      net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END, p));
          MapDecoration icon = map.mapDecorations.get(p.getName());
          boolean inside = point >= center - half && point < center + half;
          assertEquals(
              inside ? MapDecoration.Type.PLAYER : MapDecoration.Type.PLAYER_OFF_MAP,
              icon.getType());
          if (inside) assertEquals(4, icon.getRotation());
          if (inside) assertGridAndPlayer(map, p);
        }
      }
    }
  }

  @Test
  public void edgeCorrectionRespectsDisabledTrackingDimensionsAndNonPlayerMarkers() {
    Player p = new Player();
    ItemStack stack = ItemMap.setupNewMap(p.world, 0, 0, (byte) 1, true, false);
    p.inventory.mainInventory.set(0, stack);
    MapData map = Items.FILLED_MAP.getMapData(stack, p.world);
    p.setPosition(-64, 65, -64);
    MapDecoration off =
        new MapDecoration(MapDecoration.Type.PLAYER_OFF_MAP, (byte) -128, (byte) -128, (byte) 0);
    map.mapDecorations.put(p.getName(), off);
    map.trackingPosition = false;
    MapTracking.correctEdge(map, p);
    assertSame(off, map.mapDecorations.get(p.getName()));
    map.trackingPosition = true;
    p.dimension = 1;
    MapTracking.correctEdge(map, p);
    assertSame(off, map.mapDecorations.get(p.getName()));
    p.dimension = 0;
    MapDecoration target =
        new MapDecoration(MapDecoration.Type.MANSION, (byte) 0, (byte) 0, (byte) 0);
    map.mapDecorations.put(p.getName(), target);
    MapTracking.correctEdge(map, p);
    assertSame(target, map.mapDecorations.get(p.getName()));
    map.mapDecorations.clear();
    MapTracking.correctEdge(map, p);
    assertTrue(map.mapDecorations.isEmpty());
  }
}

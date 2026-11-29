package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import dev.legacyconsole.crafting.RecipeCatalog;
import java.util.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import org.junit.*;

public class Ps4CatalogTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  private static ConsoleRecipeGroups.Group containing(Item item, int tab) {
    return ConsoleRecipeGroups.build(RecipeCatalog.entries(), tab).stream()
        .filter(g -> g.recipes.stream().anyMatch(r -> r.output.getItem() == item))
        .findFirst()
        .get();
  }

  @Test
  public void nativeFamiliesKeepSticksWithLaddersAndDoorsWithTrapdoors() {
    assertEquals(
        containing(Items.STICK, 0).id, containing(Item.getItemFromBlock(Blocks.LADDER), 0).id);
    assertEquals(
        containing(Items.OAK_DOOR, 0).id, containing(Item.getItemFromBlock(Blocks.TRAPDOOR), 0).id);
    assertNotNull(containing(Item.getItemFromBlock(Blocks.TNT), 1));
  }

  @Test
  public void specialCraftingOutputsDoNotDuplicateTheMainTabs() {
    for (int tab = 0; tab < 7; tab++)
      for (ConsoleRecipeGroups.Group group :
          ConsoleRecipeGroups.build(RecipeCatalog.entries(), tab))
        for (RecipeCatalog.Entry recipe : group.recipes) {
          assertNotEquals(Items.BANNER, recipe.output.getItem());
          assertNotEquals(Items.FIREWORKS, recipe.output.getItem());
          assertNotEquals(Items.FIREWORK_CHARGE, recipe.output.getItem());
        }
  }

  @Test
  public void originalToolMatrixPlacesDiamondBeforeGold() {
    List<Item> items = new ArrayList<>();
    for (RecipeCatalog.Entry entry : containing(Items.WOODEN_PICKAXE, 1).recipes)
      if (!items.contains(entry.output.getItem())) items.add(entry.output.getItem());
    assertEquals(
        Arrays.asList(
            Items.WOODEN_PICKAXE,
            Items.STONE_PICKAXE,
            Items.IRON_PICKAXE,
            Items.DIAMOND_PICKAXE,
            Items.GOLDEN_PICKAXE),
        items);
  }

  @Test
  public void creativeUsesNativeTabSpecAndBlockOrder() {
    List<ConsoleCreativeCatalog.Tab> tabs = new ArrayList<>();
    for (int i = 0; i < 8; i++) tabs.add(new ConsoleCreativeCatalog.Tab("", ""));
    for (net.minecraft.block.Block block :
        Arrays.asList(Blocks.DIRT, Blocks.COBBLESTONE, Blocks.GRASS, Blocks.STONE))
      tabs.get(0).items.add(new ItemStack(block));
    tabs.get(2).items.add(new ItemStack(Blocks.DISPENSER));
    tabs.get(2).items.add(new ItemStack(Blocks.RAIL));
    Ps4CreativeOrder.apply(tabs);
    assertEquals(Item.getItemFromBlock(Blocks.STONE), tabs.get(0).items.get(0).getItem());
    assertEquals(Item.getItemFromBlock(Blocks.GRASS), tabs.get(0).items.get(1).getItem());
    assertEquals(Item.getItemFromBlock(Blocks.DIRT), tabs.get(0).items.get(2).getItem());
    assertEquals(Item.getItemFromBlock(Blocks.COBBLESTONE), tabs.get(0).items.get(3).getItem());
    assertEquals(Item.getItemFromBlock(Blocks.RAIL), tabs.get(2).items.get(0).getItem());
    assertEquals(Item.getItemFromBlock(Blocks.DISPENSER), tabs.get(2).items.get(1).getItem());
  }

  @Test
  public void tradingPanelFollowsSelectedOfferOnEitherSide() {
    assertArrayEquals(
        new float[] {254, 125},
        Ps4TradingLayout.description(133, 100, 110, 100, 0, 7, 188, 50),
        .01f);
    assertArrayEquals(
        new float[] {414, 125},
        Ps4TradingLayout.description(613, 100, 110, 100, 6, 7, 188, 50),
        .01f);
  }

  @Test
  public void offerFrameCentersOnEveryNativeCell() {
    for (int column = 0; column < 7; column++) {
      float[] position = Ps4TradingLayout.selection(148, 110, 80, 108, 108, column);
      assertEquals(134 + 80 * column, position[0], 0);
      assertEquals(96, position[1], 0);
      assertEquals(148 + 80 * column + 40, position[0] + 54, 0);
      assertEquals(150, position[1] + 54, 0);
    }
  }

  @Test
  public void tradingHtmlPaddingUsesNativeGlyphRelativeInsets() {
    Ps4PointerPanelLayout.Panel panel = Ps4PointerPanelLayout.layout(179.65f, 40, 16, true);
    assertEquals(192, panel.width, 0);
    assertEquals(56, panel.height, 0);
    assertEquals(6, panel.textX, 0);
    assertEquals(8, panel.textY, 0);
  }

  @Test
  public void furnaceUsesSynchronizedProgressWithoutOverflow() {
    assertEquals(.4f, Ps4FurnaceScreen.fraction(80, 200), .0001f);
    assertEquals(0, Ps4FurnaceScreen.fraction(20, 0), 0);
    assertEquals(1, Ps4FurnaceScreen.fraction(240, 200), 0);
  }
}

package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import dev.legacyconsole.crafting.RecipeCatalog;
import java.util.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import org.junit.*;

public class LceCraftingOrderTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  @Test
  public void defaultFamiliesStartWithStickAndWorkbenchRatherThanAlphabeticalVariants() {
    List<ConsoleRecipeGroups.Group> groups = ConsoleRecipeGroups.build(RecipeCatalog.entries(), 0);
    for (int id : new int[] {1, 4}) {
      ConsoleRecipeGroups.Group group = groups.stream().filter(g -> g.id == id).findFirst().get();
      assertEquals(
          id == 1 ? Items.STICK : Item.getItemFromBlock(Blocks.CRAFTING_TABLE),
          group.recipes.get(0).output.getItem());
    }
  }

  @Test
  public void extendedArrayNamesKeepVariantMetadata() {
    com.google.gson.JsonParser parser = new com.google.gson.JsonParser();
    ItemStack redSand = ConsoleItemNames.resolve(parser.parse("\"minecraft:red_sand\""));
    assertEquals(Item.getItemFromBlock(Blocks.SAND), redSand.getItem());
    assertEquals(1, redSand.getMetadata());
    ItemStack polished = ConsoleItemNames.resolve(parser.parse("\"minecraft:polished_granite\""));
    assertEquals(Item.getItemFromBlock(Blocks.STONE), polished.getItem());
    assertEquals(2, polished.getMetadata());
  }

  @Test
  public void allBarkAliasesCollapseToRegisteredLogVariants() {
    com.google.gson.JsonParser parser = new com.google.gson.JsonParser();
    String[] woods = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
    for (String wood : woods) {
      ItemStack bark = ConsoleItemNames.resolve(parser.parse("\"minecraft:" + wood + "_wood\""));
      ItemStack log = ConsoleItemNames.resolve(parser.parse("\"minecraft:" + wood + "_log\""));
      assertTrue(wood, bark.isItemEqual(log));
      assertTrue(wood, bark.getMetadata() < 4);
    }
  }
}

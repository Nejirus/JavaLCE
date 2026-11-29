package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import net.minecraft.init.*;
import net.minecraft.item.ItemStack;
import org.junit.*;

public class Ps4SelectedItemTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  @Test
  public void miningWearAndCountChangesDoNotRestartInformation() {
    ItemStack previous = new ItemStack(Items.DIAMOND_PICKAXE);
    previous.addEnchantment(Enchantments.EFFICIENCY, 5);
    ItemStack current = previous.copy();
    for (int damage = 1; damage < 100; damage++) {
      current.setItemDamage(damage);
      assertFalse(Ps4SelectedItem.changed(0, 0, current, previous));
    }
    assertTrue(Ps4SelectedItem.changed(1, 0, current, previous));
    previous = new ItemStack(Blocks.COBBLESTONE, 1);
    current = new ItemStack(Blocks.COBBLESTONE, 64);
    assertFalse(Ps4SelectedItem.changed(0, 0, current, previous));
  }

  @Test
  public void genuineSelectionEnchantmentsNamesAndLegacySubtypesStillNotify() {
    ItemStack previous = new ItemStack(Items.DIAMOND_PICKAXE), current = previous.copy();
    current.addEnchantment(Enchantments.EFFICIENCY, 3);
    assertTrue(Ps4SelectedItem.changed(0, 0, current, previous));
    current = previous.copy();
    current.setStackDisplayName("Named pickaxe");
    assertTrue(Ps4SelectedItem.changed(0, 0, current, previous));
    assertTrue(Ps4SelectedItem.changed(0, 0, new ItemStack(Items.IRON_PICKAXE), previous));
    assertTrue(Ps4SelectedItem.changed(0, 0, ItemStack.EMPTY, previous));
    assertTrue(
        Ps4SelectedItem.changed(
            0, 0, new ItemStack(Blocks.WOOL, 1, 14), new ItemStack(Blocks.WOOL, 1, 0)));
  }
}

package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.util.*;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.*;
import net.minecraft.item.ItemStack;
import org.junit.*;

public class TradeDescriptionTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  @Test
  public void storedBookEnchantmentsHaveVisibleNamesAndLevelsWithoutMouseHover() {
    ItemStack book =
        Items.ENCHANTED_BOOK.getEnchantedItemStack(new EnchantmentData(Enchantments.PROTECTION, 4));
    Items.ENCHANTED_BOOK.addEnchantment(book, new EnchantmentData(Enchantments.UNBREAKING, 3));
    List<String> lines = TradeDescription.details(book, null);
    assertTrue(lines.toString(), lines.contains(Enchantments.PROTECTION.getTranslatedName(4)));
    assertTrue(lines.toString(), lines.contains(Enchantments.UNBREAKING.getTranslatedName(3)));
  }
}

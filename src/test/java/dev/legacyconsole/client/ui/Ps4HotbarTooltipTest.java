package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import net.minecraft.init.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import org.junit.*;

public class Ps4HotbarTooltipTest {
  @BeforeClass
  public static void bootstrap() throws Exception {
    Bootstrap.register();
    for (java.lang.reflect.Field f : net.minecraft.client.resources.I18n.class.getDeclaredFields())
      if (f.getType() == net.minecraft.client.resources.Locale.class) {
        f.setAccessible(true);
        f.set(null, new net.minecraft.client.resources.Locale());
      }
  }

  @Test
  public void whitelistAndNumberFormattingMatchThe1171Port() {
    assertTrue(Ps4HotbarTooltip.attribute("generic.attackDamage", 7, 0).contains("+7.0 "));
    assertTrue(
        Ps4HotbarTooltip.attribute("generic.movementSpeed", -2.5, 0)
            .startsWith(TextFormatting.RED + "-2.5 "));
    assertTrue(Ps4HotbarTooltip.attribute("generic.maxHealth", 12.5, 1).contains("+12% "));
    assertNotNull(Ps4HotbarTooltip.attribute("generic.armor", 8, 0));
    for (String key :
        new String[] {"generic.attackSpeed", "generic.armorToughness", "generic.luck", "unknown"})
      assertNull(Ps4HotbarTooltip.attribute(key, 1, 0));
    assertNull(Ps4HotbarTooltip.attribute("generic.attackDamage", Double.NaN, 0));
  }

  @Test
  public void nativeTooltipAdapterRetainsEnchantmentLinesAndOriginalStackFlags() {
    ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
    pick.addEnchantment(Enchantments.EFFICIENCY, 5);
    java.util.List<String> lines = Ps4HotbarTooltip.lines(pick, null);
    assertTrue(lines.size() >= 2);
    assertTrue(lines.get(0).startsWith(pick.getRarity().rarityColor.toString()));
    assertTrue(lines.get(1).startsWith(TextFormatting.GRAY.toString()));
    assertFalse(pick.getTagCompound().hasKey("HideFlags"));
  }
}

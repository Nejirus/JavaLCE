package dev.legacyconsole.crafting;

import java.util.*;
import net.minecraft.init.Items;
import net.minecraft.item.*;

/** Original PS4 color order, adapted to the pre-flattening dye metadata. */
public final class Ps4Dyes {
  private Ps4Dyes() {}

  public static EnumDyeColor color(ItemStack stack) {
    return stack.getItem() == Items.DYE ? EnumDyeColor.byDyeDamage(stack.getMetadata()) : null;
  }

  public static ItemStack dye(int color) {
    return new ItemStack(Items.DYE, 1, EnumDyeColor.byMetadata(color).getDyeDamage());
  }

  public static ItemStack[] choices() {
    ItemStack[] out = new ItemStack[16];
    for (int i = 0; i < 16; i++) out[i] = dye(i);
    return out;
  }

  public static ItemStack[] bannerChoices() {
    ItemStack[] out = new ItemStack[16];
    for (int i = 0; i < 16; i++) out[i] = dye(15 - i);
    return out;
  }
}

package dev.legacyconsole.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreDictionary;

/** Forge's wildcard is a recipe matcher, not a renderable block-state metadata value. */
public final class Ps4IngredientDisplay {
  private Ps4IngredientDisplay() {}

  public static ItemStack concrete(ItemStack ingredient) {
    if (ingredient.isEmpty() || ingredient.getMetadata() != OreDictionary.WILDCARD_VALUE)
      return ingredient;
    ItemStack display = ingredient.copy();
    display.setItemDamage(0);
    if (hasModel(display)) return display;
    NonNullList<ItemStack> variants = NonNullList.create();
    ingredient.getItem().getSubItems(ingredient.getItem(), CreativeTabs.SEARCH, variants);
    for (ItemStack variant : variants)
      if (!variant.isEmpty() && hasModel(variant)) {
        display = variant.copy();
        display.setCount(ingredient.getCount());
        return display;
      }
    return display;
  }

  private static boolean hasModel(ItemStack stack) {
    Minecraft mc = Minecraft.getMinecraft();
    return mc.getRenderItem().getItemModelMesher().getItemModel(stack)
        != mc.getRenderItem().getItemModelMesher().getModelManager().getMissingModel();
  }
}

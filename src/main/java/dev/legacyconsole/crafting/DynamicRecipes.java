package dev.legacyconsole.crafting;

import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.*;
import net.minecraft.world.World;

/** Legacy4J's custom ingredient selectors, validated by the actual 1.11 dynamic recipe. */
public final class DynamicRecipes {
  private DynamicRecipes() {}

  public static RecipeCatalog.Entry entry(List<ItemStack> inputs, World world, boolean table) {
    int size = table ? 3 : 2;
    if (inputs.size() != size * size) return null;
    InventoryCrafting grid =
        new InventoryCrafting(
            new Container() {
              @Override
              public boolean canInteractWith(EntityPlayer p) {
                return false;
              }
            },
            size,
            size);
    List<RecipeCatalog.Ingredient> cells = new ArrayList<>();
    boolean any = false;
    for (int i = 0; i < inputs.size(); i++) {
      ItemStack s = inputs.get(i).copy();
      if (!s.isEmpty()) {
        s.setCount(1);
        any = true;
      }
      grid.setInventorySlotContents(i, s);
      cells.add(new RecipeCatalog.Ingredient(s, true));
    }
    if (!any) return null;
    for (IRecipe recipe : CraftingManager.getInstance().getRecipeList())
      if (recipe.matches(grid, world)) {
        ItemStack output = recipe.getCraftingResult(grid);
        if (!output.isEmpty())
          return new RecipeCatalog.Entry(recipe, output, size, size, false, cells);
      }
    return null;
  }
}

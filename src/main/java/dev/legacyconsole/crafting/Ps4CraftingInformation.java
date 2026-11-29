package dev.legacyconsole.crafting;

import java.util.*;
import net.minecraft.item.*;

/** IUIScene_CraftingMenu +0xe18, input 0x9ac698 and ingredients 0x9b7930. */
public final class Ps4CraftingInformation {
  public static final int INVENTORY = 0, DESCRIPTION = 1, INGREDIENTS = 2;

  public static int next(int mode) {
    return mode <= 1 ? mode + 1 : 0;
  }

  public static String prompt(int mode) {
    switch (mode) {
      case DESCRIPTION:
        return "63d85f8f";
      case INGREDIENTS:
        return "ccf37993";
      default:
        return "ae01f627";
    }
  }

  public static final class Line {
    private final ItemStack icon;
    private final List<ItemStack> alternatives;
    private final int required;
    private final boolean missing;

    public Line(ItemStack icon, List<ItemStack> alternatives, int required, boolean missing) {
      this.icon = icon;
      this.alternatives = alternatives;
      this.required = required;
      this.missing = missing;
    }

    public ItemStack icon() {
      return icon;
    }

    public List<ItemStack> alternatives() {
      return alternatives;
    }

    public int required() {
      return required;
    }

    public boolean missing() {
      return missing;
    }
  }
  /** The console lists unique ingredients, with their recipe quantity and shortage. */
  public static List<Line> ingredients(RecipeCatalog.Entry recipe, List<ItemStack> inventory) {
    if (recipe == null) return Collections.emptyList();
    boolean[] missing = recipe.missingCells(inventory);
    Map<String, List<Integer>> positions = new LinkedHashMap<String, List<Integer>>();
    for (int i = 0; i < recipe.cells.size(); i++) {
      RecipeCatalog.Ingredient cell = recipe.cells.get(i);
      if (!cell.alternatives.isEmpty())
        positions.computeIfAbsent(cell.signature(), key -> new ArrayList<>()).add(i);
    }
    List<Line> result = new ArrayList<Line>();
    for (List<Integer> indices : positions.values()) {
      RecipeCatalog.Ingredient ingredient = recipe.cells.get(indices.get(0));
      ItemStack icon =
          inventory.stream()
              .filter(ingredient::matches)
              .findFirst()
              .orElse(ingredient.alternatives.get(0))
              .copy();
      icon.setCount(indices.size());
      boolean absent = indices.stream().anyMatch(i -> missing[i]);
      result.add(new Line(icon, ingredient.alternatives, indices.size(), absent));
    }
    return Collections.unmodifiableList(result);
  }

  private Ps4CraftingInformation() {}
}

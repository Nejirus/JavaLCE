package dev.legacyconsole.crafting;

import static dev.legacyconsole.crafting.Ps4BannerPatterns.*;

import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.*;

/** PS4's staged banner transaction, adapted to 1.11 inventory storage. */
public final class Ps4BannerCrafting {
  private Ps4BannerCrafting() {}

  public static final class Plan {
    public final ItemStack output;
    public final List<RecipeCatalog.Ingredient> ingredients;
    public final List<Item> catalysts;

    private Plan(
        ItemStack output, List<RecipeCatalog.Ingredient> ingredients, List<Item> catalysts) {
      this.output = output;
      this.ingredients = Collections.unmodifiableList(ingredients);
      this.catalysts = Collections.unmodifiableList(catalysts);
    }

    public int[] allocate(List<ItemStack> inventory) {
      for (Item catalyst : catalysts)
        if (inventory.stream().noneMatch(s -> s.getItem() == catalyst)) return null;
      boolean[][] matches = new boolean[ingredients.size()][inventory.size()];
      int[] counts = new int[inventory.size()];
      for (int j = 0; j < inventory.size(); j++) {
        counts[j] = inventory.get(j).getCount();
        for (int i = 0; i < ingredients.size(); i++)
          matches[i][j] = ingredients.get(i).matches(inventory.get(j));
      }
      return IngredientAllocator.allocate(matches, counts);
    }
  }

  public static Plan plan(ItemStack base, List<Layer> layers, boolean table) {
    return plan(base, layers, table, false);
  }

  public static Plan plan(ItemStack base, List<Layer> layers, boolean table, boolean loom) {
    if (base.getItem() != Items.BANNER
        || layers.isEmpty()
        || layers.size() > 6
        || count(base) + layers.size() > 6) return null;
    List<RecipeCatalog.Ingredient> cost = new ArrayList<>();
    List<Item> catalysts = new ArrayList<>();
    cost.add(new RecipeCatalog.Ingredient(unit(base), true));
    ItemStack output = unit(base);
    for (Layer layer : layers) {
      Pattern pattern = get(layer.recipe());
      if (pattern == null || !pattern.fits(table, loom) || layer.color() < 0 || layer.color() > 15)
        return null;
      output = apply(output, pattern, layer.color());
      if (output.isEmpty()) return null;
      ItemStack dye = layer.material();
      if (dye.isEmpty()) return null;
      for (int i = 0; i < pattern.dyes(); i++) cost.add(new RecipeCatalog.Ingredient(dye, false));
      if (pattern.special != null) {
        if (pattern.reusable) {
          if (!catalysts.contains(pattern.material().getItem()))
            catalysts.add(pattern.material().getItem());
        } else cost.add(new RecipeCatalog.Ingredient(pattern.material(), false));
      }
    }
    return new Plan(output, cost, catalysts);
  }

  public static void craft(
      EntityPlayer player, ConsoleContainer menu, ItemStack base, List<Layer> layers, int batches) {
    Plan plan = plan(base, layers, menu.table, false);
    if (plan == null || batches < 1 || batches > 64 || !menu.canInteractWith(player)) {
      menu.result(NativeCrafting.INVALID, 0);
      return;
    }
    if (!player.inventory.getItemStack().isEmpty()) {
      menu.result(NativeCrafting.CURSOR, 0);
      return;
    }
    int total = 0, status = NativeCrafting.MISSING;
    for (int n = 0; n < batches; n++) {
      List<ItemStack> inventory = NativeCrafting.copies(player.inventory.mainInventory);
      int[] slots = plan.allocate(inventory);
      if (slots == null) {
        status = NativeCrafting.MISSING;
        break;
      }
      for (int slot : slots) inventory.get(slot).shrink(1);
      if (!NativeCrafting.insert(inventory, plan.output.copy())) {
        status = NativeCrafting.FULL;
        break;
      }
      NativeCrafting.awardCustom(player, plan.output, plan.ingredients);
      for (int i = 0; i < inventory.size(); i++)
        player.inventory.mainInventory.set(i, inventory.get(i));
      player.inventory.markDirty();
      total++;
      status = NativeCrafting.OK;
    }
    menu.result(total > 0 ? NativeCrafting.OK : status, total);
  }
}

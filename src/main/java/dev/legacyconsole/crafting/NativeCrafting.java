package dev.legacyconsole.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.ForgeHooks;

/**
 * Server-only transaction: validate and simulate every change before touching the live inventory.
 */
public final class NativeCrafting {
  public static final int OK = 1, MISSING = 2, FULL = 3, INVALID = 4, CURSOR = 5;

  private NativeCrafting() {}

  public static void craft(
      EntityPlayer player, ConsoleContainer container, long recipeKey, int batches) {
    RecipeCatalog.Entry entry = RecipeCatalog.get(recipeKey);
    craft(player, container, entry, batches);
  }

  public static void craft(
      EntityPlayer player, ConsoleContainer container, RecipeCatalog.Entry entry, int batches) {
    if (batches < 1
        || batches > 64
        || entry == null
        || !entry.fits(container.table)
        || !container.canInteractWith(player)) {
      container.result(INVALID, 0);
      return;
    }
    if (!player.inventory.getItemStack().isEmpty()) {
      container.result(CURSOR, 0);
      return;
    }
    int total = 0, status = MISSING;
    for (int batch = 0; batch < Math.min(64, Math.max(1, batches)); batch++) {
      List<ItemStack> simulated = copies(player.inventory.mainInventory);
      int[] assignment = entry.allocate(simulated);
      if (assignment == null) {
        status = MISSING;
        break;
      }
      int size = container.table ? 3 : 2;
      InventoryCrafting matrix = matrix(size);
      int ingredient = 0;
      for (int cell = 0; cell < entry.cells.size(); cell++) {
        if (entry.cells.get(cell).alternatives.isEmpty()) continue;
        int slot = assignment[ingredient];
        ItemStack input = simulated.get(slot).copy();
        input.setCount(1);
        int matrixSlot =
            entry.shapeless ? ingredient : (cell / entry.width) * size + cell % entry.width;
        matrix.setInventorySlotContents(matrixSlot, input);
        simulated.get(slot).shrink(1);
        ingredient++;
      }
      if (!entry.recipe.matches(matrix, player.world)) {
        status = INVALID;
        break;
      }
      ItemStack output = entry.recipe.getCraftingResult(matrix);
      if (output.isEmpty() || output.getCount() > output.getMaxStackSize()) {
        status = INVALID;
        break;
      }
      NonNullList<ItemStack> remainders;
      ForgeHooks.setCraftingPlayer(player);
      try {
        remainders = entry.recipe.getRemainingItems(matrix);
      } finally {
        ForgeHooks.setCraftingPlayer(null);
      }
      boolean fits = true;
      for (ItemStack remainder : remainders)
        if (!remainder.isEmpty() && !insert(simulated, remainder.copy())) {
          fits = false;
          break;
        }
      // A scaled map receives a new ID in onCrafting. It cannot merge with an
      // existing stack, even if the temporary recipe output still has that ID.
      boolean identityChange = MapCrafting.changesIdentity(output);
      if (!fits
          || (identityChange
              ? simulated.stream().noneMatch(ItemStack::isEmpty)
              : !insert(copies(simulated), output.copy()))) {
        status = FULL;
        break;
      }
      // Legacy4J RecipeMenu.tryCraft calls onCraft before inserting result.copy().
      // Finalize this exact output, so map ID/NBT mutations reach the inventory.
      net.minecraft.world.storage.MapData source = MapCrafting.sourceMap(output, player);
      new CraftingAwards(player, matrix).award(output);
      MapCrafting.finishUpgrade(output, player, source);
      if (!insert(simulated, output.copy()))
        throw new IllegalStateException("Crafted output exceeded reserved capacity");
      for (int i = 0; i < simulated.size(); i++)
        player.inventory.mainInventory.set(i, simulated.get(i));
      player.inventory.markDirty();
      if (output.getItem() == net.minecraft.init.Items.FILLED_MAP) MapCrafting.syncOwned(player);
      total += output.getCount();
      status = OK;
    }
    container.result(total > 0 ? OK : status, total);
  }

  public static List<ItemStack> copies(List<ItemStack> inventory) {
    List<ItemStack> result = new ArrayList<>();
    for (ItemStack stack : inventory) result.add(stack.copy());
    return result;
  }

  /** Mutates the simulated inventory only. NBT and per-item stack limits are respected. */
  public static boolean insert(List<ItemStack> inventory, ItemStack incoming) {
    for (ItemStack stack : inventory)
      if (!stack.isEmpty()
          && ItemStack.areItemsEqual(stack, incoming)
          && ItemStack.areItemStackTagsEqual(stack, incoming)) {
        int moved =
            Math.min(incoming.getCount(), Math.min(64, stack.getMaxStackSize()) - stack.getCount());
        if (moved > 0) {
          stack.grow(moved);
          incoming.shrink(moved);
        }
        if (incoming.isEmpty()) return true;
      }
    for (int i = 0; i < inventory.size(); i++)
      if (inventory.get(i).isEmpty()) {
        ItemStack placed = incoming.copy();
        placed.setCount(Math.min(incoming.getCount(), Math.min(64, incoming.getMaxStackSize())));
        incoming.shrink(placed.getCount());
        inventory.set(i, placed);
        if (incoming.isEmpty()) return true;
      }
    return incoming.isEmpty();
  }

  static void awardCustom(
      EntityPlayer player, ItemStack output, List<RecipeCatalog.Ingredient> ingredients) {
    InventoryCrafting grid = matrix(3);
    int i = 0;
    for (RecipeCatalog.Ingredient ingredient : ingredients)
      if (i < 9 && !ingredient.alternatives.isEmpty())
        grid.setInventorySlotContents(i++, ingredient.alternatives.get(0).copy());
    new CraftingAwards(player, grid).award(output);
  }

  private static InventoryCrafting matrix(int size) {
    return new InventoryCrafting(
        new Container() {
          @Override
          public boolean canInteractWith(EntityPlayer player) {
            return false;
          }
        },
        size,
        size);
  }

  private static final class CraftingAwards extends SlotCrafting {
    CraftingAwards(EntityPlayer player, InventoryCrafting matrix) {
      super(player, matrix, new InventoryCraftResult(), 0, 0, 0);
    }

    void award(ItemStack output) {
      onCrafting(output, output.getCount());
    }
  }
}

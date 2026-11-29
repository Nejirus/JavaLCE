package dev.legacyconsole.client.ui;

import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** PS4 UIScene_CreativeMenu::overrideTooltips (0xa36bb0). */
public final class Ps4CreativePrompts {
  public static final int OUTSIDE = -1, HOTBAR = 0x15, CATALOG = 0x16, NONE = -1;

  public static final class Actions {
    private final int cross, square, triangle;

    Actions(int cross, int square, int triangle) {
      this.cross = cross;
      this.square = square;
      this.triangle = triangle;
    }

    public int cross() {
      return cross;
    }

    public int square() {
      return square;
    }

    public int triangle() {
      return triangle;
    }
  }

  private Ps4CreativePrompts() {}

  public static Actions override(int section, boolean item, boolean stackable, int baseCross) {
    int cross = baseCross, triangle = NONE;
    if (section == CATALOG && item) {
      cross = 2;
      if (stackable) triangle = 3;
    }
    return new Actions(cross, 18, triangle);
  }

  public static Actions actions(
      Slot slot, ItemStack carried, EntityPlayer player, boolean outsidePanel) {
    int section =
        slot == null || !slot.canBeHovered()
            ? OUTSIDE
            : slot.slotNumber < CreativePage.SIZE ? CATALOG : HOTBAR;
    ItemStack stack = section == OUTSIDE ? ItemStack.EMPTY : slot.getStack();
    int cross = NONE;
    if (section == HOTBAR) {
      if (carried.isEmpty()) {
        if (!stack.isEmpty() && slot.canTakeStack(player)) cross = stack.getCount() > 1 ? 3 : 2;
      } else if (slot.isItemValid(carried)) {
        boolean same =
            !stack.isEmpty()
                && ItemStack.areItemsEqual(stack, carried)
                && ItemStack.areItemStackTagsEqual(stack, carried);
        if (!stack.isEmpty() && !same) {
          if (slot.canTakeStack(player)) cross = 12;
        } else {
          int remaining = slot.getItemStackLimit(carried) - (same ? stack.getCount() : 0);
          if (remaining > 0)
            cross = carried.getCount() > 1 ? (remaining >= carried.getCount() ? 8 : 6) : 5;
        }
      }
    }
    if (section == OUTSIDE && outsidePanel && !carried.isEmpty())
      cross = carried.getCount() > 1 ? 11 : 9;
    return override(section, !stack.isEmpty(), stack.isStackable(), cross);
  }

  public static String label(int action) {
    String hash;
    switch (action) {
      case 1:
        hash = "ded2ef45";
        break;
      case 2:
        hash = "3d8502af";
        break;
      case 3:
        hash = "1d6a6d67";
        break;
      case 5:
        hash = "987f8d08";
        break;
      case 6:
        hash = "b3a67e6d";
        break;
      case 8:
        hash = "9a298990";
        break;
      case 9:
        hash = "92835202";
        break;
      case 11:
        hash = "8dfd872a";
        break;
      case 12:
        hash = "86ab3498";
        break;
      case 18:
        hash = "9f741e39";
        break;
      default:
        throw new IllegalArgumentException("Creative action " + action);
    }
    return Ps4UiArt.text(hash);
  }

  public static String[] prompts(
      Slot slot, ItemStack carried, EntityPlayer player, boolean outsidePanel) {
    Actions actions = actions(slot, carried, player, outsidePanel);
    ArrayList<String> out = new ArrayList<String>();
    if (actions.cross() != NONE) Collections.addAll(out, "cross", label(actions.cross()));
    Collections.addAll(out, "square", label(actions.square()));
    if (actions.triangle() != NONE) Collections.addAll(out, "triangle", label(actions.triangle()));
    Collections.addAll(out, "circle", label(1));
    return out.toArray(new String[0]);
  }
}

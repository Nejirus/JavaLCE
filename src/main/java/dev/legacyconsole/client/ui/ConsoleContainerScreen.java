package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

/** Shared console sound for native inventory actions from mouse or controller. */
public abstract class ConsoleContainerScreen extends GuiContainer {
  private Slot highlightedSlot;
  private net.minecraft.item.ItemStack description = net.minecraft.item.ItemStack.EMPTY;

  public final boolean descriptionButton(int button) {
    if (!description.isEmpty()) {
      if (button == dev.legacyconsole.client.input.PadState.CIRCLE
          || button == dev.legacyconsole.client.input.PadState.CROSS
          || button == dev.legacyconsole.client.input.PadState.R2)
        description = net.minecraft.item.ItemStack.EMPTY;
      return true;
    }
    if (button != dev.legacyconsole.client.input.PadState.R2
        || this instanceof ConsoleCraftingScreen
        || this instanceof ConsoleSpecialCrafting
        || this instanceof ConsoleCreativeScreen) return false;
    Slot slot = getSlotUnderMouse();
    if (slot == null || slot.getStack().isEmpty() || Ps4Descriptions.get(slot.getStack()).isEmpty())
      return false;
    description = slot.getStack().copy();
    return true;
  }

  @Override
  protected void keyTyped(char c, int key) throws java.io.IOException {
    if (!description.isEmpty()) {
      description = net.minecraft.item.ItemStack.EMPTY;
      return;
    }
    if (key == org.lwjgl.input.Keyboard.KEY_X
        && descriptionButton(dev.legacyconsole.client.input.PadState.R2)) return;
    super.keyTyped(c, key);
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws java.io.IOException {
    if (!description.isEmpty()) {
      description = net.minecraft.item.ItemStack.EMPTY;
      return;
    }
    super.mouseClicked(x, y, button);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    if (!description.isEmpty()) Ps4DescriptionPopup.draw(width, height, description);
  }

  protected ConsoleContainerScreen(Container container) {
    super(container);
  }

  protected final String[] containerActionPrompts() {
    Slot slot = getSlotUnderMouse();
    return Ps4InventoryActions.prompts(slot, mc.player.inventory.getItemStack(), mc.player);
  }

  public float[] floatingItemBounds(int x, int y) {
    return null;
  }

  @Override
  protected void drawItemStack(net.minecraft.item.ItemStack stack, int x, int y, String count) {
    float[] r = floatingItemBounds(x, y);
    if (r == null) {
      super.drawItemStack(stack, x, y, count);
      return;
    }
    GlStateManager.pushMatrix();
    GlStateManager.translate(r[0], r[1], 0);
    GlStateManager.scale(r[2] / 16f, r[3] / 16f, 1);
    GlStateManager.translate(-x, -y, 0);
    super.drawItemStack(stack, x, y, count);
    GlStateManager.popMatrix();
  }

  protected void highlightSprite(float width, float height) {
    ConsoleTheme.spriteSize("gui/sprites/container/slot_highlight", 0, 0, width, height);
  }

  /** Regular holders opt in; composite and enlarged result slots keep their native overlay. */
  protected int[] inventoryHighlightBounds(Slot slot) {
    return null;
  }

  protected boolean inventoryHighlightContains(Slot slot, int mx, int my) {
    int[] bounds = inventoryHighlightBounds(slot);
    return bounds != null && inside(bounds, mx, my);
  }

  /** Visual inner face; source composites can have a different bevel than regular holders. */
  protected float[] inventoryHighlightFace(Slot slot) {
    int[] bounds = inventoryHighlightBounds(slot);
    return bounds == null
        ? null
        : new float[] {
          bounds[0] + bounds[2] / 20f,
          bounds[1] + bounds[3] / 20f,
          bounds[2] * 18f / 20f,
          bounds[3] * 18f / 20f
        };
  }

  /** Null preserves the original Java item viewport. */
  protected float[] itemDisplayBounds(Slot slot) {
    return null;
  }

  @Override
  protected void drawSlot(Slot slot) {
    float[] face = itemDisplayBounds(slot);
    if (face == null) {
      super.drawSlot(slot);
      return;
    }
    // UIScene::_customDrawSlotControl scales the native item viewport by its width/16.
    // Delegate drag splitting, counts and durability to the original renderer.
    GlStateManager.pushMatrix();
    GlStateManager.translate(face[0], face[1], 0);
    GlStateManager.scale(face[2] / 16f, face[3] / 16f, 1);
    GlStateManager.translate(-slot.xPos, -slot.yPos, 0);
    super.drawSlot(slot);
    GlStateManager.popMatrix();
  }

  protected final void drawInventoryHighlight(int mx, int my) {
    highlightedSlot = null;
    for (Slot slot : inventorySlots.inventorySlots) {
      int[] bounds = inventoryHighlightBounds(slot);
      if (bounds == null || !slot.canBeHovered() || !inventoryHighlightContains(slot, mx, my))
        continue;
      highlightedSlot = slot;
      float[] face = inventoryHighlightFace(slot);
      // Original 20x20 holder: one-pixel bevel surrounding its 18x18 inner face.
      // Empty equipment artwork is already drawn; actual items render in the native item pass.
      GlStateManager.pushMatrix();
      GlStateManager.translate(guiLeft + face[0], guiTop + face[1], 0);
      highlightSprite(face[2], face[3]);
      GlStateManager.popMatrix();
      break;
    }
  }

  private boolean inside(int[] bounds, int mx, int my) {
    return mx >= guiLeft + bounds[0]
        && mx < guiLeft + bounds[0] + bounds[2]
        && my >= guiTop + bounds[1]
        && my < guiTop + bounds[1] + bounds[3];
  }

  @Override
  protected boolean isPointInRegion(int x, int y, int w, int h, int mx, int my) {
    if (w == 16 && h == 16)
      for (Slot slot : inventorySlots.inventorySlots)
        if (slot.xPos == x && slot.yPos == y) {
          int[] bounds = inventoryHighlightBounds(slot);
          if (bounds != null) return inventoryHighlightContains(slot, mx, my);
          break;
        }
    return super.isPointInRegion(x, y, w, h, mx, my);
  }

  @Override
  protected void drawGradientRect(int x, int y, int right, int bottom, int start, int end) {
    if (highlightedSlot != null
        && x == highlightedSlot.xPos
        && y == highlightedSlot.yPos
        && right - x == 16
        && bottom - y == 16
        && start == 0x80ffffff
        && end == start) return;
    super.drawGradientRect(x, y, right, bottom, start, end);
  }

  @Override
  protected void handleMouseClick(Slot slot, int id, int button, ClickType type) {
    super.handleMouseClick(slot, id, button, type);
    ConsoleAudio.inventoryAction(type, button);
  }
}

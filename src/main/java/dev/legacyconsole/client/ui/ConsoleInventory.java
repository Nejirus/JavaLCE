package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import java.io.IOException;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import org.lwjgl.input.Keyboard;

/** Retains every vanilla inventory slot ID; the manual crafting grid is hidden. */
public final class ConsoleInventory extends ConsoleContainerScreen implements ControllerScreen {
  private final int[][] original;

  public ConsoleInventory(EntityPlayer player) {
    super(player.inventoryContainer);
    xSize = 215;
    ySize = 217;
    original = new int[inventorySlots.inventorySlots.size()][2];
    for (int i = 0; i < original.length; i++) {
      Slot s = inventorySlots.getSlot(i);
      original[i][0] = s.xPos;
      original[i][1] = s.yPos;
    }
  }

  @Override
  public void initGui() {
    super.initGui();
    mc.player.openContainer = inventorySlots;
    guiTop = Math.max(2, (height - ySize) / 2 - 6);
    for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) {
      Slot s = inventorySlots.getSlot(i);
      if (i <= 4) {
        s.xPos = -10000;
        s.yPos = -10000;
      } else if (i <= 8) {
        s.xPos = 66;
        s.yPos = 14 + (i - 5) * 21;
      } else if (i <= 35) {
        s.xPos = 15 + (i - 9) % 9 * 21;
        s.yPos = 117 + (i - 9) / 9 * 21;
      } else if (i <= 44) {
        s.xPos = 15 + (i - 36) * 21;
        s.yPos = 187;
      } else {
        s.xPos = 164;
        s.yPos = 78;
      }
    }
  }

  @Override
  public void onGuiClosed() {
    for (int i = 0; i < original.length; i++) {
      inventorySlots.getSlot(i).xPos = original[i][0];
      inventorySlots.getSlot(i).yPos = original[i][1];
    }
    super.onGuiClosed();
  }

  private void crafting() {
    mc.player.closeScreen();
    ConsoleScreens.craftingOrCreative();
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_C) crafting();
    else super.keyTyped(c, key);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {}

  @Override
  public int[] controllerSlotBounds(Slot slot) {
    return new int[] {slot.xPos - 2, slot.yPos - 2, 21, 21};
  }

  @Override
  protected int[] inventoryHighlightBounds(Slot slot) {
    return slot.xPos < 0 || slot.yPos < 0 ? null : controllerSlotBounds(slot);
  }

  @Override
  public void drawTexturedModalRect(int x, int y, TextureAtlasSprite sprite, int w, int h) {
    // GuiContainer otherwise paints Java's empty equipment sprite over our highlight.
    // The reference equipment artwork has already been drawn in the background pass.
    if (w == 16 && h == 16)
      for (int i : new int[] {5, 6, 7, 8, 45}) {
        Slot slot = inventorySlots.getSlot(i);
        if (!slot.getHasStack() && x == slot.xPos && y == slot.yPos) return;
      }
    super.drawTexturedModalRect(x, y, sprite, w, h);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleTheme.panel(guiLeft, guiTop, xSize, ySize);
    ConsoleTheme.sprite("gui/sprites/tiles/entity_panel", guiLeft + 90, guiTop + 13, 63, 84);
    GuiInventory.drawEntityOnScreen(
        guiLeft + 121, guiTop + 92, 35, guiLeft + 121 - mx, guiTop + 40 - my, mc.player);
    String[] armor = {"head", "chest", "legs", "feet"};
    for (int i = 5; i < inventorySlots.inventorySlots.size(); i++) {
      Slot s = inventorySlots.getSlot(i);
      int[] bounds = controllerSlotBounds(s);
      ConsoleTheme.slot(guiLeft + bounds[0], guiTop + bounds[1], bounds[2], false);
      if (!s.getHasStack() && (i <= 8 || i == 45))
        ConsoleTheme.sprite(
            "gui/sprites/container/" + (i == 45 ? "shield" : armor[i - 5]) + "_slot",
            guiLeft + s.xPos,
            guiTop + s.yPos,
            16,
            16);
    }
    drawInventoryHighlight(mx, my);
    ConsoleTheme.text("Inventory", guiLeft + 14, guiTop + 103, ConsoleTheme.DARK);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    drawDefaultBackground();
    super.drawScreen(mx, my, partial);
    ConsoleTheme.footer(
        width,
        height,
        "cross",
        "Take",
        "square",
        mc.player.inventory.getItemStack().isEmpty() ? "Split" : "Place One",
        "triangle",
        "Quick Move",
        "circle",
        "Back");
  }

  @Override
  public boolean controllerDirection(int direction) {
    return false;
  }

  @Override
  public boolean controllerButton(int button) {
    // IUIScene_AbstractContainerMenu maps Square/X to native right click: half / one.
    // ControllerMenus dispatches that click with the original slot and transaction IDs.
    return false;
  }

  @Override
  public boolean controllerPointer() {
    return true;
  }
}

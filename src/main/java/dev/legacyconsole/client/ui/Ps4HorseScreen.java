package dev.legacyconsole.client.ui;

import java.util.ArrayList;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.passive.AbstractChestHorse;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityLlama;

/** PS4 horse scene; Java's server-owned horse menu supplies the actual transactions. */
public final class Ps4HorseScreen extends Ps4ContainerScreen {
  private final AbstractHorse horse;

  public Ps4HorseScreen(GuiScreenHorseInventory original, AbstractHorse horse) {
    super(original, "HorseInventoryMenu");
    this.horse = horse;
  }

  @Override
  protected void layoutControls() {
    if (horse.canBeSaddled()) {
      place(0, "SlotSaddle");
      navigationSlot(0x4c, 0);
    }
    if (horse.wearsArmor()) {
      place(1, "SlotArmor");
      navigationSlot(0x4b, 1);
    }
    if (horse instanceof AbstractChestHorse && ((AbstractChestHorse) horse).hasChest()) {
      AbstractChestHorse chest = (AbstractChestHorse) horse;
      int columns = chest.getInventoryColumns();
      ArrayList<Ps4UiArt.Rect> cells = new ArrayList<Ps4UiArt.Rect>();
      // 0xa47400 scales the authored five-column list by the native horse's column count / 5.
      Ps4UiArt.Rect r = art.control("DonkeyInventoryList");
      for (int row = 0; row < 3; row++)
        for (int col = 0; col < columns; col++) {
          Ps4UiArt.Rect cell =
              new Ps4UiArt.Rect(
                  r.x() + col * r.w() / 5, r.y() + row * r.h() / 3, r.w() / 5, r.h() / 3);
          place(2 + row * columns + col, cell);
          cells.add(cell);
        }
      navigationGrid(0x4a, columns, cells);
    }
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    art.backgrounds();
    art.label(I18n.format("container.inventory"), "inventoryLabel");
    art.label(horse.getDisplayName().getFormattedText(), "horseinventoryText");
    drawHolders(mx, my);
    if (horse.canBeSaddled() && !inventorySlots.getSlot(0).getHasStack())
      art.emptyEquipment("Saddle_Slot_Small", 0);
    if (horse.wearsArmor() && !inventorySlots.getSlot(1).getHasStack())
      art.emptyEquipment(horse instanceof EntityLlama ? "Carpet_Slot" : "HorseArmor_Slot_Small", 0);
    float[] p = art.matrix("iggy_horse"), b = art.scene.player_bounds;
    Ps4UiArt.Rect r = art.rect(p[4] + b[0], p[5] + b[2], b[1] - b[0], b[3] - b[2]);
    Ps4Riding.Portrait portrait = Ps4Riding.DATA.portrait;
    // 0x9f6ba0: horse-specific 0.71 scale and -7.5 foot divisor, then Java's mesh/lighting adapter.
    GuiInventory.drawEntityOnScreen(
        Math.round(r.x() + r.w() / 2),
        Math.round(r.y() + r.h() + r.h() / portrait.foot_divisor),
        Math.round(r.w() / portrait.aspect * portrait.scale),
        r.x() + r.w() / 2 - mx,
        r.y() + r.h() / 2 + portrait.mouse_y * art.scale - my,
        horse);
  }

  @Override
  protected String[] actionPrompts() {
    return Ps4InventoryActions.prompts(
        getSlotUnderMouse(), mc.player.inventory.getItemStack(), mc.player);
  }

  @Override
  protected Ps4MenuNavigation.Route horseRoute(int section, int d, int x, int y) {
    return Ps4ContainerLogic.horse(
        section,
        d,
        x,
        y,
        false,
        secondaryVisible(),
        horse.wearsArmor(),
        horse.canBeSaddled(),
        horse instanceof AbstractChestHorse
            ? ((AbstractChestHorse) horse).getInventoryColumns()
            : 0);
  }

  @Override
  protected boolean secondaryVisible() {
    return horse instanceof AbstractChestHorse && ((AbstractChestHorse) horse).hasChest();
  }

  @Override
  public void drawTexturedModalRect(
      int x, int y, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, int w, int h) {
    if (w == 16 && h == 16)
      for (int i = 0; i < 2; i++) {
        net.minecraft.inventory.Slot slot = inventorySlots.getSlot(i);
        if (!slot.getHasStack() && slot.xPos == x && slot.yPos == y) return;
      }
    super.drawTexturedModalRect(x, y, sprite, w, h);
  }
}

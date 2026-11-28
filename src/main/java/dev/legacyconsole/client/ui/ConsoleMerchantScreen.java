package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.crafting.NativeTrading;
import dev.legacyconsole.network.TradeRequest;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.entity.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.village.*;
import org.lwjgl.input.*;

/** LCE offer descriptions, unavailable-offer red boxes and inventory-funded trading. */
public final class ConsoleMerchantScreen extends GuiMerchant implements ControllerScreen {
  private static final int OFFER_CELLS = 8, OFFER_X = 41;
  private final IMerchant merchant;
  private int selected, offset, seenHash, ticks;
  private int descriptionExtra;
  private java.util.List<String> description = new java.util.ArrayList<>();
  private final CraftRepeater repeater = new CraftRepeater();

  public ConsoleMerchantScreen(GuiMerchant original) {
    // Keep GuiMerchant ancestry: vanilla delivers MC|TrList only to that screen
    // type. The empty native presentation model suppresses Java's extra overlay;
    // getMerchant() below routes every actual status packet to the real model.
    super(
        Minecraft.getMinecraft().player.inventory,
        new NpcMerchant(Minecraft.getMinecraft().player, new TextComponentString("")),
        Minecraft.getMinecraft().world);
    merchant = original.getMerchant();
    inventorySlots = original.inventorySlots;
  }

  @Override
  public IMerchant getMerchant() {
    return merchant;
  }

  private MerchantRecipeList offers() {
    return merchant.getRecipes(mc.player);
  }

  @Override
  public void initGui() {
    xSize = 298;
    ySize = 180;
    super.initGui();
    buttonList.clear();
    guiTop = Math.max(4, (height - ySize) / 2);
    mc.player.openContainer = inventorySlots;
    for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) {
      Slot s = inventorySlots.getSlot(i);
      if (i < 3) {
        s.xPos = s.yPos = -1000;
        continue;
      }
      int n = i - 3;
      s.xPos = 133 + n % 9 * 16;
      s.yPos = n < 27 ? 88 + n / 9 * 16 : 144;
    }
    rebuild();
  }

  private void rebuild() {
    buttonList.clear();
    MerchantRecipeList list = offers();
    int count = list == null ? 0 : list.size();
    selected = Math.max(0, Math.min(selected, count - 1));
    if (selected < offset) offset = selected;
    if (selected >= offset + OFFER_CELLS) offset = selected - OFFER_CELLS + 1;
    layoutDescription(list);
    for (int i = 0; i < OFFER_CELLS && offset + i < count; i++) {
      ConsoleItemButton b =
          new ConsoleItemButton(
              100 + offset + i,
              guiLeft + OFFER_X + i * 27,
              guiTop + 32,
              27,
              list.get(offset + i).getItemToSell(),
              false);
      b.selected = selected == offset + i;
      b.warning = !NativeTrading.canTrade(mc.player, list.get(offset + i));
      buttonList.add(b);
    }
  }

  private void choose(int index) {
    MerchantRecipeList list = offers();
    if (list == null || list.isEmpty()) return;
    selected = Math.floorMod(index, list.size());
    repeater.cancel();
    ((ContainerMerchant) inventorySlots).setCurrentRecipeIndex(selected);
    PacketBuffer data = new PacketBuffer(Unpooled.buffer());
    data.writeInt(selected);
    mc.player.connection.sendPacket(new CPacketCustomPayload("MC|TrSel", data));
    rebuild();
    ConsoleAudio.play("focus");
  }

  private void trade() {
    MerchantRecipeList list = offers();
    if (list == null
        || selected >= list.size()
        || !NativeTrading.canTrade(mc.player, list.get(selected))
        || !mc.player.inventory.getItemStack().isEmpty()) {
      ConsoleAudio.play("fail");
      return;
    }
    LegacyConsole.NETWORK.sendToServer(new TradeRequest(inventorySlots.windowId, selected));
    repeater.press(selected, ticks);
    ConsoleAudio.play("craft");
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.enabled && b.id >= 100) {
      int index = b.id - 100;
      if (selected == index) trade();
      else choose(index);
    }
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws IOException {
    for (GuiButton b : buttonList)
      if (x >= b.xPosition
          && x < b.xPosition + b.width
          && y >= b.yPosition
          && y < b.yPosition + b.height) {
        actionPerformed(b);
        return;
      }
  }

  @Override
  public void updateScreen() {
    ticks++;
    MerchantRecipeList list = offers();
    int hash = list == null ? 0 : list.getRecipiesAsTags().hashCode();
    if (hash != seenHash) {
      seenHash = hash;
      rebuild();
    }
    for (GuiButton button : buttonList)
      if (list != null && button.id >= 100 && button.id - 100 < list.size())
        ((ConsoleItemButton) button).warning =
            !NativeTrading.canTrade(mc.player, list.get(button.id - 100));
    boolean held =
        ControllerCursor.active()
            ? ControllerInput.INSTANCE.state.held(PadState.CROSS)
            : Mouse.isButtonDown(0) || Keyboard.isKeyDown(Keyboard.KEY_RETURN);
    if (list == null
        || selected >= list.size()
        || !NativeTrading.canTrade(mc.player, list.get(selected))) repeater.cancel();
    else if (repeater.repeat(held, selected, ticks))
      LegacyConsole.NETWORK.sendToServer(new TradeRequest(inventorySlots.windowId, selected));
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleTheme.lcePanel(guiLeft, guiTop, xSize, ySize);
    MerchantRecipeList list = offers();
    MerchantRecipe selectedOffer = list == null || list.isEmpty() ? null : list.get(selected);
    ConsoleTheme.centered(
        ConsoleTheme.fit(
            merchant.getDisplayName().getUnformattedText()
                + (selectedOffer == null
                    ? ""
                    : " Offers " + selectedOffer.getItemToSell().getDisplayName()),
            xSize - 20),
        guiLeft + xSize / 2,
        guiTop + 12,
        ConsoleTheme.DARK);
    ConsoleTheme.recess(guiLeft + 15, guiTop + 72 + descriptionExtra, 108, 93);
    ConsoleTheme.recess(guiLeft + 126, guiTop + 72 + descriptionExtra, 156, 93);
    ConsoleTheme.centered(
        "Required Items", guiLeft + 69, guiTop + 77 + descriptionExtra, ConsoleTheme.DARK);
    ConsoleTheme.centered(
        "Inventory", guiLeft + 204, guiTop + 77 + descriptionExtra, ConsoleTheme.DARK);
    for (int i = 3; i < inventorySlots.inventorySlots.size(); i++) {
      Slot s = inventorySlots.getSlot(i);
      ConsoleTheme.slot(guiLeft + s.xPos, guiTop + s.yPos, 16, false);
    }
    if (list != null && !list.isEmpty()) {
      MerchantRecipe offer = list.get(selected);
      boolean[] warning = NativeTrading.costWarnings(mc.player, offer);
      required(offer.getItemToBuy(), 102 + descriptionExtra, warning[0]);
      required(offer.getSecondItemToBuy(), 133 + descriptionExtra, warning[1]);
      int shown = descriptionExtra / 10 + 1;
      int first = description.size() <= shown ? 0 : (ticks / 35) % (description.size() - shown + 1);
      for (int i = 0; i < shown && first + i < description.size(); i++)
        ConsoleTheme.text(
            description.get(first + i), guiLeft + OFFER_X, guiTop + 61 + i * 10, ConsoleTheme.DARK);
      if (offer.isRecipeDisabled())
        ConsoleTheme.sprite(
            "lce/anvil_cross", guiLeft + 97, guiTop + 95 + descriptionExtra, 15, 15);
    } else
      ConsoleTheme.centered(
          "Waiting for trade offers...", guiLeft + xSize / 2, guiTop + 62, ConsoleTheme.DARK);
    if (offset > 0)
      ConsoleTheme.sprite("gui/sprites/widget/scroll_left", guiLeft + 28, guiTop + 41, 8, 12);
    if (list != null && offset + OFFER_CELLS < list.size())
      ConsoleTheme.sprite("gui/sprites/widget/scroll_right", guiLeft + 261, guiTop + 41, 8, 12);
  }

  private void layoutDescription(MerchantRecipeList list) {
    description.clear();
    if (list != null && !list.isEmpty()) {
      ItemStack item = list.get(selected).getItemToSell();
      for (String line : TradeDescription.details(item, mc.player))
        description.addAll(fontRendererObj.listFormattedStringToWidth(line, xSize - 2 * OFFER_X));
      if (description.isEmpty())
        description.add(ConsoleTheme.fit(item.getDisplayName(), xSize - 2 * OFFER_X));
    }
    int lines =
        Math.min(Math.max(1, description.size()), Math.max(1, (height - 28 - 180) / 10 + 1));
    descriptionExtra = (lines - 1) * 10;
    ySize = 180 + descriptionExtra;
    guiTop = Math.max(4, (height - ySize) / 2);
    for (int i = 3; i < inventorySlots.inventorySlots.size(); i++) {
      Slot slot = inventorySlots.getSlot(i);
      int n = i - 3;
      slot.xPos = 133 + n % 9 * 16;
      slot.yPos = (n < 27 ? 88 + n / 9 * 16 : 144) + descriptionExtra;
    }
  }

  private void required(ItemStack item, int y, boolean warning) {
    if (item.isEmpty()) return;
    ConsoleTheme.sprite(
        warning ? "gui/sprites/container/red_icon_holder" : "lce/crafting_slot",
        guiLeft + 20,
        guiTop + y,
        27,
        27);
    ConsoleTheme.item(item, guiLeft + 25, guiTop + y + 5);
    ConsoleTheme.text(
        ConsoleTheme.fit(item.getDisplayName(), 69),
        guiLeft + 51,
        guiTop + y + 9,
        ConsoleTheme.DARK);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int x, int y) {}

  @Override
  protected boolean isPointInRegion(
      int rectX, int rectY, int rectWidth, int rectHeight, int pointX, int pointY) {
    // LCE funds offers directly from the inventory; this pane only displays it.
    return false;
  }

  @Override
  protected void handleMouseClick(Slot slot, int id, int button, ClickType type) {
    // Inventory cells in the trading presentation are read-only.
  }

  @Override
  public void drawScreen(int x, int y, float partial) {
    drawDefaultBackground();
    super.drawScreen(x, y, partial);
    ConsoleTheme.footer(width, height, "cross", "Trade", "circle", "Back");
    for (GuiButton b : buttonList)
      if (b.enabled
          && x >= b.xPosition
          && x < b.xPosition + b.width
          && y >= b.yPosition
          && y < b.yPosition + b.height) renderToolTip(((ConsoleItemButton) b).stack, x, y);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_LEFT) choose(selected - 1);
    else if (key == Keyboard.KEY_RIGHT) choose(selected + 1);
    else if (key == Keyboard.KEY_RETURN) trade();
    else super.keyTyped(c, key);
  }

  @Override
  public boolean controllerPointer() {
    return false;
  }

  @Override
  public boolean controllerDirection(int d) {
    if (d == PadState.LEFT || d == PadState.RIGHT) choose(selected + (d == PadState.LEFT ? -1 : 1));
    return true;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == PadState.L1 || b == PadState.R1) {
      choose(selected + (b == PadState.L1 ? -1 : 1));
      return true;
    }
    if (b == PadState.L2 || b == PadState.R2) {
      choose(selected + (b == PadState.L2 ? -OFFER_CELLS : OFFER_CELLS));
      return true;
    }
    if (b == PadState.L3 || b == PadState.TRIANGLE || b == PadState.SQUARE) return true;
    if (b == PadState.CROSS) {
      trade();
      return true;
    }
    return false;
  }

  @Override
  public void onGuiClosed() {
    repeater.cancel();
    super.onGuiClosed();
  }
}

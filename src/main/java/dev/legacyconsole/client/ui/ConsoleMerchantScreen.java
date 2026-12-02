package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.crafting.NativeTrading;
import dev.legacyconsole.network.TradeRequest;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.village.*;
import org.lwjgl.input.*;
import org.lwjgl.opengl.Display;

/** Original mcps4155 TradingMenu1080 and seven-column offer vector (0x8982f0, 0x939690). */
public final class ConsoleMerchantScreen extends GuiMerchant implements ControllerScreen {
  private static final int COLUMNS = 7;
  private final IMerchant merchant;
  private Ps4UiArt art;
  private final Ps4MenuInputFocus focus = new Ps4MenuInputFocus();
  private final CraftRepeater repeater = new CraftRepeater();
  private int column, offset, ticks, seenHash;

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
    MerchantRecipeList list = merchant.getRecipes(mc.player);
    return list == null ? new MerchantRecipeList() : list;
  }

  private int selected() {
    return offset + column;
  }

  private MerchantRecipe offer() {
    return selected() < offers().size() ? offers().get(selected()) : null;
  }

  private boolean available() {
    MerchantRecipe offer = offer();
    return offer != null
        && NativeTrading.canTrade(mc.player, offer)
        && mc.player.inventory.getItemStack().isEmpty();
  }

  @Override
  public void initGui() {
    art = new Ps4UiArt("TradingMenu155", width, height);
    Ps4UiArt.Rect panel = art.panelBounds();
    xSize = (int) Math.ceil(panel.w());
    ySize = (int) Math.ceil(panel.h());
    super.initGui();
    guiLeft = (int) Math.floor(art.x);
    guiTop = (int) Math.floor(art.y);
    buttonList.clear();
    mc.player.openContainer = inventorySlots;
    for (Slot slot : inventorySlots.inventorySlots) slot.xPos = slot.yPos = -10000;
  }

  private Ps4UiArt.Rect cell(int column) {
    return art.cell("TradingBar", column, 0, COLUMNS, 1);
  }

  private float[] selectorPosition() {
    float[] row = art.matrix("TradingBar");
    Ps4UiArt.Sprite frame = Ps4UiArt.DATA.sprites.get("v155:Craft_Highlight_L_Small");
    return Ps4TradingLayout.selection(
        row[4], row[5], Math.round(50 * row[3]), frame.size[0], frame.size[1], column);
  }

  private Ps4UiArt.Rect inventory(int index) {
    return art.cell(
        index < 9 ? "HotBar" : "Inventory",
        index % 9,
        index < 9 ? 0 : (index - 9) / 9,
        9,
        index < 9 ? 1 : 3);
  }

  private void choose(int next) {
    // Host mouse/keyboard adapter to the native column/scroll-offset pair. Empty cells remain
    // selectable.
    next = Math.max(0, Math.min(next, Math.max(COLUMNS, offers().size()) - 1));
    if (next < offset) offset = next;
    if (next >= offset + COLUMNS) offset = next - COLUMNS + 1;
    column = next - offset;
    repeater.cancel();
    if (next < offers().size()) {
      ((ContainerMerchant) inventorySlots).setCurrentRecipeIndex(next);
      PacketBuffer data = new PacketBuffer(Unpooled.buffer());
      data.writeInt(next);
      mc.player.connection.sendPacket(new CPacketCustomPayload("MC|TrSel", data));
    }
    ConsoleAudio.play("focus");
  }

  private void trade() {
    if (!available()) {
      ConsoleAudio.play("fail");
      return;
    }
    LegacyConsole.NETWORK.sendToServer(new TradeRequest(inventorySlots.windowId, selected()));
    repeater.press(selected(), ticks);
    ConsoleAudio.play("craft");
  }

  @Override
  public void updateScreen() {
    ticks++;
    MerchantRecipeList list = offers();
    int hash = list.getRecipiesAsTags().hashCode();
    // 0x8982f0 clamps the scroll offset when the offer vector shrinks; keep the selector column.
    if (hash != seenHash) {
      seenHash = hash;
      offset = Math.max(0, Math.min(offset, list.size() - COLUMNS));
    }
    boolean held =
        ControllerCursor.active()
            ? ControllerInput.INSTANCE.state.held(PadState.CROSS)
            : Mouse.isButtonDown(0) || Keyboard.isKeyDown(Keyboard.KEY_RETURN);
    if (!available() || !Display.isActive()) repeater.cancel();
    else if (repeater.repeat(held, selected(), ticks))
      LegacyConsole.NETWORK.sendToServer(new TradeRequest(inventorySlots.windowId, selected()));
  }

  private void slot(ItemStack item, Ps4UiArt.Rect bounds, boolean missing) {
    art.image("v155:" + (missing ? "IconHolderRed_1x1border" : "IconHolder_1x1border"), bounds);
    art.item(item, bounds);
    if (missing && !item.isEmpty()) {
      float[] w =
          Ps4ItemGeometry.warning(bounds.x(), bounds.y(), bounds.w(), bounds.h(), art.scale);
      art.image("v155:Warning", new Ps4UiArt.Rect(w[0], w[1], w[2], w[3]));
    }
  }

  private void label(String text, String control, String style) {
    Ps4UiArt.Label l = Ps4UiArt.DATA.typography.get("v155:" + style);
    float[] m = art.matrix(control);
    // Java's font has no FUI text-field gutter. Match the authored inventory
    // slot inset so the label clears the recessed panel's left bevel.
    float textX = control.equals("InventoryLabel") ? art.matrix("Inventory")[4] : m[4];
    art.text(
        text,
        art.rect(
            textX + l.matrix[4] + l.bounds[0],
            m[5] + l.matrix[5] + l.bounds[2],
            (l.bounds[1] - l.bounds[0]) * m[0],
            l.bounds[3] - l.bounds[2]),
        ConsolePackPalette.color(style, Integer.rotateRight((int) l.color, 8)),
        l.alignment == 2,
        l.font_size / 10);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    art.backgrounds();
    MerchantRecipe offer = offer();
    String title = merchant.getDisplayName().getUnformattedText();
    // Original 0x8982f0 combines the merchant name with the localized offer name.
    if (offer != null) title += " offers " + offer.getItemToSell().getDisplayName();
    label(title, "VillagerText", "FJ_Label_Black_Centered");
    label("Required Items", "RequiredLabel", "FJ_Label_Black_Centered");
    label("Inventory", "InventoryLabel", "FJ_LabelBlack");
    for (int i = 0; i < COLUMNS; i++) {
      int index = offset + i;
      MerchantRecipe value = index < offers().size() ? offers().get(index) : null;
      slot(
          value == null ? ItemStack.EMPTY : value.getItemToSell(),
          cell(i),
          value != null && !NativeTrading.canTrade(mc.player, value));
    }
    Ps4UiArt.Sprite highlight = Ps4UiArt.DATA.sprites.get("v155:Craft_Highlight_L_Small");
    float[] selector = selectorPosition();
    art.image(
        "v155:Craft_Highlight_L_Small",
        art.rect(selector[0], selector[1], highlight.size[0], highlight.size[1]));
    for (int i = 0; i < 36; i++)
      slot(mc.player.inventory.mainInventory.get(i), inventory(i), false);
    boolean[] missing =
        offer == null ? new boolean[2] : NativeTrading.costWarnings(mc.player, offer);
    ItemStack first = offer == null ? ItemStack.EMPTY : offer.getItemToBuy(),
        second = offer == null ? ItemStack.EMPTY : offer.getSecondItemToBuy();
    slot(first, art.control("Request1"), missing[0]);
    slot(second, art.control("Request2"), missing[1]);
    label(first.isEmpty() ? "" : first.getDisplayName(), "Request1Label", "FJ_Label_SmallBlack");
    label(second.isEmpty() ? "" : second.getDisplayName(), "Request2Label", "FJ_Label_SmallBlack");
    if (offset > 0) arrow("ScrollLeft", "scrollLeft");
    if (offset + COLUMNS < offers().size()) arrow("ScrollRight", "scrollRight");
  }

  private void arrow(String control, String symbol) {
    float[] m = art.matrix(control);
    Ps4UiArt.Sprite sprite = Ps4UiArt.DATA.sprites.get("v155:" + symbol);
    art.image(
        "v155:" + symbol,
        art.rect(m[4] - 9 * m[0], m[5] - 16 * m[3], sprite.size[0] * m[0], sprite.size[1] * m[3]));
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int x, int y) {}

  @Override
  protected boolean isPointInRegion(int x, int y, int w, int h, int mx, int my) {
    return false;
  }

  @Override
  protected void handleMouseClick(Slot slot, int id, int button, ClickType type) {}

  @Override
  protected void renderToolTip(ItemStack stack, int x, int y) {
    // Trading is an offer selector. Its read-only inventory has no item cursor
    // or hover cards; only the selected offer owns an information panel.
  }

  private void description() {
    MerchantRecipe offer = offer();
    if (offer == null) return;
    List<String> lines = new ArrayList<>();
    // FJ_HtmlTextPanel imports the graphics-file small label. Runtime item
    // description HTML supplies the foreground color; the black template is not used.
    Ps4UiArt.Label style = Ps4UiArt.DATA.typography.get("v155:FJ_Label_Black_Small");
    float textWidth = style.bounds[1] - style.bounds[0];
    for (String text : TradeDescription.details(offer.getItemToSell(), mc.player))
      lines.addAll(fontRendererObj.listFormattedStringToWidth(text, (int) (textWidth / 2)));
    if (lines.isEmpty()) return;
    float[] selector = selectorPosition();
    Ps4UiArt.Sprite highlight = Ps4UiArt.DATA.sprites.get("v155:Craft_Highlight_L_Small");
    // Original FJ_HtmlTextPanel::setText, 0x6b5270: grow by 0.8 glyph heights
    // horizontally / one glyph vertically, then inset by 0.35 / 0.5 glyph heights.
    // 1.11 FontRenderer draws an eight-unit character quad, including Unicode.
    Ps4PointerPanelLayout.Panel layout =
        Ps4PointerPanelLayout.layout(
            textWidth, lines.size() * style.font_size, 8 * style.font_size / 10, true);
    float w = layout.width, h = layout.height;
    float[] position =
        Ps4TradingLayout.description(
            selector[0], selector[1], highlight.size[0], highlight.size[1], column, COLUMNS, w, h);
    Ps4UiArt.Panel panel = Ps4UiArt.DATA.panels.get("v155:FJ_PointerTextPanel");
    float[] last = panel.pieces.get(8).rect;
    art.panel(
        "v155:FJ_PointerTextPanel",
        position[0],
        position[1],
        w / (last[0] + last[2]),
        h / (last[1] + last[3]));
    for (int i = 0; i < lines.size(); i++)
      art.text(
          lines.get(i),
          art.rect(
              position[0] + layout.textX,
              position[1] + layout.textY + i * style.font_size,
              textWidth,
              style.font_size),
          0xffffffff,
          false,
          style.font_size / 10);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    drawDefaultBackground();
    super.drawScreen(mx, my, partial);
    focus.observe(mx, my);
    boolean selection = focus.focused(ControllerCursor.active(), cell(column).contains(mx, my));
    if (selection && available())
      ConsoleTheme.footer(width, height, "cross", "Trade", "circle", "Back");
    else ConsoleTheme.footer(width, height, "circle", "Back");
    GlStateManager.pushMatrix();
    GlStateManager.translate(0, 0, 400);
    description();
    GlStateManager.popMatrix();
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws IOException {
    focus.mouse();
    if (button != 0) return;
    for (int i = 0; i < COLUMNS; i++)
      if (cell(i).contains(x, y)) {
        if (column == i) trade();
        else choose(offset + i);
        return;
      }
    if (art.control("ScrollLeft").inset(-20 * art.scale).contains(x, y))
      choose(selected() - COLUMNS);
    else if (art.control("ScrollRight").inset(-20 * art.scale).contains(x, y))
      choose(selected() + COLUMNS);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    focus.keyboard();
    if (key == Keyboard.KEY_LEFT) choose(selected() - 1);
    else if (key == Keyboard.KEY_RIGHT) choose(selected() + 1);
    else if (key == Keyboard.KEY_RETURN) trade();
    else super.keyTyped(c, key);
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) choose(selected() + (wheel > 0 ? -1 : 1));
  }

  @Override
  public boolean controllerPointer() {
    return false;
  }

  @Override
  public boolean controllerDirection(int d) {
    if (d == PadState.LEFT || d == PadState.RIGHT)
      choose(selected() + (d == PadState.LEFT ? -1 : 1));
    return true;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == PadState.CROSS) {
      trade();
      return true;
    }
    if (b == PadState.L1 || b == PadState.R1) {
      choose(selected() + (b == PadState.L1 ? -1 : 1));
      return true;
    }
    if (b == PadState.L2 || b == PadState.R2) {
      choose(selected() + (b == PadState.L2 ? -COLUMNS : COLUMNS));
      return true;
    }
    return b == PadState.TRIANGLE || b == PadState.SQUARE || b == PadState.L3;
  }

  @Override
  public void onGuiClosed() {
    repeater.cancel();
    super.onGuiClosed();
  }
}

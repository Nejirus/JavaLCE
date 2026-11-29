package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.client.gui.inventory.*;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.*;

/** LCE ItemPickerMenu/TabSpec presentation with Minecraft's native creative transactions. */
public final class ConsoleCreativeScreen extends ConsoleContainerScreen
    implements ControllerScreen {
  private static final Method TAB =
      ReflectionHelper.findMethod(
          GuiContainerCreative.class, "setCurrentCreativeTab", "func_147050_b", CreativeTabs.class);
  private static final Method CLICK =
      ReflectionHelper.findMethod(
          GuiContainerCreative.class,
          "handleMouseClick",
          "func_184098_a",
          Slot.class,
          int.class,
          int.class,
          ClickType.class);
  private final GuiContainerCreative nativeGui;
  private final ConsoleCreativeContainer picker;
  private List<ConsoleCreativeCatalog.Tab> tabs;
  private List<ItemStack> displayItems;
  private final int[] tabPages = new int[8];
  private int tab, page, stickDirection, stickTicks;
  private boolean carryingCreativeItem;
  private int returnCatalogSlot, lastHotbarSlot;
  private boolean initialized, editingSearch, draggingScroll;
  private String query = "";

  public ConsoleCreativeScreen(EntityPlayer player) {
    this(player, new ConsoleCreativeContainer(player));
  }

  private ConsoleCreativeScreen(EntityPlayer player, ConsoleCreativeContainer picker) {
    super(picker);
    this.picker = picker;
    nativeGui = new GuiContainerCreative(player);
  }

  private void call(Method method, Object... args) {
    try {
      method.invoke(nativeGui, args);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Native creative transaction failed", e);
    }
  }

  @Override
  public void initGui() {
    editingSearch = false;
    if (initialized) {
      IContainerListener listener =
          ReflectionHelper.getPrivateValue(
              GuiContainerCreative.class, nativeGui, "listener", "field_147059_E");
      mc.player.inventoryContainer.removeListener(listener);
    }
    nativeGui.setWorldAndResolution(mc, width, height);
    call(TAB, CreativeTabs.BUILDING_BLOCKS);
    initialized = true;
    super.initGui();
    mc.player.openContainer = picker;
    ySize = Math.min(212, height - 58);
    xSize = Math.min(ySize >= 210 ? 321 : 270, width - 8);
    guiLeft = (width - xSize) / 2;
    guiTop = Math.max(35, (height - ySize + 20) / 2);
    if (tabs == null) tabs = ConsoleCreativeCatalog.build();
    buttonList.clear();
    layout();
    rebuildItems();
  }

  private void layout() {
    int step = ySize >= 210 ? 27 : 22, firstY = ySize >= 210 ? 32 : 26;
    for (int i = 0; i < CreativePage.SIZE; i++) {
      Slot s = picker.getSlot(i);
      s.xPos = (ySize >= 210 ? 18 : 15) + i % 10 * step;
      s.yPos = firstY + i / 10 * step;
    }
    int start = (xSize - 9 * step) / 2 + (ySize >= 210 ? 5 : 3);
    for (int i = 0; i < 9; i++) {
      Slot s = picker.getSlot(CreativePage.SIZE + i);
      s.xPos = start + i * step;
      s.yPos = ySize - 29;
    }
  }

  private void rebuildItems() {
    displayItems = new ArrayList<>();
    if (query.isEmpty()) displayItems.addAll(tabs.get(tab).items);
    else {
      String term = query.toLowerCase(Locale.ROOT);
      Set<String> seen = new HashSet<>();
      for (ConsoleCreativeCatalog.Tab t : tabs)
        for (ItemStack s : t.items)
          if (s.getDisplayName().toLowerCase(Locale.ROOT).contains(term)
              && seen.add(s.serializeNBT().toString())) displayItems.add(s);
    }
    fill();
  }

  private int pages() {
    return CreativePage.count(displayItems.size());
  }

  private void fill() {
    page = Math.max(0, Math.min(page, pages() - 1));
    tabPages[tab] = page;
    // TabSpec::populateMenu: page offset, fill fifty slots, clear the remainder.
    for (int i = 0; i < CreativePage.SIZE; i++) {
      int index = page * CreativePage.SIZE + i;
      picker.catalog.setInventorySlotContents(
          i, index < displayItems.size() ? displayItems.get(index).copy() : ItemStack.EMPTY);
    }
  }

  private void choose(int next) {
    tab = Math.floorMod(next, tabs.size());
    query = "";
    page = tabPages[tab];
    rebuildItems();
    ConsoleAudio.play("tab");
  }

  private void scroll(int delta) {
    int before = page;
    page = Math.max(0, Math.min(page + delta, pages() - 1));
    if (page != before) {
      fill();
      ConsoleAudio.play("focus");
    }
  }

  private int scrollTop() {
    return guiTop + 25;
  }

  private int scrollHeight() {
    return ySize >= 210 ? 135 : 109;
  }

  private void scrollBar(int my) {
    // UIScene_CreativeMenu::ScrollBar rounds normalized pointer position to a tab page.
    page =
        CreativePage.at(
            (my - scrollTop() - 8) / (float) (scrollHeight() - 16), displayItems.size());
    fill();
  }

  private void search() {
    editingSearch = true;
    mc.displayGuiScreen(
        new ConsoleKeyboard(
            this,
            "Search Items",
            query,
            v -> {
              query = v;
              page = 0;
            }));
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleTheme.portion("lce/creative_panel", guiLeft, guiTop - 34, xSize, 34, 0, 0, 643, 68);
    ConsoleTheme.portion("lce/creative_panel", guiLeft, guiTop, xSize, ySize, 0, 68, 643, 422);
    float scale = xSize / 643f;
    ConsoleTheme.lceTab(
        "lce/creative_tab_" + (tab == 0 ? "left" : tab == 7 ? "right" : "middle"),
        guiLeft + tab * 80 * scale,
        guiTop - 35.5f,
        scale,
        0);
    for (int i = 0; i < tabs.size(); i++)
      ConsoleTheme.sprite(
          "gui/sprites/icon/" + tabs.get(i).icon,
          guiLeft + i * xSize / 8 + (xSize / 8 - 24) / 2,
          guiTop - 29,
          24,
          24);
    ConsoleTheme.centered(
        ConsoleTheme.fit(query.isEmpty() ? tabs.get(tab).title : "Search: " + query, xSize - 26),
        guiLeft + xSize / 2,
        guiTop + 9,
        ConsoleTheme.DARK);
    for (Slot s : picker.inventorySlots) {
      boolean compact = ySize < 210;
      int pad = compact ? 3 : 5, size = compact ? 22 : 27;
      ConsoleTheme.sprite(
          "lce/crafting_slot", guiLeft + s.xPos - pad, guiTop + s.yPos - pad, size, size);
    }
    int sx = guiLeft + xSize - 25, sy = scrollTop(), sh = scrollHeight();
    ConsoleTheme.sprite("gui/sprites/tiles/square_recessed_panel", sx, sy, 13, sh);
    int thumb = sy + (pages() > 1 ? Math.round(page * (sh - 16) / (float) (pages() - 1)) : 0);
    ConsoleTheme.panel(sx - 1, thumb, 16, 16);
    if (page > 0) ConsoleTheme.sprite("gui/sprites/widget/scroll_up", sx, sy - 10, 13, 7);
    if (page < pages() - 1)
      ConsoleTheme.sprite("gui/sprites/widget/scroll_down", sx, sy + sh + 4, 13, 7);
    ConsoleTheme.text(
        (page + 1) + "/" + pages(), guiLeft + 9, guiTop + ySize - 15, ConsoleTheme.DARK);
    drawInventoryHighlight(mx, my);
  }

  @Override
  public int[] controllerSlotBounds(Slot slot) {
    int size = ySize < 210 ? 22 : 27, pad = ySize < 210 ? 3 : 5;
    return new int[] {slot.xPos - pad, slot.yPos - pad, size, size};
  }

  @Override
  protected int[] inventoryHighlightBounds(Slot slot) {
    return controllerSlotBounds(slot);
  }

  @Override
  protected float[] inventoryHighlightFace(Slot slot) {
    int[] bounds = controllerSlotBounds(slot);
    // Crafting_SlotLarge.png has a 3px bevel on each side of its 54px holder.
    float inset = bounds[2] / 18f, inner = bounds[2] * 48f / 54f;
    return new float[] {bounds[0] + inset, bounds[1] + inset, inner, inner};
  }

  @Override
  protected float[] itemDisplayBounds(Slot slot) {
    return inventoryHighlightFace(slot);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int mx, int my) {}

  private void pointToSlot(int index) {
    Slot slot = picker.getSlot(index);
    int[] r = controllerSlotBounds(slot);
    ControllerMenus.pointAt(guiLeft + r[0] + r[2] / 2, guiTop + r[1] + r[3] / 2);
  }

  @Override
  public float[] floatingItemBounds(int x, int y) {
    return Ps4ItemGeometry.creativeCarried(x + 8, y + 8, ySize < 210 ? 22 : 27);
  }

  private void nativeClick(Slot visible, int id, int button, ClickType type) {
    Slot actual = null;
    int nativeId = id;
    if (visible != null) {
      if (visible.slotNumber < CreativePage.SIZE) {
        actual = nativeGui.inventorySlots.getSlot(0);
        actual.putStack(visible.getStack().copy());
      } else actual = nativeGui.inventorySlots.getSlot(45 + visible.slotNumber - CreativePage.SIZE);
      nativeId = actual.slotNumber;
    }
    call(CLICK, actual, nativeId, button, type);
  }

  @Override
  protected void handleMouseClick(Slot slot, int id, int button, ClickType type) {
    creativeClick(slot, id, button, type);
    ConsoleAudio.inventoryAction(type, button);
  }

  private void creativeClick(Slot slot, int id, int button, ClickType type) {
    if (slot == null && id == -999) {
      // LCE handleOutsideClicked: drop the carried stack, or one item with right click.
      ItemStack carried = mc.player.inventory.getItemStack();
      if (!carried.isEmpty()) {
        ItemStack dropped = carried.splitStack(button == 0 ? carried.getCount() : 1);
        mc.playerController.sendPacketDropItem(dropped);
        if (carried.isEmpty()) mc.player.inventory.setItemStack(ItemStack.EMPTY);
      }
      return;
    }
    if (slot != null
        && slot.slotNumber < CreativePage.SIZE
        && (type == ClickType.PICKUP || type == ClickType.CLONE || type == ClickType.QUICK_MOVE)) {
      if (button == 1 && type == ClickType.PICKUP) {
        clearHotbar();
        return;
      }
      if (slot.getStack().isEmpty()) return;
      // 0xa35ff0 clones to the cursor first. Instant placement is allowed only
      // when 0xa36890 finds a complete merge or an empty quick-select cell.
      mc.player.inventory.setItemStack(
          Ps4CreativeHotbar.take(slot.getStack(), type != ClickType.PICKUP));
      carryingCreativeItem = true;
      returnCatalogSlot = slot.slotNumber;
      int target =
          Ps4CreativeHotbar.findRoom(
              mc.player.inventory.mainInventory, mc.player.inventory.getItemStack());
      if (target >= 0) {
        Slot destination = picker.getSlot(CreativePage.SIZE + target);
        creativeClick(destination, destination.slotNumber, 0, ClickType.PICKUP);
      } else if (ControllerCursor.active()) pointToSlot(CreativePage.SIZE + lastHotbarSlot);
      return;
    }
    nativeClick(slot, id, button, type);
    if (slot != null && slot.slotNumber >= CreativePage.SIZE && carryingCreativeItem) {
      lastHotbarSlot = slot.slotNumber - CreativePage.SIZE;
      mc.player.inventory.setItemStack(ItemStack.EMPTY);
      mc.player.inventory.setItemStack(ItemStack.EMPTY);
      carryingCreativeItem = false;
      if (ControllerCursor.active()) pointToSlot(returnCatalogSlot);
    }
  }

  private void clearHotbar() {
    for (int i = 0; i < 9; i++) {
      mc.player.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
      mc.playerController.sendSlotPacket(ItemStack.EMPTY, 36 + i);
    }
    ConsoleAudio.play("confirm");
  }

  @Override
  protected void mouseClicked(int mx, int my, int button) throws IOException {
    if (button == 0 && my >= guiTop - 35 && my < guiTop && mx >= guiLeft && mx < guiLeft + xSize) {
      choose(Math.min(7, (mx - guiLeft) * 8 / xSize));
      return;
    }
    if (button == 0
        && mx >= guiLeft + xSize - 29
        && mx < guiLeft + xSize - 5
        && my >= scrollTop() - 11
        && my < scrollTop() + scrollHeight() + 12) {
      if (my < scrollTop()) scroll(-1);
      else if (my >= scrollTop() + scrollHeight()) scroll(1);
      else {
        draggingScroll = true;
        scrollBar(my);
      }
      return;
    }
    super.mouseClicked(mx, my, button);
  }

  @Override
  protected void mouseReleased(int mx, int my, int button) {
    if (!ControllerCursor.active() || !ControllerInput.INSTANCE.state.held(PadState.CROSS))
      draggingScroll = false;
    super.mouseReleased(mx, my, button);
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    if (Mouse.getEventDWheel() != 0) scroll(Mouse.getEventDWheel() > 0 ? -1 : 1);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_TAB) {
      choose(tab + (isShiftKeyDown() ? -1 : 1));
      return;
    }
    if (key == Keyboard.KEY_F) {
      search();
      return;
    }
    if (key == Keyboard.KEY_PRIOR || key == Keyboard.KEY_NEXT) {
      scroll(key == Keyboard.KEY_PRIOR ? -1 : 1);
      return;
    }
    super.keyTyped(c, key);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    if (draggingScroll) {
      if (Mouse.isButtonDown(0)
          || ControllerCursor.active() && ControllerInput.INSTANCE.state.held(PadState.CROSS))
        scrollBar(my);
      else draggingScroll = false;
    }
    drawDefaultBackground();
    super.drawScreen(mx, my, partial);
    ConsoleTheme.footer(
        width,
        height,
        Ps4CreativePrompts.prompts(
            getSlotUnderMouse(),
            mc.player.inventory.getItemStack(),
            mc.player,
            mx < guiLeft || mx >= guiLeft + xSize || my < guiTop || my >= guiTop + ySize));
  }

  @Override
  public void updateScreen() {
    if (!mc.playerController.isInCreativeMode())
      mc.displayGuiScreen(new ConsoleInventory(mc.player));
  }

  @Override
  public void onGuiClosed() {
    if (!editingSearch) nativeGui.onGuiClosed();
    if (mc.player != null && mc.player.openContainer == picker)
      mc.player.openContainer = mc.player.inventoryContainer;
  }

  @Override
  public boolean controllerPointer() {
    return true;
  }

  @Override
  public boolean controllerDirection(int direction) {
    return false;
  }

  @Override
  public void controllerOpened() {
    ControllerMenus.pointAt(guiLeft + 28, guiTop + picker.getSlot(0).yPos + 8);
  }

  @Override
  public void controllerTick(PadState state, PadState previous) {
    float axis = ClientConfig.cursorStick == 1 ? state.ly : state.ry;
    int direction = ClientConfig.cursorStick == 2 || Math.abs(axis) < .65f ? 0 : axis > 0 ? -1 : 1;
    if (direction != stickDirection) stickTicks = 0;
    else stickTicks++;
    if (direction != 0 && (stickTicks == 0 || stickTicks >= 8 && stickTicks % 3 == 0))
      scroll(direction);
    stickDirection = direction;
  }

  @Override
  public boolean controllerButton(int button) {
    if (button == PadState.L1 || button == PadState.R1) {
      choose(tab + (button == PadState.L1 ? -1 : 1));
      return true;
    }
    if (button == PadState.L2 || button == PadState.R2) {
      scroll(button == PadState.L2 ? -1 : 1);
      return true;
    }
    if (button == PadState.TRIANGLE) {
      Slot slot = getSlotUnderMouse();
      if (slot != null && slot.slotNumber < CreativePage.SIZE && slot.getStack().isStackable())
        handleMouseClick(slot, slot.slotNumber, 0, ClickType.CLONE);
      return true;
    }
    if (button == PadState.L3) {
      search();
      return true;
    }
    if (button == PadState.SQUARE) {
      clearHotbar();
      return true;
    }
    return false;
  }
}

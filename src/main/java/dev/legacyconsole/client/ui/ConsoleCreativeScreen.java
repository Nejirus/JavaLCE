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
  private Ps4MenuArt art;
  private float cellSize;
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
    art=new Ps4MenuArt("CreativeMenu",width,height);
    xSize=Math.round(965*art.scale);ySize=Math.round(735*art.scale);
    guiLeft=Math.round(art.rootX());guiTop=Math.round(art.rootY());
    cellSize=81*art.scale;
    if (tabs == null) tabs = ConsoleCreativeCatalog.build();
    buttonList.clear();
    layout();
    rebuildItems();
  }

  private void layout() {
    float[] catalog=art.control("containerList",50,50),hotbar=art.control("hotbarList",50,50);
    for(int i=0;i<CreativePage.SIZE+9;i++) {
      Slot slot=picker.getSlot(i);
      float[] list=i<CreativePage.SIZE?catalog:hotbar;
      int index=i<CreativePage.SIZE?i:i-CreativePage.SIZE;
      slot.xPos=Math.round(list[0]-guiLeft+index%(i<CreativePage.SIZE?10:9)*cellSize+cellSize/20);
      slot.yPos=Math.round(list[1]-guiTop+(i<CreativePage.SIZE?index/10:0)*cellSize+cellSize/20);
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
    return Math.round(art.py(art.scene.root[1]+186));
  }

  private int scrollHeight() {
    return Math.round(405*art.scale);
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
    art.group("BackgroundPanel");
    float rx=art.scene.root[0],ry=art.scene.root[1];
    String[] icons={"structures","decoration","Redstone_and_Transport","Materials","food","tools","brewing","misc"};
    art.widget("skinHDGraphicsInGame:Tab_Creative8_"+(tab==0?"L":tab==7?"R":"M"),
        rx+tab*120,ry+(tab==0?-2:0),125,117);
    art.widget("skinHDGraphicsInGame:icon_"+icons[tab],rx+tab*120+(tab==7?26:25),
        ry+(tab==0?24:26),72,72);
    art.label(query.isEmpty()?tabs.get(tab).title:"Search: "+query,rx+36,ry+132,850,"FJ_Label_Black",ConsoleTheme.DARK);
    for(Slot slot:picker.inventorySlots) {
      int[] r=controllerSlotBounds(slot);
      Ps4MenuArt.widgetAt("skinHDGraphicsInGame:IconHolder_1x1border",
          guiLeft+r[0],guiTop+r[1],cellSize,cellSize);
    }
    art.widget("skinHDGraphics:FJ_SquareRecessedPanel",rx+894,ry+186,32,403);
    float thumb=pages()>1?page*(405-48f)/(pages()-1):0;
    art.widget("skinHDGraphics:FJ_panel9Grid_16",rx+885,ry+183+thumb,48,48);
    if(page>0)art.widget("skinHDGraphics:scrollUp",rx+910,ry+164,48,33);
    if(page+1<pages())art.widget("skinHDGraphics:scrollDown",rx+910,ry+612,48,33);
    art.label((page+1)+"/"+pages(),rx+717.4f,ry+595,180,"FJ_Label_Black_Small",ConsoleTheme.DARK);
    drawInventoryHighlight(mx, my);
  }

  @Override
  public int[] controllerSlotBounds(Slot slot) {
    int index=slot.slotNumber;
    float[] list=art.control(index<CreativePage.SIZE?"containerList":"hotbarList",50,50);
    int cell=index<CreativePage.SIZE?index:index-CreativePage.SIZE;
    int columns=index<CreativePage.SIZE?10:9;
    return new int[]{Math.round(list[0]-guiLeft+cell%columns*cellSize),
        Math.round(list[1]-guiTop+(index<CreativePage.SIZE?cell/10:0)*cellSize),
        Math.round(cellSize),Math.round(cellSize)};
  }

  @Override protected void highlightSprite(float width,float height) {
    Ps4MenuArt.widgetAt("skinHDGraphicsInGame:SlotHighlight",0,0,width,height);
  }

  @Override
  protected int[] inventoryHighlightBounds(Slot slot) {
    return controllerSlotBounds(slot);
  }

  @Override
  protected float[] inventoryHighlightFace(Slot slot) {
    int[] bounds = controllerSlotBounds(slot);
    float border=Math.round(81/20f)*art.scale;
    return new float[]{bounds[0]+border,bounds[1]+border,cellSize-2*border,cellSize-2*border};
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
    return Ps4ItemGeometry.creativeCarried(x + 8, y + 8, cellSize);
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
    if (button == 0 && my >= guiTop && my < guiTop+117*art.scale && mx >= guiLeft && mx < guiLeft + xSize) {
      choose(Math.min(7, (mx - guiLeft) * 8 / xSize));
      return;
    }
    if (button == 0
        && mx >= art.px(art.scene.root[0]+885)
        && mx < art.px(art.scene.root[0]+945)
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
    Ps4MenuArt.backdrop(width,height);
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

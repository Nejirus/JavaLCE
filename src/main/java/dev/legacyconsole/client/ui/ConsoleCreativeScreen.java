package dev.legacyconsole.client.ui;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.player.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.server.*;
import net.minecraft.client.resources.language.*;
import net.minecraft.client.sounds.*;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.model.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.vehicle.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.saveddata.maps.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.flat.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.*;
import net.minecraft.resources.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.server.IntegratedServer;
import dev.legacyconsole.port.*;
import dev.legacyconsole.port.Gui;
import dev.legacyconsole.port.GlStateManager;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import dev.legacyconsole.port.ReflectionHelper;

import dev.legacyconsole.client.ClientConfig;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;



/** Native PS4 1.95 CreativeMenu1080 display list and Java creative transactions. */
public final class ConsoleCreativeScreen extends ConsoleContainerScreen
    implements ControllerScreen {
  private static final Method TAB =
      ReflectionHelper.findMethod(
          GuiContainerCreative.class, "setCurrentCreativeTab", "func_147050_b", CreativeModeTab.class);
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
  private int tab, page, stickDirection, stickTicks, lastHotbarSlot;
  private boolean initialized, editingSearch, draggingScroll;
  private boolean carryingCreativeItem;
  private int returnCatalogSlot;
  private String query = "";

  public ConsoleCreativeScreen(Player player) {
    this(player, new ConsoleCreativeContainer(player));
  }

  private ConsoleCreativeScreen(Player player, ConsoleCreativeContainer picker) {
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
      mc.player.inventoryMenu.removeSlotListener(nativeGui.listener);
    }
    nativeGui.setWorldAndResolution(mc, width, height);
    call(TAB, CreativeModeTab.TAB_BUILDING_BLOCKS);
    initialized = true;
    // Keep one authored layout; the shared transform fits the reference scale
    // to the window instead of substituting different-sized compact icons.
    super.initGui();
    mc.player.containerMenu = picker;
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
      slot.x=Math.round(list[0]-guiLeft+index%(i<CreativePage.SIZE?10:9)*cellSize+cellSize/20);
      slot.y=Math.round(list[1]-guiTop+(i<CreativePage.SIZE?index/10:0)*cellSize+cellSize/20);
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
          if (s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(term)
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
      picker.catalog.setItem(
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
    return Math.round(art.py(art.scene.root[1]+183));
  }

  private int scrollHeight() {
    return Math.round(405*art.scale);
  }

  private void scrollBar(int my) {
    // UIScene_CreativeMenu::ScrollBar rounds normalized pointer position to a tab page.
    page =
        CreativePage.at(
            (my - scrollTop() - 24*art.scale) / (scrollHeight() - 48*art.scale), displayItems.size());
    fill();
  }

  private void search() {
    editingSearch = true;
    mc.setScreen(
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
    for(Slot slot:picker.slots) {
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
    int index=slot.index;
    float[] list=art.control(index<CreativePage.SIZE?"containerList":"hotbarList",50,50);
    int cell=index<CreativePage.SIZE?index:index-CreativePage.SIZE;
    int columns=index<CreativePage.SIZE?10:9;
    return new int[]{Math.round(list[0]-guiLeft+cell%columns*cellSize),
        Math.round(list[1]-guiTop+(index<CreativePage.SIZE?cell/10:0)*cellSize),
        Math.round(cellSize),Math.round(cellSize)};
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

  @Override protected void highlightSprite(float width,float height) {
    Ps4MenuArt.widgetAt("skinHDGraphicsInGame:SlotHighlight",0,0,width,height);
  }

  @Override
  protected float[] itemDisplayBounds(Slot slot) {
    return inventoryHighlightFace(slot);
  }

  @Override public float[] floatingItemBounds(int x,int y) {
    return Ps4ItemGeometry.creativeCarried(x+8,y+8,cellSize);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int mx, int my) {}

  private void nativeClick(Slot visible, int id, int button, ClickType type) {
    Slot actual = null;
    int nativeId = id;
    if (visible != null) {
      if (visible.index < CreativePage.SIZE) {
        actual = nativeGui.inventorySlots.getSlot(0);
        actual.set(visible.getItem().copy());
      } else actual = nativeGui.inventorySlots.getSlot(45 + visible.index - CreativePage.SIZE);
      nativeId = actual.index;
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
      ItemStack carried = picker.getCarried();
      if (!carried.isEmpty()) {
        ItemStack dropped = carried.split(button == 0 ? carried.getCount() : 1);
        mc.gameMode.handleCreativeModeItemDrop(dropped);
        if (carried.isEmpty()) picker.setCarried(ItemStack.EMPTY);
      }
      return;
    }
    if (slot != null && slot.index < CreativePage.SIZE
        && (type == ClickType.PICKUP || type == ClickType.CLONE || type == ClickType.QUICK_MOVE)) {
      if (button == 1 && type == ClickType.PICKUP) { clearHotbar(); return; }
      if(slot.getItem().isEmpty())return;
      // 0xa35ff0 clones to the cursor first. Instant placement is allowed only
      // when 0xa36890 finds a complete merge or an empty quick-select cell.
      picker.setCarried(Ps4CreativeHotbar.take(slot.getItem(),type!=ClickType.PICKUP));
      carryingCreativeItem=true;returnCatalogSlot=slot.index;
      int target=Ps4CreativeHotbar.findRoom(mc.player.getInventory().items,picker.getCarried());
      if(target>=0) {
        Slot destination=picker.getSlot(CreativePage.SIZE+target);
        creativeClick(destination,destination.index,0,ClickType.PICKUP);
      }else if(ControllerCursor.active())pointToSlot(CreativePage.SIZE+lastHotbarSlot);
      return;
    }
    nativeClick(slot, id, button, type);
    if(slot!=null&&slot.index>=CreativePage.SIZE&&carryingCreativeItem) {
      lastHotbarSlot=slot.index-CreativePage.SIZE;
      picker.setCarried(ItemStack.EMPTY);nativeGui.inventorySlots.setCarried(ItemStack.EMPTY);
      carryingCreativeItem=false;
      if(ControllerCursor.active())pointToSlot(returnCatalogSlot);
    }
  }

  private void clearHotbar() {
    for (int i = 0; i < 9; i++) {
      mc.player.getInventory().setItem(i, ItemStack.EMPTY);
      mc.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, 36 + i);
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
        && mx < art.px(art.scene.root[0]+958)
        && my >= art.py(art.scene.root[1]+164)
        && my < art.py(art.scene.root[1]+645)) {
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
    ConsoleTheme.footer(width,height,creativeActionPrompts(mx,my));
  }

  private String[] creativeActionPrompts(int mx,int my){
    return Ps4CreativePrompts.prompts(getSlotUnderMouse(),picker.getCarried(),mc.player,
        mx<guiLeft||mx>=guiLeft+xSize||my<guiTop||my>=guiTop+ySize);
  }
  private void pointToSlot(int index) {
    float[] r=consoleSlotBounds(picker.getSlot(index));
    ControllerMenus.pointAt(Math.round(r[0]+r[2]/2),Math.round(r[1]+r[3]/2));
  }

  @Override
  public void updateScreen() {
    if (!mc.gameMode.hasInfiniteItems())
      mc.setScreen(new ConsoleInventory(mc.player));
  }

  @Override
  public void onGuiClosed() {
    if (!editingSearch) nativeGui.onGuiClosed();
    if (mc.player != null && mc.player.containerMenu == picker)
      mc.player.containerMenu = mc.player.inventoryMenu;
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
    pointToSlot(0);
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
      Slot s = getSlotUnderMouse();
      if (s != null && s.index < CreativePage.SIZE && s.getItem().isStackable())
        handleMouseClick(s, s.index, 0, ClickType.CLONE);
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

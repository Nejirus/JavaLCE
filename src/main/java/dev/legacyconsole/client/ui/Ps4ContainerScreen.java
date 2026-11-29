package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.ControllerMenus;
import dev.legacyconsole.client.input.ControllerScreen;
import dev.legacyconsole.client.input.PadState;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

/** FUI slot lists mapped to Java's synchronized menu slots. */
abstract class Ps4ContainerScreen extends ConsoleContainerScreen implements ControllerScreen {
  private final String sceneName;
  protected Ps4UiArt art;
  protected final Map<Integer, Ps4UiArt.Rect> holders = new HashMap<>();

  private static final class Section {
    final int columns, rows;
    final List<Ps4UiArt.Rect> cells;

    Section(int columns, int rows, List<Ps4UiArt.Rect> cells) {
      this.columns = columns;
      this.rows = rows;
      this.cells = cells;
    }
  }

  private final Map<Integer, Section> sections = new LinkedHashMap<>();

  Ps4ContainerScreen(GuiContainer original, String scene) {
    this(original.inventorySlots, scene);
  }

  Ps4ContainerScreen(Container menu, String scene) {
    super(menu);
    sceneName = scene;
  }

  @Override
  public void initGui() {
    art = new Ps4UiArt(sceneName, width, height);
    Ps4UiArt.Rect panel = art.panelBounds();
    xSize = (int) Math.ceil(panel.w());
    ySize = (int) Math.ceil(panel.h());
    super.initGui();
    guiLeft = (int) Math.floor(art.x);
    guiTop = (int) Math.floor(art.y);
    mc.player.openContainer = inventorySlots;
    holders.clear();
    buttonList.clear();
    sections.clear();
    for (Slot slot : inventorySlots.inventorySlots) {
      slot.xPos = slot.yPos = -10000;
      if (slot.inventory != mc.player.inventory) continue;
      int index = slot.getSlotIndex();
      if (index >= 36) continue;
      place(
          slot.slotNumber,
          index < 9
              ? art.cell("hotbarList", index, 0, 9, 1)
              : art.cell("inventoryList", (index - 9) % 9, (index - 9) / 9, 9, 3));
    }
    layoutControls();
    int hotbar;
    switch (sceneName) {
      case "BrewingStandMenu":
        hotbar = 0x29;
        break;
      case "EnchantingMenu":
        hotbar = 0x21;
        break;
      case "BeaconMenu":
        hotbar = 0x38;
        break;
      case "AnvilMenu":
        hotbar = 0x31;
        break;
      case "FurnaceMenu":
        hotbar = 4;
        break;
      case "HorseInventoryMenu":
        hotbar = 0x48;
        break;
      case "InventoryMenu":
        hotbar = 10;
        break;
      case "ChestMenu":
      case "ChestMenu155":
      case "ChestLargeMenu":
        hotbar = 0;
        break;
      default:
        throw new IllegalStateException(sceneName);
    }
    for (int i = 0; i < 2; i++) {
      List<Ps4UiArt.Rect> cells = new ArrayList<>();
      int rows = i == 0 ? 1 : 3;
      for (int row = 0; row < rows; row++)
        for (int col = 0; col < 9; col++)
          cells.add(art.cell(i == 0 ? "hotbarList" : "inventoryList", col, row, 9, rows));
      sections.put(hotbar + i, new Section(9, rows, cells));
    }
  }

  protected abstract void layoutControls();

  protected Ps4MenuNavigation.Route horseRoute(int section, int d, int x, int y) {
    throw new IllegalStateException(sceneName);
  }

  protected final void navigationGrid(int section, String control, int columns, int rows) {
    List<Ps4UiArt.Rect> cells = new ArrayList<>();
    for (int row = 0; row < rows; row++)
      for (int column = 0; column < columns; column++)
        cells.add(art.cell(control, column, row, columns, rows));
    sections.put(section, new Section(columns, rows, cells));
  }

  protected final void navigationGrid(int section, int columns, List<Ps4UiArt.Rect> cells) {
    sections.put(section, new Section(columns, cells.size() / columns, new ArrayList<>(cells)));
  }

  protected final void navigationSlot(int section, int slot) {
    Ps4UiArt.Rect r = holders.get(slot);
    sections.put(
        section,
        new Section(
            1,
            1,
            java.util.Collections.singletonList(
                new Ps4UiArt.Rect(guiLeft + r.x(), guiTop + r.y(), r.w(), r.h()))));
  }

  protected final void navigationButton(int section, Ps4UiArt.Rect bounds) {
    sections.put(section, new Section(0, 0, java.util.Collections.singletonList(bounds)));
  }

  protected boolean secondaryVisible() {
    return true;
  }

  protected final void place(int index, String control) {
    place(index, art.control(control));
  }

  protected final void place(int index, Ps4UiArt.Rect r) {
    Ps4UiArt.Rect local = new Ps4UiArt.Rect(r.x() - guiLeft, r.y() - guiTop, r.w(), r.h());
    holders.put(index, local);
    Slot slot = inventorySlots.getSlot(index);
    float[] viewport =
        Ps4ItemGeometry.viewport(local.x(), local.y(), local.w(), local.h(), art.scale);
    slot.xPos = Math.round(viewport[0]);
    slot.yPos = Math.round(viewport[1]);
  }

  @Override
  protected int[] inventoryHighlightBounds(Slot slot) {
    Ps4UiArt.Rect r = holders.get(slot.slotNumber);
    if (r == null) return null;
    return new int[] {
      (int) Math.floor(r.x()),
      (int) Math.floor(r.y()),
      (int) Math.ceil(r.x() + r.w()) - (int) Math.floor(r.x()),
      (int) Math.ceil(r.y() + r.h()) - (int) Math.floor(r.y())
    };
  }

  @Override
  protected boolean inventoryHighlightContains(Slot slot, int mx, int my) {
    Ps4UiArt.Rect r = holders.get(slot.slotNumber);
    return r != null && r.contains(mx - guiLeft, my - guiTop);
  }

  @Override
  protected float[] inventoryHighlightFace(Slot slot) {
    Ps4UiArt.Rect r = holders.get(slot.slotNumber);
    if (r == null) return null;
    return new float[] {r.x() + r.w() / 20, r.y() + r.h() / 20, r.w() * .9f, r.h() * .9f};
  }

  @Override
  protected float[] itemDisplayBounds(Slot slot) {
    Ps4UiArt.Rect r = holders.get(slot.slotNumber);
    return r == null ? null : Ps4ItemGeometry.viewport(r.x(), r.y(), r.w(), r.h(), art.scale);
  }

  @Override
  public float[] floatingItemBounds(int x, int y) {
    return Ps4ItemGeometry.carried(x + 8, y + 8, art.scale);
  }

  @Override
  protected void highlightSprite(float w, float h) {
    ConsoleTheme.spriteAt(
        "ps4/workstations/" + (sceneName.endsWith("155") ? "v155/" : "") + "slothighlight",
        0,
        0,
        w,
        h);
  }

  @Override
  public float[] controllerSlotBoundsExact(Slot slot) {
    Ps4UiArt.Rect r = holders.get(slot.slotNumber);
    return r == null
        ? ControllerScreen.super.controllerSlotBoundsExact(slot)
        : new float[] {r.x(), r.y(), r.w(), r.h()};
  }

  protected void drawHolders(int mx, int my) {
    for (Ps4UiArt.Rect r : holders.values())
      art.image(
          (sceneName.endsWith("155") ? "v155:" : "") + "IconHolder_1x1border",
          new Ps4UiArt.Rect(guiLeft + r.x(), guiTop + r.y(), r.w(), r.h()));
    drawInventoryHighlight(mx, my);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int x, int y) {}

  protected String[] actionPrompts() {
    String[] inventory = containerActionPrompts();
    if (getSlotUnderMouse() == null && mc.player.inventory.getItemStack().isEmpty())
      for (net.minecraft.client.gui.GuiButton button : buttonList)
        if (button.visible && button.enabled && button.isMouseOver()) {
          String[] out = new String[inventory.length + 2];
          out[0] = "cross";
          out[1] = "Select";
          System.arraycopy(inventory, 0, out, 2, inventory.length);
          return out;
        }
    return inventory;
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    ConsoleTheme.footer(width, height, actionPrompts());
  }

  @Override
  public boolean controllerPointer() {
    return true;
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (sections.isEmpty()) return true;
    int current = -1, cell = 0;
    double distance = Double.POSITIVE_INFINITY;
    float px = ControllerMenus.pointerX(), py = ControllerMenus.pointerY();
    for (Map.Entry<Integer, Section> entry : sections.entrySet())
      for (int i = 0; i < entry.getValue().cells.size(); i++) {
        Ps4UiArt.Rect r = entry.getValue().cells.get(i);
        double dx = px - (r.x() + r.w() / 2), dy = py - (r.y() + r.h() / 2), d = dx * dx + dy * dy;
        if (d < distance) {
          distance = d;
          current = entry.getKey();
          cell = i;
        }
      }
    Section from = sections.get(current);
    int d =
        direction == PadState.UP
            ? 1
            : direction == PadState.DOWN ? 2 : direction == PadState.LEFT ? 3 : 4;
    int x = from.columns > 0 ? cell % from.columns : 0,
        y = from.columns > 0 ? cell / from.columns : 0;
    if (d == 1) y--;
    else if (d == 2) y++;
    else if (d == 3) x--;
    else x++;
    Ps4UiArt.Rect target;
    if (x >= 0 && y >= 0 && x < from.columns && y < from.rows)
      target = from.cells.get(y * from.columns + x);
    else {
      Ps4MenuNavigation.Route route;
      switch (sceneName) {
        case "BrewingStandMenu":
          route = Ps4MenuNavigation.brewing(current, d, x, false);
          break;
        case "EnchantingMenu":
          route = Ps4MenuNavigation.enchanting(current, d, x, false);
          break;
        case "BeaconMenu":
          route = Ps4MenuNavigation.beacon(current, d, x, false, secondaryVisible());
          break;
        case "AnvilMenu":
          route = Ps4MenuNavigation.anvil(current, d, x, false);
          break;
        case "FurnaceMenu":
          route = Ps4MenuNavigation.furnace(current, d, x, false);
          break;
        case "HorseInventoryMenu":
          route = horseRoute(current, d, x, y);
          break;
        case "InventoryMenu":
          route = Ps4ContainerLogic.inventory(current, d, x, y, false);
          break;
        case "ChestMenu":
        case "ChestMenu155":
        case "ChestLargeMenu":
          route = Ps4ContainerLogic.chest(current, d, false);
          break;
        default:
          throw new IllegalStateException(sceneName);
      }
      Section to = sections.get(route.section());
      if (to == null) return true;
      int[] position = Ps4MenuNavigation.position(current, route, d, x, y, to.columns, to.rows);
      int index = to.columns == 0 ? 0 : position[1] * to.columns + position[0];
      target = to.cells.get(Math.max(0, Math.min(to.cells.size() - 1, index)));
    }
    ControllerMenus.pointAt(
        Math.round(target.x() + target.w() / 2), Math.round(target.y() + target.h() / 2));
    ConsoleAudio.play("focus");
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    return false;
  }
}

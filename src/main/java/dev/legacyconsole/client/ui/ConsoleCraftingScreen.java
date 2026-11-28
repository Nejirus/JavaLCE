package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.crafting.*;
import dev.legacyconsole.network.CraftRequest;
import java.io.IOException;
import java.util.*;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Horizontal recipe families, with variants above/below the focused console recipe. */
public final class ConsoleCraftingScreen extends ConsoleContainerScreen
    implements ControllerScreen {
  private final ConsoleContainer container;
  private List<ConsoleRecipeGroups.Group> groups = new ArrayList<>();
  private final Map<Long, Boolean> available = new HashMap<>();
  private final Map<Integer, Integer> variants = new HashMap<>();
  private int tab,
      selected,
      offset,
      columns,
      inventoryHash = Integer.MIN_VALUE,
      seenRevision,
      ticks;
  private boolean onlyCraftable, inventoryFocus;
  private int selectionOffset;
  private LceCraftingView view = LceCraftingView.INVENTORY;
  private static final int[] PERSONAL_TABS = {0, 1, 2, 4, 5, 6}, TABLE_TABS = {0, 1, 2, 3, 4, 5, 6};

  private int[] tabs() {
    return container.table ? TABLE_TABS : PERSONAL_TABS;
  }

  private int tabIndex() {
    int[] tabs = tabs();
    for (int i = 0; i < tabs.length; i++) if (tabs[i] == tab) return i;
    return 0;
  }

  private String result = "";
  private int resultUntil;
  private int split, spacing;
  private final CraftRepeater repeater = new CraftRepeater();
  private int repeatSource; // 1 gamepad, 2 mouse, 3 Enter

  private void craftPress(int batches, int source) {
    RecipeCatalog.Entry e = entry();
    if (e == null) return;
    request(batches);
    if (batches == 1 && Boolean.TRUE.equals(available.get(e.key))) {
      repeater.press(e.key, ticks);
      repeatSource = source;
    } else repeater.cancel();
  }

  private int inputSource() {
    return ControllerCursor.active()
            && dev.legacyconsole.client.input.ControllerInput.INSTANCE.state.held(PadState.CROSS)
        ? 1
        : 2;
  }

  public ConsoleCraftingScreen(ConsoleContainer container) {
    super(container);
    this.container = container;
    ySize = 196;
  }

  @Override
  public void initGui() {
    xSize = Math.min(container.table ? 344 : 295, width - 8);
    ySize = Math.min(211, height - 54);
    super.initGui();
    guiTop = Math.max(35, (height - ySize + 12) / 2);
    split = container.table ? 156 : 132;
    columns = Math.max(1, (xSize - 20) / 27);
    spacing = 16;
    for (int i = 0; i < container.inventorySlots.size(); i++) {
      Slot s = container.inventorySlots.get(i);
      s.xPos = (container.table ? 176 : 139) + i % 9 * spacing;
      s.yPos = i < 27 ? gridTop() - (ySize >= 210 ? 4 : 0) + i / 9 * 16 : gridTop() + 52;
    }
    buttonList.clear();
    mc.player.openContainer = container;
    ConsoleCraftingTypes.add(buttonList, guiLeft, guiTop, 0, 5);
    refresh();
  }

  private int gridTop() {
    return ySize >= 210 ? 132 : 114;
  }

  private int rowStart() {
    // Original PNG row bounds: table x=21, personal x=26 (at 2:1 scale).
    return container.table ? 13 : 15;
  }

  private int outputX() {
    return container.table ? 114 : 89;
  }

  private int outputY() {
    return gridTop() + (container.table ? 16 : 10);
  }

  private int hashInventory() {
    int hash = 1;
    for (ItemStack s : mc.player.inventory.mainInventory)
      hash =
          31 * hash
              + (s.isEmpty()
                  ? 0
                  : Objects.hash(
                      Item.getIdFromItem(s.getItem()),
                      s.getMetadata(),
                      s.getCount(),
                      s.getTagCompound()));
    return hash;
  }

  private void refresh() {
    RecipeCatalog.Entry old = entry();
    List<RecipeCatalog.Entry> recipes = new ArrayList<>();
    available.clear();
    for (RecipeCatalog.Entry e : RecipeCatalog.entries())
      if (e.fits(container.table)) {
        boolean ready = e.allocate(mc.player.inventory.mainInventory) != null;
        available.put(e.key, ready);
        if (!onlyCraftable || ready) recipes.add(e);
      }
    groups = ConsoleRecipeGroups.build(recipes, tab);
    selected = Math.max(0, Math.min(selected, groups.size() - 1));
    if (old != null)
      for (int i = 0; i < groups.size(); i++)
        for (int j = 0; j < groups.get(i).recipes.size(); j++)
          if (groups.get(i).recipes.get(j).key == old.key) {
            selected = i;
            variants.put(
                groups.get(i).id, Math.floorMod(j - selectionOffset, groups.get(i).recipes.size()));
          }
    if (group() == null
        || group().recipes.size() < 2
        || (group().recipes.size() == 2 && selectionOffset < 0)) selectionOffset = 0;
    visibleSelection();
    inventoryHash = hashInventory();
  }

  private ConsoleRecipeGroups.Group group() {
    return groups.isEmpty() ? null : groups.get(Math.min(selected, groups.size() - 1));
  }

  private RecipeCatalog.Entry entry() {
    ConsoleRecipeGroups.Group g = group();
    return g == null
        ? null
        : g.recipes.get(
            Math.floorMod(variants.getOrDefault(g.id, 0) + selectionOffset, g.recipes.size()));
  }

  private void visibleSelection() {
    if (selected < offset) offset = selected;
    if (selected >= offset + columns) offset = selected - columns + 1;
    offset = Math.max(0, Math.min(offset, Math.max(0, groups.size() - columns)));
  }

  private void move(int delta) {
    if (groups.isEmpty()) return;
    selected = Math.floorMod(selected + delta, groups.size());
    inventoryFocus = false;
    selectionOffset = 0;
    visibleSelection();
    ConsoleAudio.play("focus");
  }

  private void variant(int delta) {
    ConsoleRecipeGroups.Group g = group();
    if (g == null || g.recipes.size() < 2) return;
    int next = Math.max(g.recipes.size() > 2 ? -1 : 0, Math.min(1, selectionOffset + delta));
    if (next == selectionOffset)
      variants.put(g.id, Math.floorMod(variants.getOrDefault(g.id, 0) + delta, g.recipes.size()));
    selectionOffset = next;
    ConsoleAudio.play("focus");
  }

  private void category(int delta) {
    int[] tabs = tabs();
    tab = tabs[Math.floorMod(tabIndex() + delta, tabs.length)];
    selectionOffset = 0;
    selected = offset = 0;
    inventoryFocus = false;
    groups.clear();
    refresh();
    ConsoleAudio.play("tab");
  }

  private void craftingType(int type) {
    if (!mc.player.inventory.getItemStack().isEmpty()) {
      ConsoleAudio.play("fail");
      return;
    }
    mc.displayGuiScreen(new ConsoleSpecialCrafting(container, type));
  }

  private void filter() {
    onlyCraftable = !onlyCraftable;
    refresh();
    ConsoleAudio.play("focus");
  }

  private void toggleInventory() {
    inventoryFocus = !inventoryFocus;
    if (inventoryFocus) {
      view = LceCraftingView.INVENTORY;
      ControllerMenus.pointAt(guiLeft + split + 19, guiTop + 134);
      ControllerCursor.navigation();
    } else ControllerCursor.navigation();
  }

  private void cycleView() {
    if (!mc.player.inventory.getItemStack().isEmpty()) {
      ConsoleAudio.play("fail");
      return;
    }
    view = view.next();
    inventoryFocus = false;
    repeater.cancel();
    ConsoleAudio.play("focus");
  }

  @Override
  protected void drawSlot(Slot slot) {
    if (view == LceCraftingView.INVENTORY) super.drawSlot(slot);
  }

  @Override
  protected boolean isPointInRegion(int x, int y, int w, int h, int mx, int my) {
    return view == LceCraftingView.INVENTORY && super.isPointInRegion(x, y, w, h, mx, my);
  }

  private void request(int batches) {
    RecipeCatalog.Entry e = entry();
    if (e == null || !Boolean.TRUE.equals(available.get(e.key))) {
      ConsoleAudio.play("fail");
      return;
    }
    if (!mc.player.inventory.getItemStack().isEmpty()) {
      result = "Put down the held stack first";
      resultUntil = ticks + 60;
      ConsoleAudio.play("fail");
      return;
    }
    LegacyConsole.NETWORK.sendToServer(new CraftRequest(container.windowId, e.key, batches));
  }

  @Override
  public void updateScreen() {
    super.updateScreen();
    ticks++;
    RecipeCatalog.Entry selectedRecipe = entry();
    boolean held =
        repeatSource == 1
            ? ControllerInput.INSTANCE.state.held(PadState.CROSS)
            : repeatSource == 2
                ? Mouse.isButtonDown(0)
                : Keyboard.isKeyDown(Keyboard.KEY_RETURN)
                    || Keyboard.isKeyDown(Keyboard.KEY_NUMPADENTER);
    if (inventoryFocus || !org.lwjgl.opengl.Display.isActive() || selectedRecipe == null)
      repeater.cancel();
    else if (repeater.repeat(held, selectedRecipe.key, ticks)) {
      if (Boolean.TRUE.equals(available.get(selectedRecipe.key))) request(1);
      else repeater.cancel();
    }
    if (ticks % 5 == 0 && hashInventory() != inventoryHash) refresh();
    if (seenRevision != container.revision) {
      seenRevision = container.revision;
      if (container.status != NativeCrafting.OK) repeater.cancel();
      result =
          container.status == NativeCrafting.OK
              ? "Crafted " + container.crafted + " items"
              : container.status == NativeCrafting.MISSING
                  ? "Missing ingredients"
                  : container.status == NativeCrafting.FULL
                      ? "Inventory is full"
                      : "Recipe unavailable";
      resultUntil = ticks + 55;
      ConsoleAudio.play(container.status == NativeCrafting.OK ? "craft" : "fail");
      refresh();
    }
  }

  private void recipeIcon(RecipeCatalog.Entry e, int x, int y, int size, boolean highlight) {
    net.minecraft.client.renderer.GlStateManager.pushMatrix();
    net.minecraft.client.renderer.GlStateManager.translate(container.table ? -.5f : 0, 0, 0);
    // LCE's panel and vertical selector already contain the complete slot artwork.
    // A second icon holder here creates the erroneous square inside each square.
    ItemStack preview = e.output.copy();
    preview.setCount(1); // LCE customDraw disables decorations on the horizontal/vertical previews.
    ConsoleTheme.centeredItem(preview, x, y, size, size, 16);
    if (!Boolean.TRUE.equals(available.get(e.key))) {
      // IUIScene_CraftingMenu uses alpha 16/31 for unavailable previews. Compositing
      // the original slot grey over the item gives that fade without another border.
      net.minecraft.client.renderer.GlStateManager.pushMatrix();
      net.minecraft.client.renderer.GlStateManager.translate(
          x + (size - 16) / 2f, y + (size - 16) / 2f, 0);
      drawRect(0, 0, 16, 16, 0x7b8b8b8b);
      net.minecraft.client.renderer.GlStateManager.popMatrix();
    }
    if (highlight) {
      net.minecraft.client.renderer.GlStateManager.translate(-.5f, -.5f, 0);
      ConsoleTheme.sprite("lce/crafting_highlight", x - 6, y - 6, 36, 36);
    }
    net.minecraft.client.renderer.GlStateManager.popMatrix();
  }

  private void drawGroup(int gi, int x, int cy, boolean focus) {
    ConsoleRecipeGroups.Group g = groups.get(gi);
    int vi = Math.floorMod(variants.getOrDefault(g.id, 0), g.recipes.size());

    if (focus && g.recipes.size() > 1) {
      net.minecraft.client.renderer.GlStateManager.pushMatrix();
      // The selector's 54px cell begins at source x=13; align it with the panel's row cell.
      net.minecraft.client.renderer.GlStateManager.translate(container.table ? -1f : -.5f, 0, 0);
      ConsoleTheme.sprite(
          "lce/" + (g.recipes.size() > 2 ? "crafting_selector" : "crafting_selector_two"),
          x - 8,
          cy - (g.recipes.size() > 2 ? 53 : 26),
          40,
          g.recipes.size() > 2 ? 129 : 102);
      net.minecraft.client.renderer.GlStateManager.popMatrix();
      if (g.recipes.size() > 2)
        recipeIcon(
            g.recipes.get(Math.floorMod(vi - 1, g.recipes.size())),
            x,
            cy - 27,
            23,
            selectionOffset == -1);
      recipeIcon(g.recipes.get((vi + 1) % g.recipes.size()), x, cy + 27, 23, selectionOffset == 1);
    }
    recipeIcon(g.recipes.get(vi), x, cy, 23, focus && selectionOffset == 0);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleCraftingTypes.draw(buttonList, false);
    String panel = container.table ? "lce/crafting_panel" : "lce/crafting_panel_personal";
    // The final source column is the 1px shadow fringe; the row's true width
    // is 688/590px. Cropping only that fringe gives exact 2:1 cell placement.
    int sourceWidth = container.table ? 688 : 590;
    ConsoleTheme.portion(panel, guiLeft, guiTop - 34, xSize, 34, 0, 0, sourceWidth, 68);
    // Keep the source's 54px row holders square at every GUI scale. Only the
    // empty band and lower recesses compress when the screen is short.
    int recessY = gridTop() - 25;
    ConsoleTheme.portion(panel, guiLeft, guiTop, xSize, 70, 0, 68, sourceWidth, 140);
    ConsoleTheme.portion(panel, guiLeft, guiTop + 70, xSize, recessY - 70, 0, 208, sourceWidth, 74);
    ConsoleTheme.portion(
        panel, guiLeft, guiTop + recessY, xSize, ySize - recessY, 0, 282, sourceWidth, 208);
    int[] tabs = tabs();
    int ti = tabIndex();
    float scale = xSize / (float) sourceWidth;
    ConsoleTheme.lceTab(
        "lce/crafting_tab_" + (ti == 0 ? "left" : ti == tabs.length - 1 ? "right" : "middle"),
        guiLeft + (98 * ti - 3) * scale,
        guiTop - 35f,
        scale,
        3);
    ConsoleCraftingTypes.draw(buttonList, true);
    for (int i = 0; i < tabs.length; i++)
      ConsoleTheme.sprite(
          "gui/sprites/icon/" + ConsoleRecipeGroups.ICONS[tabs[i]],
          guiLeft + i * xSize / tabs.length + (xSize / tabs.length - 24) / 2,
          guiTop - 28,
          24,
          24);
    ConsoleTheme.centered(
        ConsoleRecipeGroups.NAMES[tab], guiLeft + xSize / 2, guiTop + 10, ConsoleTheme.DARK);
    int cx = guiLeft + rowStart(), cy = guiTop + 38;
    for (int i = 0; i < columns; i++) {
      int gi = offset + i, x = cx + i * 27;
      if (gi < groups.size() && (gi != selected || inventoryFocus)) drawGroup(gi, x, cy, false);
    }
    // The 36px selector overlaps 27px columns: paint the focused family last.
    if (!inventoryFocus && !groups.isEmpty())
      drawGroup(selected, cx + (selected - offset) * 27, cy, true);
    if (groups.isEmpty())
      ConsoleTheme.centered("No recipes", guiLeft + xSize / 2, cy + 8, ConsoleTheme.DARK);
    if (offset > 0)
      ConsoleTheme.sprite("gui/sprites/widget/scroll_left", guiLeft + 3, cy + 8, 6, 11);
    if (offset + columns < groups.size())
      ConsoleTheme.sprite("gui/sprites/widget/scroll_right", guiLeft + xSize - 8, cy + 8, 6, 11);
    RecipeCatalog.Entry e = entry();
    int headingY = guiTop + Math.max(recessY + 4, 103);
    ConsoleTheme.centered(
        e == null
            ? ConsoleRecipeGroups.NAMES[tab]
            : ConsoleTheme.fit(e.output.getDisplayName(), split - 20),
        guiLeft + (container.table ? 81 : 69),
        headingY,
        ConsoleTheme.DARK);
    ConsoleTheme.centered(
        view.title, guiLeft + (container.table ? 247 : 215), headingY, ConsoleTheme.DARK);
    if (e != null) {
      int grid = container.table ? 3 : 2,
          gx = guiLeft + (grid == 3 ? 12 : 14),
          gy = guiTop + gridTop() + (grid == 3 ? 0 : 5);
      for (int cell = 0; cell < grid * grid; cell++)
        ConsoleTheme.slot(gx + cell % grid * 23, gy + cell / grid * 23, 23, false);
      for (int cell = 0; cell < e.cells.size(); cell++) {
        RecipeCatalog.Ingredient ingredient = e.cells.get(cell);
        if (ingredient.alternatives.isEmpty()) continue;
        ItemStack sample =
            ingredient
                .alternatives
                .get((int) ((mc.getSystemTime() / 1000) % ingredient.alternatives.size()))
                .copy();
        if (sample.getMetadata() == OreDictionary.WILDCARD_VALUE) sample.setItemDamage(0);
        sample.setCount(1);
        int col = e.shapeless ? cell % grid : cell % e.width,
            row = e.shapeless ? cell / grid : cell / e.width;
        boolean has = false;
        for (ItemStack stack : mc.player.inventory.mainInventory)
          if (ingredient.matches(stack)) {
            has = true;
            break;
          }
        if (!has)
          ConsoleTheme.sprite(
              "gui/sprites/container/red_icon_holder", gx + col * 23, gy + row * 23, 23, 23);
        ConsoleTheme.item(sample, gx + col * 23 + 3, gy + row * 23 + 3);
      }
      ConsoleTheme.sprite(
          "gui/sprites/container/small_arrow",
          guiLeft + (container.table ? 87 : 68),
          guiTop + outputY() + 7,
          16,
          16);
      ConsoleTheme.slot(guiLeft + outputX(), guiTop + outputY(), 36, false);
      ConsoleTheme.item(e.output, guiLeft + outputX() + 10, guiTop + outputY() + 10);
    }
    if (view == LceCraftingView.INVENTORY) {
      for (Slot slot : container.inventorySlots)
        ConsoleTheme.slot(guiLeft + slot.xPos, guiTop + slot.yPos, 16, false);
    } else if (view == LceCraftingView.DESCRIPTION
        && e != null
        && Boolean.TRUE.equals(available.get(e.key))) {
      String description =
          LceCraftingDescriptions.get(
              Item.getIdFromItem(e.output.getItem()), e.output.getMetadata());
      int x = guiLeft + split + 12, y = guiTop + gridTop() - 2;
      int availableWidth = xSize - split - 22;
      List<String> lines = fontRendererObj.listFormattedStringToWidth(description, availableWidth);
      int rows = Math.max(0, (guiTop + ySize - 9 - y) / 9);
      for (int i = 0; i < Math.min(rows, lines.size()); i++)
        fontRendererObj.drawString(lines.get(i), x, y + i * 9, ConsoleTheme.DARK);
    } else if (view == LceCraftingView.INGREDIENTS && e != null) drawIngredientList(e);
  }

  /** The original right panel groups ingredient counts into its four description slots. */
  private void drawIngredientList(RecipeCatalog.Entry entry) {
    Map<String, ItemStack> items = new LinkedHashMap<>();
    for (RecipeCatalog.Ingredient ingredient : entry.cells) {
      if (ingredient.alternatives.isEmpty()) continue;
      List<String> alternatives = new ArrayList<>();
      for (ItemStack stack : ingredient.alternatives)
        alternatives.add(
            Item.getIdFromItem(stack.getItem())
                + ":"
                + stack.getMetadata()
                + ":"
                + stack.getTagCompound());
      Collections.sort(alternatives);
      String key = alternatives.toString();
      if (items.containsKey(key)) items.get(key).grow(1);
      else {
        ItemStack sample = ingredient.alternatives.get(0).copy();
        sample.setCount(1);
        if (sample.getMetadata() == OreDictionary.WILDCARD_VALUE) sample.setItemDamage(0);
        items.put(key, sample);
      }
    }
    int row = 0, x = guiLeft + split + 12, y = guiTop + gridTop() - 3;
    for (ItemStack sample : items.values()) {
      if (row == 4) break;
      ConsoleTheme.item(sample, x, y + row * 18);
      ConsoleTheme.text(
          ConsoleTheme.fit(sample.getDisplayName(), xSize - split - 36),
          x + 20,
          y + row * 18 + 4,
          ConsoleTheme.DARK);
      row++;
    }
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int x, int y) {}

  @Override
  public void drawScreen(int mx, int my, float partial) {
    drawDefaultBackground();
    super.drawScreen(mx, my, partial);
    if (inventoryFocus)
      ConsoleTheme.footer(
          width,
          height,
          "cross",
          "Take",
          "circle",
          "Back",
          "square",
          "Split",
          "triangle",
          "Quick Move");
    else {
      RecipeCatalog.Entry recipe = entry();
      ConsoleTheme.footer(
          width,
          height,
          view.prompts(recipe != null && Boolean.TRUE.equals(available.get(recipe.key))));
    }
    if (ticks < resultUntil && container.status != NativeCrafting.OK)
      ConsoleTheme.centered(result, width / 2, guiTop + 94, ConsoleTheme.DARK);
    int[] tabs = tabs();
    for (int i = 0; i < tabs.length; i++)
      if (mx >= guiLeft + i * xSize / tabs.length
          && mx < guiLeft + (i + 1) * xSize / tabs.length
          && my >= guiTop - 34
          && my < guiTop)
        drawHoveringText(Collections.singletonList(ConsoleRecipeGroups.NAMES[tabs[i]]), mx, my);
  }

  @Override
  protected void mouseClicked(int x, int y, int b) throws IOException {
    for (net.minecraft.client.gui.GuiButton button : buttonList)
      if (button.id >= 900
          && x >= button.xPosition
          && x < button.xPosition + button.width
          && y >= button.yPosition
          && y < button.yPosition + button.height) {
        if (button.id > 900) craftingType(button.id - 900);
        return;
      }
    if (y >= guiTop - 34 && y < guiTop && x >= guiLeft && x < guiLeft + xSize) {
      int count = tabs().length, next = 0;
      while (next + 1 < count && x >= guiLeft + (next + 1) * xSize / count) next++;
      category(next - tabIndex());
      return;
    }
    for (int i = 0; i < columns && offset + i < groups.size(); i++) {
      int sx = guiLeft + rowStart() + i * 27;
      if (x >= sx && x < sx + 25 && y >= guiTop + 38 && y < guiTop + 61) {
        if (selected == offset + i && !inventoryFocus && selectionOffset == 0)
          craftPress(b == 1 ? 64 : 1, inputSource());
        else {
          selected = offset + i;
          selectionOffset = 0;
          inventoryFocus = false;
          ConsoleAudio.play("focus");
        }
        return;
      }
    }
    int sx = guiLeft + rowStart() + (selected - offset) * 27;
    if (x >= sx - 3 && x < sx + 28 && group() != null && group().recipes.size() > 1) {
      if (y >= guiTop + 11 && y < guiTop + 34) {
        if (selectionOffset == -1) craftPress(b == 1 ? 64 : 1, inputSource());
        else if (group().recipes.size() > 2) selectionOffset = -1;
        return;
      }
      if (y >= guiTop + 65 && y < guiTop + 88) {
        if (selectionOffset == 1) craftPress(b == 1 ? 64 : 1, inputSource());
        else selectionOffset = 1;
        return;
      }
    }
    if (x >= guiLeft + outputX()
        && x < guiLeft + outputX() + 36
        && y >= guiTop + outputY()
        && y < guiTop + outputY() + 36) {
      craftPress(b == 1 ? 64 : 1, inputSource());
      return;
    }
    super.mouseClicked(x, y, b);
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    if (Mouse.getEventDWheel() != 0) variant(Mouse.getEventDWheel() > 0 ? -1 : 1);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
      if (!Keyboard.isRepeatEvent()) craftPress(isShiftKeyDown() ? 64 : 1, 3);
    } else if (key == Keyboard.KEY_LBRACKET || key == Keyboard.KEY_RBRACKET) {
      if (isShiftKeyDown())
        craftingType(key == Keyboard.KEY_LBRACKET ? ConsoleCraftingTypes.NAMES.length - 1 : 1);
      else category(key == Keyboard.KEY_LBRACKET ? -1 : 1);
    } else if (key == Keyboard.KEY_TAB) category(isShiftKeyDown() ? -1 : 1);
    else if (key == Keyboard.KEY_X) cycleView();
    else if (key == Keyboard.KEY_F) filter();
    else if (key == Keyboard.KEY_I) toggleInventory();
    else if (key == Keyboard.KEY_LEFT) move(-1);
    else if (key == Keyboard.KEY_RIGHT) move(1);
    else if (key == Keyboard.KEY_UP) variant(-1);
    else if (key == Keyboard.KEY_DOWN) variant(1);
    else if (key == Keyboard.KEY_PRIOR) move(-columns);
    else if (key == Keyboard.KEY_NEXT) move(columns);
    else super.keyTyped(c, key);
  }

  @Override
  public boolean controllerDirection(int d) {
    if (inventoryFocus) return false;
    if (d == PadState.LEFT || d == PadState.RIGHT) move(d == PadState.LEFT ? -1 : 1);
    else variant(d == PadState.UP ? -1 : 1);
    return true;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == PadState.L1 || b == PadState.R1) {
      category(b == PadState.L1 ? -1 : 1);
      return true;
    }
    if (b == PadState.L2 || b == PadState.R2) {
      craftingType(b == PadState.L2 ? ConsoleCraftingTypes.NAMES.length - 1 : 1);
      return true;
    }
    if (b == PadState.L3) {
      toggleInventory();
      return true;
    }
    if (inventoryFocus) return false;
    if (b == PadState.CROSS) {
      craftPress(1, 1);
      return true;
    }
    if (b == PadState.SQUARE) {
      cycleView();
      return true;
    }
    // LCE has no Triangle recipe filter. Inventory operations retain their own bindings above.
    if (b == PadState.TRIANGLE) return true;
    return false;
  }

  @Override
  public boolean controllerPointer() {
    return false;
  }

  @Override
  public void onGuiClosed() {
    repeater.cancel();
    super.onGuiClosed();
  }
}

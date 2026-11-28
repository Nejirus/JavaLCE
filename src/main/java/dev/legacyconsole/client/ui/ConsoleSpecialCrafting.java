package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.crafting.*;
import dev.legacyconsole.network.DynamicCraftRequest;
import java.io.IOException;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.init.*;
import net.minecraft.inventory.Slot;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.tileentity.BannerPattern;
import org.lwjgl.input.*;

/** LegacyCraftingScreen / CustomRecipeIconHolder translated to native 1.11 recipes. */
public final class ConsoleSpecialCrafting extends ConsoleContainerScreen
    implements ControllerScreen {
  private final ConsoleContainer container;
  private final int type;
  private int mode, selected, ticks, seenRevision, inventoryHash;
  private boolean inventoryFocus, bannerPatterns, overflow;
  private final List<Selector> selectors = new ArrayList<>();
  private List<ItemStack> grid = new ArrayList<>();
  private RecipeCatalog.Entry recipe;
  private final CraftRepeater repeater = new CraftRepeater();
  private int repeatSource;

  public ConsoleSpecialCrafting(ConsoleContainer container, int type) {
    super(container);
    this.container = container;
    this.type = type;
  }

  private final class Selector {
    final String title;
    final List<ItemStack> fixed;
    final Predicate<ItemStack> inventoryFilter;
    final List<ItemStack> added = new ArrayList<>();
    final int addLimit;
    final boolean unique;
    ItemStack current = ItemStack.EMPTY;
    List<ItemStack> choices = new ArrayList<>();
    int index;

    Selector(
        String title,
        List<ItemStack> fixed,
        Predicate<ItemStack> filter,
        int addLimit,
        boolean unique) {
      this.title = title;
      this.fixed = fixed;
      inventoryFilter = filter;
      this.addLimit = addLimit;
      this.unique = unique;
      refresh();
    }

    void refresh() {
      choices = fixed == null ? inventoryChoices(inventoryFilter) : fixed;
      int old = -1;
      for (int i = 0; i < choices.size(); i++)
        if (same(current, choices.get(i))) {
          old = i;
          break;
        }
      index = old < 0 ? Math.floorMod(index, Math.max(1, choices.size())) : old;
      current = choices.isEmpty() ? ItemStack.EMPTY : choices.get(index);
    }

    void cycle(int delta) {
      refresh();
      if (!choices.isEmpty()) {
        index = Math.floorMod(index + delta, choices.size());
        current = choices.get(index);
      }
    }

    boolean canAdd() {
      if (current.isEmpty() || added.size() >= addLimit || !hasItem(current)) return false;
      if (unique && added.stream().anyMatch(s -> same(s, current))) return false;
      if (grid.stream().noneMatch(ItemStack::isEmpty)) return false;
      // Count duplicates too: adding a second identical dye/powder needs another item.
      int needed = 1;
      for (ItemStack s : grid) if (same(s, current)) needed++;
      return itemCount(current) >= needed;
    }
  }

  private static boolean same(ItemStack a, ItemStack b) {
    return !a.isEmpty()
        && !b.isEmpty()
        && a.isItemEqual(b)
        && ItemStack.areItemStackTagsEqual(a, b);
  }

  private List<ItemStack> inventoryChoices(Predicate<ItemStack> filter) {
    List<ItemStack> values = new ArrayList<>();
    for (ItemStack stack : mc.player.inventory.mainInventory)
      if (!stack.isEmpty()
          && filter.test(stack)
          && values.stream().noneMatch(s -> same(s, stack))) {
        ItemStack unit = stack.copy();
        unit.setCount(1);
        values.add(unit);
      }
    return values;
  }

  private int itemCount(ItemStack item) {
    int count = 0;
    for (ItemStack stack : mc.player.inventory.mainInventory)
      if (same(item, stack)) count += stack.getCount();
    return count;
  }

  private boolean hasItem(ItemStack item) {
    return itemCount(item) > 0;
  }

  private Selector byInventory(String title, Predicate<ItemStack> filter, int addLimit) {
    return new Selector(title, null, filter, addLimit, false);
  }

  private Selector byList(String title, int addLimit, boolean unique, ItemStack... choices) {
    return new Selector(title, Arrays.asList(choices), null, addLimit, unique);
  }

  private Selector colours(String title, boolean add) {
    ItemStack[] dyes = new ItemStack[16];
    for (int i = 0; i < 16; i++)
      dyes[i] = new ItemStack(Items.DYE, 1, EnumDyeColor.byMetadata(i).getDyeDamage());
    return byList(title, add ? 8 : 0, false, dyes);
  }

  private boolean patterned(ItemStack item) {
    return item.hasTagCompound()
        && item.getTagCompound()
                .getCompoundTag("BlockEntityTag")
                .getTagList("Patterns", 10)
                .tagCount()
            > 0;
  }

  private void resetSelectors() {
    selectors.clear();
    selected = 0;
    inventoryFocus = false;
    repeater.cancel();
    if (type == 4) {
      selectors.add(byInventory("Select Map", s -> s.getItem() == Items.FILLED_MAP, 0));
      if (mode == 1)
        selectors.add(
            byList("Blank Maps", container.table ? 7 : 2, false, new ItemStack(Items.MAP)));
    } else if (type == 1 && bannerPatterns) {
      selectors.add(byInventory("Select Banner", s -> s.getItem() == Items.BANNER, 0));
      selectors.add(colours("Colour", false));
      List<ItemStack> patterns = new ArrayList<>();
      for (int i = 1; i < BannerPattern.values().length; i++) {
        BannerPattern pattern = BannerPattern.values()[i];
        if (!container.table && !pattern.hasPatternItem()) continue;
        ItemStack sample = new ItemStack(Items.BANNER, 1, 15);
        NBTTagCompound tag = sample.getOrCreateSubCompound("BlockEntityTag");
        NBTTagList list = new NBTTagList();
        NBTTagCompound layer = new NBTTagCompound();
        layer.setString("Pattern", pattern.getHashname());
        layer.setInteger("Color", 14);
        list.appendTag(layer);
        tag.setTag("Patterns", list);
        patterns.add(sample);
      }
      selectors.add(new Selector("Pattern", patterns, null, 0, false));
    } else if (type == 1 && mode == 0) {
      selectors.add(
          byInventory("Copy Banner", s -> s.getItem() == Items.BANNER && patterned(s), 0));
    } else if (type == 1) {
      selectors.add(
          byInventory("Select Shield", s -> s.getItem() == Items.SHIELD && !patterned(s), 0));
      selectors.add(byInventory("Select Banner", s -> s.getItem() == Items.BANNER, 0));
    } else if (type == 2 && mode == 0) {
      selectors.add(colours("Colour", true));
      selectors.add(
          byList(
              "Shape",
              1,
              true,
              new ItemStack(Items.FIRE_CHARGE),
              new ItemStack(Items.GOLD_NUGGET),
              new ItemStack(Items.SKULL, 1, 4),
              new ItemStack(Items.FEATHER)));
      selectors.add(
          byList(
              "Effect",
              2,
              true,
              new ItemStack(Items.GLOWSTONE_DUST),
              new ItemStack(Items.DIAMOND)));
    } else if (type == 2 && mode == 1) {
      selectors.add(byInventory("Select Star", s -> s.getItem() == Items.FIREWORK_CHARGE, 0));
      selectors.add(colours("Add Fade", true));
    } else if (type == 2) {
      selectors.add(byList("Add Power", 2, false, new ItemStack(Items.GUNPOWDER)));
      selectors.add(byInventory("Select Star", s -> s.getItem() == Items.FIREWORK_CHARGE, 7));
    } else {
      selectors.add(
          byInventory(
              mode == 0 ? "Armour" : "Item",
              s ->
                  mode == 0
                      ? s.getItem() instanceof ItemArmor
                          && ((ItemArmor) s.getItem()).getArmorMaterial()
                              == ItemArmor.ArmorMaterial.LEATHER
                      : s.getItem() instanceof ItemShulkerBox,
              0));
      selectors.add(colours("Colour", mode == 0));
    }
    compose();
    rebuildButtons();
  }

  private int baseGridY() {
    return ySize >= 210 ? 133 : 112;
  }

  private int outputX() {
    return container.table ? 124 : 113;
  }

  private int outputY() {
    return baseGridY() + 18;
  }

  @Override
  public void initGui() {
    xSize = 348;
    ySize = Math.min(215, height - 54);
    super.initGui();
    guiTop = Math.max(38, (height - ySize + 12) / 2);
    mc.player.openContainer = container;
    for (int i = 0; i < 36; i++) {
      Slot slot = container.getSlot(i);
      slot.xPos = 186 + i % 9 * 16;
      slot.yPos = i < 27 ? baseGridY() + i / 9 * 16 : ySize >= 210 ? 186 : baseGridY() + 52;
    }
    if (selectors.isEmpty()) resetSelectors();
    else rebuildButtons();
  }

  private ItemStack value(int i) {
    return selectors.get(i).current;
  }

  private void set(int x, int y, ItemStack item) {
    int size = container.table ? 3 : 2;
    if (!item.isEmpty()) {
      ItemStack copy = item.copy();
      copy.setCount(1);
      grid.set(y * size + x, copy);
    }
  }

  private void append(ItemStack item) {
    if (item.isEmpty()) return;
    for (int i = 0; i < grid.size(); i++)
      if (grid.get(i).isEmpty()) {
        ItemStack copy = item.copy();
        copy.setCount(1);
        grid.set(i, copy);
        return;
      }
    overflow = true;
  }

  private void compose() {
    int size = container.table ? 3 : 2;
    overflow = false;
    grid = new ArrayList<>(Collections.nCopies(size * size, ItemStack.EMPTY));
    for (Selector selector : selectors) selector.refresh();
    if (type == 4) {
      if (mode == 0 && container.table) {
        for (int y = 0; y < 3; y++)
          for (int x = 0; x < 3; x++)
            set(x, y, x == 1 && y == 1 ? value(0) : new ItemStack(Items.PAPER));
      } else if (mode == 1) {
        set(0, 0, value(0));
        set(1, 0, new ItemStack(Items.MAP));
      }
    } else if (type == 1 && bannerPatterns) {
      ItemStack sample = value(2);
      if (!sample.isEmpty()) {
        String hash =
            sample
                .getTagCompound()
                .getCompoundTag("BlockEntityTag")
                .getTagList("Patterns", 10)
                .getCompoundTagAt(0)
                .getString("Pattern");
        for (BannerPattern pattern : BannerPattern.values())
          if (pattern.getHashname().equals(hash)) {
            if (pattern.hasPatternItem()) {
              append(value(0));
              append(value(1));
              append(pattern.getPatternItem());
            } else if (container.table) {
              String[] rows = pattern.getPatterns();
              for (int y = 0; y < 3; y++)
                for (int x = 0; x < 3; x++) if (rows[y].charAt(x) != ' ') set(x, y, value(1));
              append(value(0));
            }
            break;
          }
      }
    } else if (type == 1 && mode == 0) {
      ItemStack banner = value(0);
      if (!banner.isEmpty()) {
        set(0, 1, new ItemStack(Items.BANNER, 1, banner.getMetadata()));
        set(1, 1, banner);
      }
    } else if (type == 1) {
      set(0, 1, value(0));
      set(1, 1, value(1));
    } else if (type == 2 && mode == 0) {
      set(1, 0, value(0));
      set(1, 1, new ItemStack(Items.GUNPOWDER));
    } else if (type == 2 && mode == 1) {
      set(1, 0, value(1));
      set(1, 1, value(0));
    } else if (type == 2) {
      set(1, 0, new ItemStack(Items.GUNPOWDER));
      set(1, 1, new ItemStack(Items.PAPER));
    } else {
      set(1, 0, value(1));
      set(1, 1, value(0));
    }
    for (Selector selector : selectors) for (ItemStack item : selector.added) append(item);
    boolean sourceMissing =
        type == 1
            ? value(0).isEmpty() || (mode == 1 && value(1).isEmpty())
            : type == 3 || type == 4 || type == 2 && mode == 1 ? value(0).isEmpty() : false;
    recipe =
        overflow || sourceMissing ? null : DynamicRecipes.entry(grid, mc.world, container.table);
    inventoryHash = inventoryHash();
  }

  private int inventoryHash() {
    int hash = 1;
    for (ItemStack stack : mc.player.inventory.mainInventory)
      hash = 31 * hash + stack.serializeNBT().hashCode();
    return hash;
  }

  private boolean canCraft() {
    return recipe != null && recipe.allocate(mc.player.inventory.mainInventory) != null;
  }

  private void rebuildButtons() {
    buttonList.clear();
    ConsoleCraftingTypes.add(buttonList, guiLeft, guiTop, type, 8);
    for (int i = 0; i < selectors.size(); i++) {
      int count = selectors.size();
      int x = count == 1 ? 77 : count == 2 ? 52 + i * 62 : 21 + i * 55;
      buttonList.add(new SelectorButton(i, guiLeft + x, guiTop + (type == 4 ? 40 : 39)));
    }
    buttonList.add(
        new GuiButton(0, guiLeft + outputX(), guiTop + outputY(), 36, 36, "") {
          @Override
          public void drawButton(Minecraft mc, int x, int y) {}
        });
  }

  private ItemStack[] tabIcons() {
    if (type == 4) return new ItemStack[] {new ItemStack(Items.PAPER), new ItemStack(Items.MAP, 2)};
    if (type == 1)
      return new ItemStack[] {new ItemStack(Items.BANNER, 1, 15), new ItemStack(Items.SHIELD)};
    if (type == 2) {
      ItemStack red = new ItemStack(Items.FIREWORK_CHARGE);
      red.getOrCreateSubCompound("Explosion")
          .setIntArray("Colors", new int[] {ItemDye.DYE_COLORS[EnumDyeColor.RED.getDyeDamage()]});
      return new ItemStack[] {
        new ItemStack(Items.FIREWORK_CHARGE), red, new ItemStack(Items.FIREWORKS)
      };
    }
    ItemStack green = new ItemStack(Items.LEATHER_CHESTPLATE);
    ((ItemArmor) green.getItem())
        .setColor(green, ItemDye.DYE_COLORS[EnumDyeColor.GREEN.getDyeDamage()]);
    return new ItemStack[] {green, new ItemStack(Items.DYE, 1, 6)};
  }

  private void changeMode(int next) {
    if (!mc.player.inventory.getItemStack().isEmpty()) return;
    mode = Math.floorMod(next, tabIcons().length);
    bannerPatterns = false;
    resetSelectors();
    ConsoleAudio.play("tab");
  }

  private void changeType(int next) {
    if (!mc.player.inventory.getItemStack().isEmpty()) {
      ConsoleAudio.play("fail");
      return;
    }
    mc.displayGuiScreen(
        next == 0
            ? new ConsoleCraftingScreen(container)
            : new ConsoleSpecialCrafting(container, next));
  }

  private void edit(int delta) {
    inventoryFocus = false;
    selectors.get(selected).cycle(delta);
    repeater.cancel();
    compose();
    ConsoleAudio.play("focus");
  }

  private void addIngredient() {
    if (type == 1 && mode == 0) {
      bannerPatterns = !bannerPatterns;
      resetSelectors();
      return;
    }
    Selector selector = selectors.get(selected);
    if (selector.canAdd()) {
      selector.added.add(selector.current.copy());
      compose();
      ConsoleAudio.play("focus");
    } else ConsoleAudio.play("fail");
    repeater.cancel();
  }

  private void removeIngredient() {
    Selector selector = selectors.get(selected);
    if (!selector.added.isEmpty()) {
      selector.added.remove(selector.added.size() - 1);
      compose();
    }
    repeater.cancel();
  }

  private void craft(int batches) {
    if (!canCraft() || !mc.player.inventory.getItemStack().isEmpty()) {
      ConsoleAudio.play("fail");
      return;
    }
    LegacyConsole.NETWORK.sendToServer(new DynamicCraftRequest(container.windowId, grid, batches));
    if (batches == 1) {
      repeater.press(recipe.key, ticks);
      repeatSource = ControllerCursor.active() ? 1 : Mouse.isButtonDown(0) ? 2 : 3;
    }
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    if (button.id >= 900) changeType(button.id - 900);
    else if (button.id >= 100) {
      if (selected == button.id - 100 && !inventoryFocus) craft(1);
      else {
        selected = button.id - 100;
        inventoryFocus = false;
        repeater.cancel();
      }
    } else if (button.id == 0) craft(1);
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws IOException {
    ItemStack[] icons = tabIcons();
    if (y >= guiTop - 37
        && y < guiTop
        && x >= guiLeft
        && x < guiLeft + Math.round(icons.length * 49.5f)) {
      changeMode(Math.min(icons.length - 1, (int) ((x - guiLeft) / 49.5f)));
      return;
    }
    for (GuiButton b : buttonList)
      if (x >= b.xPosition
          && x < b.xPosition + b.width
          && y >= b.yPosition
          && y < b.yPosition + b.height) {
        if (b.id == 0 && button == 1) craft(64);
        else actionPerformed(b);
        return;
      }
    if (!inventoryFocus) {
      GuiButton b = buttonList.get(ConsoleCraftingTypes.NAMES.length + selected);
      if (x >= b.xPosition
          && x < b.xPosition + 27
          && y >= b.yPosition - 16
          && y < b.yPosition + 44) {
        edit(y < b.yPosition ? 1 : -1);
        return;
      }
    }
    super.mouseClicked(x, y, button);
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0 && !inventoryFocus) edit(wheel > 0 ? 1 : -1);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleCraftingTypes.draw(buttonList, false);
    ItemStack[] icons = tabIcons();
    for (int i = 0; i < icons.length; i++)
      if (i != mode)
        ConsoleTheme.craftingIconTab(guiLeft + Math.round(i * 49.5f), guiTop, false, i, icons[i]);
    ConsoleTheme.sprite("gui/sprites/tiles/small_panel", guiLeft, guiTop, xSize, ySize);
    ConsoleTheme.craftingIconTab(
        guiLeft + Math.round(mode * 49.5f), guiTop, true, mode, icons[mode]);
    ConsoleCraftingTypes.draw(buttonList, true);
    int recessY = baseGridY() - 30;
    ConsoleTheme.recess(guiLeft + 9, guiTop + recessY, 163, ySize - recessY - 4);
    ConsoleTheme.recess(guiLeft + 176, guiTop + recessY, 163, ySize - recessY - 4);
    ConsoleTheme.recess(guiLeft + 176, guiTop + 8, 163, recessY - 10);
    ConsoleTheme.centered(
        type == 4 ? (mode == 0 ? "Zoom Out" : "Copy Map") : selectors.get(selected).title,
        guiLeft + 87,
        guiTop + (type == 4 ? 8 : 17),
        ConsoleTheme.DARK);
    if (type == 4) {
      ItemStack map = value(0);
      net.minecraft.world.storage.MapData data =
          map.isEmpty() ? null : Items.FILLED_MAP.getMapData(map, mc.world);
      String status =
          map.isEmpty()
              ? "Select a Filled Map"
              : mode == 0 && !container.table
                  ? "Use a Crafting Table"
                  : data == null
                      ? "Loading Map..."
                      : mode == 0 && data.scale >= 4
                          ? "Maximum Map Size"
                          : "Map #" + map.getMetadata() + " | Level " + data.scale + "/4";
      ConsoleTheme.centered(
          ConsoleTheme.fit(status, 155), guiLeft + 87, guiTop + 18, ConsoleTheme.DARK);
    }
    ConsoleTheme.centered(
        recipe == null ? "Ingredients" : ConsoleTheme.fit(recipe.output.getDisplayName(), 151),
        guiLeft + 90,
        guiTop + recessY + 11,
        ConsoleTheme.DARK);
    ConsoleTheme.centered("Inventory", guiLeft + 257, guiTop + recessY + 11, ConsoleTheme.DARK);
    int size = container.table ? 3 : 2,
        gx = container.table ? 21 : 33,
        gy = baseGridY() + (container.table ? 0 : 12);
    for (int i = 0; i < grid.size(); i++) {
      int x = guiLeft + gx + i % size * 23, y = guiTop + gy + i / size * 23;
      ConsoleTheme.sprite(
          "gui/sprites/container/"
              + (!grid.get(i).isEmpty() && !hasItem(grid.get(i))
                  ? "red_icon_holder"
                  : "icon_holder"),
          x,
          y,
          23,
          23);
      ConsoleTheme.centeredItem(grid.get(i), x, y, 23, 23, 20);
    }
    ConsoleTheme.sprite(
        "gui/sprites/container/small_arrow",
        guiLeft + (container.table ? 97 : 87),
        guiTop + outputY() + 10,
        16,
        13);
    ConsoleTheme.sprite(
        "gui/sprites/container/"
            + (recipe != null && !canCraft() ? "red_icon_holder" : "icon_holder"),
        guiLeft + outputX(),
        guiTop + outputY(),
        36,
        36);
    if (recipe != null)
      ConsoleTheme.itemScaled(recipe.output, guiLeft + outputX() + 2, guiTop + outputY() + 2, 32);
    for (Slot slot : container.inventorySlots)
      ConsoleTheme.slot(guiLeft + slot.xPos, guiTop + slot.yPos, 16, false);
    ItemStack tooltip = recipe == null ? selectors.get(selected).current : recipe.output;
    if (!tooltip.isEmpty()) {
      List<String> lines = tooltip.getTooltip(mc.player, false);
      int limit = Math.min(lines.size(), (recessY - 16) / 13);
      for (int i = 0; i < limit; i++)
        ConsoleTheme.text(
            ConsoleTheme.fit(
                net.minecraft.util.text.TextFormatting.getTextWithoutFormattingCodes(lines.get(i)),
                151),
            guiLeft + 181,
            guiTop + 15 + i * 13,
            ConsoleTheme.DARK);
    }
    if (!inventoryFocus)
      for (Slot slot : container.inventorySlots)
        if (same(slot.getStack(), selectors.get(selected).current)) {
          ConsoleTheme.sprite(
              "gui/sprites/container/slot_highlight",
              guiLeft + slot.xPos - 1,
              guiTop + slot.yPos - 1,
              18,
              18);
          break;
        }
  }

  private final class SelectorButton extends GuiButton {
    final int selectorIndex;

    SelectorButton(int index, int x, int y) {
      super(100 + index, x, y, 27, 27, "");
      selectorIndex = index;
    }

    @Override
    public void drawButton(Minecraft mc, int mx, int my) {
      Selector selector = selectors.get(selectorIndex);
      ConsoleTheme.sprite("gui/sprites/container/icon_holder", xPosition, yPosition, 27, 27);
      if (!selector.current.isEmpty()) {
        net.minecraft.client.renderer.GlStateManager.color(
            1, 1, 1, hasItem(selector.current) ? 1 : .5f);
        ConsoleTheme.centeredItem(selector.current, xPosition, yPosition, 27, 27, 24);
      }
      if (selected == selectorIndex && !inventoryFocus) {
        ConsoleTheme.sprite(
            "gui/sprites/container/select_icon_highlight", xPosition - 3, yPosition - 3, 33, 33);
        if (selector.choices.size() > 1) {
          ConsoleTheme.sprite("gui/sprites/widget/scroll_up", xPosition + 7, yPosition - 14, 13, 8);
          ConsoleTheme.sprite(
              "gui/sprites/widget/scroll_down", xPosition + 7, yPosition + 32, 13, 8);
        }
      }
    }
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int x, int y) {}

  @Override
  public void drawScreen(int x, int y, float partial) {
    drawDefaultBackground();
    super.drawScreen(x, y, partial);
    if (type == 4 && !inventoryFocus) {
      if (mode == 0) ConsoleTheme.footer(width, height, "cross", "Zoom Out", "circle", "Back");
      else
        ConsoleTheme.footer(
            width,
            height,
            "cross",
            "Copy",
            "triangle",
            "Add Blank Map",
            "square",
            "Remove",
            "circle",
            "Back");
      return;
    }
    String extra = type == 1 && mode == 0 ? (bannerPatterns ? "Copy Banner" : "Patterns") : "Add";
    ConsoleTheme.footer(
        width,
        height,
        "cross",
        inventoryFocus ? "Take" : "Craft",
        "square",
        inventoryFocus ? "Split" : "Remove",
        "triangle",
        extra,
        "circle",
        "Back");
  }

  @Override
  public void updateScreen() {
    super.updateScreen();
    ticks++;
    if (ticks % 5 == 0 && (type == 4 || inventoryHash() != inventoryHash)) compose();
    if (seenRevision != container.revision) {
      seenRevision = container.revision;
      ConsoleAudio.play(container.status == NativeCrafting.OK ? "craft" : "fail");
      if (container.status != NativeCrafting.OK) repeater.cancel();
      compose();
    }
    boolean held =
        repeatSource == 1
            ? ControllerInput.INSTANCE.state.held(PadState.CROSS)
            : repeatSource == 2 ? Mouse.isButtonDown(0) : Keyboard.isKeyDown(Keyboard.KEY_RETURN);
    if (inventoryFocus || recipe == null || !canCraft() || !org.lwjgl.opengl.Display.isActive())
      repeater.cancel();
    else if (repeater.repeat(held, recipe.key, ticks))
      LegacyConsole.NETWORK.sendToServer(new DynamicCraftRequest(container.windowId, grid, 1));
  }

  private void inventory() {
    inventoryFocus = !inventoryFocus;
    repeater.cancel();
    ControllerCursor.navigation();
    if (inventoryFocus) ControllerMenus.pointAt(guiLeft + 194, guiTop + baseGridY() + 8);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_ESCAPE && bannerPatterns) {
      bannerPatterns = false;
      resetSelectors();
    } else if (key == Keyboard.KEY_RETURN) craft(isShiftKeyDown() ? 64 : 1);
    else if (key == Keyboard.KEY_I) inventory();
    else if (key == Keyboard.KEY_O) addIngredient();
    else if (key == Keyboard.KEY_X) removeIngredient();
    else if (key == Keyboard.KEY_LEFT || key == Keyboard.KEY_RIGHT) {
      selected = Math.floorMod(selected + (key == Keyboard.KEY_LEFT ? -1 : 1), selectors.size());
      inventoryFocus = false;
      repeater.cancel();
    } else if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN)
      edit(key == Keyboard.KEY_UP ? 1 : -1);
    else if (key == Keyboard.KEY_TAB) changeMode(mode + (isShiftKeyDown() ? -1 : 1));
    else if (key == Keyboard.KEY_LBRACKET || key == Keyboard.KEY_RBRACKET) {
      int delta = key == Keyboard.KEY_LBRACKET ? -1 : 1;
      if (isShiftKeyDown())
        changeType(Math.floorMod(type + delta, ConsoleCraftingTypes.NAMES.length));
      else changeMode(mode + delta);
    } else super.keyTyped(c, key);
  }

  @Override
  public boolean controllerPointer() {
    return false;
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (inventoryFocus) return false;
    if (direction == PadState.LEFT || direction == PadState.RIGHT) {
      selected = Math.floorMod(selected + (direction == PadState.LEFT ? -1 : 1), selectors.size());
      repeater.cancel();
    } else edit(direction == PadState.UP ? 1 : -1);
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    if (button == PadState.L2 || button == PadState.R2) {
      changeType(
          Math.floorMod(
              type + (button == PadState.L2 ? -1 : 1), ConsoleCraftingTypes.NAMES.length));
      return true;
    }
    if (button == PadState.L1 || button == PadState.R1) {
      changeMode(mode + (button == PadState.L1 ? -1 : 1));
      return true;
    }
    if (button == PadState.L3) {
      inventory();
      return true;
    }
    if (inventoryFocus) return false;
    if (button == PadState.CROSS) {
      craft(1);
      return true;
    }
    if (button == PadState.TRIANGLE) {
      addIngredient();
      return true;
    }
    if (button == PadState.SQUARE) {
      removeIngredient();
      return true;
    }
    if (button == PadState.CIRCLE && bannerPatterns) {
      bannerPatterns = false;
      resetSelectors();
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

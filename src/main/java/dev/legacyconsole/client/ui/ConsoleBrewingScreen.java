package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.ControllerScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** Legacy4J 1.20.1 brewing layout over the unmodified 1.11.2 container and fuel rules. */
public final class ConsoleBrewingScreen extends ConsoleContainerScreen implements ControllerScreen {
  private static final int[] BUBBLE_LENGTHS = {29, 24, 20, 16, 11, 6, 0};
  private static final ResourceLocation PROGRESS =
      new ResourceLocation("legacyconsole", "textures/gui/sprites/container/brewing_progress.png");
  private final IInventory stand;
  private float[][] frames, items;

  public ConsoleBrewingScreen(GuiContainer original) {
    super(original.inventorySlots);
    stand = inventorySlots.getSlot(0).inventory;
  }

  @Override
  public void initGui() {
    xSize = 213;
    ySize = 225;
    super.initGui();
    if (!(mc.getTextureManager().getTexture(PROGRESS) instanceof BrewingProgressTexture)) {
      mc.getTextureManager().deleteTexture(PROGRESS);
      mc.getTextureManager().loadTexture(PROGRESS, new BrewingProgressTexture(PROGRESS));
    }
    // Keep the reference layout intact; raise it six pixels at Auto/240px for the footer.
    guiTop = Math.max(0, Math.min(guiTop, height - ySize - 14));
    mc.player.openContainer = inventorySlots;
    int count = inventorySlots.inventorySlots.size();
    frames = new float[count][];
    items = new float[count][];
    for (Slot slot : inventorySlots.inventorySlots) {
      int id = slot.slotNumber;
      float x, y, size;
      if (id < 5) {
        // BrewingStandMenuMixin: native origins plus the source's half-pixel offsets.
        float[][] origins = {{60, 76.5f}, {94.5f, 87}, {129, 76.5f}, {94.5f, 25.5f}, {19, 25.5f}};
        x = origins[id][0];
        y = origins[id][1];
        size = 27;
      } else {
        int index = slot.getSlotIndex();
        x = 13 + index % 9 * 21;
        y = index < 9 ? 195 : 126 + (index - 9) / 9 * 21;
        size = 21;
      }
      // LegacyIconHolder: outer corner at origin - width/20; inner width is 18/20.
      frames[id] = new float[] {x - size / 20, y - size / 20, size, size};
      items[id] = new float[] {x, y, size * .9f, size * .9f};
      slot.xPos = Math.round(x);
      slot.yPos = Math.round(y);
    }
  }

  @Override
  protected int[] inventoryHighlightBounds(Slot slot) {
    float[] frame = frames[slot.slotNumber];
    int x = (int) Math.floor(frame[0]), y = (int) Math.floor(frame[1]);
    return new int[] {
      x, y, (int) Math.ceil(frame[0] + frame[2]) - x, (int) Math.ceil(frame[1] + frame[3]) - y
    };
  }

  @Override
  protected boolean inventoryHighlightContains(Slot slot, int mx, int my) {
    float[] frame = frames[slot.slotNumber];
    float x = mx - guiLeft, y = my - guiTop;
    return x >= frame[0] && y >= frame[1] && x < frame[0] + frame[2] && y < frame[1] + frame[3];
  }

  @Override
  protected float[] inventoryHighlightFace(Slot slot) {
    return items[slot.slotNumber];
  }

  @Override
  protected float[] itemDisplayBounds(Slot slot) {
    return items[slot.slotNumber];
  }

  @Override
  public int[] controllerSlotBounds(Slot slot) {
    return inventoryHighlightBounds(slot);
  }

  @Override
  public float[] controllerSlotBoundsExact(Slot slot) {
    return frames[slot.slotNumber];
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleTheme.sprite("gui/sprites/tiles/small_panel", guiLeft, guiTop, xSize, ySize);
    ConsoleTheme.spriteAt(
        "gui/sprites/container/brewing_slots", guiLeft + 58.5f, guiTop + 22.5f, 96, 96);
    for (Slot slot : inventorySlots.inventorySlots) {
      int id = slot.slotNumber;
      // The source composite already contains the four bottle/reagent holders.
      if (id < 4) continue;
      float[] frame = frames[id];
      ConsoleTheme.spriteAt(
          "gui/sprites/container/icon_holder",
          guiLeft + frame[0],
          guiTop + frame[1],
          frame[2],
          frame[3]);
    }
    if (!inventorySlots.getSlot(4).getHasStack()) {
      float[] face = items[4];
      ConsoleTheme.spriteAt(
          "gui/sprites/container/brewing_fuel_slot",
          guiLeft + face[0],
          guiTop + face[1],
          face[2],
          face[3]);
    }
    int remaining = stand.getField(0);
    if (remaining > 0) {
      // BrewingStandScreenMixin: 27x84 source viewport at half scale.
      int progress = (int) (84 * (1 - remaining / 400f));
      if (progress > 0)
        ConsoleTheme.croppedSprite(
            "gui/sprites/container/brewing_progress",
            guiLeft + 121.5f,
            guiTop + 22.5f,
            13.5f,
            42,
            0,
            0,
            1,
            MathHelper.clamp(progress / 84f, 0, 1));
      int bubbles = BUBBLE_LENGTHS[remaining / 2 % 7];
      if (bubbles > 0)
        ConsoleTheme.croppedSprite(
            "gui/sprites/container/brewing_bubbles",
            guiLeft + 71,
            guiTop + 21,
            18,
            43.5f,
            0,
            (29 - bubbles) / 29f,
            1,
            1);
    }
    drawInventoryHighlight(mx, my);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int mx, int my) {
    String title = stand.getDisplayName().getUnformattedText();
    mc.fontRendererObj.drawString(
        title, (xSize - mc.fontRendererObj.getStringWidth(title)) / 2, 11, 0x323232);
    mc.fontRendererObj.drawString(
        mc.player.inventory.getDisplayName().getUnformattedText(), 13, 115, 0x323232);
    ConsoleTheme.sprite("gui/sprites/container/brewing_coil_flame", 43, 42, 51, 33);
    // The server owns the fuel field; no custom refills.
    int fuelWidth = MathHelper.clamp((27 * stand.getField(1) + 19) / 20, 0, 27);
    if (fuelWidth > 0)
      ConsoleTheme.croppedSprite(
          "gui/sprites/container/brewing_fuel_length", 65.5f, 66, 27, 6, 0, 0, fuelWidth / 27f, 1);
  }

  @Override
  protected void handleMouseClick(Slot slot, int id, int button, ClickType type) {
    if (slot != null
        && slot.inventory == mc.player.inventory
        && type == ClickType.QUICK_MOVE
        && slot.getStack().getItem() == Items.BLAZE_POWDER) {
      // 1.11 tries ingredient before fuel and fails when reagent is occupied.
      // Keep the newer fuel-first behavior through ordinary server-validated clicks.
      Slot fuel = inventorySlots.getSlot(4);
      ItemStack source = slot.getStack(), existing = fuel.getStack();
      if (!mc.player.inventory.getItemStack().isEmpty()
          || !fuel.isItemValid(source)
          || !existing.isEmpty()
              && (!existing.isItemEqual(source)
                  || !ItemStack.areItemStackTagsEqual(existing, source)
                  || existing.getCount() >= fuel.getItemStackLimit(source))) return;
      click(slot.slotNumber);
      click(4);
      if (!mc.player.inventory.getItemStack().isEmpty()) click(slot.slotNumber);
      ConsoleAudio.inventoryAction(type, button);
      return;
    }
    super.handleMouseClick(slot, id, button, type);
  }

  private void click(int id) {
    mc.playerController.windowClick(inventorySlots.windowId, id, 0, ClickType.PICKUP, mc.player);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    ConsoleTheme.footer(
        width,
        height,
        "cross",
        "Take / Select",
        "square",
        "Split",
        "triangle",
        "Quick Move",
        "circle",
        "Back");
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
  public boolean controllerButton(int button) {
    return false;
  }
}

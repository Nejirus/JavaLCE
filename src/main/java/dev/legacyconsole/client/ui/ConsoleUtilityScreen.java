package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.*;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

/** LCE anvil and enchanting book behavior with Legacy4J enchantment controls. */
public final class ConsoleUtilityScreen extends ConsoleContainerScreen implements ControllerScreen {
  private final int kind; // 0 anvil, 1 enchanting
  private String rename = "", lastInput = "";
  private final GuiEnchantment enchanting;
  private final String[] enchantNames = new String[3];
  private static final ModelBook BOOK = new ModelBook();

  public ConsoleUtilityScreen(GuiContainer original) {
    super(original.inventorySlots);
    kind = original instanceof GuiRepair ? 0 : 1;
    enchanting = kind == 1 ? (GuiEnchantment) original : null;
  }

  @Override
  public void initGui() {
    xSize = kind == 0 ? 208 : 215;
    ySize = Math.min(kind == 1 ? 217 : 215, height - 20);
    super.initGui();
    guiTop = Math.max(2, (height - ySize) / 2 - 5);
    mc.player.openContainer = inventorySlots;
    int first = kind == 0 ? 3 : 2;
    int inventoryY = kind == 0 ? 117 : 115;
    int hotbarY = kind == 0 ? 186 : 185;
    for (int i = first; i < inventorySlots.inventorySlots.size(); i++) {
      Slot s = inventorySlots.getSlot(i);
      int n = s.getSlotIndex();
      s.xPos = (kind == 0 ? 11 : 14) + n % 9 * 21;
      s.yPos = n < 9 ? hotbarY : inventoryY + (n - 9) / 9 * 21;
    }
    if (kind == 0) {
      place(0, 21, 62);
      place(1, 90, 62);
      place(2, 173, 62);
      buttonList.add(new ConsoleButton(10, guiLeft + 73, guiTop + 26, 122, 20, rename));
    } else if (kind == 1) {
      place(0, 19, 66);
      place(1, 50, 66);
      for (int i = 0; i < 3; i++)
        buttonList.add(new EnchantButton(i, guiLeft + 81, guiTop + 24 + i * 21));
    }
  }

  private void place(int i, int x, int y) {
    Slot s = inventorySlots.getSlot(i);
    s.xPos = x;
    s.yPos = y;
  }

  @Override
  public void updateScreen() {
    super.updateScreen();
    if (enchanting != null) enchanting.tickBook();
    if (kind == 0) {
      ItemStack s = inventorySlots.getSlot(0).getStack();
      String signature = s.serializeNBT().toString();
      if (!signature.equals(lastInput)) {
        lastInput = signature;
        rename = s.isEmpty() ? "" : s.getDisplayName();
      }
      if (!buttonList.isEmpty()) buttonList.get(0).displayString = s.isEmpty() ? "Name" : rename;
      if (!buttonList.isEmpty()) buttonList.get(0).enabled = !s.isEmpty();
    }
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (kind == 0
        && b.id == 10
        && inventorySlots.getSlot(0).getHasStack()
        && mc.player.inventory.getItemStack().isEmpty())
      mc.displayGuiScreen(
          new ConsoleKeyboard(
              this,
              "Repair & Name",
              rename,
              value -> {
                rename = value.substring(0, Math.min(31, value.length()));
                ItemStack input = inventorySlots.getSlot(0).getStack();
                String name =
                    !input.hasDisplayName() && rename.equals(input.getDisplayName()) ? "" : rename;
                ((ContainerRepair) inventorySlots).updateItemName(name);
                mc.player.connection.sendPacket(
                    new CPacketCustomPayload(
                        "MC|ItemName", new PacketBuffer(Unpooled.buffer()).writeString(name)));
              }));
    if (kind == 1 && b.id >= 0 && b.id < 3) {
      ContainerEnchantment c = (ContainerEnchantment) inventorySlots;
      if (c.enchantItem(mc.player, b.id)) mc.playerController.sendEnchantPacket(c.windowId, b.id);
    }
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws IOException {
    for (GuiButton b : buttonList)
      if (button == 0 && b.mousePressed(mc, x, y)) {
        b.playPressSound(mc.getSoundHandler());
        actionPerformed(b);
        return;
      }
    super.mouseClicked(x, y, button);
  }

  private void box(int x, int y, int size) {
    ConsoleTheme.slot(guiLeft + x, guiTop + y, size, false);
  }

  @Override
  protected int[] inventoryHighlightBounds(Slot slot) {
    if (slot.inventory == mc.player.inventory || kind == 1)
      return new int[] {slot.xPos - (kind == 1 ? 1 : 2), slot.yPos - (kind == 1 ? 1 : 2), 21, 21};
    return null;
  }

  @Override
  protected float[] inventoryHighlightFace(Slot slot) {
    if (kind == 1) return new float[] {slot.xPos, slot.yPos, 18.9f, 18.9f};
    return super.inventoryHighlightFace(slot);
  }

  @Override
  protected float[] itemDisplayBounds(Slot slot) {
    return kind == 1 ? inventoryHighlightFace(slot) : null;
  }

  @Override
  public int[] controllerSlotBounds(Slot slot) {
    int[] bounds = inventoryHighlightBounds(slot);
    return bounds == null ? ControllerScreen.super.controllerSlotBounds(slot) : bounds;
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    ConsoleTheme.lcePanel(guiLeft, guiTop, xSize, ySize);
    int first = kind == 0 ? 3 : 2;
    for (int i = first; i < inventorySlots.inventorySlots.size(); i++) {
      Slot s = inventorySlots.getSlot(i);
      ConsoleTheme.spriteAt(
          "gui/sprites/container/icon_holder",
          guiLeft + s.xPos - (kind == 1 ? 1.05f : 2),
          guiTop + s.yPos - (kind == 1 ? 1.05f : 2),
          21,
          21);
    }
    int labelY = kind == 0 ? 102 : 104;
    ConsoleTheme.text(
        "Inventory", guiLeft + (kind == 0 ? 9 : 14), guiTop + labelY, ConsoleTheme.DARK);
    if (kind == 0) {
      ConsoleTheme.text("Repair & Name", guiLeft + 73, guiTop + 9, ConsoleTheme.DARK);
      ConsoleTheme.sprite("lce/anvil_hammer", guiLeft + 14, guiTop + 10, 20, 20);
      box(14, 55, 30);
      box(83, 55, 30);
      box(166, 55, 30);
      ConsoleTheme.sprite("lce/anvil_plus", guiLeft + 53, guiTop + 60, 10, 10);
      boolean invalid =
          (inventorySlots.getSlot(0).getHasStack() || inventorySlots.getSlot(1).getHasStack())
              && !inventorySlots.getSlot(2).getHasStack();
      ConsoleTheme.sprite(
          invalid ? "lce/anvil_cross" : "lce/arrow_off",
          guiLeft + 121,
          guiTop + 58,
          invalid ? 24 : 36,
          24);
      ContainerRepair c = (ContainerRepair) inventorySlots;
      if (c.maximumCost > 0) {
        String cost =
            c.maximumCost >= 40 && !mc.player.capabilities.isCreativeMode
                ? "Too Expensive!"
                : "Enchantment Cost: " + c.maximumCost;
        ConsoleTheme.centered(
            cost,
            guiLeft + xSize / 2,
            guiTop + 88,
            inventorySlots.getSlot(2).canTakeStack(mc.player) ? 0xff80c020 : 0xffff5555);
      }
    } else if (kind == 1) {
      ConsoleTheme.text(
          I18n.format("container.enchant"), guiLeft + 14, guiTop + 10, ConsoleTheme.DARK);
      for (int i = 0; i < 2; i++) {
        Slot slot = inventorySlots.getSlot(i);
        ConsoleTheme.spriteAt(
            "gui/sprites/container/icon_holder",
            guiLeft + slot.xPos - 1.05f,
            guiTop + slot.yPos - 1.05f,
            21,
            21);
      }
      if (!inventorySlots.getSlot(0).getHasStack())
        ConsoleTheme.spriteAt(
            "gui/sprites/container/enchanting_slot", guiLeft + 20.45f, guiTop + 67.45f, 16, 16);
      ConsoleTheme.sprite(
          "gui/sprites/tiles/square_recessed_panel", guiLeft + 79, guiTop + 22, 123, 66);
      net.minecraft.util.EnchantmentNameParts words =
          net.minecraft.util.EnchantmentNameParts.getInstance();
      ContainerEnchantment c = (ContainerEnchantment) inventorySlots;
      words.reseedRandomGenerator(c.xpSeed);
      for (int i = 0; i < 3; i++)
        enchantNames[i] =
            c.enchantLevels[i] == 0
                ? ""
                : words.generateNewRandomName(
                    mc.standardGalacticFontRenderer,
                    86 - mc.fontRendererObj.getStringWidth(String.valueOf(c.enchantLevels[i])));
      book(guiLeft + 13, guiTop + 24, 61, 39, partial);
    }
    drawInventoryHighlight(mx, my);
  }

  private void book(int x, int y, int w, int h, float partial) {
    // XUI_Ctrl_EnchantmentBook::OnRender: orthographic, control-height * 1.5.
    // The scene's 122x78 control at 26/48 becomes 61x39 at 13/24 GUI units.
    ScaledResolution resolution = new ScaledResolution(mc);
    int factor = resolution.getScaleFactor();
    org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
    org.lwjgl.opengl.GL11.glScissor(
        (x - 2) * factor,
        (resolution.getScaledHeight() - y - h - 2) * factor,
        (w + 4) * factor,
        (h + 4) * factor);
    GlStateManager.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT);
    org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
    GlStateManager.pushMatrix();
    GlStateManager.translate(x + w / 2f, y + h / 2f, 50);
    float size = h * 1.5f;
    GlStateManager.scale(-size, size, size);
    GlStateManager.enableDepth();
    GlStateManager.enableRescaleNormal();
    GlStateManager.enableColorMaterial();
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.rotate(135, 0, 1, 0);
    RenderHelper.enableStandardItemLighting();
    GlStateManager.rotate(-135, 0, 1, 0);
    mc.getTextureManager()
        .bindTexture(new ResourceLocation("textures/entity/enchanting_table_book.png"));
    GlStateManager.rotate(20, 1, 0, 0);
    float open = enchanting.oOpen + (enchanting.open - enchanting.oOpen) * partial;
    GlStateManager.translate((1 - open) * .2f, (1 - open) * .1f, (1 - open) * .25f);
    GlStateManager.rotate(-(1 - open) * 90 - 90, 0, 1, 0);
    GlStateManager.rotate(180, 1, 0, 0);
    float flip = enchanting.oFlip + (enchanting.flip - enchanting.oFlip) * partial;
    GlStateManager.enableCull();
    BOOK.render(null, 0, pageFlip(flip + .25f), pageFlip(flip + .75f), open, 0, .0625f);
    GlStateManager.disableCull();
    RenderHelper.disableStandardItemLighting();
    GlStateManager.disableRescaleNormal();
    GlStateManager.disableDepth();
    GlStateManager.popMatrix();
    GlStateManager.color(1, 1, 1, 1);
  }

  private float pageFlip(float flip) {
    return MathHelper.clamp((flip - (float) Math.floor(flip)) * 1.6f - .3f, 0, 1);
  }

  @Override
  protected void drawGuiContainerForegroundLayer(int x, int y) {}

  @Override
  public void drawScreen(int x, int y, float partial) {
    drawDefaultBackground();
    super.drawScreen(x, y, partial);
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
    if (kind == 1)
      for (GuiButton b : buttonList)
        if (x >= b.xPosition
            && x < b.xPosition + b.width
            && y >= b.yPosition
            && y < b.yPosition + b.height) {
          ContainerEnchantment c = (ContainerEnchantment) inventorySlots;
          Enchantment enchant = Enchantment.getEnchantmentByID(c.enchantClue[b.id]);
          if (enchant != null && c.enchantLevels[b.id] > 0 && c.worldClue[b.id] >= 0) {
            List<String> lines = new ArrayList<>();
            lines.add(
                TextFormatting.WHITE
                    + I18n.format(
                        "container.enchant.clue", enchant.getTranslatedName(c.worldClue[b.id])));
            if (!mc.player.capabilities.isCreativeMode) {
              lines.add("");
              if (mc.player.experienceLevel < c.enchantLevels[b.id])
                lines.add(
                    TextFormatting.RED
                        + I18n.format(
                            "container.enchant.level.requirement", c.enchantLevels[b.id]));
              else {
                int amount = b.id + 1;
                lines.add(
                    (c.getLapisAmount() >= amount ? TextFormatting.GRAY : TextFormatting.RED)
                        + I18n.format(
                            amount == 1
                                ? "container.enchant.lapis.one"
                                : "container.enchant.lapis.many",
                            amount));
                lines.add(
                    TextFormatting.GRAY
                        + I18n.format(
                            amount == 1
                                ? "container.enchant.level.one"
                                : "container.enchant.level.many",
                            amount));
              }
            }
            drawHoveringText(lines, x, y);
          }
        }
  }

  @Override
  public boolean controllerPointer() {
    return true;
  }

  @Override
  public boolean controllerDirection(int d) {
    return false;
  }

  @Override
  public boolean controllerButton(int b) {
    if (kind == 0 && b == PadState.SQUARE) {
      actionPerformed(buttonList.get(0));
      return true;
    }
    return false;
  }

  private final class EnchantButton extends GuiButton {
    EnchantButton(int id, int x, int y) {
      super(id, x, y, 120, 21, "");
    }

    @Override
    public void drawButton(net.minecraft.client.Minecraft minecraft, int mx, int my) {
      ContainerEnchantment c = (ContainerEnchantment) inventorySlots;
      int cost = c.enchantLevels[id];
      enabled =
          cost > 0
              && c.enchantClue[id] >= 0
              && (mc.player.capabilities.isCreativeMode
                  || mc.player.experienceLevel >= cost && c.getLapisAmount() >= id + 1);
      hovered = contains(mx, my);
      // Legacy4J's 80.5/23.5 origin and the original numbered offer symbols.
      GlStateManager.pushMatrix();
      GlStateManager.translate(-.5f, -.5f, 0);
      ConsoleTheme.spriteAt(
          "gui/sprites/container/enchantment_button_"
              + (!enabled ? "empty" : hovered ? "selected" : "active"),
          xPosition,
          yPosition,
          width,
          height);
      ConsoleTheme.sprite(
          "gui/sprites/container/enchanting_level_" + (id + 1) + (!enabled ? "_disabled" : ""),
          xPosition - 1,
          yPosition - 1,
          24,
          24);
      if (cost > 0) {
        int runesColor = enabled ? hovered ? 0xffff80 : 6839882 : (6839882 & 0xfefefe) >> 1;
        mc.standardGalacticFontRenderer.drawSplitString(
            enchantNames[id],
            xPosition + 24,
            yPosition + 3,
            86 - mc.fontRendererObj.getStringWidth(String.valueOf(cost)),
            runesColor);
        mc.fontRendererObj.drawStringWithShadow(
            String.valueOf(cost),
            xPosition + width - mc.fontRendererObj.getStringWidth(String.valueOf(cost)),
            yPosition + 12,
            enabled ? 8453920 : 4226832);
      }
      GlStateManager.popMatrix();
    }

    @Override
    public boolean mousePressed(net.minecraft.client.Minecraft minecraft, int mx, int my) {
      return enabled && visible && contains(mx, my);
    }

    private boolean contains(int mx, int my) {
      return mx >= xPosition - .5f
          && mx < xPosition + width - .5f
          && my >= yPosition - .5f
          && my < yPosition + height - .5f;
    }
  }
}

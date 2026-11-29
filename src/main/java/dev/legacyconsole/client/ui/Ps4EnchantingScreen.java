package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

/** Original EnchantingMenu1080 scene and numbered PS4 offer widgets. */
public final class Ps4EnchantingScreen extends Ps4ContainerScreen {
  private final ContainerEnchantment enchant;
  private final GuiEnchantment animation;
  private ModelBook book;
  private final String[] runes = new String[3];
  private final int[] lastCosts = new int[3];
  private static final ResourceLocation BOOK =
      new ResourceLocation("textures/entity/enchanting_table_book.png");

  public Ps4EnchantingScreen(GuiContainer original) {
    super(original, "EnchantingMenu");
    enchant = (ContainerEnchantment) inventorySlots;
    animation = (GuiEnchantment) original;
  }

  @Override
  protected void layoutControls() {
    place(0, "ingredient");
    place(1, "lapis");
    animation.setWorldAndResolution(mc, width, height);
    book = new ModelBook();
    for (int i = 0; i < 3; i++)
      buttonList.add(new Offer(i, art.control("Button" + (i + 1), 360, 63)));
    navigationSlot(0x23, 0);
    navigationSlot(0x24, 1);
    for (int i = 0; i < 3; i++)
      navigationButton(0x25 + i, art.control("Button" + (i + 1), 360, 63));
  }

  @Override
  public void updateScreen() {
    animation.tickBook();
  }

  private boolean available(int i) {
    return enchant.enchantLevels[i] > 0
        && Enchantment.getEnchantmentByID(enchant.enchantClue[i]) != null
        && (mc.player.capabilities.isCreativeMode
            || mc.player.experienceLevel >= enchant.enchantLevels[i]
                && enchant.getLapisAmount() >= i + 1);
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    // 0x00a3c100: call the menu first, then send the accepted button index to the server.
    if (enchant.enchantItem(mc.player, button.id))
      mc.playerController.sendEnchantPacket(enchant.windowId, button.id);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    art.backgrounds();
    art.label(I18n.format("container.enchant"), "enchantLabel");
    art.label(I18n.format("container.inventory"), "inventoryLabel");
    drawHolders(mx, my);
    if (!inventorySlots.getSlot(1).getHasStack()) art.emptyIcon("LapisIcon");
    if (!inventorySlots.getSlot(0).getHasStack()) {
      float[] m = art.matrix("ingredient");
      art.image("Enchant_Slot", art.rect(m[4] + 3, m[5] + 3, 57, 57));
    }
    for (int i = 0; i < 3; i++) {
      if (lastCosts[i] != enchant.enchantLevels[i]) {
        lastCosts[i] = enchant.enchantLevels[i];
        runes[i] = Ps4EnchantmentNames.INSTANCE.next();
      }
      if (runes[i] == null) runes[i] = "";
    }
    drawBook(partial);
  }

  private void drawBook(float partial) {
    // EnchantingMenu1080.fui local:2 / shape:0 is 65x59, rather than a 50x50 slot placeholder.
    Ps4UiArt.Rect r = art.control("iggy_EnchantmentBook", 65, 59);
    // UIControl_EnchantmentBook::render, 0x009e0b10, constants 0x00ee28e4..0x00ee2924.
    // The original renderer's combined X/Y scale is 57, verified at four viewport ratios.
    // Java supplies the 1.17 book mesh and synchronized animation state.
    GlStateManager.pushMatrix();
    GlStateManager.translate(r.x() + r.w() * .5f, r.y() + r.h() * .5f, 50);
    GlStateManager.scale(-57 * art.scale, 57 * art.scale, 360 * art.scale);
    GlStateManager.enableDepth();
    GlStateManager.enableRescaleNormal();
    GlStateManager.enableColorMaterial();
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.rotate(135, 0, 1, 0);
    RenderHelper.enableStandardItemLighting();
    GlStateManager.rotate(-135, 0, 1, 0);
    GlStateManager.rotate(20, 1, 0, 0);
    float open = animation.oOpen + (animation.open - animation.oOpen) * partial, closed = 1 - open;
    GlStateManager.translate(closed * .2f, closed * .1f, closed * .25f);
    GlStateManager.rotate(-90 * closed - 90, 0, 1, 0);
    GlStateManager.rotate(180, 1, 0, 0);
    float flip = animation.oFlip + (animation.flip - animation.oFlip) * partial;
    mc.getTextureManager().bindTexture(BOOK);
    GlStateManager.enableCull();
    book.render(null, 0, page(flip + .25f), page(flip + .75f), open, 0, .0625f);
    GlStateManager.disableCull();
    RenderHelper.disableStandardItemLighting();
    GlStateManager.disableRescaleNormal();
    GlStateManager.disableDepth();
    GlStateManager.popMatrix();
  }

  private static float page(float f) {
    return MathHelper.clamp((f - (float) Math.floor(f)) * 1.6f - .3f, 0, 1);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    for (GuiButton button : buttonList)
      if (((Offer) button).bounds.contains(mx, my)) {
        int i = button.id;
        Enchantment clue = Enchantment.getEnchantmentByID(enchant.enchantClue[i]);
        if (clue == null || enchant.enchantLevels[i] < 1 || enchant.worldClue[i] < 0) continue;
        // 0x00a3c2b0: clue, then XP requirement or lapis/level costs; creative omits costs.
        List<String> lines = new ArrayList<>();
        lines.add(
            TextFormatting.WHITE
                + I18n.format(
                    "container.enchant.clue", clue.getTranslatedName(enchant.worldClue[i])));
        if (!mc.player.capabilities.isCreativeMode) {
          lines.add("");
          if (mc.player.experienceLevel < enchant.enchantLevels[i])
            lines.add(
                TextFormatting.RED
                    + I18n.format("container.enchant.level.requirement", enchant.enchantLevels[i]));
          else {
            int amount = i + 1;
            lines.add(
                (enchant.getLapisAmount() >= amount ? TextFormatting.GRAY : TextFormatting.RED)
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
        drawHoveringText(lines, mx, my);
      }
  }

  private final class Offer extends GuiButton {
    final Ps4UiArt.Rect bounds;

    Offer(int id, Ps4UiArt.Rect r) {
      super(id, (int) r.x(), (int) r.y(), (int) Math.ceil(r.w()), (int) Math.ceil(r.h()), "");
      bounds = r;
    }

    @Override
    public void drawButton(net.minecraft.client.Minecraft game, int mx, int my) {
      enabled = available(id);
      hovered = bounds.contains(mx, my);
      art.image(
          !enabled
              ? "EnchantmentButtonEmpty"
              : hovered ? "EnchantmentButtonSelected" : "EnchantmentButtonActive",
          bounds);
      art.image(
          "Level" + (id + 1) + (enabled ? "_On" : "_Off"),
          new Ps4UiArt.Rect(
              bounds.x() + 5 * art.scale,
              bounds.y() + 9.5f * art.scale,
              52 * art.scale,
              44 * art.scale));
      if (enchant.enchantLevels[id] > 0) {
        // Original local:57 rune placeholder: (59,8), 297x48 after its FUI transforms.
        // Minecraft's bitmap font is the host font adapter; retain the authored viewport.
        double framebufferScale = new ScaledResolution(mc).getScaleFactor();
        int left = (int) Math.floor((bounds.x() + 59 * art.scale) * framebufferScale);
        int right = (int) Math.ceil((bounds.x() + 356 * art.scale) * framebufferScale);
        int top = (int) Math.floor((bounds.y() + 8 * art.scale) * framebufferScale);
        int bottom = (int) Math.ceil((bounds.y() + 56 * art.scale) * framebufferScale);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(
            left, mc.displayHeight - bottom, right - left, bottom - top);
        GlStateManager.pushMatrix();
        GlStateManager.translate(bounds.x() + 59 * art.scale, bounds.y() + 8 * art.scale, 0);
        GlStateManager.scale(art.scale * 3, art.scale * 3, 1);
        // Native 0x9e1b90 requests texture-pack colors 0x1c2..0x1c4. Java's book-font
        // palette is the host adapter for that unavailable texture-pack color table.
        int color = enabled ? (hovered ? 0xffff80 : 0x685e4a) : (0x685e4a & 0xfefefe) >> 1;
        int y = 0;
        for (String line :
            mc.standardGalacticFontRenderer.listFormattedStringToWidth(runes[id], 99)) {
          mc.standardGalacticFontRenderer.drawString(line, 0, y, color);
          y += 9;
        }
        GlStateManager.popMatrix();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        art.styledText(
            String.valueOf(enchant.enchantLevels[id]),
            enabled ? "FJ_Label_Enchanting" : "FJ_Label_Enchanting_Inactive",
            (bounds.x() - art.x) / art.scale + 280,
            (bounds.y() - art.y) / art.scale + 26);
      }
    }
  }
}

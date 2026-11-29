package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.loading.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

/** 1.17.1 FullscreenProgress720 layout, rendered over this build's PS4 panorama. */
public final class ConsoleLoadingView {
  private ConsoleLoadingView() {}

  public static void draw(
      int width, int height, ConsoleLoading.State state, String tip, long elapsedMillis) {
    ConsoleTheme.background(width, height);
    ConsoleMenuLayout.logo(width, height);
    float scale = LceViewport.scale(width, height);
    if (state.kind() == ConsoleLoading.Kind.CONNECTING) {
      for (LceConnectionTimer.Square square :
          LceConnectionTimer.squares(width, height, elapsedMillis)) {
        LceLoadingLayout.Bounds b = square.bounds();
        GlStateManager.pushMatrix();
        GlStateManager.translate(b.x(), b.y(), 0);
        GlStateManager.scale(b.width(), b.height(), 1);
        net.minecraft.client.gui.Gui.drawRect(
            0, 0, 1, 1, (Math.round(square.opacity() * 255 / 256f) << 24) | 0xffffff);
        GlStateManager.popMatrix();
      }
      cancelFooter(width, height);
      return;
    }
    centered(state.title(), width / 2f, LceViewport.y(width, height, 300));
    centered(state.status(), width / 2f, LceViewport.y(width, height, 374));
    LceLoadingLayout.Bounds bar = LceLoadingLayout.bar(width, height);
    ConsoleTheme.spriteAt(
        "startup/progress_background", bar.x(), bar.y(), bar.width(), bar.height());
    LceLoadingLayout.Bounds fill = LceLoadingLayout.fill(width, height, state.progress());
    if (fill.width() > 0)
      ConsoleTheme.regionSprite(
          "startup/progress_fill",
          fill.x(),
          fill.y(),
          fill.width(),
          fill.height(),
          0,
          0,
          LceLoadingLayout.progress(state.progress()),
          1);
    if (state.tips() && !tip.isEmpty()) {
      LceLoadingLayout.Bounds panel = LceLoadingLayout.tips(width, height);
      GlStateManager.pushMatrix();
      GlStateManager.translate(panel.x(), panel.y(), 0);
      GlStateManager.scale(scale, scale, 1);
      ConsoleTheme.spriteAt("startup/tip_panel", 0, 0, 800, 110);
      GlStateManager.popMatrix();
      net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
      int textWidth = Math.max(1, Math.round(panel.width() - 40 * scale));
      float y = panel.y() + 20 * scale;
      for (String line : font.listFormattedStringToWidth(tip, textWidth)) {
        if (y + font.FONT_HEIGHT > panel.y() + panel.height() - 10 * scale) break;
        font.drawStringWithShadow(line, (width - font.getStringWidth(line)) / 2f, y, 0xffffffff);
        y += font.FONT_HEIGHT + 1;
      }
    }
    if (state.kind() == ConsoleLoading.Kind.JOINING) cancelFooter(width, height);
  }

  private static void cancelFooter(int width, int height) {
    if (ConsoleLoading.canCancelConnection())
      ConsoleTheme.footer(width, height, "circle", "Cancel Join");
  }

  public static LceLoadingLayout.Bounds cancelBounds(int width, int height) {
    LceGlyphLayout.Family family = ConsoleTheme.glyphFamily();
    LceGlyphLayout.Prompt prompt =
        LceGlyphLayout.footer(
                family, width, height, LcePromptFont.INSTANCE::width, "circle", "Cancel Join")
            .get(0);
    float[] glyph = family.glyph("circle").bounds;
    float top = Math.min(prompt.y + glyph[2] / family.units, prompt.textY),
        bottom =
            Math.max(
                prompt.y + glyph[3] / family.units,
                prompt.textY + LcePromptFont.INSTANCE.cellHeight);
    return new LceLoadingLayout.Bounds(prompt.x, top, prompt.nextX - prompt.x, bottom - top);
  }

  private static void centered(String text, float x, float middleY) {
    net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
    font.drawStringWithShadow(
        text, x - font.getStringWidth(text) / 2f, middleY - font.FONT_HEIGHT / 2f, 0xffffffff);
  }
}

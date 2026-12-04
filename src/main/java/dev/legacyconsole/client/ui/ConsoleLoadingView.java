package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.loading.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

/** mcps4155 FullscreenProgress1080 and its reloadable native skin over the PS4 panorama. */
public final class ConsoleLoadingView {
  private ConsoleLoadingView() {}

  public static void draw(
      int width, int height, ConsoleLoading.State state, String tip, long elapsedMillis) {
    ConsoleTheme.background(width, height);
    ConsoleMenuLayout.logo(width, height);
    // FullscreenProgress1080 is a fullscreen scene, independent of menu/HUD size.
    Ps4MenuArt art = new Ps4MenuArt("FullscreenProgress", width, height, 1);
    if (state.kind() == ConsoleLoading.Kind.CONNECTING) {
      float[] timer = art.control("Timer", 1, 1);
      Ps4MenuArt.Timer animation = Ps4MenuArt.loadingTimer();
      int frame = (int) ((Math.max(0, elapsedMillis) * animation.fps / 1000) % animation.frames.length);
      for (float[] square : animation.frames[frame]) {
        float x = timer[0] + square[0] * art.scale, y = timer[1] + square[1] * art.scale;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(square[2] * art.scale, square[3] * art.scale, 1);
        net.minecraft.client.gui.Gui.drawRect(0, 0, 1, 1,
            (Math.round(square[4] * 255) << 24) | 0xffffff);
        GlStateManager.popMatrix();
      }
      cancelFooter(width, height);
      return;
    }
    float[] heading = art.control("Title", 454, 70);
    title(state.title(), heading[0] + heading[2] / 2, heading[1], art.scale);
    float[] status = art.control("FJ_TextContainer", 960, 37);
    text(state.status(), status[0], status[1], status[2], art.scale * 3);
    float[] bar = art.control("ProgressBarBackground", 960, 30);
    Ps4MenuArt.widgetAt("skinHDGraphics:ProgressbarBG", bar[0], bar[1], bar[2], bar[3]);
    float[] fill = art.control("ProgressBarFiller", 954, 24);
    float progress = LceLoadingLayout.progress(state.progress());
    if (progress > 0)
      ConsoleTheme.regionSprite("ps4/menus/skinhdgraphics/progressbarfiller",
          fill[0], fill[1], fill[2] * progress, fill[3], 0, 0, progress, 1);
    if (state.tips() && !tip.isEmpty()) {
      float[] panel = art.control("TipPanel", 300, 150);
      art.widget("skinHDGraphics:FJ_PointerTextPanel", 360, 765, 1200, 165);
      net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
      float fontScale = art.scale * 3;
      // FJ_HtmlText_WithPanel::Init (0x6b5dc0) replaces the authored
      // (16.9,19.5) text position with a 20 HD-pixel margin. Its viewport
      // also reserves 1.4 times the native 33-pixel scroll-arrow height.
      float inset = 20 * art.scale;
      float textHeight = panel[3] - inset - 1.4f * 33 * art.scale;
      GlStateManager.pushMatrix();
      GlStateManager.translate(panel[0] + inset, panel[1] + inset, 0);
      GlStateManager.scale(fontScale, fontScale, 1);
      int textWidth = Math.max(1, (int) ((panel[2] - 2 * inset) / fontScale));
      float y = 0;
      for (String line : font.listFormattedStringToWidth(tip, textWidth)) {
        if ((y + font.FONT_HEIGHT) * fontScale > textHeight) break;
        font.drawString(line, 0, y, ConsolePackPalette.loadingTipText(), false);
        y += font.FONT_HEIGHT + 1;
      }
      GlStateManager.popMatrix();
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

  private static void text(String value, float x, float y, float width, float scale) {
    GlStateManager.pushMatrix();
    GlStateManager.translate(x, y, 0);
    GlStateManager.scale(scale, scale, 1);
    ConsoleTheme.rawText(ConsoleTheme.fit(value, Math.max(1, Math.round(width / scale))), 0, 0, 0xffffffff);
    GlStateManager.popMatrix();
  }

  private static void title(String value, float center, float y, float unit) {
    net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
    float scale = unit * 6;
    GlStateManager.pushMatrix();
    GlStateManager.translate(center - font.getStringWidth(value) * scale / 2, y, 0);
    GlStateManager.scale(scale, scale, 1);
    // FJ_OutlineTitle's eight black copies are three HD pixels from the white copy.
    for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++)
      if (dx != 0 || dy != 0) font.drawString(value, dx * .5f, dy * .5f, 0xff000000, false);
    font.drawString(value, 0, 0, 0xffffffff);
    GlStateManager.popMatrix();
  }
}

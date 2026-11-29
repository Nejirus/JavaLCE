package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Release 1.0.16's PS4 pointer HTML panel, adapted to Forge 1.11's string tooltip event. */
public final class Ps4ItemTooltips {
  @SubscribeEvent
  public void tooltip(RenderTooltipEvent.Pre event) {
    Minecraft mc = Minecraft.getMinecraft();
    if (!ClientConfig.consoleMenus
        || mc.currentScreen == null
        || event.getStack().isEmpty()
        || event.getLines().isEmpty()) return;
    event.setCanceled(true);
    FontRenderer font = event.getFontRenderer();
    List<String> lines = event.getLines();
    int width = lines.stream().mapToInt(font::getStringWidth).max().orElse(1),
        height = lines.size() * 10;
    float base = Math.min(mc.currentScreen.width / 1920f, mc.currentScreen.height / 1080f),
        scale = base * Ps4UiScale.factor(ClientConfig.consoleUiSize),
        textScale = 2;
    // Both FontRenderer::renderDefaultChar and ::renderUnicodeChar draw an eight-unit quad.
    float glyph = 8 * textScale;
    Ps4PointerPanelLayout.Panel panel =
        Ps4PointerPanelLayout.layout(width * textScale, height * textScale, glyph, false);
    float fit =
        Math.min(
            1,
            Math.min(
                mc.currentScreen.width / (panel.width * scale),
                mc.currentScreen.height / (panel.height * scale)));
    textScale *= fit;
    glyph *= fit;
    panel = Ps4PointerPanelLayout.layout(width * textScale, height * textScale, glyph, false);
    float w = Math.max(24, panel.width) * scale, h = Math.max(24, panel.height) * scale;
    float[] anchor = Ps4Information.DATA.cursor.get("PointerTextPanel");
    float x = event.getX() + anchor[4] * scale, y = event.getY() + anchor[5] * scale;
    if (x + w > mc.currentScreen.width) x = event.getX() - w - anchor[4] * scale;
    x = Math.max(0, Math.min(x, mc.currentScreen.width - w));
    y = Math.max(0, Math.min(y, mc.currentScreen.height - h));
    GlStateManager.pushMatrix();
    GlStateManager.translate(0, 0, 500);
    GlStateManager.disableDepth();
    try {
      Ps4UiArt art = new Ps4UiArt(x, y, scale);
      art.panel("FJ_PointerTextPanel", 0, 0, w / scale / 36, h / scale / 36);
      GlStateManager.translate(x + panel.textX * scale, y + panel.textY * scale, 0);
      GlStateManager.scale(textScale * scale, textScale * scale, 1);
      for (int i = 0; i < lines.size(); i++)
        font.drawStringWithShadow(lines.get(i), 0, i * 10, 0xffffffff);
    } finally {
      GlStateManager.enableDepth();
      GlStateManager.color(1, 1, 1, 1);
      GlStateManager.popMatrix();
    }
  }
}

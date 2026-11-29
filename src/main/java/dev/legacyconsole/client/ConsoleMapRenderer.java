package dev.legacyconsole.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** LCE map paper and coordinate caption, with a separate caption margin on held maps. */
public final class ConsoleMapRenderer extends MapItemRenderer {
  // Center the complete map inside the LCE paper with equal margins on all four sides.
  // Two seven-pixel inset units also leave room for the coordinate caption above it.
  private static final float BORDER = 7;
  private static final float INSET = BORDER * 2;
  private static final float CONTENT_SCALE = (128 - INSET * 2) / 128;

  public ConsoleMapRenderer(Minecraft mc, MapItemRenderer original) {
    super(mc.getTextureManager());
    // Retain native map instances, textures and update packets across installation.
    ReflectionHelper.setPrivateValue(
        MapItemRenderer.class,
        this,
        ReflectionHelper.getPrivateValue(
            MapItemRenderer.class, original, "loadedMaps", "field_148252_c"),
        "loadedMaps",
        "field_148252_c");
  }

  public static String coordinates(double x, double y, double z) {
    return "X: "
        + MathHelper.floor(x)
        + ", Y: "
        + MathHelper.floor(y)
        + ", Z: "
        + MathHelper.floor(z);
  }

  @Override
  public void renderMap(MapData data, boolean inFrame) {
    if (inFrame) {
      super.renderMap(data, true);
      return;
    }
    GlStateManager.pushMatrix();
    boolean legacy = LegacyWorldPresentation.finiteOverworld();
    if (!legacy) {
      GlStateManager.translate(INSET, INSET, 0);
      GlStateManager.scale(CONTENT_SCALE, CONTENT_SCALE, 1);
    }
    super.renderMap(data, inFrame);
    GlStateManager.popMatrix();
    Minecraft mc = Minecraft.getMinecraft();
    if (mc.player == null) return;
    String text = coordinates(mc.player.posX, mc.player.posY, mc.player.posZ);
    GlStateManager.pushMatrix();
    GlStateManager.translate(0, legacy ? 0 : 4, -.06f);
    float scale = Math.min(1f, 128f / Math.max(1, mc.fontRendererObj.getStringWidth(text)));
    GlStateManager.scale(scale, scale, 1);
    GlStateManager.color(1, 1, 1, 1);
    mc.fontRendererObj.drawString(text, 0, 0, 0xff000000);
    GlStateManager.popMatrix();
    GlStateManager.color(1, 1, 1, 1);
  }
}

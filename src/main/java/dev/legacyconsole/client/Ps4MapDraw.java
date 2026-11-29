package dev.legacyconsole.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.*;

/**
 * Native Java map image/marker transform with the 1.17 port's PS4 atlases and stable float depths.
 */
public final class Ps4MapDraw {
  private static final ResourceLocation JAVA_ICONS =
      new ResourceLocation("textures/map/map_icons.png");
  private static final ResourceLocation
      PLAYERS = new ResourceLocation("legacyconsole", "textures/ps4/maps/mapicons.png"),
      OFF_MAP = new ResourceLocation("legacyconsole", "textures/ps4/maps/additionalmapicons.png");

  private Ps4MapDraw() {}

  public static float nextLayer(float layer) {
    return layer - .01f;
  }

  public static void render(MapData data, ResourceLocation texture, boolean frame) {
    Minecraft mc = Minecraft.getMinecraft();
    Tessellator t = Tessellator.getInstance();
    VertexBuffer b = t.getBuffer();
    mc.getTextureManager().bindTexture(texture);
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.enableBlend();
    GlStateManager.tryBlendFuncSeparate(
        GlStateManager.SourceFactor.ONE,
        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
        GlStateManager.SourceFactor.ZERO,
        GlStateManager.DestFactor.ONE);
    GlStateManager.disableAlpha();
    quad(b, 0, 0, 128, 128, -.02f, 0, 0, 1, 1);
    t.draw();
    GlStateManager.enableAlpha();
    GlStateManager.disableBlend();
    int id = mapId(data.mapName), index = 0;
    float layer = -.04f;
    for (MapDecoration marker : data.mapDecorations.values()) {
      int image = Ps4MapMarkers.image(ClientMapPlayers.slot(id, index++), marker.getType());
      if (frame && !marker.renderOnFrame()) continue;
      mc.getTextureManager().bindTexture(image < 0 ? JAVA_ICONS : image >= 16 ? OFF_MAP : PLAYERS);
      int cell = image < 0 ? marker.getImage() & 255 : image & 15;
      float u = (cell % 4) / 4f, v = (cell / 4) / 4f;
      GlStateManager.pushMatrix();
      GlStateManager.translate(marker.getX() / 2f + 64, marker.getY() / 2f + 64, layer);
      GlStateManager.rotate(marker.getRotation() * 360f / 16, 0, 0, 1);
      GlStateManager.scale(4, 4, 3);
      GlStateManager.translate(-.125f, .125f, 0);
      // The native icon's V direction is reversed relative to the map image.
      quad(b, -1, -1, 1, 1, 0, u, v + .25f, u + .25f, v);
      t.draw();
      GlStateManager.popMatrix();
      layer = nextLayer(layer);
    }
    GlStateManager.color(1, 1, 1, 1);
  }

  private static int mapId(String name) {
    try {
      return Integer.parseInt(name.substring(name.lastIndexOf('_') + 1));
    } catch (NumberFormatException e) {
      return -1;
    }
  }

  private static void quad(
      VertexBuffer b,
      double left,
      double top,
      double right,
      double bottom,
      double z,
      double u0,
      double v0,
      double u1,
      double v1) {
    b.begin(7, DefaultVertexFormats.POSITION_TEX);
    b.pos(left, bottom, z).tex(u0, v1).endVertex();
    b.pos(right, bottom, z).tex(u1, v1).endVertex();
    b.pos(right, top, z).tex(u1, v0).endVertex();
    b.pos(left, top, z).tex(u0, v0).endVertex();
  }
}

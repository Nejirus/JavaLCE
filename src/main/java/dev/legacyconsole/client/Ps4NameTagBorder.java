package dev.legacyconsole.client;

import dev.legacyconsole.world.Ps4PlayerColors;
import java.lang.reflect.*;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

/** Original PS4 name-tag outline, sharing server color slots with the map markers. */
public final class Ps4NameTagBorder {
  private Ps4NameTagBorder() {}

  public static int[] bounds(int width, int baseline) {
    return new int[] {-width / 2 - 1, baseline - 1, width / 2 + 1, baseline + 9};
  }

  public static void drawNameplate(
      FontRenderer font,
      String label,
      float x,
      float y,
      float z,
      int baseline,
      float viewY,
      float viewX,
      boolean reverse,
      boolean sneaking,
      Entity entity) {
    // Preserve the native font/background passes and OptiFine's handling of them.
    EntityRenderer.drawNameplate(font, label, x, y, z, baseline, viewY, viewX, reverse, sneaking);
    if (!(entity instanceof EntityPlayer)) return;
    int slot = ClientPlayerColors.index(entity.getUniqueID());
    if (slot < 0
        || !(label.equals(entity.getDisplayName().getFormattedText())
            || label.equals(entity.getDisplayName().getUnformattedText()))) return;
    int[] box = bounds(font.getStringWidth(label), baseline);
    int rgb = Ps4PlayerColors.nameTagColor(slot);
    float line = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
    GlStateManager.pushMatrix();
    GlStateManager.translate(x, y, z);
    GlStateManager.rotate(-viewY, 0, 1, 0);
    GlStateManager.rotate((reverse ? -1 : 1) * viewX, 1, 0, 0);
    GlStateManager.scale(-.025f, -.025f, .025f);
    GlStateManager.disableLighting();
    GlStateManager.disableTexture2D();
    GlStateManager.enableDepth();
    GlStateManager.depthMask(false);
    GlStateManager.disableBlend();
    GlStateManager.color((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, 1);
    boolean shader = false;
    try {
      shader = ShaderLines.begin();
      GL11.glLineWidth(1);
      GL11.glBegin(GL11.GL_LINE_LOOP);
      GL11.glVertex3f(box[0], box[1], -.005f);
      GL11.glVertex3f(box[0], box[3], -.005f);
      GL11.glVertex3f(box[2], box[3], -.005f);
      GL11.glVertex3f(box[2], box[1], -.005f);
      GL11.glEnd();
    } finally {
      if (shader) ShaderLines.end();
      GL11.glLineWidth(line);
      GlStateManager.color(1, 1, 1, 1);
      GlStateManager.enableTexture2D();
      GlStateManager.enableLighting();
      GlStateManager.depthMask(true);
      GlStateManager.popMatrix();
    }
  }

  private static final class ShaderLines {
    static Method begin, end;
    static Field loaded, world, shadow;

    static {
      try {
        Class<?> c =
            Class.forName(
                "net.optifine.shaders.Shaders", false, Ps4NameTagBorder.class.getClassLoader());
        try {
          begin = c.getMethod("beginLines");
          end = c.getMethod("endLines");
        } catch (NoSuchMethodException old) {
          begin = c.getMethod("beginLeash");
          end = c.getMethod("endLeash");
        }
        loaded = c.getField("shaderPackLoaded");
        world = c.getField("isRenderingWorld");
        shadow = c.getField("isShadowPass");
      } catch (ReflectiveOperationException | LinkageError e) {
        begin = null;
      }
    }

    static boolean begin() {
      if (begin == null) return false;
      try {
        if (!loaded.getBoolean(null) || !world.getBoolean(null) || shadow.getBoolean(null))
          return false;
        begin.invoke(null);
        return true;
      } catch (ReflectiveOperationException e) {
        throw new IllegalStateException("OptiFine line pass", e);
      }
    }

    static void end() {
      try {
        end.invoke(null);
      } catch (ReflectiveOperationException e) {
        throw new IllegalStateException("OptiFine line pass", e);
      }
    }
  }
}

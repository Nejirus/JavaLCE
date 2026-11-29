package dev.legacyconsole.client.loading;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.*;

/** The modern GUI shader's neutral texture/color path on 1.11's fixed-function renderer. */
final class ConsoleLoadingCanvas implements AutoCloseable {
  private final int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
  private final boolean fog = GL11.glIsEnabled(GL11.GL_FOG),
      lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
  private final boolean srgbSupported =
      GLContext.getCapabilities().GL_EXT_framebuffer_sRGB
          || GLContext.getCapabilities().GL_ARB_framebuffer_sRGB;
  private final boolean srgb = srgbSupported && GL11.glIsEnabled(0x8db9);
  private final int program = OpenGlHelper.shadersSupported ? GL11.glGetInteger(0x8b8d) : 0;
  private final boolean lightmap;

  ConsoleLoadingCanvas() {
    GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
    lightmap = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
    GlStateManager.disableTexture2D();
    GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    GlStateManager.enableTexture2D();
    GlStateManager.disableFog();
    GlStateManager.disableLighting();
    GlStateManager.color(1, 1, 1, 1);
    if (OpenGlHelper.shadersSupported) OpenGlHelper.glUseProgram(0);
    if (srgbSupported) GL11.glDisable(0x8db9);
  }

  @Override
  public void close() {
    if (OpenGlHelper.shadersSupported) OpenGlHelper.glUseProgram(program);
    if (srgbSupported) {
      if (srgb) GL11.glEnable(0x8db9);
      else GL11.glDisable(0x8db9);
    }
    if (fog) GlStateManager.enableFog();
    else GlStateManager.disableFog();
    if (lighting) GlStateManager.enableLighting();
    else GlStateManager.disableLighting();
    GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
    if (lightmap) GlStateManager.enableTexture2D();
    else GlStateManager.disableTexture2D();
    GlStateManager.setActiveTexture(active);
    GlStateManager.color(1, 1, 1, 1);
  }
}

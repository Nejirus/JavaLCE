package dev.legacyconsole.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderManager;

/** Fullscreen branch of LCE Gui.cpp's animated-character renderer. */
public final class LcePaperDoll {
  private static LcePaperDollState state = new LcePaperDollState();
  private static EntityPlayerSP previousPlayer;
  private static boolean visible;

  private LcePaperDoll() {}

  public static boolean visible() {
    return visible;
  }

  public static void render() {
    Minecraft game = Minecraft.getMinecraft();
    EntityPlayerSP player = game.player;
    if (player != previousPlayer) {
      state = new LcePaperDollState();
      previousPlayer = player;
    }
    boolean gui =
        ClientConfig.consoleHud
            && ClientConfig.animatedCharacter
            && player != null
            && game.currentScreen == null
            && !game.gameSettings.hideGUI
            && !game.gameSettings.showDebugInfo
            && !player.isSpectator();
    visible =
        state.frame(
            gui,
            player != null && player.isSneaking(),
            player != null && player.isSprinting(),
            player != null && player.capabilities.isFlying);
    if (!visible) return;
    RenderManager manager = game.getRenderManager();
    float yaw = player.rotationYaw, oldYaw = player.prevRotationYaw;
    float pitch = player.rotationPitch, oldPitch = player.prevRotationPitch;
    float head = player.rotationYawHead, oldHead = player.prevRotationYawHead;
    float view = manager.playerViewY;
    boolean shadow = manager.isRenderShadow();
    GlStateManager.enableColorMaterial();
    GlStateManager.enableRescaleNormal();
    GlStateManager.enableDepth();
    GlStateManager.pushMatrix();
    try {
      GlStateManager.translate(game.displayHeight >= 720 ? 29 : 51, 39, 50);
      GlStateManager.scale(-12, 12, 12);
      GlStateManager.rotate(180, 0, 0, 1);
      GlStateManager.rotate(135, 0, 1, 0);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135, 0, 1, 0);
      float tilt = -(float) Math.atan(10f / 40f) * 20;
      GlStateManager.rotate(tilt, 1, 0, 0);
      GlStateManager.rotate(player.renderYawOffset - (float) Math.atan(-1) * 20, 0, 1, 0);
      GlStateManager.color(1, 1, 1, 1);
      player.rotationYaw = player.prevRotationYaw = player.renderYawOffset;
      player.rotationYawHead = player.prevRotationYawHead = player.renderYawOffset;
      player.rotationPitch = player.prevRotationPitch = tilt;
      manager.setPlayerViewY(180);
      // LCE isGuiRender omits the world shadow/fire pass. Render the native
      // player model directly, preserving skins, equipment and cape layers.
      manager.setRenderShadow(false);
      manager.<EntityPlayerSP>getEntityRenderObject(player).doRender(player, 0, 0, 0, 0, 1);
    } finally {
      manager.setPlayerViewY(view);
      manager.setRenderShadow(shadow);
      player.rotationYaw = yaw;
      player.prevRotationYaw = oldYaw;
      player.rotationPitch = pitch;
      player.prevRotationPitch = oldPitch;
      player.rotationYawHead = head;
      player.prevRotationYawHead = oldHead;
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.color(1, 1, 1, 1);
    }
  }
}

package dev.legacyconsole.client;

import dev.legacyconsole.client.input.ControllerInput;
import dev.legacyconsole.client.ui.ConsoleTheme;
import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.*;

/**
 * LCE's original floating HUD, with the native HUD retained for unsupported Java status effects.
 */
public final class ConsoleHud {
  private static final EnumSet<RenderGameOverlayEvent.ElementType> BOTTOM =
      EnumSet.of(
          RenderGameOverlayEvent.ElementType.HOTBAR, RenderGameOverlayEvent.ElementType.ARMOR,
          RenderGameOverlayEvent.ElementType.HEALTH, RenderGameOverlayEvent.ElementType.FOOD,
          RenderGameOverlayEvent.ElementType.AIR, RenderGameOverlayEvent.ElementType.HEALTHMOUNT,
          RenderGameOverlayEvent.ElementType.JUMPBAR,
              RenderGameOverlayEvent.ElementType.EXPERIENCE);
  private boolean tooltips, tooltipsSuppressed, originalHud;
  private static final java.lang.reflect.Method TOOL =
      net.minecraftforge.fml.relauncher.ReflectionHelper.findMethod(
          net.minecraftforge.client.GuiIngameForge.class,
          "renderToolHighlight",
          "renderToolHighlight",
          net.minecraft.client.gui.ScaledResolution.class);
  private final EnumSet<RenderGameOverlayEvent.ElementType> pushed =
      EnumSet.noneOf(RenderGameOverlayEvent.ElementType.class);

  @SubscribeEvent
  public void chat(RenderGameOverlayEvent.Chat event) {
    Minecraft game = Minecraft.getMinecraft();
    if (ClientConfig.consoleHud
        && game.ingameGUI.getChatGUI() instanceof dev.legacyconsole.client.ui.ConsoleChat) {
      dev.legacyconsole.client.ui.ConsoleChat chat =
          (dev.legacyconsole.client.ui.ConsoleChat) game.ingameGUI.getChatGUI();
      event.setPosX(chat.inset());
      event.setPosY(chat.baseline());
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public void before(RenderGameOverlayEvent.Pre e) {
    if (ClientConfig.consoleHud && e.getType() == RenderGameOverlayEvent.ElementType.ALL) {
      originalHud = LceHudRenderer.supported(Minecraft.getMinecraft());
      tooltips = Minecraft.getMinecraft().gameSettings.heldItemTooltips;
      Minecraft.getMinecraft().gameSettings.heldItemTooltips = false;
      tooltipsSuppressed = true;
    }
    if (ClientConfig.consoleHud
        && e.getType()==RenderGameOverlayEvent.ElementType.CROSSHAIRS
        && (Minecraft.getMinecraft().currentScreen!=null
            || originalHud && !Minecraft.getMinecraft().gameSettings.showDebugInfo)) {
      e.setCanceled(true);
      return;
    }
    if (ClientConfig.consoleHud
        && BOTTOM.contains(e.getType())
        && (Minecraft.getMinecraft().currentScreen != null || originalHud)) {
      e.setCanceled(true);
      return;
    }
    if (ClientConfig.consoleHud && BOTTOM.contains(e.getType()) && !e.isCanceled()) {
      GlStateManager.pushMatrix();
      float factor=LceHudLayout.factor(ClientConfig.hudSize);
      float cx=e.getResolution().getScaledWidth()/2f,cy=e.getResolution().getScaledHeight();
      GlStateManager.translate(cx,cy-(20+ClientConfig.hudLift),0);
      GlStateManager.scale(factor,factor,1);
      GlStateManager.translate(-cx,-cy,0);
      pushed.add(e.getType());
    }
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public void after(RenderGameOverlayEvent.Post e) {
    if (pushed.remove(e.getType())) GlStateManager.popMatrix();
    if (e.getType() == RenderGameOverlayEvent.ElementType.ALL && tooltipsSuppressed) {
      Minecraft mc = Minecraft.getMinecraft();
      mc.gameSettings.heldItemTooltips = tooltips;
      tooltipsSuppressed = false;
      if (originalHud && mc.currentScreen == null && !mc.gameSettings.hideGUI)
        LceHudRenderer.render(e.getResolution(), e.getPartialTicks());
      if (tooltips && mc.currentScreen == null) {
        GlStateManager.pushMatrix();
        float offset = -(20 + ClientConfig.hudLift);
        if (originalHud) {
          float target =
              LceHudRenderer.layout(e.getResolution()).rootY
                  + (mc.playerController.shouldDrawHUD() ? -16 : 11)
                      * LceHudRenderer.layout(e.getResolution()).factor;
          offset =
              target
                  - (e.getResolution().getScaledHeight()
                      - (mc.playerController.shouldDrawHUD() ? 59 : 45));
        }
        GlStateManager.translate(0, offset, 0);
        try {
          TOOL.invoke(mc.ingameGUI, e.getResolution());
        } catch (ReflectiveOperationException error) {
          dev.legacyconsole.LegacyConsole.log.warn("Cannot render held item label", error);
        } finally {
          GlStateManager.popMatrix();
        }
      }
    }
  }

  @SubscribeEvent
  public void hints(RenderGameOverlayEvent.Post e) {
    Minecraft mc = Minecraft.getMinecraft();
    if (e.getType() == RenderGameOverlayEvent.ElementType.ALL) LcePaperDoll.render();
    if (!ClientConfig.consoleHud
        || e.getType() != RenderGameOverlayEvent.ElementType.ALL
        || mc.player == null
        || mc.currentScreen != null
        || mc.gameSettings.hideGUI
        || mc.gameSettings.showDebugInfo) return;
    int h = e.getResolution().getScaledHeight();
    if (ControllerInput.INSTANCE.state.connected) {
      String[] actions = LceActionPrompts.actions(mc);
      ConsoleTheme.footer(e.getResolution().getScaledWidth(), h, actions);
    } else mc.fontRendererObj.drawStringWithShadow("C  Crafting", 7, h - 13, ConsoleTheme.TEXT);
    if (ClientConfig.coordinates)
      mc.fontRendererObj.drawStringWithShadow(
          "Position: "
              + MathHelper.floor(mc.player.posX)
              + ", "
              + MathHelper.floor(mc.player.posY)
              + ", "
              + MathHelper.floor(mc.player.posZ),
          LcePaperDoll.visible() ? 48 : 7,
          7,
          ConsoleTheme.TEXT);
    GlStateManager.color(1, 1, 1, 1);
  }
}

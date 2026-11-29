package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import java.nio.FloatBuffer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.*;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * UIComponent_Chat's ten lines and Gui::getOpacity, retaining Java's history and rich components.
 */
public final class ConsoleChat extends GuiNewChat {
  private final Minecraft game;
  private final FloatBuffer pose = BufferUtils.createFloatBuffer(16);

  public ConsoleChat(Minecraft mc, GuiNewChat previous) {
    super(mc);
    game = mc;
    for (String[] field :
        new String[][] {
          {"chatLines", "field_146252_h"},
          {"drawnChatLines", "field_146253_i"},
          {"sentMessages", "field_146248_g"}
        }) {
      List target = ReflectionHelper.getPrivateValue(GuiNewChat.class, this, field);
      List source = ReflectionHelper.getPrivateValue(GuiNewChat.class, previous, field);
      target.addAll(source);
    }
  }

  public int baseline() {
    ScaledResolution resolution = new ScaledResolution(game);
    int h = resolution.getScaledHeight();
    if (getChatOpen()) return h - 34;
    return dev.legacyconsole.client.LceHudRenderer.supported(game)
        ? Math.round(dev.legacyconsole.client.LceHudRenderer.layout(resolution).rootY - 12)
        : h - (ClientConfig.hudLift + 85);
  }

  public int inset() {
    return 12;
  }

  private List<ChatLine> lines() {
    return ReflectionHelper.getPrivateValue(
        GuiNewChat.class, this, "drawnChatLines", "field_146253_i");
  }

  private int scroll() {
    return ReflectionHelper.getPrivateValue(GuiNewChat.class, this, "scrollPos", "field_146250_j");
  }

  @Override
  public int getChatWidth() {
    if (!ClientConfig.consoleHud) return super.getChatWidth();
    return Math.max(
        80,
        Math.round(
            (new ScaledResolution(game).getScaledWidth() - 2 * inset())
                * game.gameSettings.chatWidth));
  }

  @Override
  public int getLineCount() {
    if (!ClientConfig.consoleHud) return super.getLineCount();
    int top =
        game.guiAchievement instanceof ConsoleAchievement
                && ((ConsoleAchievement) game.guiAchievement).visible()
            ? 106
            : 12;
    return Math.max(1, Math.min(10, (int) ((baseline() - top) / (10 * getChatScale()))));
  }

  @Override
  public void drawChat(int tick) {
    if (!ClientConfig.consoleHud) {
      super.drawChat(tick);
      return;
    }
    if (game.gameSettings.chatVisibility == EntityPlayer.EnumChatVisibility.HIDDEN) return;
    List<ChatLine> lines = lines();
    int offset = scroll(), width = (int) (getChatWidth() / getChatScale());
    GlStateManager.pushMatrix();
    GlStateManager.scale(getChatScale(), getChatScale(), 1);
    pose.clear();
    GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, pose);
    LceChatBackground.Span background =
        LceChatBackground.span(
            new ScaledResolution(game).getScaledWidth(), pose.get(12), pose.get(0));
    for (int i = 0; i < getLineCount() && i + offset < lines.size(); i++) {
      ChatLine line = lines.get(i + offset);
      double fade = Math.max(0, Math.min(1, (1 - (tick - line.getUpdatedCounter()) / 200.0) * 10));
      int alpha =
          (int)
              (255
                  * (getChatOpen() ? 1 : fade * fade)
                  * (game.gameSettings.chatOpacity * .9f + .1f));
      if (alpha <= 3) continue;
      int y = -i * 10;
      drawRect(
          background.left(),
          y - 10,
          background.right(),
          y,
          LceChatBackground.color(alpha / 2 << 24));
      GlStateManager.enableBlend();
      game.fontRendererObj.drawStringWithShadow(
          line.getChatComponent().getFormattedText(), 0, y - 9, (alpha << 24) | 0xFFFFFF);
    }
    if (getChatOpen() && lines.size() > getLineCount()) {
      int extent = getLineCount() * 10, thumb = Math.max(5, extent * getLineCount() / lines.size());
      int sy = -offset * (extent - thumb) / Math.max(1, lines.size() - getLineCount());
      drawRect(width + 6, sy - thumb, width + 8, sy, 0xBFC6C6C6);
    }
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.popMatrix();
  }

  @Override
  public ITextComponent getChatComponent(int mouseX, int mouseY) {
    if (!ClientConfig.consoleHud) return super.getChatComponent(mouseX, mouseY);
    if (!getChatOpen()) return null;
    ScaledResolution r = new ScaledResolution(game);
    float scale = getChatScale();
    float x = (mouseX / (float) r.getScaleFactor() - inset()) / scale;
    float y = (mouseY / (float) r.getScaleFactor() - (r.getScaledHeight() - baseline())) / scale;
    int row = (int) (y / 10) + scroll();
    List<ChatLine> lines = lines();
    if (x < 0
        || x > getChatWidth() / scale
        || y < 0
        || y >= getLineCount() * 10
        || row >= lines.size()) return null;
    int advance = 0;
    for (ITextComponent part : lines.get(row).getChatComponent())
      if (part instanceof TextComponentString) {
        advance +=
            game.fontRendererObj.getStringWidth(
                GuiUtilRenderComponents.removeTextColorsIfConfigured(
                    ((TextComponentString) part).getText(), false));
        if (advance > x) return part;
      }
    return null;
  }
}

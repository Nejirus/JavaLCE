package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.Achievement;

/** Legacy4J's centered pointer-panel notification, adapted to 1.11's achievement API. */
public final class ConsoleAchievement extends GuiAchievement {
  private final Minecraft game;
  private Achievement achievement;
  private long since;
  private boolean helper;

  public ConsoleAchievement(Minecraft mc) {
    super(mc);
    game = mc;
  }

  @Override
  public void displayAchievement(Achievement value) {
    super.displayAchievement(value);
    achievement = value;
    since = Minecraft.getSystemTime();
    helper = false;
  }

  @Override
  public void displayUnformattedAchievement(Achievement value) {
    super.displayUnformattedAchievement(value);
    achievement = value;
    since = Minecraft.getSystemTime();
    helper = true;
  }

  @Override
  public void clearAchievements() {
    super.clearAchievements();
    achievement = null;
    since = 0;
  }

  public boolean visible() {
    return achievement != null && Minecraft.getSystemTime() - since < 5000;
  }

  @Override
  public void updateAchievementWindow() {
    if (!ClientConfig.consoleHud) {
      super.updateAchievementWindow();
      return;
    }
    if (!visible()) {
      if (achievement != null) clearAchievements();
      return;
    }
    if (game.player == null || game.gameSettings.hideGUI) return;
    ScaledResolution resolution = new ScaledResolution(game);
    long elapsed = Minecraft.getSystemTime() - since;
    String name = achievement.getStatName().getUnformattedText();
    String subtitle = helper ? achievement.getDescription() : I18n.format("achievement.get");
    int w =
        Math.min(
            resolution.getScaledWidth() - 24,
            Math.max(
                220,
                Math.max(
                        game.fontRendererObj.getStringWidth(name),
                        game.fontRendererObj.getStringWidth(subtitle))
                    + 84));
    int x = (resolution.getScaledWidth() - w) / 2;
    float show = Math.min(1, Math.min(elapsed / 250f, (5000 - elapsed) / 250f));
    int y = Math.round(-46 + 96 * show);
    game.entityRenderer.setupOverlayRendering();
    GlStateManager.disableDepth();
    GlStateManager.disableLighting();
    GlStateManager.enableBlend();
    GlStateManager.color(1, 1, 1, 1);
    ConsoleTheme.sprite("gui/sprites/tiles/pointer_panel", x, y, w, 46);
    game.getTextureManager().bindTexture(game.player.getLocationSkin());
    Gui.drawScaledCustomSizeModalRect(x + 8, y + 9, 8, 8, 8, 8, 28, 28, 64, 64);
    Gui.drawScaledCustomSizeModalRect(x + 8, y + 9, 40, 8, 8, 8, 28, 28, 64, 64);
    ConsoleTheme.centered(ConsoleTheme.fit(name, w - 88), x + w / 2, y + 10, ConsoleTheme.TEXT);
    ConsoleTheme.centered(ConsoleTheme.fit(subtitle, w - 88), x + w / 2, y + 27, 0xFFFFFF55);
    ConsoleTheme.sprite("gui/sprites/tiles/small_panel", x + w - 36, y + 9, 28, 28);
    RenderHelper.enableGUIStandardItemLighting();
    game.getRenderItem().renderItemAndEffectIntoGUI(achievement.theItemStack, x + w - 30, y + 15);
    RenderHelper.disableStandardItemLighting();
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.enableDepth();
  }
}

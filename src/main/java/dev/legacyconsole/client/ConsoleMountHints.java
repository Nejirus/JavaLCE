package dev.legacyconsole.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.entity.passive.AbstractHorse;

/** Only the native passenger-packet mount hint; normal overlay messages keep their own path. */
public final class ConsoleMountHints {
  private ConsoleMountHints() {}

  public static void overlay(GuiIngame gui, String message, boolean animateColor) {
    Minecraft mc = Minecraft.getMinecraft();
    if (ClientConfig.consoleHud
        && mc.player != null
        && mc.player.getRidingEntity() instanceof AbstractHorse) return;
    gui.setOverlayMessage(message, animateColor);
  }
}

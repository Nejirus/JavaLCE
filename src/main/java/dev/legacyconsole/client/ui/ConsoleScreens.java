package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.network.OpenCraftingRequest;
import net.minecraft.client.Minecraft;

/** LCE keeps the creative item picker separate from the player's inventory. */
public final class ConsoleScreens {
  private ConsoleScreens() {}

  public static void craftingOrCreative() {
    Minecraft mc = Minecraft.getMinecraft();
    if (mc.player == null || mc.player.isSpectator()) return;
    if (mc.playerController.isInCreativeMode())
      mc.displayGuiScreen(new ConsoleCreativeScreen(mc.player));
    else LegacyConsole.NETWORK.sendToServer(new OpenCraftingRequest());
  }
}

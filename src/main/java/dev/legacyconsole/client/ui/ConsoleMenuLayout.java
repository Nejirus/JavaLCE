package dev.legacyconsole.client.ui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

/** LCE's 720p pause/settings scene coordinates projected into Minecraft GUI units. */
final class ConsoleMenuLayout extends Gui {
  private static final ResourceLocation LOGO =
      new ResourceLocation("textures/gui/title/minecraft.png");

  private static final ConsoleMenuLayout DRAW = new ConsoleMenuLayout();

  private ConsoleMenuLayout() {}

  static void background(int width, int height) {
    if (Minecraft.getMinecraft().world == null) ConsoleTheme.background(width, height);
    // MenuBackground720.swf: original solid black fill, alpha 0x3f.
    else drawRect(0, 0, width, height, 0x3f000000);
  }

  static void logo(int width, int height) {
    Minecraft.getMinecraft().getTextureManager().bindTexture(LOGO);
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.enableBlend();
    GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    int y = Math.round(height * 56f / 720f);
    DRAW.drawTexturedModalRect(width / 2 - 137, y, 0, 0, 155, 44);
    DRAW.drawTexturedModalRect(width / 2 + 18, y, 0, 45, 119, 44);
  }

  static void rows(List<GuiButton> buttons, int width, int height, int buttonWidth) {
    int top = Math.round(height * 250f / 720f);
    int pitch =
        buttons.size() < 2
            ? 25
            : Math.min(25, Math.max(18, (height - 32 - top - 20) / (buttons.size() - 1)));
    for (int i = 0; i < buttons.size(); i++) {
      GuiButton b = buttons.get(i);
      b.xPosition = (width - buttonWidth) / 2;
      b.yPosition = top + i * pitch;
      b.width = buttonWidth;
      b.height = 20;
    }
  }

  static GuiButton activation(GuiScreen screen, List<GuiButton> buttons) {
    GuiButton b = MenuFocus.vertical(buttons, MenuFocus.id(screen), 0);
    if (b != null) b.playPressSound(Minecraft.getMinecraft().getSoundHandler());
    return b;
  }
}

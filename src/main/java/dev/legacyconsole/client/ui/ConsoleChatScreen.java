package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.text.ITextComponent;
import org.lwjgl.input.Mouse;

/** Original reference text-field artwork around native history, commands, links and completion. */
public final class ConsoleChatScreen extends GuiChat {
  public ConsoleChatScreen(String text) {
    super(text);
  }

  @Override
  public void initGui() {
    super.initGui();
    inputField.xPosition = 15;
    inputField.yPosition = height - 19;
    inputField.width = width - 30;
    inputField.height = 14;
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    ConsoleTheme.sprite(
        "gui/sprites/widget/text_field_highlighted", 8, height - 25, width - 16, 21);
    inputField.drawTextBox();
    ITextComponent part = mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
    if (part != null && part.getStyle().getHoverEvent() != null) handleComponentHover(part, mx, my);
  }
}

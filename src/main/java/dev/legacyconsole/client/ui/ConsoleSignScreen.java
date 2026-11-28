package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.network.play.client.CPacketUpdateSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.text.TextComponentString;
import org.lwjgl.input.Keyboard;

/** LCE SignEntryMenu: four 15-character rows, its original board, and one final confirmation. */
public final class ConsoleSignScreen extends GuiScreen implements ControllerScreen {
  private final TileEntitySign sign;
  private final String[] original = new String[4], lines = new String[4];
  private int boardX, boardY, selected;
  private boolean submitted;

  public ConsoleSignScreen(TileEntitySign sign) {
    this.sign = sign;
    for (int i = 0; i < 4; i++) original[i] = lines[i] = sign.signText[i].getUnformattedText();
  }

  @Override
  public void initGui() {
    boardX = width / 2 - 72;
    boardY = height / 2 - 80;
    buttonList.clear();
    for (int i = 0; i < 4; i++) buttonList.add(new Line(i, boardX + 5, boardY + 3 + i * 15));
    buttonList.add(new ConsoleButton(4, width / 2 - 100, boardY + 160, 200, 20, "Done"));
    sign.setEditable(false);
    Keyboard.enableRepeatEvents(true);
  }

  private void edit(int row) {
    selected = row;
    ConsoleAudio.play("confirm");
    mc.displayGuiScreen(
        new ConsoleKeyboard(
            this,
            "Edit Sign - Line " + (row + 1),
            lines[row],
            value -> lines[row] = value,
            15,
            value -> fontRendererObj.getStringWidth(value) <= 90));
  }

  private void finish(boolean save) {
    if (submitted) return;
    submitted = true;
    for (int i = 0; i < 4; i++)
      sign.signText[i] = new TextComponentString(save ? lines[i] : original[i]);
    sign.markDirty();
    if (mc.getConnection() != null)
      mc.getConnection().sendPacket(new CPacketUpdateSign(sign.getPos(), sign.signText));
    sign.setEditable(true);
    if (!save) ConsoleAudio.play("back");
    mc.displayGuiScreen(null);
  }

  @Override
  public void onGuiClosed() {
    // Opening the keyboard/settings is not final confirmation of the sign.
    Keyboard.enableRepeatEvents(false);
    sign.setEditable(true);
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    if (button.id < 4) edit(button.id);
    else finish(true);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_ESCAPE) finish(false);
    else if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN)
      controllerDirection(key == Keyboard.KEY_UP ? PadState.UP : PadState.DOWN);
    else if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
      if (selected < 4) edit(selected);
      else {
        ConsoleAudio.play("confirm");
        finish(true);
      }
    } else if (selected < 4) {
      if (key == Keyboard.KEY_BACK && !lines[selected].isEmpty())
        lines[selected] = lines[selected].substring(0, lines[selected].length() - 1);
      else if (ChatAllowedCharacters.isAllowedCharacter(c)
          && lines[selected].length() < 15
          && fontRendererObj.getStringWidth(lines[selected] + c) <= 90) lines[selected] += c;
    }
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    drawDefaultBackground();
    ConsoleTheme.centered("Edit Sign", width / 2, boardY - 25, ConsoleTheme.TEXT);
    ConsoleTheme.sprite("lce/sign_background", boardX, boardY, 144, 156);
    super.drawScreen(mx, my, partial);
    ConsoleTheme.footer(
        width, height, "cross", "Edit", "start_button", "Done", "circle", "Back");
  }

  @Override
  public void controllerOpened() {
    MenuFocus.set(this, selected);
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (direction == PadState.UP || direction == PadState.DOWN) {
      selected = Math.floorMod(selected + (direction == PadState.UP ? -1 : 1), 5);
      MenuFocus.set(this, selected);
      ConsoleAudio.play("focus");
    }
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    if (button == PadState.CROSS) {
      if (selected < 4) edit(selected);
      else {
        ConsoleAudio.play("confirm");
        finish(true);
      }
      return true;
    }
    if (button == PadState.OPTIONS) {
      ConsoleAudio.play("confirm");
      finish(true);
      return true;
    }
    if (button == PadState.CIRCLE) {
      finish(false);
      return true;
    }
    return false;
  }

  private final class Line extends GuiButton {
    Line(int row, int x, int y) {
      super(row, x, y, 134, 15, "");
    }

    @Override
    public void playPressSound(net.minecraft.client.audio.SoundHandler sounds) {
      // edit() owns the press sound for mouse, keyboard and controller alike.
    }

    @Override
    public void drawButton(Minecraft mc, int mx, int my) {
      hovered =
          mx >= xPosition && mx < xPosition + width && my >= yPosition && my < yPosition + height;
      boolean focus = MenuFocus.focused(this, hovered);
      if (hovered && !ControllerCursor.active()) selected = id;
      if (focus)
        ConsoleTheme.sprite(
            "gui/sprites/widget/text_field_highlighted", xPosition, yPosition, width, height);
      ConsoleTheme.centered(
          lines[id], xPosition + width / 2, yPosition + 6, focus ? ConsoleTheme.TEXT : 0xff000000);
    }
  }
}

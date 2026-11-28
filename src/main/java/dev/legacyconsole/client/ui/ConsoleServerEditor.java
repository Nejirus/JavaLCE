package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import java.io.IOException;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.*;
import org.lwjgl.input.Keyboard;

public final class ConsoleServerEditor extends ConsolePanelScreen implements ControllerScreen {
  private final ConsolePlayScreen play;
  private final ServerList servers;
  private final int index;
  private GuiTextField name, address;
  private String savedName, savedAddress;
  private ServerData.ServerResourceMode resources = ServerData.ServerResourceMode.PROMPT;

  public ConsoleServerEditor(ConsolePlayScreen play, ServerList servers, int index) {
    super(play, index == -2 ? "Direct Connection" : index < 0 ? "Add Server" : "Edit Server");
    this.play = play;
    this.servers = servers;
    this.index = index;
    panelH = 200;
    ServerData old = index >= 0 ? servers.getServerData(index) : null;
    savedName = old == null ? "Minecraft Server" : old.serverName;
    savedAddress = old == null ? "" : old.serverIP;
    if (old != null) resources = old.getResourceMode();
  }

  @Override
  public void initGui() {
    super.initGui();
    Keyboard.enableRepeatEvents(true);
    name = new GuiTextField(10, fontRendererObj, panelX + 24, panelY + 45, panelW - 48, 16);
    address = new GuiTextField(11, fontRendererObj, panelX + 24, panelY + 90, panelW - 48, 16);
    name.setEnableBackgroundDrawing(false);
    address.setEnableBackgroundDrawing(false);
    name.setMaxStringLength(128);
    address.setMaxStringLength(32500);
    name.setText(savedName);
    address.setText(savedAddress);
    name.setFocused(true);
    buttonList.add(new ConsoleTextInput(10, panelX + 18, panelY + 41, panelW - 36, 23, savedName));
    buttonList.add(new ConsoleTextInput(11, panelX + 18, panelY + 86, panelW - 36, 23, savedAddress));
    buttonList.add(
        new ConsoleButton(
            0,
            panelX + 18,
            panelY + 123,
            panelW - 36,
            20,
            "Server Textures: " + resources.getMotd().getUnformattedText()));
    buttonList.add(
        new ConsoleButton(
            1,
            panelX + 18,
            panelY + 149,
            panelW - 36,
            20,
            index == -2 ? "Join Server" : "Save Server"));
    buttonList.add(new ConsoleButton(2, panelX + 18, panelY + 173, panelW - 36, 20, "Cancel"));
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 10 || b.id == 11) {
      enterText(b.id == 10);
    } else if (b.id == 0) {
      ServerData.ServerResourceMode[] modes = ServerData.ServerResourceMode.values();
      resources = modes[(resources.ordinal() + 1) % modes.length];
      b.displayString = "Server Textures: " + resources.getMotd().getUnformattedText();
    } else if (b.id == 1) {
      if (address.getText().trim().isEmpty()) return;
      ServerData data =
          index >= 0
              ? servers.getServerData(index)
              : new ServerData(name.getText().trim(), address.getText().trim(), false);
      data.serverName =
          name.getText().trim().isEmpty() ? "Minecraft Server" : name.getText().trim();
      data.serverIP = address.getText().trim();
      data.setResourceMode(resources);
      if (index == -2) play.connect(data);
      else {
        if (index < 0) servers.addServerData(data);
        else servers.set(index, data);
        servers.saveServerList();
        mc.displayGuiScreen(play);
      }
    } else back();
  }

  @Override
  public void updateScreen() {
    name.updateCursorCounter();
    address.updateCursorCounter();
    for (GuiButton b : buttonList) {
      if (b.id == 1) b.enabled = !address.getText().trim().isEmpty();
      if (b.id == 10) b.displayString = name.getText().isEmpty() ? "Server Name" : name.getText();
      if (b.id == 11)
        b.displayString = address.getText().isEmpty() ? "Server Address" : address.getText();
    }
    savedName = name.getText();
    savedAddress = address.getText();
  }

  @Override
  public void onGuiClosed() {
    savedName = name.getText();
    savedAddress = address.getText();
    Keyboard.enableRepeatEvents(false);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_TAB) {
      name.setFocused(!name.isFocused());
      address.setFocused(!name.isFocused());
    } else if (key == Keyboard.KEY_RETURN) {
      for (GuiButton b : buttonList) if (b.id == 1) actionPerformed(b);
    } else if (key == 1) back();
    else {
      name.textboxKeyTyped(c, key);
      address.textboxKeyTyped(c, key);
    }
  }

  @Override
  protected void mouseClicked(int x, int y, int b) throws IOException {
    super.mouseClicked(x, y, b);
    name.mouseClicked(x, y, b);
    address.mouseClicked(x, y, b);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    ConsoleTheme.text("Server Name", panelX + 18, panelY + 29, ConsoleTheme.DARK);
    ConsoleTheme.text("Server Address", panelX + 18, panelY + 74, ConsoleTheme.DARK);
  }

  @Override
  protected String[] footerHints() {
    return new String[] {"cross", "Select / Edit", "square", "Enter Text", "circle", "Back"};
  }

  private void enterText(boolean editName) {
    name.setFocused(editName);
    address.setFocused(!editName);
    mc.displayGuiScreen(
        new ConsoleKeyboard(
            this,
            editName ? "Server Name" : "Server Address",
            editName ? savedName : savedAddress,
            value -> {
              if (editName) savedName = value;
              else savedAddress = value;
            }));
  }

  @Override
  public boolean controllerDirection(int d) {
    return false;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == PadState.SQUARE) {
      int id = MenuFocus.id(this);
      enterText(id == 10 || id != 11 && name.isFocused());
      return true;
    }
    if (b == PadState.L1 || b == PadState.R1) {
      boolean editName = MenuFocus.id(this) != 10;
      name.setFocused(editName);
      address.setFocused(!editName);
      ControllerMenus.focus(this, editName ? 10 : 11);
      return true;
    }
    return false;
  }
}

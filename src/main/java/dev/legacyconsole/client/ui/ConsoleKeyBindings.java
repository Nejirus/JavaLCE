package dev.legacyconsole.client.ui;

import java.io.IOException;
import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public final class ConsoleKeyBindings extends ConsoleVerticalList {
  private KeyBinding[] keys;
  private KeyBinding waiting;

  public ConsoleKeyBindings(GuiScreen parent) {
    super(parent, "Keyboard Bindings");
    panelW = 310;
    panelH = 202;
  }

  @Override
  public void initGui() {
    keys = mc.gameSettings.keyBindings.clone();
    Arrays.sort(
        keys,
        Comparator.comparing(KeyBinding::getKeyCategory)
            .thenComparing(KeyBinding::getKeyDescription));
    super.initGui();
  }

  @Override
  protected int itemCount() {
    return keys.length;
  }

  @Override
  protected String itemLabel(int index) {
    KeyBinding key = keys[index];
    return ConsoleTheme.fit(I18n.format(key.getKeyDescription()), waiting == key ? 95 : 150)
        + ": "
        + (waiting == key
            ? "> Press a key <"
            : net.minecraft.client.settings.GameSettings.getKeyDisplayString(key.getKeyCode()));
  }

  @Override
  protected void activateItem(int index) {
    waiting = keys[index];
    rebuildList();
  }

  private void bind(int key) {
    waiting.setKeyCode(key);
    waiting = null;
    KeyBinding.resetKeyBindingArrayAndHash();
    mc.gameSettings.saveOptions();
    rebuildList();
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (waiting != null) {
      if (key == Keyboard.KEY_ESCAPE) {
        waiting = null;
        rebuildList();
      } else bind(key != 0 ? key : c + 256);
    } else super.keyTyped(c, key);
  }

  @Override
  protected void mouseClicked(int x, int y, int b) throws IOException {
    if (waiting != null) bind(b - 100);
    else super.mouseClicked(x, y, b);
  }
}

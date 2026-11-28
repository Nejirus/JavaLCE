package dev.legacyconsole.client.ui;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.gui.*;
import net.minecraft.world.gen.ChunkProviderSettings;

/** The game's complete preset data, displayed with the reference console widgets. */
public final class ConsolePresetScreen extends ConsolePanelScreen {
  private final List<String> names = new ArrayList<>(), values = new ArrayList<>();
  private final Consumer<String> accept;
  private int page;

  public ConsolePresetScreen(GuiScreen parent, boolean flat, Consumer<String> accept) {
    super(parent, flat ? "Superflat Presets" : "World Presets");
    this.accept = accept;
    panelW = 300;
    panelH = 202;
    Class<?> type = flat ? GuiFlatPresets.class : GuiScreenCustomizePresets.class;
    try {
      Class.forName(type.getName(), true, type.getClassLoader());
      for (Field f : type.getDeclaredFields())
        if (Modifier.isStatic(f.getModifiers()) && List.class.isAssignableFrom(f.getType())) {
          f.setAccessible(true);
          for (Object entry : (List<?>) f.get(null)) {
            String name = null, value = null;
            for (Field v : entry.getClass().getDeclaredFields()) {
              v.setAccessible(true);
              Object o = v.get(entry);
              if (o instanceof String) {
                String s = (String) o;
                if (flat && s.contains(";")) value = s;
                else name = s;
              } else if (o instanceof ChunkProviderSettings.Factory) value = o.toString();
            }
            if (name != null && value != null) {
              names.add(name);
              values.add(value);
            }
          }
          break;
        }
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Cannot read native presets", e);
    }
  }

  @Override
  public void initGui() {
    super.initGui();
    rebuild();
  }

  private void rebuild() {
    buttonList.clear();
    for (int i = 0; i < 5 && page * 5 + i < names.size(); i++)
      addRow(i, i, names.get(page * 5 + i));
    buttonList.add(new ConsoleButton(10, panelX + 18, panelY + 173, 40, 20, "<"));
    buttonList.add(new ConsoleButton(11, panelX + 62, panelY + 173, 40, 20, ">"));
    buttonList.add(
        new ConsoleButton(12, panelX + 106, panelY + 173, panelW - 124, 20, "Enter Preset Code"));
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id < 5) {
      accept.accept(values.get(page * 5 + b.id));
      mc.displayGuiScreen(parent);
    } else if (b.id == 10 || b.id == 11) {
      page = Math.floorMod(page + (b.id == 10 ? -1 : 1), Math.max(1, (names.size() + 4) / 5));
      rebuild();
    } else
      mc.displayGuiScreen(
          new ConsoleKeyboard(parent, "Preset Code", "", value -> accept.accept(value)));
  }
}

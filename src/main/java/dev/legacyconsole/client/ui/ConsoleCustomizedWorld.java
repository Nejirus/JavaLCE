package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.gui.*;

/** Keep Minecraft's actual slider ranges, validators and generator responders. */
public final class ConsoleCustomizedWorld extends GuiCustomizeWorldScreen
    implements ControllerScreen {
  private final GuiCreateWorld create;
  private final List<List<Gui>> categories = new ArrayList<>();
  private int section, page, x, y, w = 316, h = 202;

  public ConsoleCustomizedWorld(GuiCreateWorld parent, String json) {
    super(parent, json);
    create = parent;
  }

  @Override
  public void initGui() {
    super.initGui();
    w = Math.min(316, width - 16);
    h = Math.min(202, height - 46);
    x = (width - w) / 2;
    y = Math.max(29, (height - h + 8) / 2);
    GuiPageButtonList list = NativeFields.first(this, GuiPageButtonList.class);
    categories.clear();
    for (int p = 0; p < list.getPageCount(); p++) {
      list.setPage(p);
      List<Gui> rows = new ArrayList<>();
      for (int i = 0; i < list.getSize(); i++) {
        GuiPageButtonList.GuiEntry e = list.getListEntry(i);
        for (Gui component : new Gui[] {e.getComponent1(), e.getComponent2()})
          if (component instanceof GuiButton || component instanceof GuiTextField)
            rows.add(component);
      }
      categories.add(rows);
    }
    section = Math.min(section, categories.size() - 1);
    rebuild();
  }

  private List<Gui> rows() {
    return categories.get(section);
  }

  private void rebuild() {
    buttonList.clear();
    page = Math.min(page, Math.max(0, (rows().size() - 1) / 5));
    int rowY=y+31;
    for (int i = 0; i < 5 && page * 5 + i < rows().size(); i++) {
      final Gui model = rows().get(page * 5 + i);
      GuiButton b;
      if (model instanceof GuiSlider) {
        GuiSlider slider = (GuiSlider) model;
        b =
            new ConsoleSlider(
                i,
                x + 18,
                y + 31 + i * 25,
                w - 36,
                slider::getSliderPosition,
                v -> slider.setSliderPosition((float) v),
                () -> slider.displayString);
      } else b = new ConsoleButton(i, x + 18, y + 31 + i * 25, w - 36, 20, label(model));
      if(b instanceof ConsoleButton)((ConsoleButton)b).allowCheckbox=model instanceof GuiListButton;
      boolean checkbox=model instanceof GuiListButton;
      b.yPosition=rowY;
      b.height=checkbox?ConsoleOptionLayout.CHECKBOX_HEIGHT:ConsoleOptionLayout.HEIGHT;
      rowY+=checkbox?ConsoleOptionLayout.CHECKBOX_PITCH:ConsoleOptionLayout.PITCH;
      buttonList.add(b);
    }
    buttonList.add(new ConsoleButton(10, x + 18, y + h - 28, 36, 20, "<"));
    buttonList.add(new ConsoleButton(11, x + 58, y + h - 28, 36, 20, ">"));
    buttonList.add(new ConsoleButton(12, x + 98, y + h - 28, 64, 20, "Presets"));
    buttonList.add(new ConsoleButton(13, x + 166, y + h - 28, 54, 20, "Reset"));
    buttonList.add(new ConsoleButton(14, x + 224, y + h - 28, w - 242, 20, "Done"));
  }

  private String label(Gui model) {
    if (model instanceof GuiButton) return ((GuiButton) model).displayString;
    GuiTextField field = (GuiTextField) model;
    GuiPageButtonList list = NativeFields.first(this, GuiPageButtonList.class);
    Gui related = list.getComponent(field.getId() - 32);
    String name =
        related instanceof GuiButton ? ((GuiButton) related).displayString.split(":")[0] : "Value";
    return name + ": " + field.getText();
  }

  private void edit(int index) {
    Gui model = rows().get(page * 5 + index);
    if (model instanceof GuiSlider) return;
    if (model instanceof GuiButton) {
      GuiButton b = (GuiButton) model;
      b.visible = true;
      b.mousePressed(mc, b.xPosition + 2, b.yPosition + 2);
      rebuild();
    } else {
      GuiTextField field = (GuiTextField) model;
      mc.displayGuiScreen(
          new ConsoleKeyboard(
              this,
              label(field).split(":")[0],
              field.getText(),
              value -> {
                try {
                  Float.parseFloat(value);
                  setEntryValue(field.getId(), value);
                } catch (NumberFormatException ignored) {
                }
              }));
    }
  }

  private void section(int delta) {
    section = Math.floorMod(section + delta, categories.size());
    page = 0;
    rebuild();
    ControllerMenus.focus(this, 0);
    ConsoleAudio.play("tab");
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id < 5) edit(b.id);
    else if (b.id == 10 || b.id == 11) {
      page = Math.floorMod(page + (b.id == 10 ? -1 : 1), Math.max(1, (rows().size() + 4) / 5));
      rebuild();
      ControllerMenus.focus(this, 0);
    } else if (b.id == 12)
      mc.displayGuiScreen(new ConsolePresetScreen(this, false, this::loadValues));
    else if (b.id == 13)
      mc.displayGuiScreen(
          new ConsoleConfirmScreen(
              this,
              "Reset World Settings",
              "Reset all generator options to their defaults?",
              () -> {
                loadValues("");
                mc.displayGuiScreen(this);
              }));
    else {
      create.chunkProviderSettingsJson = saveValues();
      mc.displayGuiScreen(create);
    }
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    ConsoleTheme.background(width, height);
    ConsoleTheme.panel(x, y, w, h);
    String[] titles = {"Basic", "Ores", "Terrain", "Expert"};
    for (int i = 0; i < categories.size(); i++) {
      int tw = w / categories.size();
      int tx = x + i * w / categories.size() - (i == 0 ? 0 : 1),
          width = (i + 1) * w / categories.size() - i * w / categories.size() + (i == 0 ? 0 : 1);
      ConsoleTheme.joinedTab(
          tx, y, width, section == i, i == 0 ? 0 : i == categories.size() - 1 ? 2 : 1, titles[i]);
    }
    for (GuiButton b : buttonList) b.drawButton(mc, mx, my);
    ConsoleTheme.centered(
        (page + 1) + " / " + Math.max(1, (rows().size() + 4) / 5),
        width / 2,
        y + h - 42,
        ConsoleTheme.DARK);
    ConsoleTheme.footer(width, height, "cross", "Select", "circle", "Back");
  }

  @Override
  protected void mouseClicked(int mx, int my, int button) throws IOException {
    if (button == 0 && my >= y - 25 && my < y && mx >= x && mx < x + w) {
      section((mx - x) / (w / categories.size()) - section);
      return;
    }
    for (GuiButton b : buttonList)
      if (b.mousePressed(mc, mx, my)) {
        b.playPressSound(mc.getSoundHandler());
        actionPerformed(b);
        break;
      }
  }

  @Override
  protected void mouseReleased(int mx, int my, int button) {
    for (GuiButton b : buttonList) b.mouseReleased(mx, my);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == 1) mc.displayGuiScreen(create);
    else if (key == org.lwjgl.input.Keyboard.KEY_TAB) section(isShiftKeyDown() ? -1 : 1);
  }

  @Override
  public boolean controllerDirection(int d) {
    if (d == PadState.UP || d == PadState.DOWN) return false;
    GuiButton b = MenuFocus.button(this);
    if (b != null && b.id < 5) {
      Gui g = rows().get(page * 5 + b.id);
      if (g instanceof GuiSlider) {
        GuiSlider slider = (GuiSlider) g;
        slider.setSliderPosition(
            Math.max(
                0, Math.min(1, slider.getSliderPosition() + (d == PadState.LEFT ? -.05f : .05f))));
      }
      return true;
    }
    return false;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == PadState.CROSS && MenuFocus.button(this) instanceof ConsoleSlider) return true;
    if (b == PadState.L1 || b == PadState.R1) {
      section(b == PadState.L1 ? -1 : 1);
      return true;
    }
    if (b == PadState.L2 || b == PadState.R2) {
      actionPerformed(new GuiButton(b == PadState.L2 ? 10 : 11, 0, 0, ""));
      return true;
    }
    return false;
  }
}

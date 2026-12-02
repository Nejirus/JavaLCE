package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** LCE presentation of OptiFine's live controls, including its original callbacks and guards. */
public final class ConsoleOptifineScreen extends ConsolePanelScreen implements ControllerScreen {
  private final GuiScreen delegate;
  private final List<Entry> entries = new ArrayList<>();
  private int first, selected, visibleRows, messageHeight;
  private String message = "";

  private final class Entry {
    final GuiButton button;
    final Object packList;
    final int packIndex;
    final String packName;
    final GameSettings.Options option;
    final Object shader;

    Entry(GuiButton button) {
      this.button = button;
      packList = null;
      packIndex = -1;
      packName = null;
      option = OptifineMenus.option(button);
      shader =
          button.getClass().getName().contains("GuiSliderShaderOption")
              ? OptifineMenus.call(button, "getShaderOption", new Class<?>[0])
              : null;
    }

    Entry(Object list, int index, String name) {
      button = null;
      packList = list;
      packIndex = index;
      packName = name;
      option = null;
      shader = null;
    }

    boolean enabled() {
      return button == null || button.enabled;
    }

    boolean slider() {
      return shader != null || (option != null && option.getEnumFloat());
    }

    boolean allowCheckbox() {
      // Default/On/Off and Fast/Fancy/Off remain value selectors, including shader Old Lighting.
      if(button!=null && button.getClass().getSimpleName().equals("GuiButtonEnumShaderOption")) {
        Object kind=OptifineMenus.field(button,"enumShaderOption");
        String name=String.valueOf(kind);
        return name.equals("NORMAL_MAP") || name.equals("SPECULAR_MAP");
      }
      if(button!=null && button.getClass().getSimpleName().equals("GuiButtonShaderOption")) {
        Object setting=OptifineMenus.call(button,"getShaderOption",new Class<?>[0]);
        Object values=OptifineMenus.call(setting,"getValues",new Class<?>[0]);
        return values instanceof String[] && ((String[])values).length==2;
      }
      if(option!=null) {
        String name=option.name().replace("OF_","");
        for(String multiple:new String[]{"DYNAMIC_LIGHTS","WATER_ANIMATED","LAVA_ANIMATED",
            "FOG_FANCY","VIGNETTE","TIME","TRANSLUCENT_BLOCKS","BETTER_GRASS",
            "CONNECTED_TEXTURES","TREES","RAIN","DROPPED_ITEMS","RENDER_CLOUDS"})
          if(name.equals(multiple))return false;
      }
      return true;
    }

    boolean action() {
      return button != null
          && option == null
          && shader == null
          && !button.getClass().getName().contains("GuiButtonEnumShaderOption")
          && !button.getClass().getName().contains("GuiButtonShaderOption");
    }

    String label() {
      if (button == null) {
        int active = (Integer) OptifineMenus.call(packList, "getSelectedIndex", new Class<?>[0]);
        String name =
            packName.equals("OFF")
                ? I18n.format("of.options.shaders.packNone")
                : packName.equals("(internal)")
                    ? I18n.format("of.options.shaders.packDefault")
                    : packName;
        return (active == packIndex ? "\u00a7a" : "") + name;
      }
      if (option != null) return mc.gameSettings.getKeyBinding(option);
      if (button.getClass().getSimpleName().equals("GuiButtonDownloadShaders"))
        return "Download Shaders...";
      return button.displayString;
    }

    double value() {
      return shader != null
          ? ((Number) OptifineMenus.call(shader, "getIndexNormalized", new Class<?>[0]))
              .doubleValue()
          : option.normalizeValue(mc.gameSettings.getOptionFloatValue(option));
    }

    void change(double normalized) {
      if (!enabled()) return;
      float value = (float) Math.max(0, Math.min(1, normalized));
      if (shader != null) {
        Object previous = OptifineMenus.call(shader, "getValue", new Class<?>[0]);
        OptifineMenus.call(shader, "setIndexNormalized", new Class<?>[] {float.class}, value);
        // The native slider callback marks changes, refreshes profiles and saves shader options.
        if (!Objects.equals(previous, OptifineMenus.call(shader, "getValue", new Class<?>[0])))
          OptifineMenus.action(delegate, button, 1);
      } else {
        float next = option.denormalizeValue(value);
        if (next != mc.gameSettings.getOptionFloatValue(option)) {
          mc.gameSettings.setOptionFloatValue(option, next);
          button.displayString = mc.gameSettings.getKeyBinding(option);
        }
      }
    }

    void step(int delta) {
      if (!enabled()) return;
      if (option == GameSettings.Options.GUI_SCALE) {
        int max = Math.max(1, Math.min(mc.displayWidth / 320, mc.displayHeight / 240));
        mc.gameSettings.guiScale = Math.floorMod(mc.gameSettings.guiScale + delta, max + 1);
      } else if (slider()) {
        if (shader != null) {
          Object values = OptifineMenus.call(shader, "getValues", new Class<?>[0]);
          change(value() + delta / (double) Math.max(1, ((String[]) values).length - 1));
        } else {
          float current = mc.gameSettings.getOptionFloatValue(option);
          float next = NativeOptionStep.next(option, current, delta);
          if (next != current) {
            mc.gameSettings.setOptionFloatValue(option, next);
            button.displayString = mc.gameSettings.getKeyBinding(option);
          }
        }
      } else if (packList != null) OptifineMenus.selectPack(packList, packIndex);
      else if (delta < 0 && option != null) {
        mc.gameSettings.setOptionValue(option, -1);
        button.displayString = mc.gameSettings.getKeyBinding(option);
      } else OptifineMenus.action(delegate, button, delta);
    }
  }

  ConsoleOptifineScreen(GuiScreen delegate, GuiScreen previous) {
    super(previous, "Graphics");
    this.delegate = delegate;
  }

  private List<GuiButton> nativeButtons() {
    return ReflectionHelper.getPrivateValue(
        GuiScreen.class, delegate, "buttonList", "field_146292_n");
  }

  private boolean shaders() {
    return delegate.getClass().getSimpleName().equals("GuiShaders");
  }

  private boolean dialog() {
    return delegate instanceof GuiYesNo || delegate.getClass().getSimpleName().equals("GuiMessage");
  }

  private void populate() {
    entries.clear();
    Object heading =
        OptifineMenus.field(delegate, "screenText", "screenTitle", "title", "field_146500_a");
    title = heading instanceof String ? (String) heading : I18n.format("options.videoTitle");
    if (shaders()) {
      Object list = OptifineMenus.field(delegate, "shaderList");
      List<?> names = (List<?>) OptifineMenus.field(list, "shaderslist");
      for (int i = 0; i < names.size(); i++) entries.add(new Entry(list, i, (String) names.get(i)));
    }
    for (GuiButton b : nativeButtons())
      if (b.visible) {
        if (delegate.getClass() == GuiVideoSettings.class && b.id == 200)
          entries.add(
              new Entry(
                  new GuiOptionSlider(
                      GameSettings.Options.FOV.ordinal(), 0, 0, GameSettings.Options.FOV)));
        entries.add(new Entry(b));
      }
    message = "";
    if (dialog()) {
      Object line1 = OptifineMenus.field(delegate, "messageLine1", "field_146351_f");
      Object line2 = OptifineMenus.field(delegate, "messageLine2", "field_146353_s");
      message =
          (line1 == null ? "" : line1.toString())
              + "\n\n"
              + (line2 == null ? "" : line2.toString());
      title = "Graphics";
    }
  }

  @Override
  public void initGui() {
    delegate.setWorldAndResolution(mc, width, height);
    populate();
    panelW = Math.min(ConsoleOptionLayout.WIDTH + 16, width - 16);
    messageHeight =
        message.isEmpty()
            ? 0
            : fontRendererObj.listFormattedStringToWidth(message, panelW - 24).size() * 9 + 10;
    selected = Math.max(0, Math.min(selected, entries.size() - 1));
    rebuild();
  }

  private ConsoleOptionLayout keepVisible() {
    boolean[] boxes = new boolean[entries.size()];
    for(int i=0;i<boxes.length;i++) {
      Entry entry=entries.get(i);
      boxes[i]=!entry.slider() && entry.allowCheckbox() && LceWidgets.toggle(entry.label())!=null;
    }
    ConsoleOptionLayout layout = new ConsoleOptionLayout(width,height,boxes,messageHeight,
        first,selected,ConsoleOptionLayout.CHECKBOX_PITCH);
    panelW=layout.w; panelH=layout.h; panelX=layout.x; panelY=layout.y;
    first=layout.first; visibleRows=layout.rows;
    return layout;
  }

  private void rebuild() {
    ConsoleOptionLayout layout=keepVisible();
    buttonList.clear();
    for (int i = first; i < Math.min(entries.size(), first + visibleRows); i++) {
      Entry entry = entries.get(i);
      int y = layout.rowY(i);
      GuiButton b =
          entry.slider()
              ? new ConsoleSlider(
                  i, panelX + 8, y, panelW - 16, entry::value, entry::change, entry::label)
              : new ConsoleButton(
                  i, panelX + 8, y, panelW - 16, ConsoleOptionLayout.HEIGHT, entry.label());
      b.height = layout.rowHeight(i);
      b.enabled = entry.enabled();
      if (b instanceof ConsoleButton) {
        ((ConsoleButton)b).deferredPressSound=true;
        ((ConsoleButton)b).allowCheckbox=entry.allowCheckbox();
      }
      buttonList.add(b);
    }
    MenuFocus.set(this, selected);
  }

  private void move(int direction) {
    if (entries.isEmpty()) return;
    int previous = selected;
    for (int tries = 0; tries < entries.size(); tries++) {
      selected = Math.floorMod(selected + direction, entries.size());
      if (entries.get(selected).enabled()) break;
    }
    keepVisible();
    rebuild();
    ControllerCursor.navigation();
    ControllerMenus.focus(this, selected);
    if (previous != selected) ConsoleAudio.play("focus");
  }

  private void adjust(int index, int delta) {
    if (index < 0 || index >= entries.size()) return;
    selected = index;
    int scale = mc.gameSettings.guiScale;
    entries.get(index).step(delta);
    mc.gameSettings.saveOptions();
    if (mc.currentScreen != this) return;
    if (scale != mc.gameSettings.guiScale) {
      ScaledResolution r = new ScaledResolution(mc);
      setWorldAndResolution(mc, r.getScaledWidth(), r.getScaledHeight());
    } else {
      populate();
      keepVisible();
      rebuild();
    }
    if (ControllerCursor.active()) ControllerMenus.focus(this, selected);
  }

  private void details() {
    Entry entry = entries.get(selected);
    Object manager = OptifineMenus.field(delegate, "tooltipManager");
    if (entry.button == null || manager == null) return;
    Object provider = OptifineMenus.field(manager, "tooltipProvider");
    String[] lines =
        (String[])
            OptifineMenus.call(
                provider,
                "getTooltipLines",
                new Class<?>[] {GuiButton.class, int.class},
                entry.button,
                Math.min(250, width - 60));
    if (lines != null && lines.length > 0)
      mc.displayGuiScreen(new ConsoleOptionInfo(this, entry.label(), lines));
  }

  @Override
  protected String[] footerHints() {
    return new String[] {"cross", "Select", "circle", "Back", "square", "Details"};
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    selected = b.id;
    if (!(b instanceof ConsoleSlider)) {
      adjust(selected, 1);
      ConsoleAudio.play("confirm");
    }
  }

  @Override
  protected void back() {
    ConsoleAudio.play("back");
    int id =
        delegate instanceof GuiYesNo
            ? 1
            : delegate.getClass().getSimpleName().equals("GuiMessage") ? 0 : shaders() ? 202 : 200;
    for (GuiButton b : nativeButtons())
      if (b.id == id && b.enabled) {
        OptifineMenus.action(delegate, b, 1);
        return;
      }
    if (!dialog()) mc.displayGuiScreen(parent);
  }

  @Override
  public void updateScreen() {
    delegate.updateScreen();
    for (GuiButton b : buttonList) {
      Entry e = entries.get(b.id);
      b.enabled = e.enabled();
      if (!e.slider()) b.displayString = e.label();
    }
  }

  @Override
  public void onGuiClosed() {
    delegate.onGuiClosed();
    mc.gameSettings.saveOptions();
  }

  @Override
  protected void mouseReleased(int x, int y, int button) {
    super.mouseReleased(x, y, button);
    mc.gameSettings.saveOptions();
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) move(wheel > 0 ? -1 : 1);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_UP || key == Keyboard.KEY_PRIOR) move(-1);
    else if (key == Keyboard.KEY_DOWN || key == Keyboard.KEY_NEXT) move(1);
    else if (key == Keyboard.KEY_RETURN) {
      ConsoleTheme.buttonPressed(MenuFocus.button(this));
      ControllerCursor.navigation();
      adjust(selected, 1);
      ConsoleAudio.play("confirm");
    } else if (key == Keyboard.KEY_LEFT || key == Keyboard.KEY_RIGHT) {
      ControllerCursor.navigation();
      if (!entries.get(selected).action()) adjust(selected, key == Keyboard.KEY_LEFT ? -1 : 1);
    } else if (key == Keyboard.KEY_F1) details();
    else super.keyTyped(c, key);
  }

  @Override
  protected void shell() {
    ConsoleMenuLayout.background(width, height);
    ConsoleMenuLayout.logo(width, height);
    Ps4MenuArt.widgetAt("skinHDGraphics:FJ_Panel9Grid", panelX, panelY, panelW, panelH);
    ConsoleTheme.centered(
        ConsoleTheme.fit(title, panelW), width / 2, panelY - 12, ConsoleTheme.TEXT);
    if (!message.isEmpty())
      fontRendererObj.drawSplitString(
          message, panelX + 12, panelY + 8, panelW - 24, ConsoleTheme.DARK);
  }

  @Override
  public void drawScreen(int x, int y, float partial) {
    super.drawScreen(x, y, partial);
    if (first > 0)
      ConsoleTheme.sprite("gui/sprites/widget/scroll_up", panelX + panelW + 5, panelY + 8, 7, 5);
    if (first + visibleRows < entries.size())
      ConsoleTheme.sprite(
          "gui/sprites/widget/scroll_down", panelX + panelW + 5, panelY + panelH - 13, 7, 5);
  }

  @Override
  public void controllerOpened() {
    selected = first = 0;
    if (!entries.isEmpty() && !entries.get(selected).enabled()) move(1);
    else {
      rebuild();
      ControllerMenus.focus(this, selected);
    }
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (direction == PadState.UP || direction == PadState.DOWN)
      move(direction == PadState.UP ? -1 : 1);
    else if (!entries.get(selected).action()) adjust(selected, direction == PadState.LEFT ? -1 : 1);
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    if (button == PadState.SQUARE) {
      details();
      return true;
    }
    if (button == PadState.L2 || button == PadState.R2) {
      move(button == PadState.L2 ? -1 : 1);
      return true;
    }
    if (button == PadState.CROSS) {
      adjust(selected, 1);
      ConsoleAudio.play("confirm");
      return true;
    }
    return false;
  }
}

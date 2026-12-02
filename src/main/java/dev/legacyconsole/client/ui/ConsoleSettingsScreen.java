package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.client.GuiModList;
import org.lwjgl.input.Mouse;

/** Console vertical option lists; settings still use the game's native persistence. */
public final class ConsoleSettingsScreen extends ConsolePanelScreen implements ControllerScreen {
  private static final String[] SECTIONS = {
    "Options", "Audio", "Control", "Graphics", "User Interface"
  };
  private static final int CONTROL = 2, GRAPHICS = 3, USER_INTERFACE = 4;
  private final int section;
  private int first, selected, visibleRows;
  private final List<Setting> entries = new ArrayList<>();

  private static final class Setting {
    final Supplier<String> label;
    final IntConsumer step;
    DoubleSupplier value;
    DoubleConsumer change;
    boolean action;
    boolean binary;

    Setting(Supplier<String> label, IntConsumer step) {
      this.label = label;
      this.step = step;
    }
  }

  public ConsoleSettingsScreen(GuiScreen parent) {
    this(parent, -1);
  }

  public ConsoleSettingsScreen(GuiScreen parent, int section) {
    super(parent, section < 0 ? "Settings" : SECTIONS[section]);
    this.section = section;
    panelW = 276;
    panelH = 202;
  }

  private String on(boolean b) {
    return b ? "On" : "Off";
  }

  private void toggle(String name, BooleanSupplier read, Runnable change) {
    Setting setting = new Setting(() -> name + ": " + on(read.getAsBoolean()), d -> change.run());
    setting.binary = true;
    entries.add(setting);
  }

  private void action(String name, Runnable run) {
    Setting setting = new Setting(() -> name, d -> run.run());
    setting.action = true;
    entries.add(setting);
  }

  private void scalar(
      String name,
      DoubleSupplier read,
      DoubleConsumer write,
      double low,
      double high,
      DoubleFunction<String> format) {
    Setting s =
        new Setting(
            () -> name + ": " + format.apply(read.getAsDouble()),
            d ->
                write.accept(
                    Math.max(low, Math.min(high, read.getAsDouble() + d * (high - low) / 20))));
    s.value = () -> (read.getAsDouble() - low) / (high - low);
    s.change =
        v -> {
          write.accept(low + v * (high - low));
        };
    entries.add(s);
  }

  private void nativeOption(GameSettings.Options option) {
    if (option == GameSettings.Options.GUI_SCALE) {
      entries.add(
          new Setting(
              () ->
                  "GUI Scale: "
                      + (mc.gameSettings.guiScale == 0
                          ? "Console Auto (" + new ScaledResolution(mc).getScaleFactor() + "x)"
                          : mc.gameSettings.guiScale + "x"),
              d -> {
                int max = Math.max(1, Math.min(mc.displayWidth / 320, mc.displayHeight / 240));
                mc.gameSettings.guiScale = Math.floorMod(mc.gameSettings.guiScale + d, max + 1);
              }));
      return;
    }
    Setting s =
        new Setting(
            () ->
                option.getEnumBoolean()
                    ? net.minecraft.client.resources.I18n.format(option.getEnumString())
                        + ": "
                        + on(mc.gameSettings.getOptionOrdinalValue(option))
                    : mc.gameSettings.getKeyBinding(option),
            d -> {
              if (option.getEnumFloat()) {
                float f = mc.gameSettings.getOptionFloatValue(option);
                mc.gameSettings.setOptionFloatValue(option, NativeOptionStep.next(option, f, d));
              } else mc.gameSettings.setOptionValue(option, d);
            });
    s.binary = option.getEnumBoolean();
    if (option.getEnumFloat()) {
      s.value = () -> option.normalizeValue(mc.gameSettings.getOptionFloatValue(option));
      s.change =
          v -> mc.gameSettings.setOptionFloatValue(option, option.denormalizeValue((float) v));
    }
    entries.add(s);
  }

  private void populate() {
    entries.clear();
    if (section < 0) {
      for (int i = 0; i < SECTIONS.length; i++) {
        final int category = i;
        action(
            SECTIONS[i],
            () ->
                mc.displayGuiScreen(
                    category == GRAPHICS && OptifineMenus.available()
                        ? OptifineMenus.video(this)
                        : new ConsoleSettingsScreen(this, category)));
      }
      action(
          "Reset to Defaults",
          () ->
              mc.displayGuiScreen(
                  new ConsoleConfirmScreen(
                      this,
                      "Reset to Defaults",
                      "Reset console interface, controller and menu audio settings to their"
                          + " defaults?",
                      () -> {
                        ClientConfig.resetDefaults();
                        mc.displayGuiScreen(this);
                      })));
      return;
    }
    if (section == 0) {
      nativeOption(GameSettings.Options.VIEW_BOBBING);
      nativeOption(GameSettings.Options.AUTO_JUMP);
      toggle(
          "Legacy Movement",
          () -> ClientConfig.noSprintStrafe,
          () -> ClientConfig.noSprintStrafe = !ClientConfig.noSprintStrafe);
      nativeOption(GameSettings.Options.MAIN_HAND);
      action("Keyboard Bindings", () -> mc.displayGuiScreen(new ConsoleKeyBindings(this)));
      action("Language", () -> mc.displayGuiScreen(new ConsoleLanguageScreen(this)));
      action("Mods", () -> mc.displayGuiScreen(new GuiModList(this)));
    }
    if (section == 1) {
      SoundCategory[] categories = {
        SoundCategory.MUSIC,
        SoundCategory.MASTER,
        SoundCategory.RECORDS,
        SoundCategory.WEATHER,
        SoundCategory.BLOCKS,
        SoundCategory.HOSTILE,
        SoundCategory.NEUTRAL,
        SoundCategory.PLAYERS,
        SoundCategory.AMBIENT,
        SoundCategory.VOICE
      };
      for (SoundCategory c : categories)
        scalar(
            c == SoundCategory.MASTER
                ? "Sound"
                : net.minecraft.client.resources.I18n.format("soundCategory." + c.getName()),
            () -> mc.gameSettings.getSoundLevel(c),
            v -> mc.gameSettings.setSoundLevel(c, (float) v),
            0,
            1,
            v -> Math.round(v * 100) + "%");
      toggle(
          "Console Menu Sounds",
          () -> ClientConfig.menuSounds,
          () -> ClientConfig.menuSounds = !ClientConfig.menuSounds);
      entries.add(
          new Setting(
              () ->
                  "Console Music: "
                      + (!ClientConfig.menuMusic
                          ? "Vanilla"
                          : ClientConfig.musicMode == 0
                              ? "LCE Mix"
                              : ClientConfig.musicMode == 1 ? "Moog City 2" : "Beginning 2"),
              d -> {
                int next =
                    Math.floorMod((ClientConfig.menuMusic ? ClientConfig.musicMode : 3) + d, 4);
                ClientConfig.menuMusic = next != 3;
                ClientConfig.musicMode = Math.min(2, next);
              }));
      scalar(
          "Console Music Volume",
          () -> ClientConfig.musicVolume,
          v -> ClientConfig.musicVolume = (float) v,
          0,
          1,
          v -> Math.round(v * 100) + "%");
      nativeOption(GameSettings.Options.SHOW_SUBTITLES);
    }
    if (section == GRAPHICS) {
      nativeOption(GameSettings.Options.RENDER_CLOUDS);
      nativeOption(GameSettings.Options.GRAPHICS);
      nativeOption(GameSettings.Options.RENDER_DISTANCE);
      nativeOption(GameSettings.Options.GAMMA);
      nativeOption(GameSettings.Options.FOV);
      nativeOption(GameSettings.Options.AMBIENT_OCCLUSION);
      nativeOption(GameSettings.Options.FRAMERATE_LIMIT);
      nativeOption(GameSettings.Options.ENABLE_VSYNC);
      nativeOption(GameSettings.Options.PARTICLES);
      nativeOption(GameSettings.Options.ENTITY_SHADOWS);
      nativeOption(GameSettings.Options.USE_FULLSCREEN);
      nativeOption(GameSettings.Options.MIPMAP_LEVELS);
    }
    if (section == USER_INTERFACE) {
      nativeOption(GameSettings.Options.GUI_SCALE);
      Setting hud =
          new Setting(
              () -> "HUD Size: " + (ClientConfig.hudSize + 1),
              d -> ClientConfig.hudSize = Math.max(0, Math.min(2, ClientConfig.hudSize + d)));
      hud.value = () -> ClientConfig.hudSize / 2.0;
      hud.change = v -> ClientConfig.hudSize = (int) Math.round(v * 2);
      entries.add(hud);
      Setting menus =
          new Setting(
              () -> "Console UI Size: " + (ClientConfig.consoleUiSize + 1),
              d ->
                  ClientConfig.consoleUiSize =
                      Math.max(0, Math.min(2, ClientConfig.consoleUiSize + d)));
      menus.value = () -> ClientConfig.consoleUiSize / 2.0;
      menus.change = v -> ClientConfig.consoleUiSize = (int) Math.round(v * 2);
      entries.add(menus);
      scalar(
          "HUD Extra Lift",
          () -> ClientConfig.hudLift,
          v -> ClientConfig.hudLift = (int) Math.round(v),
          0,
          50,
          v -> Math.round(v) + "");
      toggle(
          "Console Menus",
          () -> ClientConfig.consoleMenus,
          () -> ClientConfig.consoleMenus = !ClientConfig.consoleMenus);
      toggle(
          "Console HUD",
          () -> ClientConfig.consoleHud,
          () -> ClientConfig.consoleHud = !ClientConfig.consoleHud);
      toggle(
          "Animated Character",
          () -> ClientConfig.animatedCharacter,
          () -> ClientConfig.animatedCharacter = !ClientConfig.animatedCharacter);
      toggle(
          "Display Coordinates",
          () -> ClientConfig.coordinates,
          () -> ClientConfig.coordinates = !ClientConfig.coordinates);

      nativeOption(GameSettings.Options.ATTACK_INDICATOR);
      nativeOption(GameSettings.Options.CHAT_VISIBILITY);
      nativeOption(GameSettings.Options.CHAT_OPACITY);
      nativeOption(GameSettings.Options.CHAT_SCALE);
      nativeOption(GameSettings.Options.CHAT_COLOR);
      nativeOption(GameSettings.Options.FORCE_UNICODE_FONT);
    }
    if (section == CONTROL) {
      toggle(
          "Crouch to Shield",
          () -> ClientConfig.crouchShield,
          () -> ClientConfig.crouchShield = !ClientConfig.crouchShield);
      scalar(
          "Look Sensitivity",
          () -> ClientConfig.sensitivity,
          v -> ClientConfig.sensitivity = (float) v,
          40,
          400,
          v -> Math.round(v) + "");
      scalar(
          "Menu Pointer Speed",
          () -> ClientConfig.cursorSpeed,
          v -> ClientConfig.cursorSpeed = (float) v,
          80,
          600,
          v -> Math.round(v) + "");
      toggle(
          "Controller",
          () -> ClientConfig.controller,
          () -> ClientConfig.controller = !ClientConfig.controller);
      toggle(
          "Invert Look",
          () -> ClientConfig.invertY,
          () -> ClientConfig.invertY = !ClientConfig.invertY);
      scalar(
          "Stick Deadzone",
          () -> ClientConfig.deadzone,
          v -> ClientConfig.deadzone = (float) v,
          .05,
          .6,
          v -> Math.round(v * 100) + "%");
      entries.add(
          new Setting(
              () ->
                  "Controller: "
                      + (ClientConfig.controllerIndex < 0
                          ? "Automatic"
                          : "Slot " + (ClientConfig.controllerIndex + 1)),
              d ->
                  ClientConfig.controllerIndex =
                      Math.floorMod(ClientConfig.controllerIndex + 1 + d, 5) - 1));
      entries.add(
          new Setting(
              () ->
                  "Inventory Cursor: "
                      + new String[] {"Left Stick", "Right Stick", "Both Sticks"}
                          [ClientConfig.cursorStick],
              d -> ClientConfig.cursorStick = Math.floorMod(ClientConfig.cursorStick + d, 3)));
      entries.add(
          new Setting(
              () ->
                  "Controller Glyphs: "
                      + dev.legacyconsole.client.input.ControllerGlyphs.optionLabel(),
              d -> ClientConfig.glyphStyle = Math.floorMod(ClientConfig.glyphStyle + d, 5)));
      action("How to Play", () -> mc.displayGuiScreen(new ConsoleHelpScreen(this)));
    }
  }

  @Override
  public void initGui() {
    populate();
    selected = Math.max(0, Math.min(selected, entries.size() - 1));
    rebuild();
  }

  private void rebuild() {
    boolean[] boxes = new boolean[entries.size()];
    for (int i = 0; i < boxes.length; i++) boxes[i] = entries.get(i).binary;
    ConsoleOptionLayout layout =
        new ConsoleOptionLayout(
            width,
            height,
            boxes,
            0,
            first,
            selected,
            section == USER_INTERFACE
                ? ConsoleOptionLayout.UI_CHECKBOX_PITCH
                : ConsoleOptionLayout.CHECKBOX_PITCH);
    panelW = layout.w;
    panelH = layout.h;
    panelX = layout.x;
    panelY = layout.y;
    first = layout.first;
    visibleRows = layout.rows;
    buttonList.clear();
    for (int i = first; i < Math.min(entries.size(), first + visibleRows); i++) {
      Setting setting = entries.get(i);
      int y = layout.rowY(i);
      GuiButton button =
          setting.value == null
              ? new ConsoleButton(
                  i, panelX + 8, y, panelW - 16, ConsoleOptionLayout.HEIGHT, setting.label.get())
              : new ConsoleSlider(
                  i, panelX + 8, y, panelW - 16, setting.value, setting.change, setting.label);
      button.height = layout.rowHeight(i);
      if (button instanceof ConsoleButton) ((ConsoleButton) button).allowCheckbox = setting.binary;
      buttonList.add(button);
    }
    MenuFocus.set(this, selected);
  }

  private void move(int delta) {
    if (entries.isEmpty()) return;
    int previous = selected;
    selected = Math.floorMod(selected + delta, entries.size());
    rebuild();
    ControllerCursor.navigation();
    ControllerMenus.focus(this, selected);
    if (previous != selected) ConsoleAudio.play("focus");
  }

  private void scroll(int delta) {
    move(delta);
  }

  private void adjust(int index, int delta) {
    if (index < 0 || index >= entries.size()) return;
    int scale = mc.gameSettings.guiScale;
    entries.get(index).step.accept(delta);
    ClientConfig.save();
    mc.gameSettings.saveOptions();
    if (mc.currentScreen != this) return;
    if (scale != mc.gameSettings.guiScale) {
      ScaledResolution resolution = new ScaledResolution(mc);
      setWorldAndResolution(mc, resolution.getScaledWidth(), resolution.getScaledHeight());
    } else rebuild();
    if (ControllerCursor.active()) ControllerMenus.focus(this, index);
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    selected = button.id;
    if (!(button instanceof ConsoleSlider)) adjust(selected, 1);
  }

  @Override
  protected void mouseReleased(int x, int y, int button) {
    super.mouseReleased(x, y, button);
    ClientConfig.save();
    mc.gameSettings.saveOptions();
  }

  @Override
  public void onGuiClosed() {
    ClientConfig.save();
    mc.gameSettings.saveOptions();
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) scroll(wheel > 0 ? -1 : 1);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == org.lwjgl.input.Keyboard.KEY_UP) move(-1);
    else if (key == org.lwjgl.input.Keyboard.KEY_DOWN) move(1);
    else if (key == org.lwjgl.input.Keyboard.KEY_LEFT
        || key == org.lwjgl.input.Keyboard.KEY_RIGHT) {
      ControllerCursor.navigation();
      if (!entries.get(selected).action)
        adjust(selected, key == org.lwjgl.input.Keyboard.KEY_LEFT ? -1 : 1);
    } else if (key == org.lwjgl.input.Keyboard.KEY_PRIOR) scroll(-1);
    else if (key == org.lwjgl.input.Keyboard.KEY_NEXT) scroll(1);
    else if (key == org.lwjgl.input.Keyboard.KEY_RETURN) {
      ConsoleTheme.buttonPressed(MenuFocus.button(this));
      ControllerCursor.navigation();
      ConsoleAudio.play("confirm");
      adjust(selected, 1);
    } else super.keyTyped(c, key);
  }

  @Override
  protected void shell() {
    ConsoleMenuLayout.background(width, height);
    ConsoleMenuLayout.logo(width, height);
    if (section >= 0)
      Ps4MenuArt.widgetAt("skinHDGraphics:FJ_Panel9Grid", panelX, panelY, panelW, panelH);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    {
      if (first > 0)
        ConsoleTheme.sprite("gui/sprites/widget/scroll_up", panelX + panelW + 5, panelY + 8, 7, 5);
      if (first + visibleRows < entries.size())
        ConsoleTheme.sprite(
            "gui/sprites/widget/scroll_down", panelX + panelW + 5, panelY + panelH - 13, 7, 5);
      if (section == CONTROL && panelY + panelH + 18 < height - 24)
        ConsoleTheme.centered(
            ConsoleTheme.fit(ControllerInput.INSTANCE.status, width - 20),
            width / 2,
            panelY + panelH + 8,
            ConsoleTheme.TEXT);
    }
  }

  @Override
  public void controllerOpened() {
    selected = first = 0;
    rebuild();
    ControllerMenus.focus(this, 0);
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (direction == PadState.UP || direction == PadState.DOWN) {
      move(direction == PadState.UP ? -1 : 1);
    } else {
      GuiButton focused = MenuFocus.button(this);
      if (focused != null && focused.id < entries.size() && !entries.get(focused.id).action) {
        selected = focused.id;
        adjust(selected, direction == PadState.LEFT ? -1 : 1);
      }
    }
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    if (button == PadState.L2 || button == PadState.R2) {
      scroll(button == PadState.L2 ? -1 : 1);
      return true;
    }
    if (button == PadState.CROSS) {
      GuiButton focused = MenuFocus.button(this);
      if (focused != null) {
        selected = focused.id;
        ConsoleAudio.play("confirm");
        adjust(selected, 1);
      }
      return true;
    }
    return false;
  }
}

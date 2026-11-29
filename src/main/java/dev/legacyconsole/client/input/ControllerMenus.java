package dev.legacyconsole.client.input;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ClientConfig;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.ui.MenuFocus;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ControllerMenus {
  private static final Method CLICK =
      ReflectionHelper.findMethod(
          GuiScreen.class, "mouseClicked", "func_73864_a", int.class, int.class, int.class);
  private static final Method RELEASE =
      ReflectionHelper.findMethod(
          GuiScreen.class, "mouseReleased", "func_146286_b", int.class, int.class, int.class);
  private static final Method KEY =
      ReflectionHelper.findMethod(
          GuiScreen.class, "keyTyped", "func_73869_a", char.class, int.class);
  private static final Method SLOT_CLICK =
      ReflectionHelper.findMethod(
          GuiContainer.class,
          "handleMouseClick",
          "func_184098_a",
          Slot.class,
          int.class,
          int.class,
          ClickType.class);
  private static GuiScreen lastScreen;
  private static int lastActivation;
  private static final MenuRepeater repeat = new MenuRepeater();
  private static float pointerX, pointerY;

  private ControllerMenus() {}

  public static void tick(PadState pad, PadState previous) {
    Minecraft mc = Minecraft.getMinecraft();
    GuiScreen screen = mc.currentScreen;
    ScaledResolution resolution = new ScaledResolution(mc);
    if (screen != lastScreen) {
      lastScreen = screen;
      ControllerCursor.controller(usesCursor(screen));
      repeat.clear();
      pointerX = resolution.getScaledWidth() / 2f;
      pointerY = resolution.getScaledHeight() / 2f;
      List<GuiButton> initialButtons =
          ReflectionHelper.getPrivateValue(GuiScreen.class, screen, "buttonList", "field_146292_n");
      MenuFocus.enter(screen, initialButtons);
      GuiButton first = MenuFocus.button(screen);
      if (first != null) {
        pointerX = first.xPosition + first.width / 2f;
        pointerY = first.yPosition + first.height / 2f;
      }
      if (screen instanceof ControllerScreen) ((ControllerScreen) screen).controllerOpened();
      position();
    } else if (lastActivation != ControllerCursor.activation()) {
      if (usesCursor(screen)) {
        pointerX = Mouse.getX() * resolution.getScaledWidth() / (float) mc.displayWidth;
        pointerY =
            resolution.getScaledHeight()
                - Mouse.getY() * resolution.getScaledHeight() / (float) mc.displayHeight
                - 1;
      } else if (!(screen instanceof GuiContainer)) {
        GuiButton focused = MenuFocus.button(screen);
        if (focused != null) {
          pointerX = focused.xPosition + focused.width / 2f;
          pointerY = focused.yPosition + focused.height / 2f;
        }
      }
    }
    lastActivation = ControllerCursor.activation();
    if (screen instanceof ControllerScreen)
      ((ControllerScreen) screen).controllerTick(pad, previous);
    boolean analogCursor = usesCursor(screen);
    if (analogCursor) {
      ControllerCursor.controller(true);
      // Center a stopped pointer before handling a pickup in this same tick.
      movePointer(pad, 0);
    }
    int direction =
        pad.held(PadState.UP) || (!analogCursor && pad.ly > .6f)
            ? PadState.UP
            : pad.held(PadState.DOWN) || (!analogCursor && pad.ly < -.6f)
                ? PadState.DOWN
                : pad.held(PadState.LEFT) || (!analogCursor && pad.lx < -.6f)
                    ? PadState.LEFT
                    : pad.held(PadState.RIGHT) || (!analogCursor && pad.lx > .6f)
                        ? PadState.RIGHT
                        : 0;
    if (repeat.tick(System.nanoTime(), direction)) {
      ControllerCursor.navigation();
      if (!(screen instanceof ControllerScreen)
          || !((ControllerScreen) screen).controllerDirection(direction))
        navigate(screen, direction);
    }
    for (int button :
        new int[] {
          PadState.CROSS,
          PadState.CIRCLE,
          PadState.SQUARE,
          PadState.TRIANGLE,
          PadState.L1,
          PadState.R1,
          PadState.L2,
          PadState.R2,
          PadState.L3,
          PadState.OPTIONS
        }) {
      if (!pad.held(button) || previous.held(button)) continue;
      if (screen instanceof dev.legacyconsole.client.ui.ConsoleContainerScreen
          && ((dev.legacyconsole.client.ui.ConsoleContainerScreen) screen)
              .descriptionButton(button)) continue;
      if (button == PadState.CROSS)
        dev.legacyconsole.client.ui.ConsoleTheme.buttonPressed(MenuFocus.button(screen));
      if (!(button == PadState.CROSS && ControllerCursor.pointerMode())
          && screen instanceof ControllerScreen
          && ((ControllerScreen) screen).controllerButton(button)) continue;
      if ((button == PadState.CIRCLE || button == PadState.OPTIONS)
          && dev.legacyconsole.client.loading.ConsoleLoading.cancelConnection()) continue;
      if (button == PadState.CIRCLE || button == PadState.OPTIONS) {
        ConsoleAudio.play("back");
        invoke(KEY, screen, '\0', Keyboard.KEY_ESCAPE);
      } else if (button == PadState.CROSS || button == PadState.SQUARE) {
        int mouseButton = button == PadState.CROSS ? 0 : 1;
        invoke(CLICK, screen, (int) pointerX, (int) pointerY, mouseButton);
        if (mc.currentScreen == screen)
          invoke(RELEASE, screen, (int) pointerX, (int) pointerY, mouseButton);
      } else if (button == PadState.TRIANGLE
          && screen instanceof GuiContainer
          && mc.player != null) {
        GuiContainer container = (GuiContainer) screen;
        Slot slot = container.getSlotUnderMouse();
        if (slot != null && slot.getHasStack() && slot.canTakeStack(mc.player))
          invoke(SLOT_CLICK, container, slot, slot.slotNumber, 0, ClickType.QUICK_MOVE);
      } else if (button == PadState.L1 || button == PadState.R1) {
        invoke(KEY, screen, '\0', button == PadState.L1 ? Keyboard.KEY_LEFT : Keyboard.KEY_RIGHT);
      } else if (button == PadState.L2 || button == PadState.R2) {
        if (!scrollList(screen, button == PadState.L2 ? -30 : 30))
          invoke(KEY, screen, '\0', button == PadState.L2 ? Keyboard.KEY_PRIOR : Keyboard.KEY_NEXT);
      }
      if (mc.currentScreen != screen) break;
    }
  }

  private static boolean usesCursor(GuiScreen screen) {
    return screen instanceof GuiContainer
        && (!(screen instanceof ControllerScreen)
            || ((ControllerScreen) screen).controllerPointer());
  }

  /** Like LCE's scene-owned pointer, only draw after this container has initialized it. */
  static boolean pointerReady(GuiScreen screen) {
    return screen != null && screen == lastScreen && usesCursor(screen);
  }

  /** Run at render speed, so the original console crosshair moves smoothly. */
  public static void movePointer(PadState pad, float delta) {
    Minecraft mc = Minecraft.getMinecraft();
    GuiScreen screen = mc.currentScreen;
    if (screen == null || screen != lastScreen || !ControllerCursor.active() || !usesCursor(screen))
      return;
    boolean inventory = usesCursor(screen);
    float x = inventory && ClientConfig.cursorStick != 1 ? pad.lx : pad.rx;
    float y = inventory && ClientConfig.cursorStick != 1 ? pad.ly : pad.ry;
    if (inventory && ClientConfig.cursorStick == 2) {
      x = InputMath.clamp(pad.lx + pad.rx, -1, 1);
      y = InputMath.clamp(pad.ly + pad.ry, -1, 1);
    }
    if (Math.abs(x) + Math.abs(y) < .001f) {
      snapToSlot((GuiContainer) screen);
      return;
    }
    if (delta <= 0) return;
    ControllerCursor.controller(true);
    pointerX =
        InputMath.clamp(pointerX + x * ClientConfig.cursorSpeed * delta, 1, screen.width - 2);
    pointerY =
        InputMath.clamp(pointerY - y * ClientConfig.cursorSpeed * delta, 1, screen.height - 2);
    position();
  }

  /** LCE AbstractContainerMenu: no stick input over a slot snaps to its center. */
  private static void snapToSlot(GuiContainer screen) {
    for (Slot slot : screen.inventorySlots.inventorySlots) {
      if (!slot.canBeHovered() || slot.xPos < 0 || slot.yPos < 0) continue;
      float[] bounds =
          screen instanceof ControllerScreen
              ? ((ControllerScreen) screen).controllerSlotBoundsExact(slot)
              : new float[] {slot.xPos, slot.yPos, 16, 16};
      float left = screen.getGuiLeft() + bounds[0], top = screen.getGuiTop() + bounds[1];
      if (pointerX >= left
          && pointerX < left + bounds[2]
          && pointerY >= top
          && pointerY < top + bounds[3]) {
        float x = left + bounds[2] / 2f, y = top + bounds[3] / 2f;
        if (pointerX != x || pointerY != y) {
          pointerX = x;
          pointerY = y;
          position();
        }
        return;
      }
    }
  }

  public static float pointerX() {
    return pointerX;
  }

  public static float pointerY() {
    return pointerY;
  }

  private static boolean scrollList(GuiScreen screen, int amount) {
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields())
        if (GuiSlot.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            GuiSlot list = (GuiSlot) field.get(screen);
            if (list != null) {
              list.scrollBy(amount);
              return true;
            }
          } catch (IllegalAccessException error) {
            LegacyConsole.log.debug("Cannot scroll menu list", error);
          }
        }
    }
    return false;
  }

  private static void navigate(GuiScreen screen, int direction) {
    List<int[]> targets = new ArrayList<>();
    List<GuiButton> buttons =
        ReflectionHelper.getPrivateValue(GuiScreen.class, screen, "buttonList", "field_146292_n");
    if (!(screen instanceof GuiContainer)
        && (direction == PadState.UP || direction == PadState.DOWN)
        && MenuFocus.move(screen, buttons, direction == PadState.UP ? -1 : 1)) return;
    for (GuiButton button : buttons)
      if (button.enabled && button.visible)
        targets.add(
            new int[] {button.xPosition + button.width / 2, button.yPosition + button.height / 2});
    if (screen instanceof GuiContainer) {
      GuiContainer container = (GuiContainer) screen;
      for (Slot slot : container.inventorySlots.inventorySlots)
        if (slot.canBeHovered() && slot.xPos >= 0 && slot.yPos >= 0)
          targets.add(
              new int[] {
                container.getGuiLeft() + slot.xPos + 8, container.getGuiTop() + slot.yPos + 8
              });
    }
    float best = Float.MAX_VALUE;
    int[] found = null;
    for (int[] target : targets) {
      float dx = target[0] - pointerX, dy = target[1] - pointerY;
      boolean valid =
          direction == PadState.UP
              ? dy < -3
              : direction == PadState.DOWN ? dy > 3 : direction == PadState.LEFT ? dx < -3 : dx > 3;
      if (!valid) continue;
      float along =
          direction == PadState.UP || direction == PadState.DOWN ? Math.abs(dy) : Math.abs(dx);
      float across =
          direction == PadState.UP || direction == PadState.DOWN ? Math.abs(dx) : Math.abs(dy);
      float score = along + across * 3;
      if (score < best) {
        best = score;
        found = target;
      }
    }
    if (found != null) {
      for (GuiButton b : buttons)
        if (b.xPosition + b.width / 2 == found[0] && b.yPosition + b.height / 2 == found[1])
          MenuFocus.set(screen, b.id);
      pointerX = found[0];
      pointerY = found[1];
      position();
      ControllerCursor.controller(usesCursor(screen));
      ConsoleAudio.play("focus");
    } else if (targets.isEmpty())
      invoke(
          KEY,
          screen,
          '\0',
          direction == PadState.UP
              ? Keyboard.KEY_UP
              : direction == PadState.DOWN
                  ? Keyboard.KEY_DOWN
                  : direction == PadState.LEFT ? Keyboard.KEY_LEFT : Keyboard.KEY_RIGHT);
  }

  private static void position() {
    Minecraft mc = Minecraft.getMinecraft();
    // Focus menus activate controls directly; they never move a mouse cursor.
    // Containers still need native hover coordinates for snapped slot selection.
    if (!(mc.currentScreen instanceof GuiContainer)) return;
    ControllerCursor.warp(
        (int) (pointerX * mc.displayWidth / mc.currentScreen.width),
        (int)
            ((mc.currentScreen.height - pointerY - 1)
                * mc.displayHeight
                / mc.currentScreen.height));
  }

  public static void focus(GuiScreen screen, int id) {
    MenuFocus.set(screen, id);
    GuiButton b = MenuFocus.button(screen);
    if (b != null) pointAt(b.xPosition + b.width / 2, b.yPosition + b.height / 2);
  }

  public static void reset() {
    lastScreen = null;
    ControllerCursor.screenChanged();
  }

  public static void pointAt(int x, int y) {
    pointerX = x;
    pointerY = y;
    position();
  }

  private static void invoke(Method method, GuiScreen screen, Object... arguments) {
    try {
      method.invoke(screen, arguments);
    } catch (ReflectiveOperationException error) {
      LegacyConsole.log.warn("Controller menu action failed", error);
    }
  }
}

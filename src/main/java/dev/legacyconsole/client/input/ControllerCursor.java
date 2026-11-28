package dev.legacyconsole.client.input;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ui.ConsoleTheme;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;

/** Own the native cursor only while the controller is the active input device. */
public final class ControllerCursor {
  private static Cursor blank, original;
  private static boolean controller, hidden, pointer, startupHold;
  private static int activation;
  private static final java.util.Deque<long[]> warps = new java.util.ArrayDeque<>();

  public static int activation() {
    return activation;
  }

  private ControllerCursor() {}

  public static boolean pointerMode() {
    return controller && pointer;
  }

  public static boolean active() {
    return controller;
  }

  public static void controller(boolean showPointer) {
    if (!controller) activation++;
    controller = true;
    pointer = showPointer;
    update();
  }

  public static void navigation() {
    controller(false);
  }

  public static void mouse() {
    controller = false;
    pointer = false;
    update();
  }

  public static void adoptStartup(Cursor startup, Cursor previous) {
    blank = startup;
    original = previous;
    hidden = startupHold = true;
    rememberWarp(Mouse.getX(), Mouse.getY());
    rememberWarp(Minecraft.getMinecraft().displayWidth / 2,
        Minecraft.getMinecraft().displayHeight / 2);
  }

  /** Called only after polling, so a connected neutral controller never exposes the cursor. */
  public static void ready() {
    startupHold = false;
    update();
  }

  public static void ignoreFocusWarp() {
    if (!Mouse.isCreated()) return;
    rememberWarp(Mouse.getX(), Mouse.getY());
    rememberWarp(Minecraft.getMinecraft().displayWidth / 2,
        Minecraft.getMinecraft().displayHeight / 2);
  }

  /** Retire the container pointer before Minecraft changes focus or draws the next screen. */
  public static void screenChanged() {
    pointer = false;
    if (controller) {
      // Vanilla's grab/ungrab recenters the mouse. That synthetic motion is not mouse input.
      ignoreFocusWarp();
      update();
    }
  }

  public static void warp(int x, int y) {
    rememberWarp(x, y);
    Mouse.setCursorPosition(x, y);
  }

  private static void rememberWarp(int x, int y) {
    long now = System.nanoTime();
    while (!warps.isEmpty() && warps.peekFirst()[2] < now) warps.removeFirst();
    if (warps.size() > 128) warps.removeFirst();
    // Slow frames can deliver our native cursor events after the old 250 ms limit.
    // Match their coordinates so genuine mouse movement still switches input immediately.
    warps.addLast(new long[] {x, y, now + 2_000_000_000L});
  }

  public static void mouseEvent() {
    boolean action = Mouse.getEventButton() >= 0 || Mouse.getEventDWheel() != 0;
    boolean motion = Mouse.getEventDX() != 0 || Mouse.getEventDY() != 0;
    if (!action && !motion) return;
    if (startupHold && !action) return;
    if (!action) {
      long now = System.nanoTime();
      while (!warps.isEmpty() && warps.peekFirst()[2] < now) warps.removeFirst();
      for (long[] warp : warps)
        if (Math.abs(Mouse.getEventX() - warp[0]) <= 1
            && Math.abs(Mouse.getEventY() - warp[1]) <= 1) return;
    }
    mouse();
  }

  public static void update() {
    if (!Mouse.isCreated()) return;
    dev.legacyconsole.client.loading.ConsoleStartup.handoffCursor();
    boolean shouldHide = startupHold || controller;
    try {
      if (shouldHide && !hidden) {
        if (blank == null) {
          int size = Cursor.getMinCursorSize();
          IntBuffer pixels = BufferUtils.createIntBuffer(size * size);
          blank = new Cursor(size, size, 0, 0, 1, pixels, null);
        }
        original = Mouse.getNativeCursor();
        Mouse.setNativeCursor(blank);
        hidden = true;
      } else if (!shouldHide && hidden) {
        Mouse.setNativeCursor(original);
        hidden = false;
        original = null;
      }
    } catch (Exception error) {
      LegacyConsole.log.debug("Cannot change native cursor", error);
    }
  }

  public static void draw(int x, int y) {
    update();
    if (controller
        && pointer
        && ControllerMenus.pointerReady(Minecraft.getMinecraft().currentScreen)) {
      net.minecraft.client.renderer.GlStateManager.disableDepth();
      net.minecraft.client.renderer.GlStateManager.pushMatrix();
      net.minecraft.client.renderer.GlStateManager.translate(
          ControllerMenus.pointerX(), ControllerMenus.pointerY(), 0);
      ConsoleTheme.sprite("gui/sprites/container/pointer", -8, -8, 16, 16);
      net.minecraft.client.renderer.GlStateManager.popMatrix();
    }
  }
}

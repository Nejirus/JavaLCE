package dev.legacyconsole.client.loading;

import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.ByteBuffer;
import java.util.*;
import javax.imageio.ImageIO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

/** LCE intro on Forge's splash thread, holding the original 4J frame until loading finishes. */
public final class ConsoleStartup {
  private static final Logger LOG = LogManager.getLogger("LegacyConsoleStartup");
  private static final Map<String, Texture> TEXTURES = new LinkedHashMap<>();
  private static volatile long started, frames;
  private static volatile boolean skipped, finished, fallback;
  private static Thread fallbackThread;
  private static long lastFallback;
  private static String previousStage = "", stage = "";
  private static Cursor blankCursor, originalCursor;

  private ConsoleStartup() {}

  public static boolean complete() {
    return finished;
  }

  public static boolean active() {
    return started != 0 && !finished;
  }

  /** Called on the client thread immediately after LWJGL creates the display and mouse. */
  public static void begin() {
    if (blankCursor != null || !Mouse.isCreated()) return;
    try {
      originalCursor = Mouse.getNativeCursor();
      int size = Cursor.getMinCursorSize();
      blankCursor = new Cursor(size, size, 0, 0, 1, BufferUtils.createIntBuffer(size * size), null);
      Mouse.setNativeCursor(blankCursor);
    } catch (Exception error) {
      if (blankCursor != null) blankCursor.destroy();
      blankCursor = originalCursor = null;
      LOG.debug("Cannot hide startup cursor", error);
    }
  }

  public static void frame() {
    if (finished) return;
    if (started == 0) started = System.nanoTime();
    long elapsed = (System.nanoTime() - started) / 1_000_000;
    if (Keyboard.isCreated()
        && (Keyboard.isKeyDown(Keyboard.KEY_RETURN) || Keyboard.isKeyDown(Keyboard.KEY_SPACE)))
      skipped = true;
    int section = StartupSequence.logoStage(elapsed, skipped);
    stage = StartupSequence.LOGOS[section];
    if (!stage.equals(previousStage)) {
      previousStage = stage;
      LOG.info(
          "LCE startup: {} (fullscreen={}, {}x{})",
          stage,
          Display.isFullscreen(),
          Display.getWidth(),
          Display.getHeight());
    }
    frames++;
    float width = 720f * Display.getWidth() / Math.max(1, Display.getHeight());
    float offset = (width - 1280) / 2;
    GL11.glViewport(0, 0, Display.getWidth(), Display.getHeight());
    GL11.glDisable(GL11.GL_SCISSOR_TEST);
    GL11.glDisable(GL11.GL_DEPTH_TEST);
    GL11.glDisable(GL11.GL_LIGHTING);
    GL11.glDisable(GL11.GL_CULL_FACE);
    GL11.glDisable(GL11.GL_ALPHA_TEST);
    GL11.glEnable(GL11.GL_BLEND);
    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    GL11.glMatrixMode(GL11.GL_PROJECTION);
    GL11.glLoadIdentity();
    GL11.glOrtho(0, width, 720, 0, -1, 1);
    GL11.glMatrixMode(GL11.GL_MODELVIEW);
    GL11.glLoadIdentity();
    GL11.glClearColor(1, 1, 1, 1);
    GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
    GL11.glColor4f(1, 1, 1, skipped ? 1 : StartupSequence.opacity(elapsed));
    image(texture(stage), offset, 0, 1280, 720, 0, 0, 1, 1);
    GL11.glColor4f(1, 1, 1, 1);
    GL11.glDisable(GL11.GL_TEXTURE_2D);
  }

  public static void awaitIntro() {
    while (started != 0
        && !skipped
        && !Display.isCloseRequested()
        && System.nanoTime() < started + StartupSequence.DURATION_MS * 1_000_000L) {
      dev.legacyconsole.client.ConsoleAudio.startupTick();
      if (fallback && Thread.currentThread() == fallbackThread) {
        Display.sync(30);
        fallbackFrame();
        continue;
      }
      try {
        Thread.sleep(10);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
    }
    dev.legacyconsole.client.ConsoleAudio.startupTick();
  }

  public static void fallback() {
    if (finished) return;
    fallback = true;
    fallbackThread = Thread.currentThread();
    fallbackFrame();
    // Let initialization reach the sound engine while the rating card is visible.
    // Progress callbacks advance the intro; awaitIntro renders any remaining frames.
  }

  public static void progressTick() {
    if (finished) {
      ConsoleLoading.reloadProgress();
      return;
    }
    dev.legacyconsole.client.ConsoleAudio.startupTick();
    if (!fallback || finished || Thread.currentThread() != fallbackThread || !Display.isCreated())
      return;
    long now = System.nanoTime();
    if (now - lastFallback < 33_000_000) return;
    lastFallback = now;
    fallbackFrame();
  }

  private static void fallbackFrame() {
    // Vanilla loading shares Minecraft's GL state cache; restore the raw state after drawing.
    int mode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
    GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
    GL11.glMatrixMode(GL11.GL_PROJECTION);
    GL11.glPushMatrix();
    GL11.glMatrixMode(GL11.GL_MODELVIEW);
    GL11.glPushMatrix();
    try {
      frame();
      Display.update();
    } finally {
      GL11.glMatrixMode(GL11.GL_MODELVIEW);
      GL11.glPopMatrix();
      GL11.glMatrixMode(GL11.GL_PROJECTION);
      GL11.glPopMatrix();
      GL11.glMatrixMode(mode);
      GL11.glPopAttrib();
    }
  }

  public static void finish() {
    if (finished) return;
    finished = true;
    fallback = false;
    handoffCursor();
    for (Texture texture : TEXTURES.values()) GL11.glDeleteTextures(texture.id);
    TEXTURES.clear();
    LOG.info("LCE startup complete after {} frames", frames);
  }

  /** Keep the same invisible cursor through the first menu's controller detection. */
  public static void handoffCursor() {
    if (blankCursor == null) return;
    Cursor blank = blankCursor, original = originalCursor;
    blankCursor = originalCursor = null;
    dev.legacyconsole.client.input.ControllerCursor.adoptStartup(blank, original);
  }

  private static Texture texture(String name) {
    String path =
        name.startsWith("/") ? name : "/assets/legacyconsole/textures/startup/" + name + ".png";
    Texture value = TEXTURES.get(path);
    if (value == null) {
      value = new Texture(path);
      TEXTURES.put(path, value);
    }
    return value;
  }

  private static void image(
      Texture texture, float x, float y, float w, float h, float u0, float v0, float u1, float v1) {
    if (w <= 0 || h <= 0) return;
    texture.bind();
    GL11.glBegin(GL11.GL_QUADS);
    GL11.glTexCoord2f(u0, v0);
    GL11.glVertex2f(x, y);
    GL11.glTexCoord2f(u0, v1);
    GL11.glVertex2f(x, y + h);
    GL11.glTexCoord2f(u1, v1);
    GL11.glVertex2f(x + w, y + h);
    GL11.glTexCoord2f(u1, v0);
    GL11.glVertex2f(x + w, y);
    GL11.glEnd();
  }

  private static final class Texture {
    final int id, width, height;
    final int[] pixels;

    Texture(String path) {
      try (InputStream in = ConsoleStartup.class.getResourceAsStream(path)) {
        if (in == null) throw new IOException("Missing original texture " + path);
        BufferedImage image = ImageIO.read(in);
        width = image.getWidth();
        height = image.getHeight();
        pixels = image.getRGB(0, 0, width, height, null, 0, width);
        if (image.getColorModel().getColorSpace().getType() == ColorSpace.TYPE_GRAY
            && image.getRaster().getSampleModel().getSampleSize(0) == 8)
          for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
              int gray = image.getRaster().getSample(x, y, 0);
              pixels[y * width + x] =
                  pixels[y * width + x] & 0xff000000 | gray << 16 | gray << 8 | gray;
            }
        ByteBuffer data = BufferUtils.createByteBuffer(width * height * 4);
        for (int pixel : pixels)
          data.put((byte) (pixel >> 16))
              .put((byte) (pixel >> 8))
              .put((byte) pixel)
              .put((byte) (pixel >>> 24));
        data.flip();
        id = GL11.glGenTextures();
        bind();
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 33071);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 33071);
        GL11.glTexImage2D(
            GL11.GL_TEXTURE_2D,
            0,
            GL11.GL_RGBA8,
            width,
            height,
            0,
            GL11.GL_RGBA,
            GL11.GL_UNSIGNED_BYTE,
            data);
      } catch (IOException e) {
        throw new IllegalStateException("Cannot load original startup art", e);
      }
    }

    void bind() {
      GL11.glEnable(GL11.GL_TEXTURE_2D);
      GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
    }
  }
}

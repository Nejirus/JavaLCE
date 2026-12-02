package dev.legacyconsole.client.loading;

import dev.legacyconsole.client.ClientConfig;
import dev.legacyconsole.client.ui.ConsoleLoadingView;
import java.io.*;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** 1.17.1 loading presentation over 1.11.2's native progress renderer and GUI callbacks. */
public final class ConsoleLoading {
  public enum Kind {
    NONE,
    CONNECTING,
    JOINING,
    ENTERING,
    LEAVING,
    RELOADING
  }

  public static final class State {
    private final Kind kind;
    private final String title, status;
    private final float progress;
    private final boolean tips;

    public State(Kind kind, String title, String status, float progress, boolean tips) {
      this.kind = kind;
      this.title = title;
      this.status = status;
      this.progress = LceLoadingLayout.progress(progress);
      this.tips = tips;
    }

    public Kind kind() {
      return kind;
    }

    public String title() {
      return title;
    }

    public String status() {
      return status;
    }

    public float progress() {
      return progress;
    }

    public boolean tips() {
      return tips;
    }
  }

  private static final class Tips {
    static final List<String> TEXT = readTips();
    static final LceLoadingTips SEQUENCE = new LceLoadingTips(TEXT.size());
  }

  private static Kind lastKind = Kind.NONE;
  private static long sceneStarted;
  private static boolean leaving, reloading;
  private static int lastPercentage;
  private static final java.util.Stack<ConsoleLoadingCanvas> canvases = new java.util.Stack<>();

  public static void beginFrame() {
    canvases.push(ready() ? new ConsoleLoadingCanvas() : null);
  }

  public static void endFrame() {
    ConsoleLoadingCanvas canvas = canvases.pop();
    if (canvas != null) canvas.close();
  }

  /** GUI loading frames also contain raw UI even while a world/shader pack is changing. */
  public static boolean isLoadingScreen() {
    return ready() && screenState(Minecraft.getMinecraft().currentScreen) != null;
  }

  /** Native LoadingScreenRenderer owns its own window swap, outside the normal render event. */
  public static void presentFrame() {
    if (!canvases.empty() && canvases.peek() != null)
      dev.legacyconsole.client.ConsoleDisplayGamma.presentLoading();
  }

  private static long lastReloadFrame;

  private static boolean ready() {
    return ClientConfig.consoleMenus && ConsoleStartup.complete();
  }

  private ConsoleLoading() {}

  /** Called inside the native framebuffer/projection and its original 100 ms throttle. */
  public static boolean loadingFrame(
      FMLClientHandler nativeHandler,
      ScaledResolution resolution,
      LoadingScreenRenderer renderer,
      int percentage)
      throws IOException {
    return loadingFrame(
        nativeHandler.handleLoadingScreen(resolution), resolution, renderer, percentage);
  }

  /** OptiFine G5 calls the Forge hook through Reflector; keep that result and its control flow. */
  public static boolean optifineFrame(
      boolean handled, LoadingScreenRenderer renderer, int percentage) {
    return loadingFrame(
        handled, new ScaledResolution(Minecraft.getMinecraft()), renderer, percentage);
  }

  private static boolean loadingFrame(
      boolean handled,
      ScaledResolution resolution,
      LoadingScreenRenderer renderer,
      int percentage) {
    if (handled || !ready()) return handled;
    lastPercentage = percentage;
    String header =
        ReflectionHelper.getPrivateValue(
            LoadingScreenRenderer.class, renderer, "currentlyDisplayedText", "field_73726_c");
    String status =
        ReflectionHelper.getPrivateValue(
            LoadingScreenRenderer.class, renderer, "message", "field_73727_a");
    Kind kind = reloading ? Kind.RELOADING : leaving ? Kind.LEAVING : Kind.ENTERING;
    float progress = percentage / 100f;
    // 1.11.2's integrated-server wait loop only calls displayLoadingString(-1).
    // Its actual spawn-area counter is public on MinecraftServer; use that
    // counter rather than inventing a timed progress animation.
    net.minecraft.server.integrated.IntegratedServer server =
        Minecraft.getMinecraft().getIntegratedServer();
    if (kind == Kind.ENTERING && percentage < 0 && server != null && server.currentTask != null) {
      progress = server.percentDone / 100f;
      status = server.currentTask;
    }
    draw(
        resolution.getScaledWidth(),
        resolution.getScaledHeight(),
        new State(
            kind,
            reloading ? "Loading" : leaving ? "Preparing to Save Level" : "Loading level",
            status == null || status.isEmpty() ? header : status,
            progress,
            true));
    return true;
  }

  public static void worldChanging(WorldClient incoming) {
    leaving = incoming == null && Minecraft.getMinecraft().world != null;
  }

  public static long frameInterval() {
    return ready() ? 16L : 100L;
  }

  /** Keep native server-wait deadlines while drawing on Minecraft's owning GL thread. */
  public static void waitForServer(long millis) throws InterruptedException {
    Minecraft mc = Minecraft.getMinecraft();
    if (!ready()
        || !mc.isCallingFromMinecraftThread()
        || lastKind == Kind.NONE
        || mc.loadingScreen == null) {
      Thread.sleep(millis);
      return;
    }
    long deadline = System.nanoTime() + millis * 1_000_000L;
    while (System.nanoTime() < deadline) {
      mc.loadingScreen.setLoadingProgress(lastPercentage);
      long remaining = (deadline - System.nanoTime()) / 1_000_000L;
      if (remaining > 0) Thread.sleep(Math.min(frameInterval(), remaining));
      else break;
    }
  }

  public static void beginRefresh() {
    if (!ready()) return;
    reloading = true;
    lastReloadFrame = Minecraft.getSystemTime();
    Minecraft mc = Minecraft.getMinecraft();
    // Forge pumps progress while resource-pack domains are temporarily cleared. Keep the
    // fill texture available before its first nonzero progress draw during that window.
    int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
    GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
    mc.getTextureManager()
        .bindTexture(
            new net.minecraft.util.ResourceLocation(
                "legacyconsole", "textures/ps4/menus/skinhdgraphics/progressbarfiller.png"));
    GlStateManager.bindTexture(texture);
    GlStateManager.setActiveTexture(active);
    if (mc.loadingScreen != null) mc.loadingScreen.displayLoadingString("Please wait");
  }

  public static void endRefresh() {
    reloading = false;
  }

  public static void reloadProgress() {
    if (!reloading || !ready()) return;
    Minecraft mc = Minecraft.getMinecraft();
    if (!mc.isCallingFromMinecraftThread() || mc.loadingScreen == null) return;
    long now = Minecraft.getSystemTime();
    if (now - lastReloadFrame < frameInterval()) return;
    lastReloadFrame = now;
    Iterator<ProgressManager.ProgressBar> bars = ProgressManager.barIterator();
    if (bars.hasNext()) {
      ProgressManager.ProgressBar bar = bars.next();
      // Forge steps can occur between texture uploads. Return their texture,
      // framebuffer and projection to the caller after the native progress frame.
      int mode = GL11.glGetInteger(GL11.GL_MATRIX_MODE),
          active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
      int framebuffer = GL11.glGetInteger(0x8ca6);
      IntBuffer viewport = BufferUtils.createIntBuffer(16);
      GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      GlStateManager.matrixMode(GL11.GL_PROJECTION);
      GlStateManager.pushMatrix();
      GlStateManager.matrixMode(GL11.GL_MODELVIEW);
      GlStateManager.pushMatrix();
      try {
        mc.loadingScreen.setLoadingProgress(
            bar.getSteps() > 0 ? bar.getStep() * 100 / bar.getSteps() : 0);
      } finally {
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.bindTexture(texture);
        GlStateManager.setActiveTexture(active);
        if (OpenGlHelper.isFramebufferEnabled())
          OpenGlHelper.glBindFramebuffer(OpenGlHelper.GL_FRAMEBUFFER, framebuffer);
        GlStateManager.viewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(mode);
      }
    }
  }

  public static boolean canCancelConnection() {
    return ready() && Minecraft.getMinecraft().currentScreen instanceof GuiConnecting;
  }

  private static List<GuiButton> buttons(GuiScreen screen) {
    return ReflectionHelper.getPrivateValue(
        GuiScreen.class, screen, "buttonList", "field_146292_n");
  }

  public static boolean cancelConnection() {
    if (!canCancelConnection()) return false;
    GuiScreen screen = Minecraft.getMinecraft().currentScreen;
    for (GuiButton button : buttons(screen))
      if (button.id == 0 && button.enabled) {
        try {
          ReflectionHelper.findMethod(
                  GuiScreen.class, "actionPerformed", "func_146284_a", GuiButton.class)
              .invoke(screen, button);
          lastKind = Kind.NONE;
          return true;
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException("Cannot invoke Minecraft's connection cancellation", e);
        }
      }
    return false;
  }

  private static void alignCancel(GuiScreen screen) {
    if (!(screen instanceof GuiConnecting)) return;
    LceLoadingLayout.Bounds bounds = ConsoleLoadingView.cancelBounds(screen.width, screen.height);
    for (GuiButton button : buttons(screen))
      if (button.id == 0) {
        button.xPosition = (int) Math.floor(bounds.x());
        button.yPosition = (int) Math.floor(bounds.y());
        button.width = (int) Math.ceil(bounds.width());
        button.height = (int) Math.ceil(bounds.height());
      }
  }

  private static State screenState(GuiScreen screen) {
    if (screen instanceof GuiConnecting) {
      Object connection =
          ReflectionHelper.getPrivateValue(
              GuiConnecting.class, (GuiConnecting) screen, "networkManager", "field_146371_g");
      return new State(
          connection == null ? Kind.CONNECTING : Kind.JOINING,
          connection == null ? "" : "Connecting to host",
          connection == null
              ? ""
              : net.minecraft.client.resources.I18n.format("connect.authorizing"),
          0,
          connection != null);
    }
    if (screen instanceof GuiDownloadTerrain)
      return new State(Kind.ENTERING, "Loading level", "Downloading terrain", 0, true);
    if (screen instanceof GuiScreenWorking) {
      String title =
          ReflectionHelper.getPrivateValue(
              GuiScreenWorking.class, (GuiScreenWorking) screen, "title", "field_146591_a");
      String stage =
          ReflectionHelper.getPrivateValue(
              GuiScreenWorking.class, (GuiScreenWorking) screen, "stage", "field_146589_f");
      int progress =
          ReflectionHelper.getPrivateValue(
              GuiScreenWorking.class, (GuiScreenWorking) screen, "progress", "field_146590_g");
      return new State(
          leaving ? Kind.LEAVING : Kind.ENTERING,
          leaving ? "Preparing to Save Level" : "Loading level",
          stage == null || stage.isEmpty() ? title : stage,
          progress / 100f,
          true);
    }
    return null;
  }

  private static void draw(int width, int height, State view) {
    long now = System.nanoTime() / 1_000_000;
    if (lastKind != view.kind()) {
      lastKind = view.kind();
      sceneStarted = now;
      if (view.tips()) Tips.SEQUENCE.begin(now);
      else Tips.SEQUENCE.end();
    }
    int index = view.tips() ? Tips.SEQUENCE.current(now) : -1;
    try (ConsoleLoadingCanvas canvas = canvases.empty() ? new ConsoleLoadingCanvas() : null) {
      ConsoleLoadingView.draw(
          width,
          height,
          view,
          index < 0 || Tips.TEXT.isEmpty() ? "" : Tips.TEXT.get(index),
          now - sceneStarted);
    }
  }

  private static List<String> readTips() {
    try (InputStream in =
        ConsoleLoading.class.getResourceAsStream("/assets/legacyconsole/startup_tips.txt")) {
      if (in == null) throw new IOException("Missing LCE tips");
      List<String> text = new ArrayList<>();
      try (BufferedReader reader =
          new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
        String line;
        while ((line = reader.readLine()) != null) if (!line.trim().isEmpty()) text.add(line);
      }
      return Collections.unmodifiableList(text);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  public static final class Events {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void overlay(GuiScreenEvent.DrawScreenEvent.Post e) {
      Minecraft mc = Minecraft.getMinecraft();
      if (!ready() || mc.currentScreen != e.getGui()) return;
      State state = screenState(e.getGui());
      if (state != null) {
        alignCancel(e.getGui());
        draw(e.getGui().width, e.getGui().height, state);
      }
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent e) {
      if (e.phase != TickEvent.Phase.START || !ready()) return;
      GuiScreen screen = Minecraft.getMinecraft().currentScreen;
      if (screen instanceof GuiConnecting) alignCancel(screen);
      if (screenState(screen) == null && !reloading) {
        lastKind = Kind.NONE;
        leaving = false;
        Tips.SEQUENCE.end();
      }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void key(GuiScreenEvent.KeyboardInputEvent.Pre e) {
      if (e.getGui() instanceof GuiConnecting
          && Keyboard.getEventKeyState()
          && Keyboard.getEventKey() == Keyboard.KEY_ESCAPE
          && cancelConnection()) e.setCanceled(true);
    }
  }
}

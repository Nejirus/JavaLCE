package dev.legacyconsole.client.input;

import com.studiohartman.jamepad.Configuration;
import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerState;
import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ClientConfig;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public final class ControllerInput {
  public static final ControllerInput INSTANCE = new ControllerInput();
  public PadState state = PadState.EMPTY, previous = PadState.EMPTY;
  public boolean sprint, sneak;
  public String status = "SDL2 waiting to start";
  private ControllerManager manager;
  private boolean attempted, neutralRequired, wasActive;
  private int active = -1;
  private long renderTime;
  private final Set<KeyBinding> injected = new HashSet<>();
  private final UseActionBuffer useBuffer = new UseActionBuffer();
  private final MenuInputBuffer menuBuffer = new MenuInputBuffer();
  private final BoatUseControl vehicleUse = new BoatUseControl();
  private final HotbarRepeater hotbar = new HotbarRepeater();
  private Object lastWorld;
  private boolean wasSleeping, wasRidingVehicle, useBlocked, menuInputBlocked;

  private ControllerInput() {}

  /** Detect before the first main-menu draw; no action is dispatched during initialization. */
  public void prepareMenu() {
    state = poll();
    previous = state;
    if (state.connected) {
      ControllerCursor.ignoreFocusWarp();
      ControllerCursor.navigation();
    }
    ControllerCursor.ready();
    wasActive = Display.isActive();
  }

  public void tick() {
    Minecraft mc = Minecraft.getMinecraft();
    previous = state;
    state = poll();
    boolean focused = Display.isActive();
    if (state.connected && (!previous.connected || focused && !wasActive)) {
      ControllerCursor.ignoreFocusWarp();
      ControllerCursor.navigation();
    }
    wasActive = focused;
    ControllerCursor.ready();
    releaseKeys();
    if (mc.world != lastWorld) {
      lastWorld = mc.world;
      useBuffer.clear();
      menuBuffer.clear();
      vehicleUse.clear();
      hotbar.clear();
      wasSleeping = false;
      wasRidingVehicle = false;
    }
    boolean sleeping = mc.player != null && mc.player.isPlayerSleeping();
    if (wasSleeping && !sleeping) blockUseAfterWake();
    wasSleeping = sleeping;
    if (!sleeping)
      useBlocked =
          useBuffer.tick(state.held(PadState.L2) || physical(mc.gameSettings.keyBindUseItem));
    if (useBlocked) suppressUseKey();
    menuInputBlocked =
        menuBuffer.tick(state.held(PadState.CROSS) || physical(mc.gameSettings.keyBindJump));
    if (menuInputBlocked) {
      suppress(mc.gameSettings.keyBindAttack);
      suppressUseKey();
    }
    if (menuInputBlocked || menuBuffer.blocksJump()) suppress(mc.gameSettings.keyBindJump);
    boolean ridingVehicle =
        mc.player != null && ConsoleVehicle.isVehicle(mc.player.getRidingEntity());
    if (ridingVehicle && !wasRidingVehicle && state.connected && mc.ingameGUI != null)
      mc.ingameGUI.setOverlayMessage("", false);
    wasRidingVehicle = ridingVehicle;
    vehicleUse.tick(
        ridingVehicle,
        state.held(PadState.L2) || physical(mc.gameSettings.keyBindUseItem),
        mc.currentScreen == null
            && mc.inGameHasFocus
            && Display.isActive()
            && !useBlocked
            && !menuInputBlocked);
    if (vehicleUse.blocksUse()) suppressUseKey();
    if (vehicleUse.dismount()) hold(mc.gameSettings.keyBindSneak, true);
    int wheel =
        hotbar.tick(
            System.nanoTime(),
            state.held(PadState.L1),
            state.held(PadState.R1),
            state.connected
                && Display.isActive()
                && mc.player != null
                && mc.inGameHasFocus
                && mc.currentScreen == null
                && !menuInputBlocked
                && !pressed(PadState.OPTIONS)
                && !pressed(PadState.SQUARE)
                && !pressed(PadState.TRIANGLE));
    if (!state.connected || !focused) {
      sprint = sneak = false;
      ControllerCursor.mouse();
      return;
    }
    if (state.buttons != 0
        || Math.abs(state.lx) + Math.abs(state.ly) + Math.abs(state.rx) + Math.abs(state.ry)
            > .1f) {
      if (!ControllerCursor.active()) ControllerCursor.navigation();
    }
    ControllerCursor.update();
    if (mc.player != null
        && pressed(PadState.SHARE)
        && (mc.currentScreen == null
            || mc.currentScreen instanceof dev.legacyconsole.client.ui.ConsolePauseMenu)) {
      dev.legacyconsole.client.ui.ConsoleHostOptions.requestOpen(mc.currentScreen);
      return;
    }
    if (mc.currentScreen != null) {
      sprint = false;
      if (ControllerCursor.active()) ControllerMenus.tick(state, previous);
      return;
    }
    if (mc.player == null || !mc.inGameHasFocus) return;
    if (menuInputBlocked) return;
    if (pressed(PadState.OPTIONS)) {
      mc.displayInGameMenu();
      return;
    }
    if (pressed(PadState.SQUARE)) {
      dev.legacyconsole.client.ui.ConsoleScreens.craftingOrCreative();
      return;
    }
    if (pressed(PadState.L3)) tap(mc.gameSettings.keyBindTogglePerspective);
    boolean flying = mc.player.capabilities.isFlying;
    boolean ridingHorse =
        mc.player.getRidingEntity() instanceof net.minecraft.entity.passive.AbstractHorse;
    if (flying || ridingVehicle || ridingHorse) sneak = false;
    else if (pressed(PadState.R3)) sneak = !sneak;
    if (state.ly < .65f || mc.player.isCollidedHorizontally) sprint = false;
    hold(
        mc.gameSettings.keyBindJump,
        !ridingVehicle && state.held(PadState.CROSS) && !menuBuffer.blocksJump());
    hold(
        mc.gameSettings.keyBindSneak,
        vehicleUse.dismount()
            || (!ridingVehicle && (flying || ridingHorse ? state.held(PadState.R3) : sneak)));

    hold(mc.gameSettings.keyBindAttack, state.held(PadState.R2));
    hold(
        mc.gameSettings.keyBindUseItem,
        state.held(PadState.L2) && !useBlocked && !vehicleUse.blocksUse());
    if (pressed(PadState.R2)) tap(mc.gameSettings.keyBindAttack);
    if (pressed(PadState.L2) && !useBlocked && !vehicleUse.blocksUse())
      tap(mc.gameSettings.keyBindUseItem);
    if (pressed(PadState.TRIANGLE)) tap(mc.gameSettings.keyBindInventory);
    if (pressed(PadState.CIRCLE)) tap(mc.gameSettings.keyBindDrop);
    if (pressed(PadState.DOWN)) tap(mc.gameSettings.keyBindSwapHands);
    if (pressed(PadState.UP) || pressed(PadState.TOUCHPAD))
      tap(mc.gameSettings.keyBindTogglePerspective);
    if (pressed(PadState.LEFT))
      mc.player.inventory.currentItem = (mc.player.inventory.currentItem + 8) % 9;
    if (pressed(PadState.RIGHT))
      mc.player.inventory.currentItem = (mc.player.inventory.currentItem + 1) % 9;
    if (wheel != 0) mc.player.inventory.changeCurrentItem(wheel);
  }

  private PadState poll() {
    if (!ClientConfig.controller) {
      status = "Controller disabled";
      return PadState.EMPTY;
    }
    if (!attempted) {
      attempted = true;
      try {
        Configuration config = new Configuration();
        config.maxNumControllers = 4;
        config.loadDatabaseInMemory = true;
        manager =
            new ControllerManager(
                config, "/assets/legacyconsole/controllerdb/gamecontrollerdb.txt");
        manager.initSDLGamepad();
        status = "SDL2 ready - connect a controller";
      } catch (RuntimeException | LinkageError error) {
        manager = null;
        status = "SDL2 unavailable (see latest.log)";
        LegacyConsole.log.warn(
            "Controller initialization failed; keyboard and mouse remain available", error);
      }
    }
    if (manager == null) return PadState.EMPTY;
    try {
      if (active >= 0
          && (ClientConfig.controllerIndex == -1 || active == ClientConfig.controllerIndex)) {
        ControllerState current = manager.getState(active);
        if (current.isConnected) return focus(new PadState(current));
      }
      for (int index = 0; index < 4; index++) {
        if (ClientConfig.controllerIndex >= 0 && ClientConfig.controllerIndex != index) continue;
        ControllerState current = manager.getState(index);
        if (current.isConnected) {
          active = index;
          neutralRequired = true;
          LegacyConsole.log.info(
              "Controller connected: {} (slot {})", current.controllerType, index);
          return focus(new PadState(current));
        }
      }
      active = -1;
      status = "SDL2 ready - no controller connected";
    } catch (RuntimeException | LinkageError error) {
      LegacyConsole.log.warn("Controller polling failed", error);
      manager = null;
      status = "SDL2 polling failed (see latest.log)";
    }
    return PadState.EMPTY;
  }

  private PadState focus(PadState current) {
    status = current.name + " - SDL2";
    if (!Display.isActive()) {
      neutralRequired = true;
      return current.neutral();
    }
    if (neutralRequired) {
      if (current.buttons != 0
          || Math.abs(current.lx)
                  + Math.abs(current.ly)
                  + Math.abs(current.rx)
                  + Math.abs(current.ry)
              > .1f) return current.neutral();
      neutralRequired = false;
    }
    return current;
  }

  public void camera() {
    long now = System.nanoTime();
    float delta = renderTime == 0 ? 0 : Math.min(.05f, (now - renderTime) / 1_000_000_000f);
    renderTime = now;
    Minecraft mc = Minecraft.getMinecraft();
    if (mc.currentScreen != null) {
      ControllerMenus.movePointer(state, delta);
      return;
    }
    if (!state.connected
        || mc.player == null
        || mc.currentScreen != null
        || !mc.inGameHasFocus
        || menuInputBlocked
        || mc.isGamePaused()) return;
    float yaw = state.rx * Math.abs(state.rx) * ClientConfig.sensitivity * delta;
    float pitch =
        state.ry
            * Math.abs(state.ry)
            * ClientConfig.sensitivity
            * delta
            * (ClientConfig.invertY ? 1 : -1);
    mc.player.turn(yaw / .15f, -pitch / .15f);
  }

  public boolean pressed(int button) {
    return state.held(button) && !previous.held(button);
  }

  public void blockUseAfterWake() {
    useBuffer.arm();
    useBlocked = true;
    suppressUseKey();
  }

  public void blockAfterMenu() {
    Minecraft mc = Minecraft.getMinecraft();
    menuBuffer.arm(state.held(PadState.CROSS) || physical(mc.gameSettings.keyBindJump));
    menuInputBlocked = true;
    suppress(mc.gameSettings.keyBindJump);
    suppress(mc.gameSettings.keyBindAttack);
    suppressUseKey();
  }

  public void menuOpened() {
    menuBuffer.clear();
    menuInputBlocked = false;
  }

  public void framePresented() {
    menuBuffer.framePresented();
    menuInputBlocked = menuBuffer.blocksActions();
  }

  public boolean blocksMenuMovement() {
    return menuInputBlocked;
  }

  public boolean blocksMenuJump() {
    return menuInputBlocked || menuBuffer.blocksJump();
  }

  public boolean blocksShieldUse() {
    return useBlocked || menuInputBlocked || vehicleUse.blocksUse();
  }

  private void suppressUseKey() {
    suppress(Minecraft.getMinecraft().gameSettings.keyBindUseItem);
  }

  private static void suppress(KeyBinding key) {
    KeyBinding.setKeyBindState(key.getKeyCode(), false);
    while (key.isPressed()) {}
  }

  /** Native mouse events occur after ClientTick.START, so guard their queued use too. */
  public boolean useMouseEvent(int button, boolean down) {
    Minecraft mc = Minecraft.getMinecraft();
    if (button >= 0
        && down
        && menuInputBlocked
        && mc.currentScreen == null
        && (mc.gameSettings.keyBindAttack.getKeyCode() == button - 100
            || mc.gameSettings.keyBindJump.getKeyCode() == button - 100)) return true;
    if (button < 0 || mc.gameSettings.keyBindUseItem.getKeyCode() != button - 100) return false;
    if (!down && !state.held(PadState.L2)) {
      useBuffer.clear();
      useBlocked = false;
    }
    return down && (useBlocked || menuInputBlocked) && mc.currentScreen == null;
  }

  public void useKeyEvent(int key, boolean down) {
    Minecraft mc = Minecraft.getMinecraft();
    if (menuInputBlocked && mc.currentScreen == null) {
      if (key == mc.gameSettings.keyBindAttack.getKeyCode())
        suppress(mc.gameSettings.keyBindAttack);
      if (key == mc.gameSettings.keyBindJump.getKeyCode()) suppress(mc.gameSettings.keyBindJump);
    }
    if (key != mc.gameSettings.keyBindUseItem.getKeyCode()) return;
    if (!down && !state.held(PadState.L2)) {
      useBuffer.clear();
      useBlocked = false;
    } else if ((useBlocked || menuInputBlocked || vehicleUse.blocksUse())
        && mc.currentScreen == null) suppressUseKey();
  }

  private void hold(KeyBinding key, boolean value) {
    if (value) {
      KeyBinding.setKeyBindState(key.getKeyCode(), true);
      injected.add(key);
    }
  }

  private void releaseKeys() {
    for (KeyBinding key : injected) KeyBinding.setKeyBindState(key.getKeyCode(), physical(key));
    injected.clear();
  }

  private static boolean physical(KeyBinding key) {
    int code = key.getKeyCode();
    if (code < 0)
      return Mouse.isCreated()
          && code + 100 >= 0
          && code + 100 < Mouse.getButtonCount()
          && Mouse.isButtonDown(code + 100);
    return Keyboard.isCreated()
        && code > 0
        && code < Keyboard.KEYBOARD_SIZE
        && Keyboard.isKeyDown(code);
  }

  private static void tap(KeyBinding key) {
    KeyBinding.onTick(key.getKeyCode());
  }
}

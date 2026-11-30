package dev.legacyconsole.client.input;

import com.studiohartman.jamepad.ControllerState;
import dev.legacyconsole.client.ClientConfig;

public final class PadState {
  public static final int CROSS = 1,
      CIRCLE = 2,
      SQUARE = 4,
      TRIANGLE = 8,
      L1 = 16,
      R1 = 32,
      OPTIONS = 64,
      SHARE = 128,
      L3 = 256,
      R3 = 512,
      UP = 1024,
      DOWN = 2048,
      LEFT = 4096,
      RIGHT = 8192,
      L2 = 16384,
      R2 = 32768,
      TOUCHPAD = 65536;
  public static final PadState EMPTY = new PadState();
  public final boolean connected;
  public final int buttons;
  public final float lx, ly, rx, ry;
  public final float movementX, movementY;
  public final String name;

  private PadState() {
    connected = false;
    buttons = 0;
    lx = ly = rx = ry = 0;
    movementX = movementY = 0;
    name = "No controller";
  }

  private PadState(String controllerName) {
    connected = true;
    name = controllerName;
    buttons = 0;
    lx = ly = rx = ry = 0;
    movementX = movementY = 0;
  }

  public PadState neutral() {
    return connected ? new PadState(name) : EMPTY;
  }

  public PadState(ControllerState state) {
    connected = state.isConnected;
    name = state.controllerType;
    float[] left = InputMath.sdlStick(state.leftStickX, state.leftStickY, ClientConfig.deadzone);
    float[] right = InputMath.sdlStick(state.rightStickX, state.rightStickY, ClientConfig.deadzone);
    float[] movement = InputMath.lceMovementStick(state.leftStickX, state.leftStickY);
    movementX = movement[0];
    movementY = movement[1];
    lx = left[0];
    ly = left[1];
    rx = right[0];
    ry = right[1];
    buttons =
        (state.a ? CROSS : 0)
            | (state.b ? CIRCLE : 0)
            | (state.x ? SQUARE : 0)
            | (state.y ? TRIANGLE : 0)
            | (state.lb ? L1 : 0)
            | (state.rb ? R1 : 0)
            | (state.start ? OPTIONS : 0)
            | (state.back ? SHARE : 0)
            | (state.leftStickClick ? L3 : 0)
            | (state.rightStickClick ? R3 : 0)
            | (state.dpadUp ? UP : 0)
            | (state.dpadDown ? DOWN : 0)
            | (state.dpadLeft ? LEFT : 0)
            | (state.dpadRight ? RIGHT : 0)
            | (state.leftTrigger > .35f ? L2 : 0)
            | (state.rightTrigger > .35f ? R2 : 0)
            | (state.touchpadButton ? TOUCHPAD : 0);
  }

  public boolean held(int button) {
    return (buttons & button) != 0;
  }
}

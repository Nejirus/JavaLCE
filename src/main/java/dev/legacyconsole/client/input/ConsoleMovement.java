package dev.legacyconsole.client.input;

import dev.legacyconsole.client.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MovementInput;

public final class ConsoleMovement extends MovementInput {
  private final MovementInput keyboard;

  public ConsoleMovement(MovementInput keyboard) {
    this.keyboard = keyboard;
  }

  @Override
  public void updatePlayerMoveState() {
    Minecraft mc = Minecraft.getMinecraft();
    keyboard.updatePlayerMoveState();
    moveStrafe = keyboard.moveStrafe;
    moveForward = keyboard.moveForward;
    jump = keyboard.jump;
    sneak = keyboard.sneak;
    forwardKeyDown = keyboard.forwardKeyDown;
    backKeyDown = keyboard.backKeyDown;
    leftKeyDown = keyboard.leftKeyDown;
    rightKeyDown = keyboard.rightKeyDown;
    if (mc.currentScreen != null
        || !mc.inGameHasFocus
        || ControllerInput.INSTANCE.blocksMenuMovement()) {
      moveStrafe = moveForward = 0;
      jump = sneak = false;
      forwardKeyDown = backKeyDown = leftKeyDown = rightKeyDown = false;
      return;
    }
    if (ControllerInput.INSTANCE.blocksMenuJump()) jump = false;
    PadState pad = ControllerInput.INSTANCE.state;
    if (pad.connected) {
      float multiplier = sneak ? .3f : 1;
      boolean legacyMovement = ClientConfig.noSprintStrafe;
      float stickX = legacyMovement ? pad.movementX : pad.lx;
      float stickY = legacyMovement ? pad.movementY : pad.ly;
      // EntityPlayerSP already uses 0.8 forward input to start and stop sprinting.
      // ConsoleBoat uses these same signed axes for steering and thrust.
      moveStrafe = InputMath.clamp(moveStrafe - stickX * multiplier, -1, 1);
      moveForward = InputMath.clamp(moveForward + stickY * multiplier, -1, 1);
      forwardKeyDown |= stickY > .3f;
      backKeyDown |= stickY < -.3f;
      leftKeyDown |= stickX < -.3f;
      rightKeyDown |= stickX > .3f;
    }
  }
}

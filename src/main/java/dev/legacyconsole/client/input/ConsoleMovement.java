package dev.legacyconsole.client.input;

import dev.legacyconsole.client.ClientConfig;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.MobEffects;
import net.minecraft.util.MovementInput;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class ConsoleMovement extends MovementInput {
  private static final Field DOUBLE_TAP =
      ReflectionHelper.findField(EntityPlayerSP.class, "sprintToggleTimer", "field_71156_d");
  private final MovementInput keyboard;

  public ConsoleMovement(MovementInput keyboard) {
    this.keyboard = keyboard;
  }

  @Override
  public void updatePlayerMoveState() {
    Minecraft mc = Minecraft.getMinecraft();
    float previousForward = moveForward;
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
      moveStrafe = InputMath.clamp(moveStrafe - pad.lx * multiplier, -1, 1);
      moveForward = InputMath.clamp(moveForward + pad.ly * multiplier, -1, 1);
      forwardKeyDown |= pad.ly > .3f;
      backKeyDown |= pad.ly < -.3f;
      leftKeyDown |= pad.lx < -.3f;
      rightKeyDown |= pad.lx > .3f;
    }
    boolean sprintIntent = mc.gameSettings.keyBindSprint.isKeyDown();
    try {
      sprintIntent |=
          previousForward < .8f && moveForward >= .8f && DOUBLE_TAP.getInt(mc.player) > 0;
    } catch (IllegalAccessException ignored) {
    }
    boolean canSprint =
        (mc.player.getFoodStats().getFoodLevel() > 6 || mc.player.capabilities.allowFlying)
            && !sneak
            && !mc.player.isHandActive()
            && !mc.player.isPotionActive(MobEffects.BLINDNESS);
    boolean sprinting =
        mc.player.isSprinting() || (sprintIntent && canSprint && moveForward >= .8f);
    moveStrafe =
        InputMath.strafe(
            moveStrafe, sprinting && !mc.player.isRiding(), ClientConfig.noSprintStrafe);
    if (ClientConfig.noSprintStrafe && sprinting && !mc.player.isRiding())
      leftKeyDown = rightKeyDown = false;
  }
}

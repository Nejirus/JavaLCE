package dev.legacyconsole.client.input;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** LCE's analog stick input, translated onto Java 1.11's native rowing mechanics. */
public final class ConsoleBoat {
  private static final Field TURN =
      ReflectionHelper.findField(EntityBoat.class, "deltaRotation", "field_184475_as");

  private ConsoleBoat() {}

  public static boolean analog(Object object) {
    if (!(object instanceof EntityBoat)) return false;
    Minecraft mc = Minecraft.getMinecraft();
    EntityBoat boat = (EntityBoat) object;
    if (!boat.world.isRemote
        || mc.player == null
        || boat.getControllingPassenger() != mc.player
        || !ControllerInput.INSTANCE.state.connected) return false;
    float strafe = mc.player.movementInput.moveStrafe,
        forward = mc.player.movementInput.moveForward;
    try {
      float turn = TURN.getFloat(boat) - strafe;
      TURN.setFloat(boat, turn);
      boat.rotationYaw += turn;
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
    float acceleration = acceleration(strafe, forward);
    boat.motionX += MathHelper.sin(-boat.rotationYaw * .017453292f) * acceleration;
    boat.motionZ += MathHelper.cos(boat.rotationYaw * .017453292f) * acceleration;
    boat.setPaddleState(strafe < 0 || forward > 0, strafe > 0 || forward > 0);
    return true;
  }

  static float acceleration(float strafe, float forward) {
    return forward > 0 ? .04f * forward : forward < 0 ? .005f * forward : .005f * Math.abs(strafe);
  }
}

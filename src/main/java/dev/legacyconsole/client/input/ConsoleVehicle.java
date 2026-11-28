package dev.legacyconsole.client.input;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.*;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Minecraft.cpp GetActionTooltips: boat/minecart Use/Exit and cart subtype actions. */
public final class ConsoleVehicle {
  private ConsoleVehicle() {}

  public static boolean isVehicle(Entity entity) {
    return entity instanceof EntityBoat || entity instanceof EntityMinecart;
  }

  public static String use(Entity target, Entity riding, ItemStack held) {
    if (isVehicle(riding)) return "Exit";
    if (target instanceof EntityBoat) return "Sail";
    if (target instanceof EntityMinecartChest || target instanceof EntityMinecartHopper)
      return "Open";
    if (target instanceof EntityMinecartFurnace)
      return !held.isEmpty() && held.getItem() == Items.COAL ? "Use" : "Hit";
    return "Ride";
  }
}

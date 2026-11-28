/*
 * Adapted from Legacy4J LegacyShieldControls by Icaro K. Bomfim and contributors.
 * Copyright (C) 2026 Icaro K. Bomfim. Licensed under LGPL-3.0.
 * See licenses/Legacy4J-controls-LICENSE.txt and CONTROLS-REFERENCE.json.
 */
package dev.legacyconsole.client.input;

import dev.legacyconsole.client.ClientConfig;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemShield;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.Display;

/** Legacy4J LegacyShieldControls, adapted to native Java 1.11 use/release transactions. */
public final class ConsoleShield {
  private static final ConsoleShield INSTANCE = new ConsoleShield();
  private static final Field CLICKS =
      ReflectionHelper.findField(KeyBinding.class, "pressTime", "field_151474_i");
  private EntityPlayerSP player;
  private EnumHand hand;

  private ConsoleShield() {}

  /** Called just before Minecraft checks its active hand, after hotbar/chat/menu inputs. */
  public static void tick() {
    Minecraft mc = Minecraft.getMinecraft();
    INSTANCE.update(mc);
  }

  private void update(Minecraft mc) {
    if (player != mc.player) {
      player = mc.player;
      hand = null;
    }
    if (player == null || mc.playerController == null) {
      hand = null;
      return;
    }
    if (!owns(player)) hand = null;
    EnumHand next = shieldHand(mc);
    if (hand != null && hand != next) {
      mc.playerController.onStoppedUsingItem(player);
      hand = null;
    }
    if (next == null
        || player.isHandActive()
        || mc.playerController.getIsHittingBlock()
        || player.getCooldownTracker().hasCooldown(player.getHeldItem(next).getItem())) return;
    mc.playerController.processRightClick(player, mc.world, next);
    if (player.isHandActive()
        && player.getActiveHand() == next
        && player.getActiveItemStack().getItem() instanceof ItemShield) hand = next;
  }

  private boolean owns(EntityPlayer player) {
    return player != null
        && this.player == player
        && hand != null
        && player.isHandActive()
        && player.getActiveHand() == hand
        && player.getActiveItemStack().getItem() instanceof ItemShield;
  }

  private EnumHand shieldHand(Minecraft mc) {
    if (!available(mc)
        || !mc.gameSettings.keyBindSneak.isKeyDown()
        || pressed(mc.gameSettings.keyBindAttack)
        || pressed(mc.gameSettings.keyBindUseItem)
        || pressed(mc.gameSettings.keyBindPickBlock)) return null;
    if (player.getHeldItemOffhand().getItem() instanceof ItemShield) return EnumHand.OFF_HAND;
    return player.getHeldItemMainhand().getItem() instanceof ItemShield ? EnumHand.MAIN_HAND : null;
  }

  private static boolean available(Minecraft mc) {
    return ClientConfig.crouchShield
        && mc.player != null
        && mc.world != null
        && mc.playerController != null
        && mc.currentScreen == null
        && mc.inGameHasFocus
        && Display.isActive()
        && mc.player.isEntityAlive()
        && !mc.player.isPlayerSleeping()
        && !mc.player.isSpectator()
        && !mc.player.isRiding()
        && !mc.player.capabilities.isFlying
        && !ControllerInput.INSTANCE.blocksShieldUse();
  }

  private static boolean pressed(KeyBinding key) {
    try {
      return key.isKeyDown() || CLICKS.getInt(key) > 0;
    } catch (IllegalAccessException error) {
      throw new IllegalStateException(error);
    }
  }

  /** Release owned blocking if a menu, focus loss or a gameplay guard suspends input. */
  public static void releaseIfUnavailable() {
    Minecraft mc = Minecraft.getMinecraft();
    if (!available(mc)) INSTANCE.update(mc);
  }

  /** Minecraft must not release a shield it did not start with the Use button. */
  public static void stopUsing(PlayerControllerMP controller, EntityPlayer player) {
    if (!INSTANCE.owns(player)) controller.onStoppedUsingItem(player);
  }

  /** Keep native block/entity interactions and non-shield item use in their original order. */
  public static EnumActionResult manualUse(
      PlayerControllerMP controller, EntityPlayer player, World world, EnumHand hand) {
    return ClientConfig.crouchShield && player.getHeldItem(hand).getItem() instanceof ItemShield
        ? EnumActionResult.PASS
        : controller.processRightClick(player, world, hand);
  }
}

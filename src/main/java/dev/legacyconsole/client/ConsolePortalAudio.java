package dev.legacyconsole.client;

import dev.legacyconsole.world.ConsolePortalSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

/** The original 1.55 eye-fill variants and global portal-opening recording. */
public final class ConsolePortalAudio {
  private ConsolePortalAudio() {}

  public static boolean event(int event, BlockPos position) {
    PositionedSoundRecord sound = sound(event, position);
    if (sound == null) return false;
    Minecraft.getMinecraft().getSoundHandler().playSound(sound);
    return true;
  }

  static PositionedSoundRecord sound(int event, BlockPos position) {
    if (event != ConsolePortalSounds.FILL && event != ConsolePortalSounds.OPEN) return null;
    boolean open = event == ConsolePortalSounds.OPEN;
    return new PositionedSoundRecord(
        new ResourceLocation("legacyconsole", open ? "block.end_portal.spawn" : "block.end_portal_frame.fill"),
        SoundCategory.BLOCKS, 1, 1, false, 0,
        open ? ISound.AttenuationType.NONE : ISound.AttenuationType.LINEAR,
        position.getX() + .5f, position.getY() + .5f, position.getZ() + .5f);
  }
}

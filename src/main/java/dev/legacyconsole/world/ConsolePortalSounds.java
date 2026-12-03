package dev.legacyconsole.world;

import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** EnderEyeItem::useOn, mcps4155 0x2486b0; vanilla effect packets retain join compatibility. */
public final class ConsolePortalSounds {
  public static final int FILL = 1039, OPEN = 1038;

  private ConsolePortalSounds() {}

  public static void inserted(World world, BlockPos frame) {
    if (world.isRemote) return;
    world.playEvent(FILL, frame, 0);
    BlockPattern.PatternHelper shape = BlockEndPortalFrame.getOrCreatePortalShape().match(world, frame);
    if (shape != null) world.playBroadcastSound(OPEN, shape.getFrontTopLeft().add(-2, 0, -2), 0);
  }
}

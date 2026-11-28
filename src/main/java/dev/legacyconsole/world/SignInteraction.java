package dev.legacyconsole.world;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** Reopen the native server-owned sign edit session on an ordinary use interaction. */
public final class SignInteraction {
  @SubscribeEvent(priority = EventPriority.LOWEST)
  public void use(PlayerInteractEvent.RightClickBlock event) {
    if (event.getWorld().isRemote
        || event.getUseBlock() == Event.Result.DENY
        || !(event.getEntityPlayer() instanceof EntityPlayerMP)) return;
    EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
    if (player.isDead
        || player.isSpectator()
        || player.isSneaking()
        || !player.capabilities.allowEdit
        || !event.getWorld().isBlockModifiable(player, event.getPos())
        || player.getDistanceSqToCenter(event.getPos()) > 64) return;
    TileEntity tile = event.getWorld().getTileEntity(event.getPos());
    if (!(tile instanceof TileEntitySign)) return;
    TileEntitySign sign = (TileEntitySign) tile;
    // Command-bearing map signs retain their normal interaction and rich text.
    for (ITextComponent line : sign.signText)
      for (ITextComponent part : line) if (part.getStyle().getClickEvent() != null) return;
    // setEditable is client-only in 1.11.2; the server flag must be set without that API.
    ReflectionHelper.setPrivateValue(
        TileEntitySign.class, sign, true, "isEditable", "field_145916_j");
    event.setCanceled(true);
    event.setCancellationResult(EnumActionResult.SUCCESS);
    player.openEditSign(sign);
  }
}

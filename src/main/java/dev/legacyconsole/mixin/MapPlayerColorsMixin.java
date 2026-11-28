package dev.legacyconsole.mixin;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.network.MapPlayerState;
import dev.legacyconsole.world.Ps4PlayerColors;
import java.util.Map;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MapItemSavedData.class)
public abstract class MapPlayerColorsMixin {
  @Shadow @Final public Map<String,MapDecoration> decorations;
  @Inject(method="getUpdatePacket",at=@At("RETURN"))
  private void legacy$sendPlayerSlots(int id,Player viewer,CallbackInfoReturnable<Packet<?>> result){
    if(!(result.getReturnValue() instanceof ClientboundMapItemDataPacket packet)
        ||((MapPacketAccess)packet).legacy$decorations()==null||!(viewer instanceof ServerPlayer player)
        ||!LegacyConsole.NETWORK.present(player))return;
    byte[] slots=new byte[decorations.size()];int i=0;
    var players=player.getServer().getPlayerList();
    for(var entry:decorations.entrySet()){
      var owner=players.getPlayerByName(entry.getKey());
      slots[i++]=(byte)(owner==null?-1:Ps4PlayerColors.index(owner));
    }
    LegacyConsole.NETWORK.sendTo(player,new MapPlayerState(id,slots));
  }
}

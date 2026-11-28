package dev.legacyconsole.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fmllegacy.network.NetworkEvent;

/** Vanilla's map packet drops decoration keys, so carry the matching player slots separately. */
public record MapPlayerState(int mapId, byte[] slots) {
  public MapPlayerState(FriendlyByteBuf input) { this(input.readVarInt(),input.readByteArray(4096)); }
  public void encode(FriendlyByteBuf output) { output.writeVarInt(mapId);output.writeByteArray(slots); }
  public static void handle(MapPlayerState packet,Supplier<NetworkEvent.Context> context) {
    var c=context.get();
    c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
        ()->()->dev.legacyconsole.client.ClientMapPlayers.receive(packet.mapId,packet.slots)));
    c.setPacketHandled(true);
  }
}

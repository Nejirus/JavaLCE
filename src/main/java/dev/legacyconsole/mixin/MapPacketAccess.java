package dev.legacyconsole.mixin;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientboundMapItemDataPacket.class)
public interface MapPacketAccess {
  @Accessor("decorations") List<MapDecoration> legacy$decorations();
}

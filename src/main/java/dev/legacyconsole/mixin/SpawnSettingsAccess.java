package dev.legacyconsole.mixin;
import net.minecraft.server.level.ServerChunkCache;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ServerChunkCache.class)
public interface SpawnSettingsAccess {
 @Accessor("spawnFriendlies") boolean legacy$spawnFriendlies();
}

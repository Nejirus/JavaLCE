package dev.legacyconsole.mixin;
import dev.legacyconsole.worldgen.LegacyPassiveSpawning;
import net.minecraft.server.level.ServerLevel;import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(NaturalSpawner.class)
public abstract class PassiveSpawnMixin {
 @Inject(method="spawnCategoryForChunk",at=@At("HEAD"),cancellable=true)
 private static void legacy$passives(MobCategory category,ServerLevel world,LevelChunk chunk,NaturalSpawner.SpawnPredicate predicate,NaturalSpawner.AfterSpawnCallback after,CallbackInfo ci){
  if(LegacyPassiveSpawning.applies(world)&&LegacyPassiveSpawning.handles(category))ci.cancel();
 }
}

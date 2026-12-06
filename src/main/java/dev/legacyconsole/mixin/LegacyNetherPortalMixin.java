package dev.legacyconsole.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.*;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Entity.class)
public abstract class LegacyNetherPortalMixin {
 @Redirect(method="findDimensionEntryPoint",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/dimension/DimensionType;getTeleportationScale(Lnet/minecraft/world/level/dimension/DimensionType;Lnet/minecraft/world/level/dimension/DimensionType;)D"))
 private double legacy$portalRatio(DimensionType from,DimensionType to,ServerLevel destination){
  Entity entity=(Entity)(Object)this;
  return entity.level instanceof ServerLevel source?dev.legacyconsole.worldgen.LegacyNetherPortal.scale(from,to,source.getChunkSource().getGenerator(),destination.getChunkSource().getGenerator()):DimensionType.getTeleportationScale(from,to);
 }
}

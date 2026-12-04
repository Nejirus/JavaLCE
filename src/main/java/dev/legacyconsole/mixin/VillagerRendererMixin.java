package dev.legacyconsole.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.resources.ResourceLocation;
@Mixin(VillagerRenderer.class)
public abstract class VillagerRendererMixin {
  @Inject(method="getTextureLocation(Lnet/minecraft/world/entity/npc/Villager;)Lnet/minecraft/resources/ResourceLocation;",at=@At("HEAD"),cancellable=true)
  private void legacy$baseSkin(Villager entity,CallbackInfoReturnable<ResourceLocation> ci) {
    ResourceLocation texture=dev.legacyconsole.client.Ps4VillagerSkins.texture(entity);
    if(texture!=null)ci.setReturnValue(texture);
  }
}

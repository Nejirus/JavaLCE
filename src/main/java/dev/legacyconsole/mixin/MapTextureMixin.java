package dev.legacyconsole.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

@Mixin(targets="net.minecraft.client.gui.MapRenderer$MapInstance")
public abstract class MapTextureMixin {
  @Unique private float legacy$iconLayer;
  @Shadow private net.minecraft.world.level.saveddata.maps.MapItemSavedData data;
  @Unique private int legacy$mapId,legacy$playerImage=-1;
  @Unique private final java.util.IdentityHashMap<net.minecraft.world.level.saveddata.maps.MapDecoration,Integer> legacy$playerImages=new java.util.IdentityHashMap<>();
  @Unique private static final net.minecraft.client.renderer.RenderType legacy$playerIcons=net.minecraft.client.renderer.RenderType.text(
      new net.minecraft.resources.ResourceLocation("legacyconsole","textures/ps4/maps/mapicons.png"));
  @Unique private static final net.minecraft.client.renderer.RenderType legacy$offMapIcons=net.minecraft.client.renderer.RenderType.text(
      new net.minecraft.resources.ResourceLocation("legacyconsole","textures/ps4/maps/additionalmapicons.png"));
  @Inject(method="<init>",at=@At("RETURN"))
  private void legacy$rememberMap(net.minecraft.client.gui.MapRenderer owner,int id,net.minecraft.world.level.saveddata.maps.MapItemSavedData map,CallbackInfo ci){legacy$mapId=id;}
  @Inject(method="draw",at=@At("HEAD"))
  private void legacy$resetLayers(PoseStack pose,MultiBufferSource buffers,boolean frame,int light,CallbackInfo ci){
    legacy$iconLayer=dev.legacyconsole.client.ConsoleMapRenderer.ICON_DEPTH;
    legacy$playerImage=-1;legacy$playerImages.clear();int index=0;
    for(var marker:data.getDecorations()){
      int slot=dev.legacyconsole.client.ClientMapPlayers.slot(legacy$mapId,index++);
      int image=dev.legacyconsole.client.Ps4MapMarkers.image(slot,marker.getType());
      if(image>=0)legacy$playerImages.put(marker,image);
    }
  }
  @Redirect(method="draw",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/saveddata/maps/MapDecoration;getImage()B"))
  private byte legacy$selectPlayerIcon(net.minecraft.world.level.saveddata.maps.MapDecoration marker){
    legacy$playerImage=legacy$playerImages.getOrDefault(marker,-1);
    // Give Java a local 0..1/16 cell before remapping into either PS4 atlas.
    return legacy$playerImage>=0?0:marker.getImage();
  }
  @Redirect(method="draw",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;",ordinal=1))
  private com.mojang.blaze3d.vertex.VertexConsumer legacy$playerTexture(MultiBufferSource source,net.minecraft.client.renderer.RenderType original){
    return source.getBuffer(legacy$playerImage>=16?legacy$offMapIcons:legacy$playerImage>=0?legacy$playerIcons:original);
  }
  @Redirect(method="draw",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/VertexConsumer;uv(FF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
  private com.mojang.blaze3d.vertex.VertexConsumer legacy$playerUv(com.mojang.blaze3d.vertex.VertexConsumer out,float u,float v){
    return legacy$playerImage<0?out.uv(u,v):out.uv(dev.legacyconsole.client.Ps4MapMarkers.u(legacy$playerImage,u),dev.legacyconsole.client.Ps4MapMarkers.v(legacy$playerImage,v));
  }
  @ModifyArg(method="draw",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V",ordinal=0),index=2)
  private double legacy$ps4IconLayer(double original){
    float depth=legacy$iconLayer;
    legacy$iconLayer=dev.legacyconsole.client.ConsoleMapRenderer.nextIconLayer(depth);
    return depth;
  }
  @ModifyConstant(method="draw",constant=@Constant(floatValue=-.01f))
  private float legacy$ps4Depth(float original) {
    return dev.legacyconsole.client.ConsoleMapRenderer.IMAGE_DEPTH;
  }
  @Redirect(method="<init>",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/RenderType;text(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
  private net.minecraft.client.renderer.RenderType legacy$mapType(net.minecraft.resources.ResourceLocation texture) {
    return dev.legacyconsole.client.LceMapRenderType.map(texture);
  }
  @Redirect(method="updateTexture",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/platform/NativeImage;setPixelRGBA(III)V",ordinal=0))
  private void legacy$unexplored(NativeImage image,int x,int y,int original) {
    image.setPixelRGBA(x,y,dev.legacyconsole.client.ConsoleMapRenderer.unexploredPixel(x,y));
  }
}

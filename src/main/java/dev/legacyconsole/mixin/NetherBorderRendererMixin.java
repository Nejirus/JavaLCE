package dev.legacyconsole.mixin;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LevelRenderer.class)
public abstract class NetherBorderRendererMixin {
 @Inject(method="renderWorldBorder",at=@At("HEAD"),cancellable=true)
 private void legacy$bedrockBoundary(net.minecraft.client.Camera camera,CallbackInfo ci){if(dev.legacyconsole.client.LegacyWorldView.finiteNether())ci.cancel();}
}

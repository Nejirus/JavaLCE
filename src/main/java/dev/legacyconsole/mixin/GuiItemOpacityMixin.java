package dev.legacyconsole.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.legacyconsole.client.Ps4GuiItemOpacity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep Java item render types from discarding the PS4 GUI draw's scoped alpha. */
@Mixin(RenderSystem.class)
public abstract class GuiItemOpacityMixin {
  @ModifyVariable(method="setShaderColor",at=@At("HEAD"),argsOnly=true,ordinal=3)
  private static float legacy$guiAlpha(float original){return original*Ps4GuiItemOpacity.value();}
  @Inject(method="disableBlend",at=@At("HEAD"),cancellable=true)
  private static void legacy$guiBlend(CallbackInfo ci){
    if(Ps4GuiItemOpacity.value()<1){RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();ci.cancel();}
  }
}

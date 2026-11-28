package dev.legacyconsole.mixin;

import dev.legacyconsole.client.Ps4NameTagBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Match the PS4 rectangle while preserving the font renderer's background material. */
@Mixin(targets="net.minecraft.client.gui.Font$StringRenderOutput")
public abstract class NameTagBackgroundMixin {
  @ModifyArg(method="finish",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/font/glyphs/BakedGlyph$Effect;<init>(FFFFFFFFF)V"),index=2)
  private float legacy$backgroundRight(float original){return Ps4NameTagBorder.backgroundRight(original);}
}

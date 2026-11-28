package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.util.ResourceLocation;

/** Preserve the original arrow's grayscale samples, as modern NativeImage does. */
public final class BrewingProgressTexture extends SimpleTexture {
  public BrewingProgressTexture(ResourceLocation location) {
    super(location);
  }

  @Override
  public void loadTexture(IResourceManager manager) throws IOException {
    deleteGlTexture();
    try (IResource resource = manager.getResource(textureLocation)) {
      BufferedImage image = ImageIO.read(resource.getInputStream());
      if (image == null) throw new IOException("Invalid brewing progress PNG: " + textureLocation);
      boolean blur = false, clamp = false;
      try {
        TextureMetadataSection metadata = resource.getMetadata("texture");
        if (metadata != null) {
          blur = metadata.getTextureBlur();
          clamp = metadata.getTextureClamp();
        }
      } catch (RuntimeException e) {
        LegacyConsole.log.warn("Invalid brewing progress texture metadata", e);
      }
      TextureUtil.uploadTextureImageAllocate(getGlTextureId(), sourceRgb(image), blur, clamp);
    }
  }

  static BufferedImage sourceRgb(BufferedImage image) {
    Raster samples = image.getRaster();
    if (image.getColorModel().getColorSpace().getType() != ColorSpace.TYPE_GRAY
        || samples.getSampleModel().getSampleSize(0) != 8) return image;
    // BufferedImage.getRGB maps gray 198 -> 228 and 139 -> 195. The source PNG
    // encodes display RGB directly; expanding its samples avoids that conversion.
    BufferedImage rgb =
        new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
    Raster alpha = image.getAlphaRaster();
    for (int y = 0; y < image.getHeight(); y++)
      for (int x = 0; x < image.getWidth(); x++) {
        int gray = samples.getSample(x, y, 0), a = alpha == null ? 255 : alpha.getSample(x, y, 0);
        rgb.setRGB(x, y, a << 24 | gray << 16 | gray << 8 | gray);
      }
    return rgb;
  }
}

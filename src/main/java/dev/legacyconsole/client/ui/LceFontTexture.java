package dev.legacyconsole.client.ui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/** CFontData consumes only the atlas's alpha; source PNG bytes remain unchanged. */
public final class LceFontTexture extends SimpleTexture {
  public LceFontTexture(ResourceLocation location) { super(location); }

  @Override
  public void loadTexture(IResourceManager manager) throws IOException {
    deleteGlTexture();
    try (IResource resource = manager.getResource(textureLocation)) {
      BufferedImage source = ImageIO.read(resource.getInputStream());
      if (source == null) throw new IOException("Invalid LCE font atlas");
      TextureUtil.uploadTextureImageAllocate(getGlTextureId(), alphaMask(source), false, false);
    }
  }

  static BufferedImage alphaMask(BufferedImage source) {
    BufferedImage mask = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < source.getHeight(); y++)
      for (int x = 0; x < source.getWidth(); x++)
        mask.setRGB(x, y, (source.getRGB(x, y) & 0xff000000) | 0xffffff);
    return mask;
  }
}

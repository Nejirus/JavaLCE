package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.Test;

public class BrewingProgressTextureTest {
  @Test
  public void originalArrowKeepsItsPanelGrayInsteadOfImageIoGamma() throws Exception {
    try (InputStream in =
        getClass()
            .getResourceAsStream(
                "/assets/legacyconsole/textures/gui/sprites/container/brewing_progress.png")) {
      assertNotNull(in);
      BufferedImage original = ImageIO.read(in);
      assertEquals(0xffe4e4e4, original.getRGB(0, 0));
      BufferedImage decoded = BrewingProgressTexture.sourceRgb(original);
      assertEquals(9, decoded.getWidth());
      assertEquals(28, decoded.getHeight());
      assertEquals(0xffc6c6c6, decoded.getRGB(0, 0));
      assertEquals(0xff8b8b8b, decoded.getRGB(6, 2));
      assertEquals(0xffffffff, decoded.getRGB(3, 1));
    }
  }

  @Test
  public void coloredResourcePackReplacementRetainsItsRgbAndAlpha() {
    BufferedImage replacement = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
    replacement.setRGB(0, 0, 0x64123456);
    replacement.setRGB(1, 0, 0x00abcdef);
    BufferedImage decoded = BrewingProgressTexture.sourceRgb(replacement);
    assertSame(replacement, decoded);
    assertEquals(0x64123456, decoded.getRGB(0, 0));
    assertEquals(0x00abcdef, decoded.getRGB(1, 0));
  }
}

package dev.legacyconsole.client.ui;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

/** Original Panorama/Panorama_Night FUI timelines and unmodified Orbis JPEGs. */
public final class Ps4Panorama {
  private Ps4Panorama() {}

  private static final class Image {
    String texture, sha256;
    int[] size;
  }

  private static final class Data {
    Map<String, Image> images;
    Map<String, float[]> frames;
  }

  private static final Data DATA;
  private static final long START = System.nanoTime();

  static {
    try (InputStreamReader r =
        new InputStreamReader(
            Ps4Panorama.class.getResourceAsStream("/assets/legacyconsole/ps4_panorama.json"),
            StandardCharsets.UTF_8)) {
      DATA = new Gson().fromJson(r, Data.class);
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  public static float offset(double seconds, boolean night) {
    float[] frames = DATA.frames.get(night ? "night" : "day");
    int frame = (int) (Math.max(0, seconds) * 30 % frames.length);
    return frames[frame];
  }

  static java.util.Set<ResourceLocation> resourceLocations() {
    java.util.Set<ResourceLocation> locations=new java.util.HashSet<>();
    for(Image image:DATA.images.values())locations.add(new ResourceLocation("legacyconsole","textures/ps4/panorama/"+image.texture));
    return locations;
  }

  public static void render(int width, int height) {
    Minecraft mc = Minecraft.getMinecraft();
    boolean night =
        mc.world != null && night(mc.world.provider.getDimension(), mc.world.getWorldTime());
    render(width, height, (System.nanoTime() - START) / 1_000_000_000.0, night);
  }

  static boolean night(int dimension, long time) {
    return dimension == 0 && Math.floorMod(time, 24000L) > 14000L;
  }

  static void render(int width, int height, double seconds, boolean night) {
    float scale = Math.max(width / 1920f, height / 1080f), x = (width - 1920 * scale) / 2;
    Image image = DATA.images.get(night ? "night" : "day");
    GlStateManager.disableLighting();
    GlStateManager.disableDepth();
    GlStateManager.enableTexture2D();
    GlStateManager.disableBlend();
    GlStateManager.color(1, 1, 1, 1);
    Minecraft.getMinecraft()
        .getTextureManager()
        .bindTexture(
            new ResourceLocation("legacyconsole", "textures/ps4/panorama/" + image.texture));
    float shift = offset(seconds, night);
    for (int i = 0; i < 2; i++)
      ConsoleTheme.quad(
          x + (shift + i * 6150) * scale, 0, 6150 * scale, 1080 * scale, 0, 0, 1, 1, 1, 1);
    GlStateManager.enableBlend();
    GlStateManager.enableDepth();
  }
}

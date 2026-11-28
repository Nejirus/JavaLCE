package dev.legacyconsole.client.ui;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

/** UIScene_MainMenu.cpp's splash selection and customDrawSplash, with the original text file. */
final class LceSplash {
  private static final List<String> TEXT = load();
  private final String text = TEXT.get(index(Calendar.getInstance(), new Random(), TEXT.size()));

  private static List<String> load() {
    List<String> result = new ArrayList<>();
    try (BufferedReader reader =
        new BufferedReader(
            new InputStreamReader(
                LceSplash.class.getResourceAsStream("/assets/legacyconsole/texts/lce_splashes.txt"),
                StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        line = line.replace("\uFEFF", "").trim();
        if (!line.isEmpty()) result.add(line);
      }
    } catch (IOException error) {
      throw new IllegalStateException("Cannot read LCE splashes", error);
    }
    if (result.size() <= 5) throw new IllegalStateException("Incomplete LCE splashes");
    return result;
  }

  static int index(Calendar date, Random random, int count) {
    int month = date.get(Calendar.MONTH) + 1, day = date.get(Calendar.DAY_OF_MONTH);
    if (month == 11 && day == 9) return 0;
    if (month == 6 && day == 1) return 1;
    if (month == 12 && day == 24) return 2;
    if (month == 1 && day == 1) return 3;
    return 5 + random.nextInt(count - 5);
  }

  void draw(int width, int height) {
    net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
    GlStateManager.pushMatrix();
    GlStateManager.translate(width * 862f / 1280f, height * 176f / 720f, 0);
    GlStateManager.rotate(-17, 0, 0, 1);
    float pulse =
        1.8f
            - Math.abs(
                (float) Math.sin((System.currentTimeMillis() % 1000) / 1000f * Math.PI * 2) * .1f);
    float scale = pulse * 100 / (font.getStringWidth(text) + 32);
    GlStateManager.scale(scale, scale, scale);
    font.drawStringWithShadow(text, -font.getStringWidth(text) / 2, -8, 0xffff00);
    GlStateManager.popMatrix();
    GlStateManager.color(1, 1, 1, 1);
  }
}

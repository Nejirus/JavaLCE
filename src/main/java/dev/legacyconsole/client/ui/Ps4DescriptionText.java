package dev.legacyconsole.client.ui;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;

/** Inline PS4 description icons, using the original 1.17 port's nine-unit bitmap font metrics. */
final class Ps4DescriptionText {
  private static final char SHANK = '\ue000', ARMOR = '\ue001';
  private static final String[] ICONS = {"icon_shank", "icon_armor"};
  private static final int[] ADVANCES = new int[2];

  static {
    try {
      for (int i = 0; i < 2; i++) {
        BufferedImage image =
            ImageIO.read(
                Ps4DescriptionText.class.getResourceAsStream(
                    "/assets/legacyconsole/textures/ps4/workstations/" + ICONS[i] + ".png"));
        int last = -1;
        for (int x = 0; x < image.getWidth(); x++)
          for (int y = 0; y < image.getHeight(); y++)
            if ((image.getRGB(x, y) >>> 24) != 0) last = Math.max(last, x);
        ADVANCES[i] = Math.round((last + 1) * 9f / image.getHeight()) + 1;
      }
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  static String expand(String text) {
    return text.replace("\r", "")
        .replace("\t", "")
        .replace("{*ICON_SHANK_01*}", String.valueOf(SHANK))
        .replace("{*ICON_ARMOR_01*}", String.valueOf(ARMOR));
  }

  private static int advance(char c) {
    return c == SHANK
        ? ADVANCES[0]
        : c == ARMOR ? ADVANCES[1] : Minecraft.getMinecraft().fontRendererObj.getCharWidth(c);
  }

  static List<String> wrap(String source, int width) {
    String text = expand(source);
    List<String> lines = new ArrayList<>();
    int start = 0;
    while (start < text.length()) {
      int pixels = 0, end = start, space = -1;
      while (end < text.length()) {
        char c = text.charAt(end);
        if (c == '\n') break;
        if (c == ' ') space = end;
        int next = advance(c);
        if (pixels + next > width && end > start) break;
        pixels += next;
        end++;
      }
      if (end < text.length() && text.charAt(end) != '\n' && space > start) end = space;
      if (end == start && text.charAt(end) != '\n') end++;
      lines.add(text.substring(start, end));
      start = end;
      if (start < text.length() && (text.charAt(start) == '\n' || text.charAt(start) == ' '))
        start++;
    }
    return lines;
  }

  static void draw(String text, int x, int y, int color) {
    int start = 0, cursor = x;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c != SHANK && c != ARMOR) continue;
      String part = text.substring(start, i);
      ConsoleTheme.text(part, cursor, y, color);
      cursor += Minecraft.getMinecraft().fontRendererObj.getStringWidth(part);
      ConsoleTheme.spriteAt("ps4/workstations/" + ICONS[c == SHANK ? 0 : 1], cursor, y, 9, 9);
      cursor += advance(c);
      start = i + 1;
    }
    ConsoleTheme.text(text.substring(start), cursor, y, color);
  }

  private Ps4DescriptionText() {}
}

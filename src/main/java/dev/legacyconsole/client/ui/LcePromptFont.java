package dev.legacyconsole.client.ui;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** UIBitmapFont/CFontData metrics from the original Mojangles7 runtime atlas. */
public final class LcePromptFont {
  public static final LcePromptFont INSTANCE;
  static {
    try (InputStreamReader in = new InputStreamReader(
        LcePromptFont.class.getResourceAsStream("/assets/legacyconsole/prompt_font.json"),
        StandardCharsets.UTF_8)) {
      INSTANCE = new Gson().fromJson(in, LcePromptFont.class);
    } catch (Exception error) {
      throw new ExceptionInInitializerError(error);
    }
  }

  public String atlas;
  public int width, height, cellWidth, cellHeight, space;
  public Map<Integer, Glyph> glyphs;

  public static final class Glyph {
    public int x, y, advance;
    // Actual opaque pixels, including the original leading and vertical cell padding.
    public int[] ink;
  }

  public Glyph glyph(int codepoint) {
    if (codepoint == 0x2019) codepoint = '\''; // UIBitmapFont::GetCodepointGlyph.
    Glyph result = glyphs.get(codepoint);
    return result == null ? glyphs.get((int) '?') : result;
  }

  public int width(String text) {
    return text.codePoints().map(cp -> glyph(cp).advance).sum();
  }

  public float[] ink(String text) {
    float left = Float.POSITIVE_INFINITY, top = left;
    float right = Float.NEGATIVE_INFINITY, bottom = right;
    int pen = 0;
    for (int cp : text.codePoints().toArray()) {
      Glyph g = glyph(cp);
      if (g.ink != null) {
        left = Math.min(left, pen + g.ink[0]);
        right = Math.max(right, pen + g.ink[2]);
        top = Math.min(top, g.ink[1]);
        bottom = Math.max(bottom, g.ink[3]);
      }
      pen += g.advance;
    }
    // A paired bumper has an empty label; retain the normal capital line for layout.
    return left == Float.POSITIVE_INFINITY
        ? new float[] {0, 0, 4, 11} : new float[] {left, right, top, bottom};
  }

  public String fit(String text, int available) {
    int end = 0, used = 0;
    while (end < text.length()) {
      int cp = text.codePointAt(end), advance = glyph(cp).advance;
      if (used + advance > available) break;
      used += advance;
      end += Character.charCount(cp);
    }
    return text.substring(0, end);
  }
}

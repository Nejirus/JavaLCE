package dev.legacyconsole.client.ui;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.ToIntFunction;

/** Normal LCE tooltip display lists and the translated ToolTips.UpdateLayout algorithm. */
public final class LceGlyphLayout {
  private static final Map<String, Family> FAMILIES;
  private static final List<String> ORDER =
      Arrays.asList(
          "cross",
          "circle",
          "square",
          "triangle",
          "left_trigger",
          "right_trigger",
          "left_bumper",
          "right_bumper",
          "left_stick");

  static {
    try (InputStreamReader in =
        new InputStreamReader(
            LceGlyphLayout.class.getResourceAsStream("/assets/legacyconsole/glyphs.json"),
            StandardCharsets.UTF_8)) {
      FAMILIES =
          new Gson()
              .fromJson(
                  in, new com.google.gson.reflect.TypeToken<Map<String, Family>>() {}.getType());
    } catch (Exception error) {
      throw new ExceptionInInitializerError(error);
    }
  }

  private LceGlyphLayout() {}

  public static final class Layer {
    public String path;
    public float x, y, width, height;
  }

  public static final class Glyph {
    // Source getRect: left, right, top, bottom. Includes the authored transparent padding.
    public float[] bounds;
    public Layer[] layers;
  }

  public static final class Family {
    public float units, space, textY, textBottom, textInset, textGutter;
    public Map<String, Glyph> glyphs;

    public Glyph glyph(String name) {
      Glyph glyph = glyphs.get(name);
      if (glyph == null) throw new IllegalArgumentException("Unknown controller glyph: " + name);
      return glyph;
    }

    public float labelX(String name) {
      return (glyph(name).bounds[1] + textInset) / units;
    }

    public float labelY(String name, String label) {
      float[] symbol = glyph(name).bounds, ink = LcePromptFont.INSTANCE.ink(label);
      return (symbol[2] + symbol[3]) / (2 * units) - (ink[2] + ink[3]) / 2;
    }

    private float glyphCenterY(String name) {
      float[] b = glyph(name).bounds;
      return (b[2] + b[3]) / (2 * units);
    }

    public float labelWidth(String text, ToIntFunction<String> textWidth) {
      float result = textWidth.applyAsInt(text);
      float adjustment = space - textWidth.applyAsInt(" ");
      for (int i = 0; i < text.length(); i++) if (text.charAt(i) == ' ') result += adjustment;
      return result;
    }

    public float width(String name, String label, ToIntFunction<String> textWidth) {
      Glyph glyph = glyph(name);
      // FJ_ToolTip.UpdateText moves the label to getRect.x + width; SetLabel adds two spaces.
      return (glyph.bounds[1] - Math.min(0, glyph.bounds[0]) + textGutter) / units
          + labelWidth(label, textWidth)
          + 2 * space;
    }

    public float originY(int height) {
      // ToolTips.UpdateLayout always uses Button A, even when that action is hidden.
      return height
          - (float) Math.floor(height * units * .05f) / units
          - Math.max(glyph("cross").bounds[3], textBottom) / units;
    }
  }

  public static Family family(String folder, int displayHeight) {
    String name = folder + (displayHeight >= 1080 && !folder.equals("ps3") ? "_hd" : "");
    Family family = FAMILIES.get(name);
    if (family == null) throw new IllegalArgumentException("Unknown controller family: " + name);
    return family;
  }

  public static final class Prompt {
    public final String glyph, label;
    public final float x, y, textX, textY, nextX;

    Prompt(
        Family family,
        String glyph,
        String label,
        float x,
        float y,
        ToIntFunction<String> textWidth) {
      this.glyph = glyph;
      this.label = label;
      this.x = x;
      if (glyph.equals("right_stick_button"))
        y += family.glyphCenterY("cross") - family.glyphCenterY(glyph);
      this.y = y;
      textX = x + family.labelX(glyph);
      textY = y + family.labelY(glyph, label);
      nextX = x + family.width(glyph, label, textWidth);
    }
  }

  public static List<Prompt> footer(
      Family family, int width, int height, ToIntFunction<String> textWidth, String... actions) {
    if (actions.length % 2 != 0) throw new IllegalArgumentException("Unpaired footer action");
    List<String[]> ordered = new ArrayList<>();
    for (int i = 0; i < actions.length; i += 2)
      ordered.add(new String[] {actions[i], actions[i + 1]});
    // The source movie's action array fixes A/B/X/Y/LT/RT/LB/RB/LS order.
    ordered.sort(
        Comparator.comparingInt(
            a -> {
              int index = ORDER.indexOf(a[0]);
              return index < 0 ? ORDER.size() : index;
            }));
    float x = (float) Math.floor(width * family.units * .05f) / family.units;
    float y = family.originY(height);
    List<Prompt> result = new ArrayList<>();
    for (String[] action : ordered) {
      Prompt prompt = new Prompt(family, action[0], action[1], x, y, textWidth);
      result.add(prompt);
      x = prompt.nextX;
    }
    return result;
  }
}

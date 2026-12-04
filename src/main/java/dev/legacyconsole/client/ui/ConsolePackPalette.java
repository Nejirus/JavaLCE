package dev.legacyconsole.client.ui;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;

/** Native skin label colors follow the selected pack and reset when Default is restored. */
public final class ConsolePackPalette implements ResourceManagerReloadListener {
  private static Map<String, Long> colors = Collections.emptyMap();

  @Override
  public void onResourceManagerReload(ResourceManager resources) {
    colors = Collections.emptyMap();
    ConsoleTheme.invalidateSprites();
    try (InputStreamReader reader =
        new InputStreamReader(
            resources
                .getResource(new ResourceLocation("legacyconsole", "plastic_ui_style.json"))
                .getInputStream(),
            StandardCharsets.UTF_8)) {
      Map<String, Long> loaded =
          new Gson().fromJson(reader, new TypeToken<Map<String, Long>>() {}.getType());
      if (loaded != null) colors = loaded;
    } catch (IOException | com.google.gson.JsonParseException absent) {
      /* Default has no pack-specific label overrides. */
    }
  }

  static boolean active(){return !colors.isEmpty();}

  public static int color(String role, int fallback) {
    if (role != null && role.startsWith("v155:")) role = role.substring(5);
    Long value = colors.get(role);
    return value == null ? fallback : value.intValue();
  }

  /** The native pointer-panel HTML label differs from ordinary menu labels. */
  public static int loadingTipText() {
    return color("FJ_Html_Label", 0xffffffff);
  }

  /** Message-box body text uses the skin's normal dark-label role. */
  public static int confirmationText() {
    return color("FJ_LabelBlack", ConsoleTheme.DARK);
  }

  static int common(int value) {
    if (value == ConsoleTheme.DARK || value == 0xff333333) return color("FJ_LabelBlack", value);
    if (value == 0xffffffff) return color("FJ_Label", value);
    if (value == 0xffffff00) return color("FJ_Label_Selected", value);
    if (value == 0xffcccccc) return color("FJ_Label_Disabled", value);
    return value;
  }
}

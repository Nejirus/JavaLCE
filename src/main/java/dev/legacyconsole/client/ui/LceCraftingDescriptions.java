package dev.legacyconsole.client.ui;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Original setUseDescriptionId bindings and strings.resx text; unknown recipes stay blank. */
final class LceCraftingDescriptions {
  private static final Map<String, String> TEXT;
  static {
    try (InputStreamReader in = new InputStreamReader(
        LceCraftingDescriptions.class.getResourceAsStream("/assets/legacyconsole/crafting_descriptions.json"),
        StandardCharsets.UTF_8)) {
      TEXT = new Gson().fromJson(in, new TypeToken<Map<String, String>>() {}.getType());
    } catch (Exception error) { throw new ExceptionInInitializerError(error); }
  }

  static String get(int id, int metadata) {
    return TEXT.getOrDefault(id + ":" + metadata, TEXT.getOrDefault(Integer.toString(id), ""));
  }
}

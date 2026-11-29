package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.item.*;

/** Original PS4 native ID/use-description bindings, with the existing LCE fallback. */
final class Ps4Descriptions {
  private static final Map<Integer, String> BASE = new HashMap<>();
  private static final Map<String, String> VARIANTS = new HashMap<>();

  private static JsonElement read(String file) throws IOException {
    try (Reader in =
        new InputStreamReader(
            Ps4Descriptions.class.getResourceAsStream("/assets/legacyconsole/" + file),
            StandardCharsets.UTF_8)) {
      return new JsonParser().parse(in);
    }
  }

  static {
    try {
      for (JsonElement e : read("ps4_block_descriptions.json").getAsJsonArray()) {
        JsonObject row = e.getAsJsonObject();
        BASE.put(row.get("native_id").getAsInt(), row.get("text").getAsString());
      }
      for (JsonElement e :
          read("ps4_item_descriptions.json").getAsJsonObject().getAsJsonArray("items")) {
        JsonObject row = e.getAsJsonObject();
        if (row.has("text"))
          BASE.put(row.get("native_id").getAsInt(), row.get("text").getAsString());
      }
      for (JsonElement e : read("ps4_stone_descriptions.json").getAsJsonArray()) {
        JsonObject row = e.getAsJsonObject();
        VARIANTS.put(
            row.get("native_id").getAsInt() + ":" + row.get("aux").getAsInt(),
            row.get("text").getAsString());
      }
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  static String get(ItemStack item) {
    if (item.isEmpty()) return "";
    int id = Item.getIdFromItem(item.getItem());
    String text = VARIANTS.getOrDefault(id + ":" + item.getMetadata(), BASE.get(id));
    return text == null ? LceCraftingDescriptions.get(id, item.getMetadata()) : text;
  }

  private Ps4Descriptions() {}
}

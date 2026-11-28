package dev.legacyconsole.client.ui;

import com.google.gson.*;
import dev.legacyconsole.crafting.RecipeCatalog;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.item.*;

/** C++ Recipes registration order is intentionally not alphabetized in the console menu. */
final class LceRecipeOrder {
  private static final Map<String, Integer> EXACT = new HashMap<>();
  private static final Map<Integer, Integer> ITEM = new HashMap<>();
  private static final Map<String, Integer> EXTENDED = new HashMap<>();

  static {
    try (Reader reader = resource("crafting_lce_order.json")) {
      int i = 0;
      for (JsonElement e :
          new JsonParser().parse(reader).getAsJsonObject().getAsJsonArray("order")) {
        JsonObject o = e.getAsJsonObject();
        int id = o.get("id").getAsInt();
        EXACT.putIfAbsent(id + ":" + o.get("meta").getAsInt(), i);
        ITEM.putIfAbsent(id, i++);
      }
    } catch (IOException e) {
      throw new ExceptionInInitializerError(e);
    }
    try (Reader reader = resource("crafting_legacy4j.json")) {
      JsonObject listing = new JsonParser().parse(reader).getAsJsonObject();
      int[] rank = {0};
      for (Map.Entry<String, JsonElement> e : listing.entrySet()) walk(e.getValue(), rank);
    } catch (IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private static Reader resource(String name) throws IOException {
    InputStream stream = LceRecipeOrder.class.getResourceAsStream("/assets/legacyconsole/" + name);
    if (stream == null) throw new FileNotFoundException(name);
    return new InputStreamReader(stream, StandardCharsets.UTF_8);
  }

  private static void walk(JsonElement e, int[] rank) {
    if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
      ItemStack s = ConsoleItemNames.resolve(e);
      if (!s.isEmpty())
        EXTENDED.putIfAbsent(Item.getIdFromItem(s.getItem()) + ":" + s.getMetadata(), rank[0]++);
    } else if (e.isJsonArray()) for (JsonElement value : e.getAsJsonArray()) walk(value, rank);
    else if (e.isJsonObject())
      for (Map.Entry<String, JsonElement> value : e.getAsJsonObject().entrySet())
        if (!value.getKey().equals("icon") && !value.getKey().equals("displayName"))
          walk(value.getValue(), rank);
  }

  static int rank(RecipeCatalog.Entry e) {
    int id = Item.getIdFromItem(e.output.getItem());
    String key = id + ":" + e.output.getMetadata();
    return EXACT.containsKey(key)
        ? EXACT.get(key) * 100
        : ITEM.containsKey(id)
            ? ITEM.get(id) * 100 + e.output.getMetadata()
            : 100000 + EXTENDED.getOrDefault(key, 10000);
  }
}

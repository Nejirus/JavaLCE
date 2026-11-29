package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.util.*;
import net.minecraft.item.*;

/** Original 1.55 TabSpec group arrays and ItemBuilder registration order. */
final class Ps4CreativeOrder {
  private Ps4CreativeOrder() {}

  static void apply(List<ConsoleCreativeCatalog.Tab> tabs) {
    List<List<ItemStack>> fallback = new ArrayList<>();
    for (ConsoleCreativeCatalog.Tab tab : tabs) {
      fallback.add(new ArrayList<>(tab.items));
      tab.items.clear();
    }
    Set<String> ordered = new HashSet<>();
    JsonObject data = Ps4CatalogData.DATA;
    for (int index = 0; index < tabs.size(); index++)
      for (JsonElement group : data.getAsJsonArray("creative_tabs").get(index).getAsJsonArray())
        for (JsonElement element : data.getAsJsonArray("creative")) {
          JsonObject row = element.getAsJsonObject();
          if (row.get("group").getAsInt() != group.getAsInt()) continue;
          Item item = Item.getByNameOrId("minecraft:" + row.get("name").getAsString());
          if (item == null)
            continue; // Console-only blocks and later colored beds have no 1.11 item.
          List<ItemStack> candidates = new ArrayList<>();
          for (List<ItemStack> list : fallback)
            for (ItemStack stack : list) if (stack.getItem() == item) candidates.add(stack);
          String mode = row.get("mode").getAsString();
          boolean exact = mode.equals("exact"), variants = mode.equals("variants");
          int metadata = exact ? row.get("aux").getAsInt() : 0;
          boolean validMetadata = candidates.stream().anyMatch(s -> s.getMetadata() == metadata);
          // Direction bits used by console block rendering do not create additional Java items.
          if (exact && !validMetadata && item instanceof ItemBlock) exact = false;
          for (ItemStack stack : candidates) {
            if (exact && stack.getMetadata() != metadata) continue;
            if (ordered.add(key(stack))) tabs.get(index).items.add(stack.copy());
            if (!variants && !exact) break;
          }
        }
    // Java-only entries and generated NBT variants retain their existing native Java ordering.
    for (int i = 0; i < tabs.size(); i++)
      for (ItemStack stack : fallback.get(i))
        if (ordered.add(key(stack))) tabs.get(i).items.add(stack);
  }

  private static String key(ItemStack stack) {
    return stack.serializeNBT().toString();
  }
}

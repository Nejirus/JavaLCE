package dev.legacyconsole.client.ui;

import com.google.gson.*;
import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.*;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.potion.*;
import net.minecraft.util.*;

/** Eight LCE tabs, ordered by Legacy4J's extended catalog after flattening-name conversion. */
public final class ConsoleCreativeCatalog {
  public static final class Tab {
    public final String title, icon;
    public final List<ItemStack> items = new ArrayList<>();

    Tab(String title, String icon) {
      this.title = title;
      this.icon = icon;
    }
  }

  private ConsoleCreativeCatalog() {}

  public static List<Tab> build() {
    List<Tab> tabs = new ArrayList<>();
    Set<String> present = new HashSet<>();
    try (Reader reader =
        new InputStreamReader(
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(new ResourceLocation(LegacyConsole.ID, "creative_lce.json"))
                .getInputStream(),
            StandardCharsets.UTF_8)) {
      for (JsonElement element :
          new JsonParser().parse(reader).getAsJsonObject().getAsJsonArray("tabs")) {
        JsonObject data = element.getAsJsonObject();
        Tab tab = new Tab(data.get("title").getAsString(), data.get("icon").getAsString());
        Set<String> inTab = new HashSet<>();
        for (JsonElement value : data.getAsJsonArray("items")) {
          JsonObject e = value.getAsJsonObject();
          if (e.has("enchantments")) {
            for (Enchantment enchantment : Enchantment.REGISTRY)
              if (enchantment.type != null)
                add(
                    tab,
                    Items.ENCHANTED_BOOK.getEnchantedItemStack(
                        new EnchantmentData(enchantment, enchantment.getMaxLevel())),
                    inTab,
                    present);
          } else add(tab, item(e), inTab, present);
        }
        tabs.add(tab);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Cannot load LCE creative catalog", e);
    }
    for (CreativeTabs original : CreativeTabs.CREATIVE_TAB_ARRAY) {
      if (original == null || original == CreativeTabs.SEARCH || original == CreativeTabs.INVENTORY)
        continue;
      int target =
          original == CreativeTabs.BUILDING_BLOCKS
              ? 0
              : original == CreativeTabs.DECORATIONS
                  ? 1
                  : original == CreativeTabs.REDSTONE || original == CreativeTabs.TRANSPORTATION
                      ? 2
                      : original == CreativeTabs.MATERIALS
                          ? 3
                          : original == CreativeTabs.FOOD
                              ? 4
                              : original == CreativeTabs.TOOLS || original == CreativeTabs.COMBAT
                                  ? 5
                                  : original == CreativeTabs.BREWING ? 6 : 7;
      NonNullList<ItemStack> extra = NonNullList.create();
      original.displayAllRelevantItems(extra);
      for (ItemStack stack : extra)
        if (!stack.isEmpty() && present.add(key(stack))) tabs.get(target).items.add(stack.copy());
    }
    // Use the reference's complete extended array. Newer blocks occupy their
    // actual material/wood/color positions rather than a second list at the end.
    Set<String> ordered = new HashSet<>();
    List<List<ItemStack>> fallbacks = new ArrayList<>();
    try (Reader reader =
        new InputStreamReader(
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(new ResourceLocation(LegacyConsole.ID, "creative_legacy4j.json"))
                .getInputStream(),
            StandardCharsets.UTF_8)) {
      int index = 0;
      for (Map.Entry<String, JsonElement> group :
          new JsonParser().parse(reader).getAsJsonObject().entrySet()) {
        Tab target = tabs.get(index++);
        fallbacks.add(new ArrayList<>(target.items));
        target.items.clear();
        Set<String> inTab = new HashSet<>();
        for (JsonElement element : group.getValue().getAsJsonObject().getAsJsonArray("listing"))
          add(target, ConsoleItemNames.resolve(element), inTab, ordered);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Cannot load Legacy4J extended catalog", e);
    }
    // Finish all reference tabs before adding Java-only entries. Otherwise an
    // early fallback duplicates items explicitly assigned to a later tab (hay,
    // bone blocks and end crystals), instead of respecting the reference category.
    for (int i = 0; i < fallbacks.size(); i++) {
      Set<String> inTab = new HashSet<>();
      for (ItemStack stack : fallbacks.get(i))
        if (!ordered.contains(key(stack))) add(tabs.get(i), stack, inTab, ordered);
    }
    // The user groups flight equipment with tools/weapons/armour. Legacy4J's
    // newer array places elytra in transport; keep this requested exception explicit.
    for (Tab t : tabs) t.items.removeIf(s -> s.getItem() == Items.ELYTRA);
    Tab equipment = tabs.get(5);
    int armourEnd = 0;
    for (int i = 0; i < equipment.items.size(); i++)
      if (equipment.items.get(i).getItem() instanceof ItemArmor) armourEnd = i + 1;
    equipment.items.add(armourEnd, new ItemStack(Items.ELYTRA));
    // Old console-only double-slab IDs can exist as Java items without a model.
    // Validate actual registered models instead of exposing missing-texture entries.
    net.minecraft.client.renderer.ItemModelMesher mesher =
        Minecraft.getMinecraft().getRenderItem().getItemModelMesher();
    for (Tab t : tabs)
      t.items.removeIf(s -> mesher.getItemModel(s) == mesher.getModelManager().getMissingModel());
    return tabs;
  }

  private static String key(ItemStack stack) {
    return stack.serializeNBT().toString();
  }

  private static void add(Tab tab, ItemStack stack, Set<String> local, Set<String> all) {
    if (!stack.isEmpty() && local.add(key(stack))) {
      tab.items.add(stack);
      all.add(key(stack));
    }
  }

  private static ItemStack item(JsonObject e) {
    if (e.has("potion")) {
      String base = e.get("potion").getAsString(), name = base;
      if (e.get("strong").getAsBoolean()
          && PotionType.REGISTRY.containsKey(new ResourceLocation("strong_" + base)))
        name = "strong_" + base;
      else if (e.get("long").getAsBoolean()
          && PotionType.REGISTRY.containsKey(new ResourceLocation("long_" + base)))
        name = "long_" + base;
      return PotionUtils.addPotionToItemStack(
          new ItemStack(e.get("splash").getAsBoolean() ? Items.SPLASH_POTION : Items.POTIONITEM),
          PotionType.REGISTRY.getObject(new ResourceLocation(name)));
    }
    Item item = Item.getItemById(e.get("id").getAsInt());
    if (item == null || item == Items.AIR) return ItemStack.EMPTY;
    ItemStack stack = new ItemStack(item, 1, e.has("meta") ? e.get("meta").getAsInt() : 0);
    if (e.has("egg")) {
      Class<? extends net.minecraft.entity.Entity> type =
          EntityList.getClassFromID(e.get("egg").getAsInt());
      if (type == null) return ItemStack.EMPTY;
      ItemMonsterPlacer.applyEntityIdToItemStack(stack, EntityList.getKey(type));
    }
    return stack;
  }
}

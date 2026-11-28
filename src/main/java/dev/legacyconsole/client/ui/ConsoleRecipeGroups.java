package dev.legacyconsole.client.ui;

import dev.legacyconsole.crafting.RecipeCatalog;
import java.util.*;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.*;

/** The seven console tabs and recipe families, adapted to the pre-flattening item IDs. */
final class ConsoleRecipeGroups {
  static final String[] NAMES = {
    "Structures", "Tools & Weapons", "Food", "Armour", "Mechanisms", "Transport", "Decoration"
  };
  static final String[] ICONS = {
    "structures", "tools", "food", "armour", "mechanisms", "transport", "decoration"
  };

  static final class Group {
    final int id;
    final List<RecipeCatalog.Entry> recipes = new ArrayList<>();

    Group(int id) {
      this.id = id;
    }
  }

  static int family(RecipeCatalog.Entry e) {
    Item item = e.output.getItem();
    String n = item.getRegistryName().getResourcePath();
    if (n.contains("rail")) return 500;
    if (n.contains("minecart")) return 501;
    if (item instanceof ItemBoat) return 502;
    if (item instanceof ItemArmor) {
      if (n.endsWith("helmet")) return 300;
      if (n.endsWith("chestplate")) return 301;
      if (n.endsWith("leggings")) return 302;
      return 303;
    }
    if (n.contains("horse_armor")) return 304;
    if (n.contains("pickaxe")) return 100;
    if (n.endsWith("shovel")) return 101;
    if (n.endsWith("_axe")) return 102;
    if (n.endsWith("_hoe")) return 103;
    if (n.equals("flint_and_steel") || n.equals("shears")) return 104;
    if (n.contains("fishing_rod") || n.contains("carrot_on_a_stick")) return 105;
    if (n.equals("bow") || n.contains("arrow")) return 106;
    if (item instanceof ItemSword) return 107;
    if (n.equals("shield")) return 108;
    if (n.equals("bucket") || n.equals("bowl") || n.equals("glass_bottle")) return 109;
    if (n.equals("torch") || n.equals("glowstone")) return 110;
    if (n.equals("map") || n.equals("compass") || n.equals("clock")) return 111;
    if (n.equals("golden_apple") || n.equals("golden_carrot") || n.equals("speckled_melon"))
      return 200;
    if (n.contains("stew") || n.contains("soup")) return 201;
    if (n.equals("cookie")) return 202;
    if (n.equals("melon_block")) return 203;
    if (n.endsWith("seeds")) return 204;
    if (n.equals("pumpkin_pie")) return 205;
    if (n.equals("fermented_spider_eye")) return 206;
    if (n.equals("blaze_powder")) return 207;
    if (n.equals("magma_cream")) return 208;
    if (n.equals("cake")) return 209;
    if (n.equals("sugar")) return 210;
    if (item instanceof ItemFood) return 211;
    if (n.equals("redstone_lamp") || n.equals("noteblock")) return 400;
    if (n.equals("beacon")) return 401;
    if (n.equals("lever") || n.equals("tripwire_hook")) return 402;
    if (n.equals("redstone_torch")) return 403;
    if (n.equals("repeater") || n.equals("comparator")) return 404;
    if (n.equals("daylight_detector")) return 405;
    if (n.equals("end_crystal")) return 406;
    if (n.equals("hopper") || n.equals("dropper") || n.equals("dispenser")) return 407;
    if (n.contains("button")) return 408;
    if (n.contains("pressure_plate")) return 409;
    if (n.equals("observer")) return 410;
    if (n.contains("piston")) return 411;
    if (n.equals("planks") || n.equals("log") || n.equals("log2")) return 0;
    if (n.equals("stick") || n.equals("ladder")) return 1;
    if (n.equals("stone")
        || n.equals("stonebrick")
        || n.equals("quartz_block")
        || n.equals("red_nether_brick")) return 2;
    if (n.contains("sandstone")
        || n.equals("prismarine")
        || n.equals("brick_block")
        || n.equals("clay")
        || n.equals("snow")
        || n.equals("snow_layer")
        || n.equals("bone_block")
        || n.equals("nether_brick")) return 3;
    if (n.equals("crafting_table")
        || n.equals("furnace")
        || n.equals("enchanting_table")
        || n.equals("anvil")
        || n.equals("brewing_stand")) return 4;
    if (n.contains("chest") || n.contains("shulker_box")) return 5;
    if (n.equals("bed")) return 6;
    if (n.contains("fence_gate")) return 8;
    if (n.contains("fence") || n.equals("cobblestone_wall") || n.equals("iron_bars")) return 7;
    if (n.contains("door")) return 9;
    if (n.contains("stairs")) return 10;
    if (n.contains("slab")) return 11;
    if (n.contains("glass")) return 600;
    if (n.endsWith("_block") || n.equals("hay_block") || n.equals("slime")) return 601;
    if (n.contains("hardened_clay")) return 602;
    if (n.equals("wool")) return 604;
    if (n.equals("dye")) return 605;
    if (n.equals("carpet")) return 606;
    if (n.equals("banner")) return 607;
    if (n.equals("painting")
        || n.equals("item_frame")
        || n.equals("flower_pot")
        || n.equals("armor_stand")) return 609;
    if (n.equals("sign") || n.equals("jukebox")) return 610;
    if (n.contains("book") || n.equals("paper")) return 611;
    if (n.equals("gold_ingot")
        || n.equals("iron_ingot")
        || n.endsWith("nugget")
        || n.equals("diamond")
        || n.equals("emerald")
        || n.equals("coal")
        || n.equals("redstone")) return 612;
    return item.getCreativeTab() == CreativeTabs.REDSTONE ? 412 : 613;
  }

  static List<Group> build(Collection<RecipeCatalog.Entry> entries, int tab) {
    SortedMap<Integer, Group> groups = new TreeMap<>();
    for (RecipeCatalog.Entry e : entries) {
      int id = family(e);
      if (id / 100 != tab) continue;
      groups.computeIfAbsent(id, Group::new).recipes.add(e);
    }
    for (Group group : groups.values())
      group.recipes.sort(
          Comparator.comparingInt(LceRecipeOrder::rank)
              .thenComparingInt(e -> e.output.getMetadata())
              .thenComparingLong(e -> e.key));
    return new ArrayList<>(groups.values());
  }

  private static int material(String n) {
    return n.startsWith("wooden")
        ? 0
        : n.startsWith("stone_")
            ? 1
            : n.startsWith("iron_")
                ? 2
                : n.startsWith("golden_") ? 3 : n.startsWith("diamond_") ? 4 : 0;
  }
}

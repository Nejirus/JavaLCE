package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.util.*;
import net.minecraft.enchantment.*;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.potion.*;
import net.minecraft.util.ResourceLocation;

/** Translate the reference's flattened names to the 1.11.2 item/metadata representation. */
final class ConsoleItemNames {
  private static final Map<String, String> ALIASES = new HashMap<>();
  private static final Map<String, Integer> META = new HashMap<>();

  static {
    alias("grass_block", "grass");
    alias("dirt_path", "grass_path");
    alias("bricks", "brick_block");
    alias("nether_bricks", "nether_brick");
    alias("red_nether_bricks", "red_nether_brick");
    alias("end_stone_bricks", "end_bricks");
    alias("snow_block", "snow");
    alias("snow", "snow_layer");
    alias("cobweb", "web");
    alias("lily_pad", "waterlily");
    alias("terracotta", "hardened_clay");
    alias("magma_block", "magma");
    alias("slime_block", "slime");
    alias("jack_o_lantern", "lit_pumpkin");
    alias("spawner", "mob_spawner");
    alias("melon", "melon_block");
    alias("melon_slice", "melon");
    alias("glistering_melon_slice", "speckled_melon");
    alias("sugar_cane", "reeds");
    alias("firework_rocket", "fireworks");
    alias("firework_star", "firework_charge");
    alias("totem_of_undying", "totem");
    alias("experience_bottle", "experience_bottle");
    alias("nether_quartz_ore", "quartz_ore");
    alias("nether_brick", "netherbrick");
    alias("nether_wart", "nether_wart");
    alias("oak_sign", "sign");
    alias("oak_door", "wooden_door");
    alias("oak_trapdoor", "trapdoor");
    alias("oak_fence", "fence");
    alias("oak_fence_gate", "fence_gate");
    alias("oak_stairs", "oak_stairs");
    alias("cobblestone_stairs", "stone_stairs");
    alias("stone_brick_stairs", "stone_brick_stairs");
    alias("redstone_torch", "redstone_torch");
    alias("note_block", "noteblock");
    alias("oak_button", "wooden_button");
    alias("oak_pressure_plate", "wooden_pressure_plate");
    alias("creeper_head", "skull", 4);
    alias("player_head", "skull", 3);
    alias("skeleton_skull", "skull", 0);
    alias("wither_skeleton_skull", "skull", 1);
    alias("zombie_head", "skull", 2);
    alias("dragon_head", "skull", 5);
    alias("charcoal", "coal", 1);
    alias("enchanted_golden_apple", "golden_apple", 1);
    alias("cod", "fish", 0);
    alias("salmon", "fish", 1);
    alias("tropical_fish", "fish", 2);
    alias("pufferfish", "fish", 3);
    alias("cooked_cod", "cooked_fish", 0);
    alias("cooked_salmon", "cooked_fish", 1);
    alias("coarse_dirt", "dirt", 1);
    alias("podzol", "dirt", 2);
    alias("red_sand", "sand", 1);
    alias("wet_sponge", "sponge", 1);
    alias("granite", "stone", 1);
    alias("polished_granite", "stone", 2);
    alias("diorite", "stone", 3);
    alias("polished_diorite", "stone", 4);
    alias("andesite", "stone", 5);
    alias("polished_andesite", "stone", 6);
    alias("chiseled_sandstone", "sandstone", 1);
    alias("smooth_sandstone", "sandstone", 2);
    alias("cut_sandstone", "sandstone", 2);
    alias("chiseled_red_sandstone", "red_sandstone", 1);
    alias("smooth_red_sandstone", "red_sandstone", 2);
    alias("cut_red_sandstone", "red_sandstone", 2);
    alias("stone_bricks", "stonebrick", 0);
    alias("mossy_stone_bricks", "stonebrick", 1);
    alias("cracked_stone_bricks", "stonebrick", 2);
    alias("chiseled_stone_bricks", "stonebrick", 3);
    alias("chiseled_quartz_block", "quartz_block", 1);
    alias("quartz_pillar", "quartz_block", 2);
    alias("prismarine_bricks", "prismarine", 1);
    alias("dark_prismarine", "prismarine", 2);
    alias("mossy_cobblestone_wall", "cobblestone_wall", 1);
    alias("chipped_anvil", "anvil", 1);
    alias("damaged_anvil", "anvil", 2);
    String[] woods = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
    for (int i = 0; i < woods.length; i++) {
      alias(woods[i] + "_planks", "planks", i);
      alias(woods[i] + "_sapling", "sapling", i);
      alias(woods[i] + "_slab", "wooden_slab", i);
      alias(woods[i] + "_log", i < 4 ? "log" : "log2", i % 4);
      // All-bark log blocks have no registered inventory model in Java 1.11.
      // Resolve to its supported log; catalog deduplication removes the alias.
      alias(woods[i] + "_wood", i < 4 ? "log" : "log2", i % 4);
      alias(woods[i] + "_leaves", i < 4 ? "leaves" : "leaves2", i % 4);
    }
    alias("oak_boat", "boat");
    String[] slabs = {
      "smooth_stone",
      "sandstone",
      "petrified_oak",
      "cobblestone",
      "brick",
      "stone_brick",
      "nether_brick",
      "quartz"
    };
    for (int i = 0; i < slabs.length; i++) alias(slabs[i] + "_slab", "stone_slab", i);
    alias("red_sandstone_slab", "stone_slab2", 0);
    String[] flowers = {
      "poppy",
      "blue_orchid",
      "allium",
      "azure_bluet",
      "red_tulip",
      "orange_tulip",
      "white_tulip",
      "pink_tulip",
      "oxeye_daisy"
    };
    for (int i = 0; i < flowers.length; i++) alias(flowers[i], "red_flower", i);
    alias("dandelion", "yellow_flower");
    String[] tall = {"sunflower", "lilac", "tall_grass", "large_fern", "rose_bush", "peony"};
    for (int i = 0; i < tall.length; i++) alias(tall[i], "double_plant", i);
    alias("grass", "tallgrass", 1);
    alias("short_grass", "tallgrass", 1);
    alias("fern", "tallgrass", 2);
    String[] colors = {
      "white",
      "orange",
      "magenta",
      "light_blue",
      "yellow",
      "lime",
      "pink",
      "gray",
      "light_gray",
      "cyan",
      "purple",
      "blue",
      "brown",
      "green",
      "red",
      "black"
    };
    for (int i = 0; i < colors.length; i++) {
      for (String kind :
          new String[] {"wool", "carpet", "stained_glass", "stained_glass_pane", "terracotta"})
        alias(
            colors[i] + "_" + kind, kind.equals("terracotta") ? "stained_hardened_clay" : kind, i);
      alias(colors[i] + "_banner", "banner", 15 - i);
      alias(colors[i] + "_dye", "dye", 15 - i);
      if (colors[i].equals("light_gray")) alias("light_gray_shulker_box", "silver_shulker_box");
    }
    alias("ink_sac", "dye", 0);
    alias("lapis_lazuli", "dye", 4);
    alias("cocoa_beans", "dye", 3);
    alias("bone_meal", "dye", 15);
    alias("red_bed", "bed");
    for (String disc :
        new String[] {
          "13", "cat", "blocks", "chirp", "far", "mall", "mellohi", "stal", "strad", "ward", "11",
          "wait"
        }) alias("music_disc_" + disc, "record_" + disc);
  }

  private static void alias(String modern, String old) {
    alias(modern, old, 0);
  }

  private static void alias(String modern, String old, int meta) {
    ALIASES.put(modern, old);
    META.put(modern, meta);
  }

  static ItemStack resolve(JsonElement value) {
    JsonObject object = value.isJsonObject() ? value.getAsJsonObject() : null;
    String name =
        (object == null ? value.getAsString() : object.get("item").getAsString())
            .replace("minecraft:", "");
    if (name.endsWith("_spawn_egg")) {
      String entity = name.substring(0, name.length() - 10);
      if (entity.equals("zombified_piglin")) entity = "zombie_pigman";
      ResourceLocation id = new ResourceLocation(entity);
      if (!EntityList.ENTITY_EGGS.containsKey(id)) return ItemStack.EMPTY;
      ItemStack stack = new ItemStack(Items.SPAWN_EGG);
      ItemMonsterPlacer.applyEntityIdToItemStack(stack, id);
      return stack;
    }
    if (object != null && object.has("nbt") && name.equals("enchanted_book")) {
      String tag = object.get("nbt").getAsString();
      java.util.regex.Matcher m =
          java.util.regex.Pattern.compile("minecraft:([a-z_]+)").matcher(tag);
      if (!m.find()) return ItemStack.EMPTY;
      Enchantment e = Enchantment.REGISTRY.getObject(new ResourceLocation(m.group(1)));
      return e == null
          ? ItemStack.EMPTY
          : Items.ENCHANTED_BOOK.getEnchantedItemStack(new EnchantmentData(e, e.getMaxLevel()));
    }
    Item item = Item.REGISTRY.getObject(new ResourceLocation(ALIASES.getOrDefault(name, name)));
    if (item == null || item == Items.AIR) return ItemStack.EMPTY;
    ItemStack result = new ItemStack(item, 1, META.getOrDefault(name, 0));
    if (object != null && object.has("nbt")) {
      String tag = object.get("nbt").getAsString();
      // The ominous banner was introduced after this target game's version.
      if (tag.contains("block.minecraft.ominous_banner")) return ItemStack.EMPTY;
      // 1.11's native parser uses [1,2,3] for int arrays, before typed SNBT [I;1,2,3].
      // Preserve the reference firework colors, shapes, flight, trail and flicker NBT.
      tag = tag.replaceAll("\\[I;\\s*", "[");
      try {
        result.setTagCompound(JsonToNBT.getTagFromJson(tag));
      } catch (NBTException e) {
        return ItemStack.EMPTY;
      }
    }
    return result;
  }
}

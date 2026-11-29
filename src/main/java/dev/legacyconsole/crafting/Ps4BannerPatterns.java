package dev.legacyconsole.crafting;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.nbt.*;

/** BannerPattern::StaticCtor at PS4 0x46fd0: original rows, groups and alternatives. */
public final class Ps4BannerPatterns {
  private Ps4BannerPatterns() {}

  public static final class Layer {
    private final String recipe;
    private final int color;

    public Layer(String recipe, int color) {
      this.recipe = recipe;
      this.color = color;
    }

    public String recipe() {
      return recipe;
    }

    public int color() {
      return color;
    }

    public ItemStack material() {
      return color < 0 || color > 15 ? ItemStack.EMPTY : Ps4Dyes.dye(color);
    }

    @Override
    public int hashCode() {
      return recipe.hashCode() * 31 + color;
    }
  }

  public static final class Pattern {
    public String hash, source_hash, special;
    public int group, ps4_id, ps4_ordinal;
    public String[] shape;
    public boolean reusable, loom;

    public ItemStack material() {
      if (special == null) return ItemStack.EMPTY;
      if (special.equals("bricks")) return new ItemStack(net.minecraft.init.Blocks.BRICK_BLOCK);
      if (special.equals("vine")) return new ItemStack(net.minecraft.init.Blocks.VINE);
      if (special.equals("creeper_head")) return new ItemStack(Items.SKULL, 1, 4);
      if (special.equals("wither_skeleton_skull")) return new ItemStack(Items.SKULL, 1, 1);
      if (special.equals("enchanted_golden_apple")) return new ItemStack(Items.GOLDEN_APPLE, 1, 1);
      if (special.equals("oxeye_daisy"))
        return new ItemStack(net.minecraft.init.Blocks.RED_FLOWER, 1, 8);
      return ItemStack.EMPTY;
    }

    public boolean supported() {
      return !reusable && !loom && (special == null || !material().isEmpty());
    }

    public boolean fits(boolean table) {
      return !loom && !reusable && supported() && (table || special != null);
    }

    public boolean fits(boolean table, boolean atLoom) {
      return atLoom ? (loom || reusable) && supported() : fits(table);
    }

    public int dyes() {
      if (loom || special != null) return 1;
      return Arrays.stream(shape)
          .mapToInt(s -> (int) s.chars().filter(c -> c == '#').count())
          .sum();
    }

    public List<ItemStack> grid(ItemStack banner, int color, boolean table) {
      return grid(banner, Ps4Dyes.dye(color), table);
    }

    public List<ItemStack> grid(ItemStack banner, ItemStack dye, boolean table) {
      return grid(banner, dye, table, false);
    }

    public List<ItemStack> grid(ItemStack banner, ItemStack dye, boolean table, boolean loom) {
      int size = table ? 3 : 2;
      List<ItemStack> cells = new ArrayList<>(Collections.nCopies(size * size, ItemStack.EMPTY));
      if (!fits(table, loom)) return cells;
      if (this.loom || special != null) {
        cells.set(0, unit(banner));
        cells.set(1, dye);
        if (special != null) cells.set(size, material());
      } else {
        for (int y = 0; y < 3; y++)
          for (int x = 0; x < 3; x++) {
            char cell = shape[y].charAt(x);
            if (cell == '#') cells.set(y * 3 + x, dye.copy());
            else if (cell == '*') cells.set(y * 3 + x, unit(banner));
          }
      }
      return cells;
    }
  }

  private static final List<Pattern> ALL;

  static {
    try (InputStreamReader in =
        new InputStreamReader(
            Ps4BannerPatterns.class.getResourceAsStream(
                "/assets/legacyconsole/ps4_banner_patterns.json"),
            StandardCharsets.UTF_8)) {
      List<Pattern> patterns =
          new ArrayList<>(Arrays.asList(new Gson().fromJson(in, Pattern[].class)));
      ALL = Collections.unmodifiableList(patterns);

    } catch (Exception error) {
      throw new ExceptionInInitializerError(error);
    }
  }

  public static List<Pattern> all() {
    return ALL;
  }

  public static Pattern get(String recipe) {
    return ALL.stream()
        .filter(p -> p.source_hash.equals(recipe) && p.supported())
        .findFirst()
        .orElse(null);
  }

  public static List<Pattern> group(int group, boolean table) {
    return ALL.stream()
        .filter(p -> p.group == group && p.supported() && p.fits(table))
        .collect(Collectors.toList());
  }

  public static List<Pattern> group(int group, boolean table, boolean loom) {
    return ALL.stream()
        .filter(p -> p.group == group && p.fits(table, loom))
        .collect(Collectors.toList());
  }

  public static int count(ItemStack banner) {
    return banner.hasTagCompound()
        ? banner
            .getTagCompound()
            .getCompoundTag("BlockEntityTag")
            .getTagList("Patterns", 10)
            .tagCount()
        : 0;
  }

  public static ItemStack unit(ItemStack item) {
    ItemStack result = item.copy();
    if (!result.isEmpty()) result.setCount(1);
    return result;
  }

  public static ItemStack apply(ItemStack banner, Pattern pattern, int color) {
    if (banner.getItem() != Items.BANNER
        || pattern == null
        || color < 0
        || color > 15
        || count(banner) >= 6) return ItemStack.EMPTY;
    ItemStack output = unit(banner);
    NBTTagCompound block = output.getOrCreateSubCompound("BlockEntityTag");
    NBTTagList list = block.getTagList("Patterns", 10).copy();
    NBTTagCompound layer = new NBTTagCompound();
    layer.setString("Pattern", pattern.hash);
    layer.setInteger("Color", EnumDyeColor.byMetadata(color).getDyeDamage());
    list.appendTag(layer);
    block.setTag("Patterns", list);
    return output;
  }
}

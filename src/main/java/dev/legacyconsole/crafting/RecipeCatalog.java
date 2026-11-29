package dev.legacyconsole.crafting;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.item.*;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

public final class RecipeCatalog {
  public enum Category {
    ALL("All"),
    BLOCKS("Blocks"),
    TOOLS("Tools"),
    GEAR("Gear"),
    LOGIC("Logic"),
    FOOD("Food"),
    OTHER("Other");
    public final String label;

    Category(String label) {
      this.label = label;
    }
  }

  public static final class Ingredient {
    public final List<ItemStack> alternatives;
    private final boolean exactNbt;

    Ingredient(Object raw) {
      this(raw, false);
    }

    Ingredient(Object raw, boolean exactNbt) {
      this.exactNbt = exactNbt;
      List<ItemStack> items = new ArrayList<>();
      if (raw instanceof ItemStack && !((ItemStack) raw).isEmpty())
        items.add(((ItemStack) raw).copy());
      if (raw instanceof Iterable)
        for (Object item : (Iterable<?>) raw)
          if (item instanceof ItemStack && !((ItemStack) item).isEmpty())
            items.add(((ItemStack) item).copy());
      alternatives = Collections.unmodifiableList(items);
    }

    public boolean matches(ItemStack stack) {
      if (stack.isEmpty()) return false;
      for (ItemStack choice : alternatives)
        if (OreDictionary.itemMatches(choice, stack, false)
            && (!exactNbt || ItemStack.areItemStackTagsEqual(choice, stack))) return true;
      return false;
    }

    String signature() {
      List<String> names = new ArrayList<>();
      for (ItemStack item : alternatives) names.add(stackSignature(item));
      Collections.sort(names);
      return names.toString();
    }
  }

  public static final class Entry {
    public final long key;
    public final IRecipe recipe;
    public final ItemStack output;
    public final int width, height;
    public final boolean shapeless;
    public final List<Ingredient> cells;
    public final Category category;

    Entry(IRecipe recipe, int width, int height, boolean shapeless, List<Ingredient> cells) {
      this(recipe, recipe.getRecipeOutput(), width, height, shapeless, cells);
    }

    Entry(
        IRecipe recipe,
        ItemStack output,
        int width,
        int height,
        boolean shapeless,
        List<Ingredient> cells) {
      this.recipe = recipe;
      this.output = output.copy();
      this.width = width;
      this.height = height;
      this.shapeless = shapeless;
      this.cells = Collections.unmodifiableList(cells);
      this.category = category(output);
      StringBuilder signature =
          new StringBuilder(stackSignature(output))
              .append(':')
              .append(output.getCount())
              .append(':')
              .append(width)
              .append('x')
              .append(height)
              .append(':')
              .append(shapeless);
      for (Ingredient cell : cells) signature.append('|').append(cell.signature());
      try {
        key =
            ByteBuffer.wrap(
                    MessageDigest.getInstance("SHA-256")
                        .digest(signature.toString().getBytes(StandardCharsets.UTF_8)))
                .getLong();
      } catch (Exception e) {
        throw new IllegalStateException(e);
      }
    }

    public boolean fits(boolean table) {
      return table || (shapeless ? ingredientCount() <= 4 : width <= 2 && height <= 2);
    }

    public int ingredientCount() {
      int count = 0;
      for (Ingredient cell : cells) if (!cell.alternatives.isEmpty()) count++;
      return count;
    }

    public boolean[] missingCells(List<ItemStack> inventory) {
      return missingIngredients(cells, inventory);
    }

    public int[] allocate(List<ItemStack> inventory) {
      List<Ingredient> ingredients = new ArrayList<>();
      for (Ingredient cell : cells) if (!cell.alternatives.isEmpty()) ingredients.add(cell);
      boolean[][] matches = new boolean[ingredients.size()][inventory.size()];
      int[] counts = new int[inventory.size()];
      for (int j = 0; j < inventory.size(); j++) {
        counts[j] = inventory.get(j).getCount();
        for (int i = 0; i < ingredients.size(); i++)
          matches[i][j] = ingredients.get(i).matches(inventory.get(j));
      }
      return IngredientAllocator.allocate(matches, counts);
    }
  }

  public static boolean[] missingGridItems(List<ItemStack> grid, List<ItemStack> inventory) {
    List<Ingredient> cells = new ArrayList<>();
    for (ItemStack item : grid) cells.add(new Ingredient(item, true));
    return missingIngredients(cells, inventory);
  }

  static boolean[] missingIngredients(List<Ingredient> cells, List<ItemStack> inventory) {
    List<Integer> indices = new ArrayList<>();
    for (int i = cells.size() - 1; i >= 0; i--)
      if (!cells.get(i).alternatives.isEmpty()) indices.add(i);
    boolean[][] matches = new boolean[indices.size()][inventory.size()];
    int[] counts = new int[inventory.size()];
    for (int k = 0; k < inventory.size(); k++) {
      counts[k] = inventory.get(k).getCount();
      for (int i = 0; i < indices.size(); i++)
        matches[i][k] = cells.get(indices.get(i)).matches(inventory.get(k));
    }
    int[] assigned = IngredientAllocator.partial(matches, counts);
    boolean[] missing = new boolean[cells.size()];
    for (int i = 0; i < assigned.length; i++) missing[indices.get(i)] = assigned[i] < 0;
    return missing;
  }

  private static Map<Long, Entry> catalog;

  private RecipeCatalog() {}

  public static synchronized void invalidate() {
    catalog = null;
  }

  public static synchronized Collection<Entry> entries() {
    if (catalog == null) {
      Map<Long, Entry> result = new LinkedHashMap<>();
      for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
        Entry entry = read(recipe);
        if (entry != null && entry.ingredientCount() > 0) result.put(entry.key, entry);
      }
      catalog = Collections.unmodifiableMap(result);
    }
    return catalog.values();
  }

  public static Entry get(long key) {
    entries();
    return catalog.get(key);
  }

  private static Entry read(IRecipe recipe) {
    // The native display output is a blank map; its real output depends on a
    // selected filled map and WorldSavedData. The Maps editor handles this.
    if (recipe instanceof net.minecraft.item.crafting.RecipesMapExtending) return null;
    if (recipe.getRecipeOutput().isEmpty()) return null;
    int width, height;
    boolean shapeless = false;
    List<?> raw;
    if (recipe instanceof ShapedRecipes) {
      ShapedRecipes shaped = (ShapedRecipes) recipe;
      width = shaped.recipeWidth;
      height = shaped.recipeHeight;
      raw = Arrays.asList(shaped.recipeItems);
    } else if (recipe instanceof ShapelessRecipes) {
      raw = ((ShapelessRecipes) recipe).recipeItems;
      width = Math.min(3, raw.size());
      height = (raw.size() + 2) / 3;
      shapeless = true;
    } else if (recipe instanceof ShapedOreRecipe) {
      ShapedOreRecipe shaped = (ShapedOreRecipe) recipe;
      width = shaped.getWidth();
      height = shaped.getHeight();
      raw = Arrays.asList(shaped.getInput());
    } else if (recipe instanceof ShapelessOreRecipe) {
      raw = ((ShapelessOreRecipe) recipe).getInput();
      width = Math.min(3, raw.size());
      height = (raw.size() + 2) / 3;
      shapeless = true;
    } else return null;
    if (width < 1 || height < 1 || width > 3 || height > 3 || raw.size() > 9) return null;
    List<Ingredient> cells = new ArrayList<>();
    for (Object object : raw) {
      if (object != null && !(object instanceof ItemStack) && !(object instanceof Iterable))
        return null;
      Ingredient ingredient = new Ingredient(object);
      if (object instanceof Iterable && ingredient.alternatives.isEmpty()) return null;
      cells.add(ingredient);
    }
    return new Entry(recipe, width, height, shapeless, cells);
  }

  private static String stackSignature(ItemStack stack) {
    return stack.getItem().getRegistryName()
        + ":"
        + stack.getMetadata()
        + ":"
        + stack.getTagCompound();
  }

  private static Category category(ItemStack stack) {
    Item item = stack.getItem();
    // Item.getCreativeTab() is stripped from a real 1.11.2 dedicated server.
    // Use gameplay types and registry names so catalog creation is safe on both sides.
    String name = item.getRegistryName().getResourcePath();
    if (item instanceof ItemRedstone
        || item instanceof ItemMinecart
        || item instanceof ItemBoat
        || name.contains("rail")
        || name.contains("redstone")
        || name.contains("piston")
        || name.contains("repeater")
        || name.contains("comparator")
        || name.contains("observer")
        || name.contains("hopper")
        || name.contains("dropper")
        || name.contains("dispenser")
        || name.contains("lever")
        || name.contains("button")
        || name.contains("pressure_plate")
        || name.contains("daylight_detector")
        || name.contains("tripwire")
        || name.equals("trapped_chest")) return Category.LOGIC;
    if (item instanceof ItemFood || name.equals("cake")) return Category.FOOD;
    if (item instanceof ItemArmor
        || item instanceof ItemSword
        || item instanceof ItemBow
        || item instanceof ItemShield
        || item instanceof ItemArrow) return Category.GEAR;
    if (item instanceof ItemTool
        || item instanceof ItemHoe
        || item instanceof ItemShears
        || item instanceof ItemFishingRod
        || item instanceof ItemFlintAndSteel
        || item instanceof ItemBucket
        || name.equals("compass")
        || name.equals("clock")
        || name.equals("lead")) return Category.TOOLS;
    if (item instanceof ItemBlock) return Category.BLOCKS;
    return Category.OTHER;
  }
}

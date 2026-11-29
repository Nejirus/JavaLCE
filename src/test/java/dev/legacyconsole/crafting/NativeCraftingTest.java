package dev.legacyconsole.crafting;

import static org.junit.Assert.*;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.SaveHandlerMP;
import net.minecraft.world.storage.WorldInfo;
import org.junit.BeforeClass;
import org.junit.Test;

public class NativeCraftingTest {
  @Test
  public void tradeCostIndicatorsAccountForBothPaymentsWithoutChangingInventory() {
    TestPlayer player = new TestPlayer();
    player.inventory.mainInventory.set(0, new ItemStack(Items.EMERALD, 3));
    net.minecraft.village.MerchantRecipe offer =
        new net.minecraft.village.MerchantRecipe(
            new ItemStack(Items.EMERALD, 2),
            new ItemStack(Items.EMERALD, 2),
            new ItemStack(Items.BREAD));
    boolean[] missing = NativeTrading.costWarnings(player, offer);
    assertFalse(missing[0]);
    assertTrue(missing[1]);
    assertEquals(3, player.inventory.mainInventory.get(0).getCount());
    assertFalse(NativeTrading.canTrade(player, offer));
  }

  private static final class TestMerchant implements net.minecraft.entity.IMerchant {
    private EntityPlayer customer;
    final net.minecraft.village.MerchantRecipeList recipes =
        new net.minecraft.village.MerchantRecipeList();

    TestMerchant(EntityPlayer p) {
      customer = p;
    }

    public void setCustomer(EntityPlayer p) {
      customer = p;
    }

    public EntityPlayer getCustomer() {
      return customer;
    }

    public net.minecraft.village.MerchantRecipeList getRecipes(EntityPlayer p) {
      return recipes;
    }

    public void setRecipes(net.minecraft.village.MerchantRecipeList r) {
      recipes.clear();
      recipes.addAll(r);
    }

    public void useRecipe(net.minecraft.village.MerchantRecipe r) {
      r.incrementToolUses();
    }

    public void verifySellingItem(ItemStack s) {}

    public net.minecraft.util.text.ITextComponent getDisplayName() {
      return new net.minecraft.util.text.TextComponentString("Test");
    }

    public World getWorld() {
      return customer.world;
    }

    public BlockPos getPos() {
      return BlockPos.ORIGIN;
    }
  }

  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  private static final class TestWorld extends World {
    TestWorld() {
      super(
          new SaveHandlerMP(),
          new WorldInfo(
              new WorldSettings(1, GameType.SURVIVAL, false, false, WorldType.FLAT), "test"),
          new WorldProviderSurface(),
          new Profiler(),
          false);
      provider.setWorld(this);
    }

    @Override
    protected IChunkProvider createChunkProvider() {
      return null;
    }

    @Override
    protected boolean isChunkLoaded(int x, int z, boolean allowEmpty) {
      return false;
    }

    @Override
    public IBlockState getBlockState(BlockPos pos) {
      return Blocks.CRAFTING_TABLE.getDefaultState();
    }
  }

  private static final class TestPlayer extends EntityPlayer {
    TestPlayer() {
      super(new TestWorld(), new GameProfile(UUID.randomUUID(), "CraftTest"));
      setPosition(.5, .5, .5);
    }

    @Override
    public boolean isSpectator() {
      return false;
    }

    @Override
    public boolean isCreative() {
      return false;
    }
  }

  private RecipeCatalog.Entry recipe(Item item, int metadata) {
    for (RecipeCatalog.Entry entry : RecipeCatalog.entries())
      if (entry.output.getItem() == item && entry.output.getMetadata() == metadata) return entry;
    throw new AssertionError("Recipe missing: " + item.getRegistryName());
  }

  private int count(EntityPlayer player, Item item) {
    int count = 0;
    for (ItemStack stack : player.inventory.mainInventory)
      if (stack.getItem() == item) count += stack.getCount();
    return count;
  }

  private void craft(TestPlayer player, boolean table, Item output, int amount) {
    ConsoleContainer container = new ConsoleContainer(player, table, BlockPos.ORIGIN);
    NativeCrafting.craft(player, container, recipe(output, 0).key, amount);
    assertEquals(NativeCrafting.OK, container.status);
  }

  @Test
  public void consumesIngredientsAndProducesVanillaOutput() {
    TestPlayer player = new TestPlayer();
    player.inventory.mainInventory.set(0, new ItemStack(Blocks.LOG, 2));
    craft(player, false, Item.getItemFromBlock(Blocks.PLANKS), 1);
    assertEquals(1, count(player, Item.getItemFromBlock(Blocks.LOG)));
    assertEquals(4, count(player, Item.getItemFromBlock(Blocks.PLANKS)));
  }

  @Test
  public void bulkCraftingStopsWhenIngredientsRunOut() {
    TestPlayer player = new TestPlayer();
    player.inventory.mainInventory.set(0, new ItemStack(Blocks.LOG, 3));
    craft(player, false, Item.getItemFromBlock(Blocks.PLANKS), 64);
    assertEquals(12, count(player, Item.getItemFromBlock(Blocks.PLANKS)));
    assertEquals(0, count(player, Item.getItemFromBlock(Blocks.LOG)));
  }

  @Test
  public void fullInventoryDoesNotConsumeAnything() {
    TestPlayer player = new TestPlayer();
    for (int i = 0; i < 36; i++)
      player.inventory.mainInventory.set(i, new ItemStack(Blocks.STONE, 64));
    player.inventory.mainInventory.set(0, new ItemStack(Blocks.LOG, 2));
    ConsoleContainer container = new ConsoleContainer(player, false, BlockPos.ORIGIN);
    NativeCrafting.craft(player, container, recipe(Item.getItemFromBlock(Blocks.PLANKS), 0).key, 1);
    assertEquals(NativeCrafting.FULL, container.status);
    assertEquals(2, count(player, Item.getItemFromBlock(Blocks.LOG)));
    assertEquals(0, count(player, Item.getItemFromBlock(Blocks.PLANKS)));
  }

  @Test
  public void consumingLastIngredientCanFreeOutputSpace() {
    TestPlayer player = new TestPlayer();
    for (int i = 0; i < 36; i++)
      player.inventory.mainInventory.set(i, new ItemStack(Blocks.STONE, 64));
    player.inventory.mainInventory.set(0, new ItemStack(Blocks.LOG));
    craft(player, false, Item.getItemFromBlock(Blocks.PLANKS), 1);
    assertEquals(4, count(player, Item.getItemFromBlock(Blocks.PLANKS)));
  }

  @Test
  public void cakeReturnsAllThreeBuckets() {
    TestPlayer player = new TestPlayer();
    for (int i = 0; i < 3; i++)
      player.inventory.mainInventory.set(i, new ItemStack(Items.MILK_BUCKET));
    player.inventory.mainInventory.set(3, new ItemStack(Items.SUGAR, 2));
    player.inventory.mainInventory.set(4, new ItemStack(Items.WHEAT, 3));
    player.inventory.mainInventory.set(5, new ItemStack(Items.EGG));
    craft(player, true, Items.CAKE, 1);
    assertEquals(1, count(player, Items.CAKE));
    assertEquals(3, count(player, Items.BUCKET));
    assertEquals(0, count(player, Items.MILK_BUCKET));
    assertEquals(0, count(player, Items.WHEAT));
  }

  @Test
  public void missingIngredientsDoNotChangeInventory() {
    TestPlayer player = new TestPlayer();
    player.inventory.mainInventory.set(0, new ItemStack(Items.STICK, 5));
    ConsoleContainer container = new ConsoleContainer(player, false, BlockPos.ORIGIN);
    NativeCrafting.craft(player, container, recipe(Item.getItemFromBlock(Blocks.PLANKS), 0).key, 1);
    assertEquals(NativeCrafting.MISSING, container.status);
    assertEquals(5, count(player, Items.STICK));
  }

  @Test
  public void personalCraftingRejectsWorkbenchRecipe() {
    TestPlayer player = new TestPlayer();
    ConsoleContainer container = new ConsoleContainer(player, false, BlockPos.ORIGIN);
    NativeCrafting.craft(player, container, recipe(Items.CAKE, 0).key, 1);
    assertEquals(NativeCrafting.INVALID, container.status);
  }

  @Test
  public void unknownRecipeIsRejected() {
    TestPlayer player = new TestPlayer();
    ConsoleContainer container = new ConsoleContainer(player, false, BlockPos.ORIGIN);
    NativeCrafting.craft(player, container, 1234567L, 1);
    assertEquals(NativeCrafting.INVALID, container.status);
  }

  @Test
  public void differentlyNamedItemsDoNotStackTogether() {
    List<ItemStack> inventory = new ArrayList<>();
    inventory.add(new ItemStack(Items.STICK, 63).setStackDisplayName("special"));
    assertFalse(NativeCrafting.insert(inventory, new ItemStack(Items.STICK)));
    assertEquals(63, inventory.get(0).getCount());
  }

  @Test
  public void invalidBatchCountsCannotProduceAnItem() {
    TestPlayer player = new TestPlayer();
    player.inventory.mainInventory.set(0, new ItemStack(Blocks.LOG, 2));
    ConsoleContainer container = new ConsoleContainer(player, false, BlockPos.ORIGIN);
    long key = recipe(Item.getItemFromBlock(Blocks.PLANKS), 0).key;
    NativeCrafting.craft(player, container, key, 0);
    assertEquals(NativeCrafting.INVALID, container.status);
    NativeCrafting.craft(player, container, key, 65);
    assertEquals(NativeCrafting.INVALID, container.status);
    assertEquals(2, count(player, Item.getItemFromBlock(Blocks.LOG)));
  }

  private static List<ItemStack> custom(ItemStack... stacks) {
    List<ItemStack> grid = new ArrayList<>(Collections.nCopies(9, ItemStack.EMPTY));
    for (int i = 0; i < stacks.length; i++) grid.set(i, stacks[i]);
    return grid;
  }

  @Test
  public void tradeUsesNativeStockAndConsumesOnlyItsActualPrice() {
    TestPlayer p = new TestPlayer();
    TestMerchant merchant = new TestMerchant(p);
    net.minecraft.village.MerchantRecipe offer =
        new net.minecraft.village.MerchantRecipe(
            new ItemStack(Items.EMERALD), ItemStack.EMPTY, new ItemStack(Items.BREAD, 3), 0, 1);
    merchant.recipes.add(offer);
    net.minecraft.inventory.ContainerMerchant c =
        new net.minecraft.inventory.ContainerMerchant(p.inventory, merchant, p.world);
    p.inventory.mainInventory.set(0, new ItemStack(Items.EMERALD, 2));
    assertTrue(NativeTrading.trade(p, c, 0));
    assertEquals(1, count(p, Items.EMERALD));
    assertEquals(3, count(p, Items.BREAD));
    assertTrue(offer.isRecipeDisabled());
    assertFalse(NativeTrading.trade(p, c, 0));
    assertEquals(3, count(p, Items.BREAD));
  }

  @Test
  public void fullTradeOutputRollsBackPriceAndStock() {
    TestPlayer p = new TestPlayer();
    TestMerchant merchant = new TestMerchant(p);
    net.minecraft.village.MerchantRecipe offer =
        new net.minecraft.village.MerchantRecipe(
            new ItemStack(Items.EMERALD), new ItemStack(Items.BREAD, 3));
    merchant.recipes.add(offer);
    net.minecraft.inventory.ContainerMerchant c =
        new net.minecraft.inventory.ContainerMerchant(p.inventory, merchant, p.world);
    for (int i = 0; i < 36; i++) p.inventory.mainInventory.set(i, new ItemStack(Blocks.STONE, 64));
    p.inventory.mainInventory.set(0, new ItemStack(Items.EMERALD, 64));
    assertFalse(NativeTrading.trade(p, c, 0));
    assertEquals(64, count(p, Items.EMERALD));
    assertEquals(0, offer.getToolUses());
  }

  @Test
  public void leatherDyeUsesTheNativeColorAndPreservesNameAndDamage() {
    TestPlayer p = new TestPlayer();
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    ItemStack armor = new ItemStack(Items.LEATHER_CHESTPLATE);
    armor.setItemDamage(20);
    armor.setStackDisplayName("Favourite");
    p.inventory.mainInventory.set(0, armor.copy());
    p.inventory.mainInventory.set(1, new ItemStack(Items.DYE, 1, 1));
    RecipeCatalog.Entry e =
        DynamicRecipes.entry(custom(armor, new ItemStack(Items.DYE, 1, 1)), p.world, true);
    assertNotNull(e);
    ItemStack expected = e.output.copy();
    NativeCrafting.craft(p, c, e, 1);
    assertEquals(NativeCrafting.OK, c.status);
    ItemStack actual =
        p.inventory.mainInventory.stream()
            .filter(s -> s.getItem() == Items.LEATHER_CHESTPLATE)
            .findFirst()
            .get();
    assertTrue(ItemStack.areItemStacksEqual(expected, actual));
    assertEquals("Favourite", actual.getDisplayName());
    assertEquals(20, actual.getItemDamage());
    assertEquals(0, count(p, Items.DYE));
  }

  @Test
  public void customSelectorsCannotConsumeADifferentNbtStack() {
    TestPlayer p = new TestPlayer();
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    p.inventory.mainInventory.set(0, new ItemStack(Items.LEATHER_HELMET));
    p.inventory.mainInventory.set(1, new ItemStack(Items.DYE, 1, 1));
    ItemStack forged = new ItemStack(Items.LEATHER_HELMET).setStackDisplayName("Not in inventory");
    RecipeCatalog.Entry e =
        DynamicRecipes.entry(custom(forged, new ItemStack(Items.DYE, 1, 1)), p.world, true);
    assertNotNull(e);
    NativeCrafting.craft(p, c, e, 1);
    assertEquals(NativeCrafting.MISSING, c.status);
    assertEquals(1, count(p, Items.LEATHER_HELMET));
    assertEquals(1, count(p, Items.DYE));
  }

  @Test
  public void nativeFireworkStarFadeAndRocketKeepTheirEffects() {
    TestPlayer p = new TestPlayer();
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    ItemStack[] ingredients = {
      new ItemStack(Items.GUNPOWDER, 4),
      new ItemStack(Items.PAPER),
      new ItemStack(Items.DYE, 1, 1),
      new ItemStack(Items.DYE, 1, 4),
      new ItemStack(Items.DIAMOND),
      new ItemStack(Items.GLOWSTONE_DUST),
      new ItemStack(Items.GOLD_NUGGET)
    };
    for (int i = 0; i < ingredients.length; i++) p.inventory.mainInventory.set(i, ingredients[i]);
    RecipeCatalog.Entry star =
        DynamicRecipes.entry(
            custom(
                new ItemStack(Items.GUNPOWDER),
                new ItemStack(Items.DYE, 1, 1),
                new ItemStack(Items.GOLD_NUGGET),
                new ItemStack(Items.DIAMOND),
                new ItemStack(Items.GLOWSTONE_DUST)),
            p.world,
            true);
    assertNotNull(star);
    NativeCrafting.craft(p, c, star, 1);
    assertEquals(NativeCrafting.OK, c.status);
    ItemStack actual =
        p.inventory.mainInventory.stream()
            .filter(s -> s.getItem() == Items.FIREWORK_CHARGE)
            .findFirst()
            .get()
            .copy();
    RecipeCatalog.Entry fade =
        DynamicRecipes.entry(custom(actual, new ItemStack(Items.DYE, 1, 4)), p.world, true);
    assertNotNull(fade);
    NativeCrafting.craft(p, c, fade, 1);
    actual =
        p.inventory.mainInventory.stream()
            .filter(s -> s.getItem() == Items.FIREWORK_CHARGE)
            .findFirst()
            .get()
            .copy();
    RecipeCatalog.Entry rocket =
        DynamicRecipes.entry(
            custom(
                new ItemStack(Items.PAPER),
                new ItemStack(Items.GUNPOWDER),
                new ItemStack(Items.GUNPOWDER),
                new ItemStack(Items.GUNPOWDER),
                actual),
            p.world,
            true);
    assertNotNull(rocket);
    NativeCrafting.craft(p, c, rocket, 1);
    assertEquals(NativeCrafting.OK, c.status);
    assertEquals(3, count(p, Items.FIREWORKS));
    ItemStack result =
        p.inventory.mainInventory.stream()
            .filter(s -> s.getItem() == Items.FIREWORKS)
            .findFirst()
            .get();
    net.minecraft.nbt.NBTTagCompound fireworks =
        result.getTagCompound().getCompoundTag("Fireworks");
    assertEquals(3, fireworks.getByte("Flight"));
    net.minecraft.nbt.NBTTagCompound effect =
        fireworks.getTagList("Explosions", 10).getCompoundTagAt(0);
    assertEquals(2, effect.getByte("Type"));
    assertTrue(effect.getBoolean("Trail"));
    assertTrue(effect.getBoolean("Flicker"));
    assertEquals(1, effect.getIntArray("FadeColors").length);
    assertEquals(0, count(p, Items.GUNPOWDER));
    assertEquals(0, count(p, Items.FIREWORK_CHARGE));
  }

  @Test
  public void nativeBannerPatternAndCopyPreserveThePatternedOriginal() {
    TestPlayer p = new TestPlayer();
    ConsoleContainer c = new ConsoleContainer(p, true, BlockPos.ORIGIN);
    ItemStack banner = new ItemStack(Items.BANNER, 1, 15);
    p.inventory.mainInventory.set(0, new ItemStack(Items.BANNER, 2, 15));
    p.inventory.mainInventory.set(1, new ItemStack(Items.DYE, 3, 1));
    List<ItemStack> grid = custom(new ItemStack(Items.DYE, 1, 1), banner);
    grid.set(3, new ItemStack(Items.DYE, 1, 1));
    grid.set(6, new ItemStack(Items.DYE, 1, 1));
    RecipeCatalog.Entry pattern = DynamicRecipes.entry(grid, p.world, true);
    assertNotNull(pattern);
    NativeCrafting.craft(p, c, pattern, 1);
    assertEquals(NativeCrafting.OK, c.status);
    ItemStack patterned =
        p.inventory.mainInventory.stream()
            .filter(s -> s.getItem() == Items.BANNER && s.hasTagCompound())
            .findFirst()
            .get()
            .copy();
    RecipeCatalog.Entry copy = DynamicRecipes.entry(custom(patterned, banner), p.world, true);
    assertNotNull(copy);
    NativeCrafting.craft(p, c, copy, 1);
    assertEquals(NativeCrafting.OK, c.status);
    int decorated = 0;
    for (ItemStack s : p.inventory.mainInventory)
      if (s.getItem() == Items.BANNER && s.hasTagCompound()) decorated += s.getCount();
    assertEquals(2, decorated);
    assertEquals(2, count(p, Items.BANNER));
  }

  @Test
  public void supportedPs4BannerRowsProduceTheNative111PatternAndMetadata() {
    for (Ps4BannerPatterns.Pattern pattern : Ps4BannerPatterns.all())
      if (pattern.fits(true))
        for (int color : new int[] {0, 5, 15}) {
          ItemStack base = new ItemStack(Items.BANNER, 1, 15);
          RecipeCatalog.Entry nativeRecipe =
              DynamicRecipes.entry(pattern.grid(base, color, true), new TestWorld(), true);
          assertNotNull(pattern.source_hash + " did not match a 1.11 recipe", nativeRecipe);
          Ps4BannerCrafting.Plan plan =
              Ps4BannerCrafting.plan(
                  base,
                  Collections.singletonList(
                      new Ps4BannerPatterns.Layer(pattern.source_hash, color)),
                  true);
          assertNotNull(plan);
          assertTrue(
              pattern.source_hash + " wrong banner metadata/NBT",
              ItemStack.areItemStacksEqual(nativeRecipe.output, plan.output));
        }
  }

  @Test
  public void stagedBannerCraftingConsumesEveryLayerWithoutConsumingTheBaseTwice() {
    TestPlayer player = new TestPlayer();
    ConsoleContainer menu = new ConsoleContainer(player, true, BlockPos.ORIGIN);
    player.inventory.mainInventory.set(0, new ItemStack(Items.BANNER, 1, 15));
    player.inventory.mainInventory.set(1, Ps4Dyes.dye(14));
    player.inventory.mainInventory.get(1).setCount(6);
    java.util.List<Ps4BannerPatterns.Layer> layers =
        Arrays.asList(new Ps4BannerPatterns.Layer("bs", 14), new Ps4BannerPatterns.Layer("ts", 14));
    Ps4BannerCrafting.craft(player, menu, new ItemStack(Items.BANNER, 1, 15), layers, 1);
    assertEquals(NativeCrafting.OK, menu.status);
    assertEquals(0, count(player, Items.DYE));
    assertEquals(1, count(player, Items.BANNER));
    ItemStack result =
        player.inventory.mainInventory.stream()
            .filter(stack -> stack.getItem() == Items.BANNER)
            .findFirst()
            .get();
    assertEquals(2, Ps4BannerPatterns.count(result));
  }

  @Test
  public void missingBannerMaterialsAndInvalidLayersLeaveLiveInventoryUntouched() {
    TestPlayer player = new TestPlayer();
    ConsoleContainer menu = new ConsoleContainer(player, true, BlockPos.ORIGIN);
    ItemStack base = new ItemStack(Items.BANNER, 1, 15);
    player.inventory.mainInventory.set(0, base.copy());
    player.inventory.mainInventory.set(1, Ps4Dyes.dye(5));
    String before = player.inventory.writeToNBT(new net.minecraft.nbt.NBTTagList()).toString();
    Ps4BannerCrafting.craft(
        player, menu, base, Collections.singletonList(new Ps4BannerPatterns.Layer("bs", 5)), 1);
    assertEquals(NativeCrafting.MISSING, menu.status);
    assertEquals(
        before, player.inventory.writeToNBT(new net.minecraft.nbt.NBTTagList()).toString());
    Ps4BannerCrafting.craft(
        player,
        menu,
        base,
        Collections.singletonList(new Ps4BannerPatterns.Layer("java117:pig", 5)),
        1);
    assertEquals(NativeCrafting.INVALID, menu.status);
    assertEquals(
        before, player.inventory.writeToNBT(new net.minecraft.nbt.NBTTagList()).toString());
  }

  @Test
  public void inventoryActionsRequireAnItemAndRespectLockedAndFullSlots() {
    TestPlayer player = new TestPlayer();
    net.minecraft.inventory.InventoryBasic inv =
        new net.minecraft.inventory.InventoryBasic("Test", false, 1);
    Slot slot = new Slot(inv, 0, 0, 0);
    assertArrayEquals(
        new String[] {"circle", "Back"},
        dev.legacyconsole.client.ui.Ps4InventoryActions.prompts(slot, ItemStack.EMPTY, player));
    inv.setInventorySlotContents(0, new ItemStack(Items.DIAMOND, 1));
    List<String> one =
        Arrays.asList(
            dev.legacyconsole.client.ui.Ps4InventoryActions.prompts(slot, ItemStack.EMPTY, player));
    assertTrue(one.contains("Take"));
    assertTrue(one.contains("Quick Move"));
    assertFalse(one.contains("Split"));
    inv.getStackInSlot(0).setCount(2);
    assertTrue(
        Arrays.asList(
                dev.legacyconsole.client.ui.Ps4InventoryActions.prompts(
                    slot, ItemStack.EMPTY, player))
            .contains("Split"));
    inv.getStackInSlot(0).setCount(64);
    List<String> full =
        Arrays.asList(
            dev.legacyconsole.client.ui.Ps4InventoryActions.prompts(
                slot, new ItemStack(Items.DIAMOND, 5), player));
    assertFalse(full.contains("Place"));
    assertFalse(full.contains("Place One"));
    Slot locked =
        new Slot(inv, 0, 0, 0) {
          @Override
          public boolean canTakeStack(EntityPlayer p) {
            return false;
          }

          @Override
          public boolean isItemValid(ItemStack item) {
            return false;
          }
        };
    List<String> disabled =
        Arrays.asList(
            dev.legacyconsole.client.ui.Ps4InventoryActions.prompts(
                locked, ItemStack.EMPTY, player));
    assertFalse(disabled.contains("Take"));
    assertFalse(disabled.contains("Quick Move"));
  }
}

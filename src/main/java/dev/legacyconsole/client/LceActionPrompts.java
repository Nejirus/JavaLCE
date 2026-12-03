package dev.legacyconsole.client;

import com.google.gson.Gson;
import dev.legacyconsole.client.input.ConsoleVehicle;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.*;
import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

/** Minecraft.cpp's tooltip decision tree. All probes are read-only; no use/craft call is made. */
public final class LceActionPrompts {
  private static final Map<String, String> LABELS;

  static {
    try (InputStreamReader reader =
        new InputStreamReader(
            LceActionPrompts.class.getResourceAsStream("/assets/legacyconsole/action_prompts.json"),
            StandardCharsets.UTF_8)) {
      LABELS =
          new Gson()
              .fromJson(
                  reader,
                  new com.google.gson.reflect.TypeToken<Map<String, String>>() {}.getType());
    } catch (Exception error) {
      throw new ExceptionInInitializerError(error);
    }
  }

  private LceActionPrompts() {}

  public static String label(String name) {
    String text = source("IDS_TOOLTIPS_" + name);
    if (text == null) throw new IllegalArgumentException("Missing LCE tooltip: " + name);
    return text;
  }

  public static String source(String id) {
    return LABELS.get(id);
  }

  public static String[] actions(Minecraft mc) {
    EntityPlayer player = mc.player;
    if (player == null || mc.world == null) return new String[0];
    List<String> result = new ArrayList<>();
    if (player.isInsideOfMaterial(Material.WATER)) add(result, "cross", "SWIMUP");
    result.add("square");
    result.add(mc.playerController.isInCreativeMode() ? label("CREATIVE") : "Crafting");
    result.add("triangle");
    result.add("Inventory");
    String use = null, attack = null;
    if (!player.isSpectator()) {
      // As in LCE, an item-use fallback is calculated before target-specific overrides.
      use = heldUse(player, player.getHeldItemMainhand(), mc);
      if (use == null) use = heldUse(player, player.getHeldItemOffhand(), mc);
      RayTraceResult hit = mc.objectMouseOver;
      if (hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK) {
        BlockPos pos = hit.getBlockPos();
        IBlockState state = mc.world.getBlockState(pos);
        Block block = state.getBlock();
        boolean mine =
            state.getMaterial() != Material.AIR
                && !dev.legacyconsole.worldgen.LegacyNetherBorder.protects(mc.world, pos)
                && !state.getMaterial().isLiquid()
                && (player.capabilities.isCreativeMode
                    || state.getBlockHardness(mc.world, pos) >= 0)
                && (player.capabilities.allowEdit || player.getHeldItemMainhand().canDestroy(block))
                && !(player.capabilities.isCreativeMode
                    && player.getHeldItemMainhand().getItem() instanceof ItemSword);
        if (mine) attack = label("MINE");
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) held = player.getHeldItemOffhand();
        String placement = placement(player, held, mc.world, pos, hit.sideHit);
        if (placement == null)
          placement = placement(player, player.getHeldItemOffhand(), mc.world, pos, hit.sideHit);
        if (placement != null) use = placement;
        String special =
            blockUse(
                block,
                player.capabilities.isCreativeMode,
                player.getFoodStats().needFood(),
                block == Blocks.JUKEBOX && state.getValue(BlockJukebox.HAS_RECORD));
        if (special != null) use = special;
        if (block == Blocks.NOTEBLOCK && !player.capabilities.isCreativeMode)
          attack = label("PLAY");
        if (block == Blocks.CAKE
            && !player.capabilities.isCreativeMode
            && player.getFoodStats().needFood()) attack = label("EAT");
        if (block == Blocks.BED && (mc.world.isDaytime() || !mc.world.provider.canRespawnHere()))
          use = placement != null ? placement : heldUse(player, held, mc);
        if (block instanceof BlockCauldron
            && held.getItem() == Items.GLASS_BOTTLE
            && state.getValue(BlockCauldron.LEVEL) > 0) use = label("COLLECT");
        if (block == Blocks.JUKEBOX
            && !state.getValue(BlockJukebox.HAS_RECORD)
            && held.getItem() instanceof ItemRecord) use = label("PLAY");
        if (block instanceof BlockFlowerPot && held.getItem() instanceof ItemBlock) {
          Block flower = ((ItemBlock) held.getItem()).getBlock();
          if (flower instanceof BlockBush || flower == Blocks.CACTUS) use = label("PLANT");
        }
      } else if (hit != null
          && hit.typeOfHit == RayTraceResult.Type.ENTITY
          && hit.entityHit != null) {
        Entity target = hit.entityHit;
        if (target.canBeAttackedWithItem()) {
          if (!(target instanceof EntityPlayer) || player.canAttackPlayer((EntityPlayer) target))
            attack = label(ConsoleVehicle.isVehicle(target) ? "MINE" : "HIT");
        }
        String special = entityUse(player, target, player.getHeldItemMainhand());
        if (special == null) special = entityUse(player, target, player.getHeldItemOffhand());
        if (special != null) use = special;
      }
      if (ConsoleVehicle.isVehicle(player.getRidingEntity())) use = label("EXIT");
    } else if (mc.objectMouseOver != null
        && mc.objectMouseOver.typeOfHit == RayTraceResult.Type.BLOCK) {
      Block block = mc.world.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock();
      if (block instanceof BlockChest
          || block instanceof BlockEnderChest
          || block instanceof BlockShulkerBox) use = label("OPEN");
    }
    if (player.getRidingEntity() instanceof AbstractHorse) {
      result.add("right_stick_button");
      result.add("Dismount");
      if (((AbstractHorse) player.getRidingEntity()).canJump()) {
        result.add("cross");
        result.add("Jump");
      }
    }
    if (use != null) {
      result.add("left_trigger");
      result.add(use);
    }
    if (attack != null) {
      result.add("right_trigger");
      result.add(attack);
    }
    return result.toArray(new String[0]);
  }

  private static void add(List<String> result, String glyph, String text) {
    result.add(glyph);
    result.add(label(text));
  }

  /** The original block switch, including the distinct chest Open and workbench Use labels. */
  public static String blockUse(Block block, boolean creative, boolean hungry, boolean occupied) {
    if (block instanceof BlockChest
        || block instanceof BlockEnderChest
        || block instanceof BlockShulkerBox) return label("OPEN");
    if (block instanceof BlockWorkbench
        || block instanceof BlockAnvil
        || block instanceof BlockEnchantmentTable
        || block instanceof BlockBrewingStand
        || block instanceof BlockFurnace
        || block instanceof BlockDispenser
        || block instanceof BlockHopper
        || block instanceof BlockBeacon
        || block instanceof BlockSign
        || block instanceof BlockLever
        || block instanceof BlockButton
        || block instanceof BlockFenceGate
        || block instanceof BlockRedstoneDiode
        || block instanceof BlockDaylightDetector
        || block instanceof BlockDoor && block.getDefaultState().getMaterial() == Material.WOOD
        || block instanceof BlockTrapDoor && block.getDefaultState().getMaterial() == Material.WOOD)
      return label("USE");
    if (block == Blocks.BED) return label("SLEEP");
    if (block == Blocks.NOTEBLOCK) return label("CHANGEPITCH");
    if (block == Blocks.CAKE && !creative && hungry) return label("EAT");
    if (block == Blocks.JUKEBOX && occupied) return label("EJECT");
    return null;
  }

  private static String heldUse(EntityPlayer player, ItemStack stack, Minecraft mc) {
    if (stack.isEmpty() || player.getCooldownTracker().hasCooldown(stack.getItem())) return null;
    Item item = stack.getItem();
    if (item == Items.WRITTEN_BOOK || item == Items.WRITABLE_BOOK) return label("READ");
    if (item == Items.FIREWORKS && player.isElytraFlying()) return label("USE");
    if (item == Items.FISHING_ROD)
      return label("USE"); // Both casting and retrieval use this source label.
    if (item instanceof ItemFood && (player.canEat(false) || item == Items.GOLDEN_APPLE))
      return label("EAT");
    if (item == Items.MILK_BUCKET || item == Items.POTIONITEM) return label("DRINK");
    if (item == Items.SNOWBALL
        || item == Items.EGG
        || item == Items.EXPERIENCE_BOTTLE
        || item == Items.ENDER_PEARL
        || item == Items.ENDER_EYE
        || item == Items.SPLASH_POTION
        || item == Items.LINGERING_POTION) return label("THROW");
    if (item == Items.BOW && (player.capabilities.isCreativeMode || hasArrows(player)))
      return label(
          player.isHandActive() && player.getActiveItemStack() == stack
              ? "RELEASE_BOW"
              : "DRAW_BOW");
    if (item instanceof ItemShield && !ClientConfig.crouchShield) return label("BLOCK");
    if (item == Items.BUCKET
        || item == Items.GLASS_BOTTLE
        || item instanceof ItemBoat
        || item instanceof ItemLilyPad
        || item instanceof ItemMonsterPlacer) {
      RayTraceResult liquid = liquidTarget(player, mc);
      if (liquid == null) return null;
      IBlockState state = mc.world.getBlockState(liquid.getBlockPos());
      if (item instanceof ItemMonsterPlacer
          && state.getBlock() instanceof BlockLiquid
          && validSpawnEgg(stack)
          && mc.world.isBlockModifiable(player, liquid.getBlockPos())
          && player.canPlayerEdit(liquid.getBlockPos(), liquid.sideHit, stack)) return label("USE");
      if (item == Items.GLASS_BOTTLE && state.getMaterial() == Material.WATER)
        return label("COLLECT");
      if (item == Items.BUCKET
          && state.getBlock() instanceof BlockLiquid
          && state.getValue(BlockLiquid.LEVEL) == 0) return label("COLLECT");
      if ((item instanceof ItemBoat || item instanceof ItemLilyPad)
          && state.getMaterial() == Material.WATER) return label("PLACE");
    }
    return null;
  }

  static boolean validSpawnEgg(ItemStack stack) {
    return stack.getItem() instanceof ItemMonsterPlacer
        && net.minecraft.entity.EntityList.ENTITY_EGGS.containsKey(
            ItemMonsterPlacer.getNamedIdFrom(stack));
  }

  private static boolean hasArrows(EntityPlayer player) {
    if (arrow(player.getHeldItemOffhand())) return true;
    for (ItemStack stack : player.inventory.mainInventory) if (arrow(stack)) return true;
    return false;
  }

  private static boolean arrow(ItemStack stack) {
    return !stack.isEmpty() && stack.getItem() instanceof ItemArrow;
  }

  private static RayTraceResult liquidTarget(EntityPlayer player, Minecraft mc) {
    Vec3d start = player.getPositionEyes(1);
    return mc.world.rayTraceBlocks(
        start,
        start.add(player.getLook(1).scale(mc.playerController.getBlockReachDistance())),
        true,
        false,
        false);
  }

  static String placement(
      EntityPlayer player, ItemStack stack, World world, BlockPos pos, EnumFacing face) {
    if (stack.isEmpty() || face == null || player.getCooldownTracker().hasCooldown(stack.getItem()))
      return null;
    Item item = stack.getItem();
    Block block = world.getBlockState(pos).getBlock();
    // TNT's block-use path precedes the held item's adventure-mode placement check.
    if (block == Blocks.TNT && (item == Items.FLINT_AND_STEEL || item == Items.FIRE_CHARGE))
      return label("USE");
    if (!player.capabilities.allowEdit && !stack.canPlaceOn(block)) return null;
    if (item instanceof ItemHoe
        && face != EnumFacing.DOWN
        && world.isAirBlock(pos.up())
        && (block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.GRASS_PATH))
      return label("TILL");
    if (item == Items.DYE && stack.getMetadata() == 15 && (block instanceof IGrowable)) {
      if (((IGrowable) block).canGrow(world, pos, world.getBlockState(pos), world.isRemote))
        return label("GROW");
    }
    if (item == Items.FLINT_AND_STEEL || item == Items.FIRE_CHARGE) {
      // The same hit/edit/air tests as native 1.11 use-on; a sky miss never reaches this branch.
      if (block == Blocks.TNT
          || player.canPlayerEdit(pos.offset(face), face, stack)
              && world.isAirBlock(pos.offset(face))) return label("USE");
    }
    if (item instanceof ItemMonsterPlacer
        && validSpawnEgg(stack)
        && player.canPlayerEdit(pos.offset(face), face, stack)) return label("USE");
    if (item == Items.WATER_BUCKET || item == Items.LAVA_BUCKET) return label("EMPTY");
    if ((item instanceof ItemSeeds || item instanceof ItemSeedFood)
        && face == EnumFacing.UP
        && world.isAirBlock(pos.up())
        && (block == Blocks.FARMLAND || item == Items.NETHER_WART && block == Blocks.SOUL_SAND))
      return label("PLANT");
    if (item == Items.ENDER_EYE
        && block == Blocks.END_PORTAL_FRAME
        && !world.getBlockState(pos).getValue(BlockEndPortalFrame.EYE)) return label("PLACE");
    if (item == Items.END_CRYSTAL
        && (block == Blocks.OBSIDIAN || block == Blocks.BEDROCK)
        && world.isAirBlock(pos.up())
        && world.isAirBlock(pos.up(2))) return label("PLACE");
    if (item instanceof ItemBlock) {
      ItemBlock placed = (ItemBlock) item;
      if (placed.canPlaceBlockOnSide(world, pos, face, player, stack)) {
        Block plant = placed.getBlock();
        return label(
            plant instanceof BlockBush || plant instanceof BlockCactus || plant instanceof BlockReed
                ? "PLANT"
                : "PLACE");
      }
    }
    if ((item instanceof ItemHangingEntity) && face.getAxis().isHorizontal()) return label("HANG");
    if (item instanceof ItemSign
        || item instanceof ItemDoor
        || item instanceof ItemBed
        || item instanceof ItemRedstone
        || item == Items.REEDS
        || item == Items.FLOWER_POT
        || item == Items.BANNER
        || item == Items.FIREWORKS) return label("PLACE");
    return null;
  }

  private static String entityUse(EntityPlayer player, Entity target, ItemStack stack) {
    Item item = stack.getItem();
    if (target instanceof net.minecraft.entity.monster.EntityCreeper
        && item == Items.FLINT_AND_STEEL) return label("USE");
    if (target instanceof net.minecraft.entity.EntityAgeable
        && item instanceof ItemMonsterPlacer
        && validSpawnEgg(stack)
        && ItemMonsterPlacer.getNamedIdFrom(stack)
            .equals(net.minecraft.entity.EntityList.getKey(target))) return label("USE");
    if (ConsoleVehicle.isVehicle(target))
      return ConsoleVehicle.use(target, player.getRidingEntity(), stack);
    if (target instanceof EntityVillager && !((EntityVillager) target).isChild())
      return label("TRADE");
    if (target instanceof EntityItemFrame) {
      if (!((EntityItemFrame) target).getDisplayedItem().isEmpty()) return label("ROTATE");
      return stack.isEmpty() ? null : label("PLACE");
    }
    if (target instanceof EntityZombieVillager
        && ((EntityZombieVillager) target).isPotionActive(MobEffects.WEAKNESS)
        && item == Items.GOLDEN_APPLE
        && stack.getMetadata() == 0) return label("CURE");
    if (target instanceof EntityCow && item == Items.BUCKET) return label("MILK");
    if (target instanceof EntityMooshroom) {
      if (item == Items.BOWL && !((EntityMooshroom) target).isChild()) return label("MILK");
      if (item == Items.SHEARS && !((EntityMooshroom) target).isChild()) return label("SHEAR");
    }
    if (target instanceof EntitySheep) {
      EntitySheep sheep = (EntitySheep) target;
      if (item == Items.SHEARS && !sheep.getSheared() && !sheep.isChild()) return label("SHEAR");
      if (item == Items.DYE
          && !sheep.getSheared()
          && sheep.getFleeceColor().getDyeDamage() != stack.getMetadata()) return label("DYE");
    }
    if (target instanceof EntityWolf) {
      EntityWolf wolf = (EntityWolf) target;
      if (item == Items.BONE && !wolf.isTamed() && !wolf.isAngry()) return label("TAME");
      if (wolf.isTamed()) {
        if (item instanceof ItemFood
            && ((ItemFood) item).isWolfsFavoriteMeat()
            && wolf.getHealth() < wolf.getMaxHealth()) return label("HEAL");
        if (item == Items.DYE && wolf.getCollarColor().getDyeDamage() != stack.getMetadata())
          return label("DYECOLLAR");
        if (adultBreeding(wolf, stack)) return label("LOVEMODE");
        if (wolf.isOwner(player)) return label(wolf.isSitting() ? "FOLLOWME" : "SIT");
      }
    }
    if (target instanceof EntityOcelot) {
      EntityOcelot cat = (EntityOcelot) target;
      if (!cat.isTamed() && cat.isBreedingItem(stack)) return label("TAME");
      if (cat.isTamed() && cat.isOwner(player) && !cat.isBreedingItem(stack))
        return label(cat.isSitting() ? "FOLLOWME" : "SIT");
    }
    if (target instanceof EntityPig) {
      EntityPig pig = (EntityPig) target;
      if (player.getRidingEntity() == pig) return label("EXIT");
      if (pig.getSaddled()) return label("RIDE");
      if (item == Items.SADDLE && !pig.isChild()) return label("SADDLE");
    }
    if (target instanceof EntityAnimal && adultBreeding((EntityAnimal) target, stack))
      return label("LOVEMODE");
    return null;
  }

  private static boolean adultBreeding(EntityAnimal animal, ItemStack stack) {
    return !stack.isEmpty()
        && animal.getGrowingAge() == 0
        && !animal.isInLove()
        && animal.isBreedingItem(stack);
  }
}

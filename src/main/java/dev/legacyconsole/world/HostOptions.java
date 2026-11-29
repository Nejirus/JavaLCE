package dev.legacyconsole.world;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.network.HostState;
import java.util.UUID;
import net.minecraft.block.*;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.*;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.*;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.*;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** PS4 option IDs and authority checks, translated from the audited 1.17.1 implementation. */
public final class HostOptions extends WorldSavedData {
  public static final int OPEN = -1, TELEPORT_TO = 200, TELEPORT_HERE = 201;
  public static final String ID = "legacyconsole_host_options";
  private final NBTTagCompound players = new NBTTagCompound();
  private boolean tnt = true, immediateRespawn;
  private static final String[] RULES = {
    "doFireTick",
    null,
    "doDaylightCycle",
    "keepInventory",
    "doMobSpawning",
    "mobGriefing",
    "doMobLoot",
    "doTileDrops",
    "naturalRegeneration",
    "doWeatherCycle"
  };

  public HostOptions() {
    super(ID);
  }

  public HostOptions(String name) {
    super(name);
  }

  public static HostOptions get(MinecraftServer server) {
    World world = server.worldServerForDimension(0);
    HostOptions data = (HostOptions) world.getMapStorage().getOrLoadData(HostOptions.class, ID);
    if (data == null) {
      data = new HostOptions();
      world.getMapStorage().setData(ID, data);
    }
    return data;
  }

  @Override
  public void readFromNBT(NBTTagCompound tag) {
    tnt = !tag.hasKey("TNTExplodes") || tag.getBoolean("TNTExplodes");
    immediateRespawn = tag.getBoolean("ImmediateRespawn");
    players.merge(tag.getCompoundTag("Players"));
  }

  @Override
  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    tag.setInteger("Version", 1);
    tag.setBoolean("TNTExplodes", tnt);
    tag.setBoolean("ImmediateRespawn", immediateRespawn);
    tag.setTag("Players", players.copy());
    return tag;
  }

  public static boolean enabled(MinecraftServer server) {
    return server != null
        && server.worldServerForDimension(0) != null
        && !server.isHardcore()
        && server.worldServerForDimension(0).getWorldInfo().areCommandsAllowed()
        && !WorldPolicy.locked(server);
  }

  public static boolean owner(EntityPlayerMP p) {
    MinecraftServer s = p.getServer();
    return s.isSinglePlayer()
        ? p.getGameProfile().getName().equals(s.getServerOwner())
        : p.canUseCommand(4, "");
  }

  private NBTTagCompound flags(UUID id) {
    return players.getCompoundTag(id.toString());
  }

  private void store(UUID id, NBTTagCompound f) {
    players.setTag(id.toString(), f);
    markDirty();
  }

  private boolean moderator(EntityPlayerMP p) {
    return owner(p) || flags(p.getUniqueID()).getBoolean("moderator");
  }

  public static boolean allowed(EntityPlayerMP p, String key) {
    if (!enabled(p.getServer())) return true;
    NBTTagCompound f = get(p.getServer()).flags(p.getUniqueID());
    return !f.hasKey(key) || f.getBoolean(key);
  }

  public static boolean noExhaustion(EntityPlayer p) {
    return p instanceof EntityPlayerMP
        && enabled(p.getServer())
        && get(p.getServer()).flags(p.getUniqueID()).getBoolean("exhaustion");
  }

  public static boolean mayRequest(
      boolean enabled, boolean moderator, boolean self, boolean grant, int action) {
    if (action == OPEN) return true;
    if (!enabled) return false;
    if (action >= 0 && action <= 18 || action == TELEPORT_TO || action == TELEPORT_HERE)
      return moderator || grant && (action == TELEPORT_TO || action == TELEPORT_HERE);
    return action >= 100
        && action <= 112
        && (moderator || self && grant && (action == 107 || action == 108 || action == 109));
  }

  public static void request(EntityPlayerMP sender, int action, int value, UUID target) {
    HostOptions h = get(sender.getServer());
    if (enabled(sender.getServer())) h.apply(sender, action, value, target);
    LegacyConsole.NETWORK.sendTo(new HostState(h.snapshot(sender)), sender);
  }

  private void apply(EntityPlayerMP sender, int action, int value, UUID targetId) {
    MinecraftServer server = sender.getServer();
    boolean admin = moderator(sender);
    EntityPlayerMP target =
        targetId == null ? sender : server.getPlayerList().getPlayerByUUID(targetId);
    boolean self = target != null && target.getUniqueID().equals(sender.getUniqueID());
    String grant =
        action == 107
            ? "allowFly"
            : action == 108 ? "allowExhaustion" : action == 109 ? "allowInvisible" : "teleport";
    if (!mayRequest(true, admin, self, flags(sender.getUniqueID()).getBoolean(grant), action))
      return;
    if (action >= 0 && action < RULES.length && RULES[action] != null) {
      for (WorldServer w : DimensionManager.getWorlds())
        w.getGameRules().setOrCreateGameRule(RULES[action], String.valueOf(value != 0));
      return;
    }
    if (action == 1) {
      tnt = value != 0;
      markDirty();
      return;
    }
    WorldServer world = server.worldServerForDimension(0);
    switch (action) {
      case 12:
      case 13:
        for (WorldServer w : DimensionManager.getWorlds())
          w.setWorldTime(action == 12 ? 6000 : 18000);
        break;
      case 14:
        world.setSpawnPoint(sender.getPosition());
        break;
      case 15:
        if (value >= 0 && value <= 3) {
          EnumDifficulty difficulty = EnumDifficulty.getDifficultyEnum(value);
          server.setDifficultyForAllWorlds(difficulty);
          server
              .getPlayerList()
              .sendPacketToAllPlayers(
                  new net.minecraft.network.play.server.SPacketServerDifficulty(difficulty, false));
        }
        break;
      case 16:
        if (value >= 0 && value <= 2) {
          GameType mode = GameType.getByID(value);
          server.setGameType(mode);
          for (EntityPlayerMP p : server.getPlayerList().getPlayers()) p.setGameType(mode);
        }
        break;
      case 17:
        if (value >= 0 && value <= 2) {
          net.minecraft.world.storage.WorldInfo info = world.getWorldInfo();
          info.setCleanWeatherTime(value == 0 ? 6000 : 0);
          info.setRainTime(value == 0 ? 0 : 6000);
          info.setThunderTime(value == 0 ? 0 : 6000);
          info.setRaining(value != 0);
          info.setThundering(value == 2);
        }
        break;
      case 18:
        immediateRespawn = value != 0;
        markDirty();
        break;
      case TELEPORT_TO:
      case TELEPORT_HERE:
        if (target == null || self) return;
        EntityPlayerMP from = action == TELEPORT_TO ? sender : target,
            to = action == TELEPORT_TO ? target : sender;
        if (from.dimension != to.dimension)
          server
              .getPlayerList()
              .transferPlayerToDimension(
                  from,
                  to.dimension,
                  new net.minecraft.world.Teleporter(to.getServerWorld()) {
                    @Override
                    public void placeInPortal(net.minecraft.entity.Entity e, float yaw) {
                      e.setLocationAndAngles(
                          to.posX, to.posY, to.posZ, to.rotationYaw, to.rotationPitch);
                    }
                  });
        from.dismountRidingEntity();
        from.connection.setPlayerLocation(
            to.posX, to.posY, to.posZ, to.rotationYaw, to.rotationPitch);
        break;
      default:
        if (target != null && action >= 100 && action <= 112)
          playerOption(sender, target, action - 100, value, admin, self);
    }
  }

  private void playerOption(
      EntityPlayerMP sender,
      EntityPlayerMP target,
      int id,
      int value,
      boolean admin,
      boolean self) {
    NBTTagCompound f = flags(target.getUniqueID());
    boolean on = value != 0;
    if (id < 5) {
      if (!admin || owner(target)) return;
      f.setBoolean(
          new String[] {"build", "doors", "containers", "attackPlayers", "attackAnimals"}[id], on);
    } else if (id == 5) {
      if (!owner(sender) || owner(target)) return;
      f.setBoolean("moderator", on);
    } else if (id == 6) {
      if (!admin) return;
      f.setBoolean("teleport", on);
    } else if (id >= 7 && id <= 9) {
      String permission = new String[] {"allowFly", "allowExhaustion", "allowInvisible"}[id - 7],
          active = new String[] {"fly", "exhaustion", "invisible"}[id - 7];
      if (self) {
        if (!admin && !f.getBoolean(permission)) return;
        f.setBoolean(active, on);
      } else {
        if (!admin || owner(target)) return;
        f.setBoolean(permission, on);
        if (id == 7 || !on) f.setBoolean(active, on);
      }
    } else if (id == 10) {
      if (!admin || owner(target) || self) return;
      target.connection.disconnect(
          new TextComponentTranslation("multiplayer.disconnect.kicked").getUnformattedText());
      return;
    } else if (id == 11) {
      if (!admin || value < 0 || value > 2) return;
      target.setGameType(GameType.getByID(value));
      return;
    } else if (id == 12) {
      if (!admin) return;
      target.setSpawnChunk(target.getPosition(), true, target.dimension);
      return;
    }
    store(target.getUniqueID(), f);
    abilities(target);
  }

  private void abilities(EntityPlayerMP p) {
    NBTTagCompound f = flags(p.getUniqueID());
    boolean active = enabled(p.getServer());
    if (f.hasKey("fly")) {
      boolean fly = active ? f.getBoolean("fly") : p.isCreative() || p.isSpectator();
      if (p.capabilities.allowFlying != fly || !fly && p.capabilities.isFlying) {
        p.capabilities.allowFlying = fly;
        if (!fly) p.capabilities.isFlying = false;
        p.sendPlayerAbilities();
      }
    }
    if (f.hasKey("invisible"))
      p.setInvisible(
          active && f.getBoolean("invisible")
              || p.isPotionActive(MobEffects.INVISIBILITY)
              || p.isSpectator());
  }

  public NBTTagCompound snapshot(EntityPlayerMP viewer) {
    MinecraftServer server = viewer.getServer();
    WorldServer world = server.worldServerForDimension(0);
    NBTTagCompound tag = new NBTTagCompound();
    tag.setBoolean("enabled", enabled(server));
    tag.setBoolean("owner", owner(viewer));
    tag.setBoolean("admin", enabled(server) && moderator(viewer));
    tag.setUniqueId("viewer", viewer.getUniqueID());
    for (int i = 0; i < RULES.length; i++)
      if (RULES[i] != null) tag.setBoolean("rule" + i, world.getGameRules().getBoolean(RULES[i]));
    tag.setBoolean("rule1", tnt);
    tag.setBoolean("rule18", immediateRespawn);
    tag.setInteger("difficulty", world.getDifficulty().getDifficultyId());
    tag.setInteger("mode", world.getWorldInfo().getGameType().getID());
    tag.setInteger("weather", world.isThundering() ? 2 : world.isRaining() ? 1 : 0);
    NBTTagList list = new NBTTagList();
    for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
      NBTTagCompound item = flags(p.getUniqueID()).copy();
      item.setUniqueId("uuid", p.getUniqueID());
      item.setString("name", p.getGameProfile().getName());
      item.setInteger("colorIndex", Ps4PlayerColors.index(p));
      item.setBoolean("owner", owner(p));
      item.setInteger("mode", p.interactionManager.getGameType().getID());
      item.setBoolean("fly", p.capabilities.allowFlying);
      list.appendTag(item);
    }
    tag.setTag("players", list);
    return tag;
  }

  public static final class Events {
    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent e) {
      if (e.phase != TickEvent.Phase.END) return;
      MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
      if (s == null || s.worldServerForDimension(0) == null) return;
      HostOptions h = get(s);
      for (EntityPlayerMP p : new java.util.ArrayList<>(s.getPlayerList().getPlayers())) {
        h.abilities(p);
        if (h.immediateRespawn && enabled(s) && p.getHealth() <= 0 && !p.isSpectator())
          p.connection.processClientStatus(
              new net.minecraft.network.play.client.CPacketClientStatus(
                  net.minecraft.network.play.client.CPacketClientStatus.State.PERFORM_RESPAWN));
      }
    }

    @SubscribeEvent
    public void explosion(ExplosionEvent.Start e) {
      MinecraftServer s = e.getWorld().getMinecraftServer();
      if (!e.getWorld().isRemote && enabled(s) && !get(s).tnt) {
        net.minecraft.entity.Entity source =
            net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
                Explosion.class, e.getExplosion(), "exploder", "field_77283_e");
        if (source instanceof EntityTNTPrimed || source instanceof EntityMinecartTNT)
          e.setCanceled(true);
      }
    }

    @SubscribeEvent
    public void breakBlock(BlockEvent.BreakEvent e) {
      if (e.getPlayer() instanceof EntityPlayerMP
          && !allowed((EntityPlayerMP) e.getPlayer(), "build")) e.setCanceled(true);
    }

    @SubscribeEvent
    public void place(BlockEvent.PlaceEvent e) {
      if (e.getPlayer() instanceof EntityPlayerMP
          && !allowed((EntityPlayerMP) e.getPlayer(), "build")) e.setCanceled(true);
    }

    @SubscribeEvent
    public void use(PlayerInteractEvent.RightClickBlock e) {
      if (!(e.getEntityPlayer() instanceof EntityPlayerMP)) return;
      EntityPlayerMP p = (EntityPlayerMP) e.getEntityPlayer();
      Block b = e.getWorld().getBlockState(e.getPos()).getBlock();
      boolean door =
          b instanceof BlockDoor
              || b instanceof BlockTrapDoor
              || b instanceof BlockFenceGate
              || b instanceof BlockButton
              || b instanceof BlockLever;
      boolean container = e.getWorld().getTileEntity(e.getPos()) instanceof IInventory;
      if (door && !allowed(p, "doors")
          || container && !allowed(p, "containers")
          || !door && !container && !allowed(p, "build")) e.setCanceled(true);
      else if (!allowed(p, "build")) e.setUseItem(Event.Result.DENY);
    }

    private boolean forbidden(EntityPlayerMP p, net.minecraft.entity.Entity target) {
      return target instanceof EntityPlayer && !allowed(p, "attackPlayers")
          || target instanceof EntityAnimal && !allowed(p, "attackAnimals")
          || (target instanceof EntityHanging || target instanceof EntityArmorStand)
              && !allowed(p, "build");
    }

    @SubscribeEvent
    public void attack(AttackEntityEvent e) {
      if (e.getEntityPlayer() instanceof EntityPlayerMP
          && forbidden((EntityPlayerMP) e.getEntityPlayer(), e.getTarget())) e.setCanceled(true);
    }

    @SubscribeEvent
    public void ranged(net.minecraftforge.event.entity.living.LivingAttackEvent e) {
      net.minecraft.entity.Entity source = e.getSource().getEntity();
      if (source instanceof EntityPlayerMP
          && forbidden((EntityPlayerMP) source, e.getEntityLiving())) e.setCanceled(true);
    }

    @SubscribeEvent
    public void entityUse(PlayerInteractEvent.EntityInteract e) {
      if (e.getEntityPlayer() instanceof EntityPlayerMP) {
        EntityPlayerMP p = (EntityPlayerMP) e.getEntityPlayer();
        net.minecraft.entity.Entity t = e.getTarget();
        if (t instanceof IInventory && !allowed(p, "containers")
            || (t instanceof EntityHanging || t instanceof EntityArmorStand)
                && !allowed(p, "build")) e.setCanceled(true);
      }
    }

    @SubscribeEvent
    public void useItem(PlayerInteractEvent.RightClickItem e) {
      if (!(e.getEntityPlayer() instanceof EntityPlayerMP)
          || allowed((EntityPlayerMP) e.getEntityPlayer(), "build")) return;
      Item item = e.getItemStack().getItem();
      if (item instanceof ItemBlock
          || item instanceof ItemBucket
          || item instanceof ItemFlintAndSteel
          || item instanceof ItemFireball
          || item instanceof ItemMonsterPlacer
          || item instanceof ItemArmorStand
          || item instanceof ItemEndCrystal
          || item instanceof ItemBoat
          || item instanceof ItemMinecart) e.setCanceled(true);
    }
  }
}

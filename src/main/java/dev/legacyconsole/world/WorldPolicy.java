package dev.legacyconsole.world;

import java.io.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Immutable creation provenance. The permanent Survival lock is the user's stricter LCE option. */
public final class WorldPolicy extends WorldSavedData {
  public static final String ID = "legacyconsole_origin";
  private int createdMode;
  private boolean createdWithPrivileges;
  private boolean createdHardcore, createdFireSpreads=true;
  private int createdDifficulty=-1;
  private boolean hasExtendedOrigin;
  private static volatile Creation pending;

  private static final class Creation {
    final String folder;
    final WorldPolicy policy;
    Creation(String folder,WorldPolicy policy) {this.folder=folder;this.policy=policy;}
  }

  public static void prepareCreation(String folder,GameType mode,boolean privileges,
      boolean hardcore,EnumDifficulty difficulty,boolean fire) {
    WorldPolicy policy=new WorldPolicy();policy.createdMode=mode.getID();
    policy.createdWithPrivileges=privileges;policy.createdHardcore=hardcore;
    policy.createdDifficulty=(hardcore?EnumDifficulty.HARD:difficulty).getDifficultyId();
    policy.createdFireSpreads=fire;policy.hasExtendedOrigin=true;policy.markDirty();
    pending=new Creation(folder,policy);
  }

  public WorldPolicy() {
    super(ID);
  }

  public WorldPolicy(String name) {
    super(name);
  }

  private WorldPolicy(WorldInfo info) {
    this();
    createdMode = info.getGameType().getID();
    createdWithPrivileges = info.areCommandsAllowed();
    extend(info);
    markDirty();
  }

  public boolean locked() {
    return createdHardcore || ((createdMode == GameType.SURVIVAL.getID() || createdMode == GameType.NOT_SET.getID())
        && !createdWithPrivileges);
  }

  private void extend(WorldInfo info) {
    if(hasExtendedOrigin)return;
    createdHardcore=info.isHardcoreModeEnabled();
    createdDifficulty=(createdHardcore?EnumDifficulty.HARD:
        info.getDifficulty()==null?EnumDifficulty.NORMAL:info.getDifficulty()).getDifficultyId();
    createdFireSpreads=info.getGameRulesInstance().getBoolean("doFireTick");
    hasExtendedOrigin=true;markDirty();
  }

  public EnumDifficulty difficulty() {return EnumDifficulty.getDifficultyEnum(createdDifficulty);}
  public boolean hardcore() {return createdHardcore;}

  public void enforce(WorldInfo info) {
    if(!locked())return;
    info.setGameType(GameType.SURVIVAL);info.setAllowCommands(false);
    info.setHardcore(createdHardcore);info.setDifficulty(difficulty());info.setDifficultyLocked(true);
    info.getGameRulesInstance().setOrCreateGameRule("doFireTick",String.valueOf(createdFireSpreads));
  }

  public GameType createdMode() {
    return GameType.getByID(createdMode);
  }

  @Override
  public void readFromNBT(NBTTagCompound tag) {
    createdMode = tag.getInteger("CreatedGameType");
    createdWithPrivileges = tag.getBoolean("CreatedWithHostPrivileges");
    hasExtendedOrigin=tag.hasKey("CreatedDifficulty",99);
    if(hasExtendedOrigin) {
      createdDifficulty=tag.getInteger("CreatedDifficulty");
      createdHardcore=tag.getBoolean("CreatedHardcore");
      createdFireSpreads=tag.getBoolean("CreatedFireSpreads");
    }
  }

  @Override
  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    tag.setInteger("Version", 2);
    tag.setInteger("CreatedGameType", createdMode);
    tag.setBoolean("CreatedWithHostPrivileges", createdWithPrivileges);
    if(hasExtendedOrigin) {
      tag.setInteger("CreatedDifficulty",createdDifficulty);
      tag.setBoolean("CreatedHardcore",createdHardcore);
      tag.setBoolean("CreatedFireSpreads",createdFireSpreads);
    }
    return tag;
  }

  public static WorldPolicy get(World world) {
    MapStorage storage = world.getMapStorage();
    WorldPolicy policy = (WorldPolicy) storage.getOrLoadData(WorldPolicy.class, ID);
    if (policy == null) {
      Creation creation=pending;
      if(creation!=null && world.getMinecraftServer()!=null
          && creation.folder.equals(world.getMinecraftServer().getFolderName())) {
        policy=creation.policy;pending=null;
      } else policy = new WorldPolicy(world.getWorldInfo());
      storage.setData(ID, policy);
    }
    policy.extend(world.getWorldInfo());
    return policy;
  }

  public static WorldPolicy read(File folder, WorldInfo fallback) {
    File file = new File(folder, "data/" + ID + ".dat");
    if (file.isFile())
      try (InputStream in = new FileInputStream(file)) {
        WorldPolicy policy = new WorldPolicy();
        policy.readFromNBT(CompressedStreamTools.readCompressed(in).getCompoundTag("data"));
        policy.extend(fallback);
        return policy;
      } catch (IOException e) {
        throw new IllegalStateException("Unable to read this world's creation policy", e);
      }
    // Java saves predating this build have no creation history. Capture their
    // existing mode/cheats setting once, before any launch edits are committed.
    return new WorldPolicy(fallback);
  }

  public static void preserve(File folder, WorldPolicy policy) {
    File file = new File(folder, "data/" + ID + ".dat");
    if (file.exists()) {
      try(InputStream in=new FileInputStream(file)) {
        NBTTagCompound tag=CompressedStreamTools.readCompressed(in).getCompoundTag("data");
        if(tag.hasKey("CreatedDifficulty",99))return;
        WorldPolicy stored=new WorldPolicy();stored.readFromNBT(tag);
        stored.createdDifficulty=policy.createdDifficulty;stored.createdHardcore=policy.createdHardcore;
        stored.createdFireSpreads=policy.createdFireSpreads;stored.hasExtendedOrigin=true;policy=stored;
      } catch(IOException error) {throw new IllegalStateException("Unable to inspect the world's policy",error);}
    }
    file.getParentFile().mkdirs();
    NBTTagCompound root = new NBTTagCompound();
    root.setTag("data", policy.writeToNBT(new NBTTagCompound()));
    try (OutputStream out = new FileOutputStream(file)) {
      CompressedStreamTools.writeCompressed(root, out);
    } catch (IOException e) {
      throw new IllegalStateException("Unable to preserve this world's creation policy", e);
    }
  }

  public static boolean locked(MinecraftServer server) {
    return server != null
        && server.isSinglePlayer()
        && server.getEntityWorld() != null
        && get(server.getEntityWorld()).locked();
  }

  public static final class Enforcer {
    @SubscribeEvent
    public void load(WorldEvent.Load event) {
      World world = event.getWorld();
      if (world.isRemote
          || world.provider.getDimension() != 0
          || world.getMinecraftServer() == null
          || !world.getMinecraftServer().isSinglePlayer()) return;
      WorldPolicy policy = get(world);
      policy.enforce(world.getWorldInfo());
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
      if (event.phase != TickEvent.Phase.END) return;
      MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
      WorldServer world = DimensionManager.getWorld(0);
      if (world == null || server == null || !server.isSinglePlayer() || !get(world).locked())
        return;
      WorldPolicy policy=get(world);
      for(WorldServer dimension:DimensionManager.getWorlds()) {
        if(dimension.getWorldInfo().getDifficulty()!=policy.difficulty())
          server.setDifficultyForAllWorlds(policy.difficulty());
        policy.enforce(dimension.getWorldInfo());
      }
      // Its setter is client-only in 1.11; the backing permission field is common.
      net.minecraftforge.fml.relauncher.ReflectionHelper.setPrivateValue(
          net.minecraft.server.management.PlayerList.class,
          server.getPlayerList(),
          false,
          "commandsAllowedForAll",
          "field_72407_n");
      for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
        // Native Hardcore death permits spectating, never a return to playing Survival.
        if (player.interactionManager.getGameType() != GameType.SURVIVAL
            && !(policy.hardcore() && player.isSpectator()))
          player.setGameType(GameType.SURVIVAL);
        if (server.getPlayerList().getOppedPlayers().getEntry(player.getGameProfile()) != null)
          server.getPlayerList().removeOp(player.getGameProfile());
      }
    }

    @SubscribeEvent
    public void command(CommandEvent event) {
      if (event.getSender() instanceof EntityPlayerMP
          && event.getCommand() instanceof net.minecraft.command.CommandBase
          && ((net.minecraft.command.CommandBase) event.getCommand()).getRequiredPermissionLevel()
              > 0
          && locked(event.getSender().getServer())) {
        event.setCanceled(true);
        event
            .getSender()
            .sendMessage(
                new TextComponentString(
                    "Host privileges are permanently disabled for this Survival world."));
      }
    }
  }
}

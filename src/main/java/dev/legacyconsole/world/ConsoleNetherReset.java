package dev.legacyconsole.world;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.*;

/** Offline adaptation of mcps4155 McRegionLevelStorage and resetNetherPlayerPositions (0x2173e0). */
public final class ConsoleNetherReset {
  private static final String RESPAWN = "LegacyNetherResetSpawn";
  public ConsoleNetherReset() {}

  @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
  public void login(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent event) {
    if (!(event.player instanceof net.minecraft.entity.player.EntityPlayerMP)
        || !event.player.getEntityData().getBoolean(RESPAWN)) return;
    net.minecraft.entity.player.EntityPlayerMP player = (net.minecraft.entity.player.EntityPlayerMP) event.player;
    if (player.dimension != 0) return;
    net.minecraft.world.WorldServer world = player.getServerWorld();
    net.minecraft.util.math.BlockPos position = world.getTopSolidOrLiquidBlock(world.getSpawnPoint());
    while (position.getY() < world.getActualHeight() - 2
        && (!world.isAirBlock(position) || !world.isAirBlock(position.up()))) position = position.up();
    player.connection.setPlayerLocation(position.getX() + .5,position.getY(),position.getZ() + .5,player.rotationYaw,player.rotationPitch);
    player.fallDistance = 0;player.getEntityData().removeTag(RESPAWN);
  }

  /** Caller must close the world and region cache first. Originals are retained in the returned backup. */
  public static Path reset(Path directory) throws IOException {
    Path root = directory.toRealPath();
    Path level = root.resolve("level.dat"),nether = root.resolve("DIM-1"),fortress = root.resolve("data/Fortress.dat");
    rejectLink(level);rejectLink(nether);rejectLink(fortress);rejectLink(root.resolve("data"));
    NBTTagCompound data = read(level).getCompoundTag("Data");
    double x = data.getInteger("SpawnX") + .5,y = data.getInteger("SpawnY"),z = data.getInteger("SpawnZ") + .5;
    Map<Path,byte[]> replacements = new LinkedHashMap<>();
    for (String name : new String[] {"level.dat","level.dat_old"}) {
      Path file = root.resolve(name);rejectLink(file);
      if (!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)) continue;
      NBTTagCompound tag = read(file),world = tag.getCompoundTag("Data");
      if (world.hasKey("Player",10) && relocate(world.getCompoundTag("Player"),x,y,z)) replacements.put(file,encode(tag));
    }
    Path players = root.resolve("playerdata");rejectLink(players);
    if (Files.isDirectory(players,LinkOption.NOFOLLOW_LINKS))
      try (DirectoryStream<Path> files = Files.newDirectoryStream(players,"*.dat")) {
        for (Path file : files) {
          rejectLink(file);
          NBTTagCompound tag = read(file);
          if (relocate(tag,x,y,z)) replacements.put(file,encode(tag));
        }
      }
    List<Path> remove = new ArrayList<>();
    if (Files.exists(nether,LinkOption.NOFOLLOW_LINKS)) remove.add(nether);
    if (Files.exists(fortress,LinkOption.NOFOLLOW_LINKS)) remove.add(fortress);
    if (remove.isEmpty() && replacements.isEmpty()) return null;
    Path backups = root.resolve("legacy-nether-backups");rejectLink(backups);Files.createDirectories(backups);
    Path backup = Files.createDirectory(backups.resolve(java.time.Instant.now().toString().replace(':','-') + "-" + UUID.randomUUID().toString().substring(0,8)));
    Map<Path,Path> saved = new LinkedHashMap<>();List<Path> moved = new ArrayList<>();
    try {
      // Validate and copy every player/host record before moving any region data.
      for (Path file : replacements.keySet()) {
        Path copy = backup.resolve(root.relativize(file));Files.createDirectories(copy.getParent());
        Files.copy(file,copy);saved.put(file,copy);
      }
      for (Path file : remove) {
        Path target = backup.resolve(root.relativize(file));Files.createDirectories(target.getParent());
        Files.move(file,target,StandardCopyOption.ATOMIC_MOVE);moved.add(file);
      }
      for (Map.Entry<Path,byte[]> entry : replacements.entrySet()) replace(entry.getKey(),entry.getValue());
      Files.write(backup.resolve("reset-complete.txt"),
          ("Nether reset complete. Original dimension and affected player records are preserved here.\n").getBytes("UTF-8"));
      return backup;
    } catch (IOException failure) {
      for (Map.Entry<Path,Path> entry : saved.entrySet())
        try {replace(entry.getKey(),Files.readAllBytes(entry.getValue()));} catch (IOException rollback) {failure.addSuppressed(rollback);}
      Collections.reverse(moved);
      for (Path file : moved)
        try {Files.move(backup.resolve(root.relativize(file)),file,StandardCopyOption.ATOMIC_MOVE);} catch (IOException rollback) {failure.addSuppressed(rollback);}
      throw failure;
    }
  }

  private static boolean relocate(NBTTagCompound player,double x,double y,double z) {
    if (!player.hasKey("Dimension",99) || player.getInteger("Dimension") != -1) return false;
    // PS4 writes DBL_MAX to Y, then its loader chooses a valid Overworld spawn.
    // Java has no matching loader branch: persist that result explicitly.
    player.setInteger("Dimension",0);player.setTag("Pos",doubles(x,y,z));player.setTag("Motion",doubles(0,0,0));
    player.setFloat("FallDistance",0);player.setBoolean("Sleeping",false);player.setShort("SleepTimer",(short) 0);
    NBTTagCompound forge = player.getCompoundTag("ForgeData");forge.setBoolean(RESPAWN,true);player.setTag("ForgeData",forge);
    player.removeTag("RootVehicle");return true;
  }
  private static NBTTagList doubles(double... values) {
    NBTTagList list = new NBTTagList();for (double value : values) list.appendTag(new NBTTagDouble(value));return list;
  }
  private static void rejectLink(Path file) throws IOException {
    if (Files.isSymbolicLink(file)) throw new IOException("Cannot reset a world with a linked save path: " + file.getFileName());
  }
  private static NBTTagCompound read(Path file) throws IOException {
    try (InputStream input = Files.newInputStream(file)) {return CompressedStreamTools.readCompressed(input);}
  }
  private static byte[] encode(NBTTagCompound tag) throws IOException {
    ByteArrayOutputStream output = new ByteArrayOutputStream();CompressedStreamTools.writeCompressed(tag,output);return output.toByteArray();
  }
  private static void replace(Path file,byte[] bytes) throws IOException {
    Path temporary = Files.createTempFile(file.getParent(),"legacy-nether-reset-",".tmp");
    try {Files.write(temporary,bytes);Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
    finally {Files.deleteIfExists(temporary);}
  }
}

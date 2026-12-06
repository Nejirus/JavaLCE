package dev.legacyconsole.world;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.*;

/** Offline reset port from 1.11.2, adapted for Java 1.17 string dimension keys and POI storage. */
public final class ConsoleNetherReset {
  private static final String RESPAWN = "LegacyNetherResetSpawn";
  public ConsoleNetherReset() {}

  @net.minecraftforge.eventbus.api.SubscribeEvent
  public void login(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (!(event.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player)
        || !player.getPersistentData().getBoolean(RESPAWN) || player.level.dimension()!=net.minecraft.world.level.Level.OVERWORLD) return;
    var world=player.getLevel();var spawn=world.getSharedSpawnPos();
    var position=world.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn);
    while(position.getY()<world.getMaxBuildHeight()-2&&(!world.isEmptyBlock(position)||!world.isEmptyBlock(position.above())))position=position.above();
    player.connection.teleport(position.getX()+.5,position.getY(),position.getZ()+.5,player.getYRot(),player.getXRot());
    player.fallDistance=0;player.getPersistentData().remove(RESPAWN);
  }

  /** Caller must close the world and region cache first. Originals are retained in the returned backup. */
  public static Path reset(Path directory) throws IOException {
    Path root = directory.toRealPath();
    Path level = root.resolve("level.dat"),nether = root.resolve("DIM-1"),fortress = root.resolve("data/Fortress.dat");
    rejectLink(level);rejectLink(nether);rejectLink(fortress);rejectLink(root.resolve("data"));
    CompoundTag header=read(level);
    if(!header.contains("Data",10))throw new IOException("Missing world data in level.dat");
    CompoundTag data = header.getCompound("Data");
    double x = data.getInt("SpawnX") + .5,y = data.getInt("SpawnY"),z = data.getInt("SpawnZ") + .5;
    Map<Path,byte[]> replacements = new LinkedHashMap<>();
    for (String name : new String[] {"level.dat","level.dat_old"}) {
      Path file = root.resolve(name);rejectLink(file);
      if (!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)) continue;
      CompoundTag tag = read(file),world = tag.getCompound("Data");
      if (world.contains("Player",10) && relocate(world.getCompound("Player"),x,y,z)) replacements.put(file,encode(tag));
    }
    Path players = root.resolve("playerdata");rejectLink(players);
    if (Files.isDirectory(players,LinkOption.NOFOLLOW_LINKS))
      try (DirectoryStream<Path> files = Files.newDirectoryStream(players,"*.dat")) {
        for (Path file : files) {
          rejectLink(file);
          CompoundTag tag = read(file);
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

  private static boolean relocate(CompoundTag player,double x,double y,double z) {
    boolean nether=player.getString("Dimension").equals("minecraft:the_nether") || player.contains("Dimension",99)&&player.getInt("Dimension")==-1;
    boolean anchor=player.getString("SpawnDimension").equals("minecraft:the_nether");
    if(anchor)for(String key:new String[]{"SpawnDimension","SpawnX","SpawnY","SpawnZ","SpawnForced","SpawnAngle"})player.remove(key);
    if(!nether)return anchor;
    // PS4 writes DBL_MAX to Y, then its loader chooses a valid Overworld spawn.
    // Java has no matching loader branch: persist that result explicitly.
    player.putString("Dimension","minecraft:overworld");player.put("Pos",doubles(x,y,z));player.put("Motion",doubles(0,0,0));
    player.putFloat("FallDistance",0);player.putBoolean("Sleeping",false);player.putShort("SleepTimer",(short) 0);
    CompoundTag forge = player.getCompound("ForgeData");forge.putBoolean(RESPAWN,true);player.put("ForgeData",forge);
    player.remove("RootVehicle");player.putBoolean("FallFlying",false);
    for(String key:new String[]{"SleepingX","SleepingY","SleepingZ"})player.remove(key);return true;
  }
  private static ListTag doubles(double... values) {
    ListTag list = new ListTag();for (double value : values) list.add(DoubleTag.valueOf(value));return list;
  }
  private static void rejectLink(Path file) throws IOException {
    if (Files.isSymbolicLink(file)) throw new IOException("Cannot reset a world with a linked save path: " + file.getFileName());
  }
  private static CompoundTag read(Path file) throws IOException {
    try (InputStream input = Files.newInputStream(file)) {return NbtIo.readCompressed(input);}
  }
  private static byte[] encode(CompoundTag tag) throws IOException {
    ByteArrayOutputStream output = new ByteArrayOutputStream();NbtIo.writeCompressed(tag,output);return output.toByteArray();
  }
  private static void replace(Path file,byte[] bytes) throws IOException {
    Path temporary = Files.createTempFile(file.getParent(),"legacy-nether-reset-",".tmp");
    try {Files.write(temporary,bytes);Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
    finally {Files.deleteIfExists(temporary);}
  }
}

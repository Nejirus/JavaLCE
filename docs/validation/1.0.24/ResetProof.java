import dev.legacyconsole.world.ConsoleNetherReset;
import java.nio.file.*;import java.util.*;import java.security.*;
import net.minecraft.nbt.*;import net.minecraft.world.level.storage.LevelStorageSource;
public class ResetProof {
 static void check(boolean v,String s){if(!v)throw new AssertionError(s);}
 static String hash(Path p)throws Exception{StringBuilder s=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p)))s.append(String.format("%02x",b&255));return s.toString();}
 static CompoundTag player(String dimension){CompoundTag p=new CompoundTag();p.putString("Dimension",dimension);p.putInt("XpLevel",33);ListTag items=new ListTag();CompoundTag item=new CompoundTag();item.putString("id","minecraft:diamond");item.putByte("Count",(byte)64);item.putByte("Slot",(byte)0);items.add(item);p.put("Inventory",items);ListTag pos=new ListTag();for(double d:new double[]{100,64,-100})pos.add(DoubleTag.valueOf(d));p.put("Pos",pos);return p;}
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);net.minecraft.SharedConstants.tryDetectVersion();
  Map<Path,String> unchanged=new LinkedHashMap<>();
  for(String dim:new String[]{"region","DIM1"})if(Files.exists(root.resolve(dim)))try(var files=Files.walk(root.resolve(dim))){for(Path p:files.filter(Files::isRegularFile).toList())unchanged.put(p,hash(p));}
  CompoundTag data=NbtIo.readCompressed(root.resolve("level.dat").toFile());data.getCompound("Data").put("Player",player("minecraft:the_nether"));NbtIo.writeCompressed(data,root.resolve("level.dat").toFile());
  Path players=root.resolve("playerdata");Files.createDirectories(players);Path nether=players.resolve("00000000-0000-0000-0000-0000000000a1.dat"),end=players.resolve("00000000-0000-0000-0000-0000000000a2.dat");
  NbtIo.writeCompressed(player("minecraft:the_nether"),nether.toFile());NbtIo.writeCompressed(player("minecraft:the_end"),end.toFile());unchanged.put(end,hash(end));
  String original=hash(root.resolve("level.dat"));Path backup;
  try(var access=LevelStorageSource.createDefault(root.getParent()).createAccess(root.getFileName().toString())){backup=ConsoleNetherReset.reset(root);}
  check(backup!=null&&Files.isDirectory(backup.resolve("DIM-1")),"Missing real Nether backup");check(!Files.exists(root.resolve("DIM-1")),"Nether not removed");check(original.equals(hash(backup.resolve("level.dat"))),"Original host record changed");
  for(var e:unchanged.entrySet())check(e.getValue().equals(hash(e.getKey())),"Unrelated save data changed: "+e.getKey());
  for(CompoundTag p:new CompoundTag[]{NbtIo.readCompressed(nether.toFile()),NbtIo.readCompressed(root.resolve("level.dat").toFile()).getCompound("Data").getCompound("Player")}){
   check(p.getString("Dimension").equals("minecraft:overworld"),"Player not moved to Overworld");check(p.getInt("XpLevel")==33,"XP changed");check(p.getList("Inventory",10).getCompound(0).getByte("Count")==64,"Inventory changed");check(p.getCompound("ForgeData").getBoolean("LegacyNetherResetSpawn"),"Safe-spawn marker missing");
  }
  Files.writeString(Path.of("/workspace/scratch/nether124/reset-runtime-report.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","passed","backup",root.relativize(backup).toString(),"unrelated_files_unchanged",unchanged.size(),"nether_regions_backed_up",true,"host_and_player_relocated",true,"inventory_and_xp_preserved",true,"session_lock_held",true)));
  System.out.println("Real save reset passed; original Nether retained at "+backup);
 }
}

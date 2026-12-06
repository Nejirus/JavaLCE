package dev.legacyconsole.world;

import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import net.minecraft.nbt.*;
import org.junit.Test;

public class ConsoleNetherResetTest {
  private static CompoundTag player(int dimension) {
    CompoundTag tag = new CompoundTag();tag.putString("Dimension",dimension==-1?"minecraft:the_nether":dimension==1?"minecraft:the_end":"minecraft:overworld");
    tag.putString("InventoryProof","kept");tag.putInt("XpLevel",27);
    ListTag pos = new ListTag();for (double v : new double[] {100,40,-200}) pos.add(DoubleTag.valueOf(v));tag.put("Pos",pos);
    tag.put("RootVehicle",new CompoundTag());return tag;
  }
  private static void write(Path file,CompoundTag tag) throws Exception {
    Files.createDirectories(file.getParent());try(OutputStream out=Files.newOutputStream(file)){NbtIo.writeCompressed(tag,out);}
  }
  private static CompoundTag read(Path file) throws Exception {try(InputStream in=Files.newInputStream(file)){return NbtIo.readCompressed(in);}}
  private static void level(Path root) throws Exception {
    CompoundTag tag = new CompoundTag(),data = new CompoundTag();
    data.putInt("SpawnX",13);data.putInt("SpawnY",70);data.putInt("SpawnZ",-5);data.put("Player",player(-1));tag.put("Data",data);write(root.resolve("level.dat"),tag);
  }
  @Test public void resetPreservesOriginalsAndOnlyRelocatesNetherPlayers() throws Exception {
    Path root=Files.createTempDirectory("legacy-nether-reset-");level(root);
    Path region=root.resolve("DIM-1/region/r.0.0.mca");Files.createDirectories(region.getParent());Files.write(region,new byte[]{1,2,3});
    Path poi=root.resolve("DIM-1/poi/r.0.0.mca");Files.createDirectories(poi.getParent());Files.write(poi,new byte[]{7,8,9});
    Path end=root.resolve("DIM1/region/r.0.0.mca");Files.createDirectories(end.getParent());Files.write(end,new byte[]{4,5,6});
    write(root.resolve("data/Fortress.dat"),new CompoundTag());
    write(root.resolve("playerdata/nether.dat"),player(-1));write(root.resolve("playerdata/end.dat"),player(1));write(root.resolve("playerdata/overworld.dat"),player(0));
    byte[] original=Files.readAllBytes(root.resolve("level.dat")),endPlayer=Files.readAllBytes(root.resolve("playerdata/end.dat")),overworld=Files.readAllBytes(root.resolve("playerdata/overworld.dat"));
    Path backup=ConsoleNetherReset.reset(root);assertNotNull(backup);assertFalse(Files.exists(root.resolve("DIM-1")));assertFalse(Files.exists(root.resolve("data/Fortress.dat")));
    assertArrayEquals(new byte[]{1,2,3},Files.readAllBytes(backup.resolve("DIM-1/region/r.0.0.mca")));assertArrayEquals(original,Files.readAllBytes(backup.resolve("level.dat")));
    assertArrayEquals(new byte[]{7,8,9},Files.readAllBytes(backup.resolve("DIM-1/poi/r.0.0.mca")));
    assertArrayEquals(new byte[]{4,5,6},Files.readAllBytes(end));assertArrayEquals(endPlayer,Files.readAllBytes(root.resolve("playerdata/end.dat")));assertArrayEquals(overworld,Files.readAllBytes(root.resolve("playerdata/overworld.dat")));
    for(CompoundTag p:new CompoundTag[]{read(root.resolve("playerdata/nether.dat")),read(root.resolve("level.dat")).getCompound("Data").getCompound("Player")}) {
      assertEquals("minecraft:overworld",p.getString("Dimension"));assertEquals("kept",p.getString("InventoryProof"));assertEquals(27,p.getInt("XpLevel"));
      assertEquals(13.5,p.getList("Pos",6).getDouble(0),0);assertEquals(70,p.getList("Pos",6).getDouble(1),0);assertEquals(-4.5,p.getList("Pos",6).getDouble(2),0);assertFalse(p.contains("RootVehicle"));
    }
    assertNull("The option is a one-time reset",ConsoleNetherReset.reset(root));
  }
  @Test public void corruptPlayerDataAbortsBeforeAnyRegionIsMoved() throws Exception {
    Path root=Files.createTempDirectory("legacy-nether-corrupt-");level(root);Files.createDirectories(root.resolve("DIM-1"));Files.createDirectories(root.resolve("playerdata"));Files.write(root.resolve("playerdata/broken.dat"),new byte[]{0,1,2});
    byte[] original=Files.readAllBytes(root.resolve("level.dat"));
    try{ConsoleNetherReset.reset(root);fail("Expected corrupt NBT rejection");}catch(IOException expected){}
    assertTrue(Files.isDirectory(root.resolve("DIM-1")));assertArrayEquals(original,Files.readAllBytes(root.resolve("level.dat")));assertFalse(Files.exists(root.resolve("legacy-nether-backups")));
  }
  @Test public void linkedDimensionDirectoryIsRejectedBeforeWriting() throws Exception {
    Path root=Files.createTempDirectory("legacy-nether-link-"),other=Files.createTempDirectory("legacy-other-");level(root);Files.createSymbolicLink(root.resolve("DIM-1"),other);
    try{ConsoleNetherReset.reset(root);fail("Expected linked dimension rejection");}catch(IOException expected){assertTrue(expected.getMessage().contains("linked save path"));}
    assertTrue(Files.isSymbolicLink(root.resolve("DIM-1")));assertFalse(Files.exists(root.resolve("legacy-nether-backups")));
  }
  @Test public void netherRespawnAnchorsAreClearedWithoutMovingOverworldPlayers()throws Exception{
    Path root=Files.createTempDirectory("legacy-anchor-reset-");level(root);CompoundTag p=player(0);p.putString("SpawnDimension","minecraft:the_nether");p.putInt("SpawnX",24);p.putBoolean("SpawnForced",true);write(root.resolve("playerdata/anchor.dat"),p);
    ConsoleNetherReset.reset(root);CompoundTag after=read(root.resolve("playerdata/anchor.dat"));assertEquals("minecraft:overworld",after.getString("Dimension"));assertEquals(100,after.getList("Pos",6).getDouble(0),0);assertFalse(after.contains("SpawnDimension"));assertFalse(after.contains("SpawnForced"));assertEquals("kept",after.getString("InventoryProof"));
  }
  @Test public void missingWorldHeaderAbortsBeforeMovingRegions()throws Exception{
    Path root=Files.createTempDirectory("legacy-missing-world-");write(root.resolve("level.dat"),new CompoundTag());Files.createDirectory(root.resolve("DIM-1"));
    try{ConsoleNetherReset.reset(root);fail("Missing world header accepted");}catch(IOException expected){}assertTrue(Files.isDirectory(root.resolve("DIM-1")));assertFalse(Files.exists(root.resolve("legacy-nether-backups")));
  }
  @Test public void repeatedResetPreservesSeedsAndGenerationSettings()throws Exception{
    for(long seed:new long[]{0,12345,-23456,82944867}){
      Path root=Files.createTempDirectory("legacy-nether-seed-");level(root);CompoundTag level=read(root.resolve("level.dat")),data=level.getCompound("Data"),settings=new CompoundTag();
      data.putLong("RandomSeed",seed);settings.putLong("seed",seed);settings.putBoolean("generate_features",true);
      CompoundTag dimensions=new CompoundTag(),nether=new CompoundTag(),generator=new CompoundTag();
      generator.putString("type","legacyconsole:legacy_nether");generator.putLong("seed",seed);generator.putString("size","classic");generator.putString("biome_scale","small");generator.putBoolean("structures",true);
      nether.put("generator",generator);dimensions.put("minecraft:the_nether",nether);settings.put("dimensions",dimensions);data.put("WorldGenSettings",settings);write(root.resolve("level.dat"),level);
      for(int reset=0;reset<2;reset++){
        Path region=root.resolve("DIM-1/region/r.0.0.mca");Files.createDirectories(region.getParent());Files.write(region,new byte[]{1,2,3});
        assertNotNull(ConsoleNetherReset.reset(root));CompoundTag after=read(root.resolve("level.dat")).getCompound("Data");
        assertEquals(seed,after.getLong("RandomSeed"));assertEquals(settings,after.getCompound("WorldGenSettings"));
      }
    }
  }
}

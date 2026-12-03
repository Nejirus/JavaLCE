package dev.legacyconsole.world;

import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import net.minecraft.nbt.*;
import org.junit.Test;

public class ConsoleNetherResetTest {
  private static NBTTagCompound player(int dimension) {
    NBTTagCompound tag = new NBTTagCompound();tag.setInteger("Dimension",dimension);
    tag.setString("InventoryProof","kept");tag.setInteger("XpLevel",27);
    NBTTagList pos = new NBTTagList();for (double v : new double[] {100,40,-200}) pos.appendTag(new NBTTagDouble(v));tag.setTag("Pos",pos);
    tag.setTag("RootVehicle",new NBTTagCompound());return tag;
  }
  private static void write(Path file,NBTTagCompound tag) throws Exception {
    Files.createDirectories(file.getParent());try(OutputStream out=Files.newOutputStream(file)){CompressedStreamTools.writeCompressed(tag,out);}
  }
  private static NBTTagCompound read(Path file) throws Exception {try(InputStream in=Files.newInputStream(file)){return CompressedStreamTools.readCompressed(in);}}
  private static void level(Path root) throws Exception {
    NBTTagCompound tag = new NBTTagCompound(),data = new NBTTagCompound();
    data.setInteger("SpawnX",13);data.setInteger("SpawnY",70);data.setInteger("SpawnZ",-5);data.setTag("Player",player(-1));tag.setTag("Data",data);write(root.resolve("level.dat"),tag);
  }
  @Test public void resetPreservesOriginalsAndOnlyRelocatesNetherPlayers() throws Exception {
    Path root=Files.createTempDirectory("legacy-nether-reset-");level(root);
    Path region=root.resolve("DIM-1/region/r.0.0.mca");Files.createDirectories(region.getParent());Files.write(region,new byte[]{1,2,3});
    Path end=root.resolve("DIM1/region/r.0.0.mca");Files.createDirectories(end.getParent());Files.write(end,new byte[]{4,5,6});
    write(root.resolve("data/Fortress.dat"),new NBTTagCompound());
    write(root.resolve("playerdata/nether.dat"),player(-1));write(root.resolve("playerdata/end.dat"),player(1));write(root.resolve("playerdata/overworld.dat"),player(0));
    byte[] original=Files.readAllBytes(root.resolve("level.dat")),endPlayer=Files.readAllBytes(root.resolve("playerdata/end.dat")),overworld=Files.readAllBytes(root.resolve("playerdata/overworld.dat"));
    Path backup=ConsoleNetherReset.reset(root);assertNotNull(backup);assertFalse(Files.exists(root.resolve("DIM-1")));assertFalse(Files.exists(root.resolve("data/Fortress.dat")));
    assertArrayEquals(new byte[]{1,2,3},Files.readAllBytes(backup.resolve("DIM-1/region/r.0.0.mca")));assertArrayEquals(original,Files.readAllBytes(backup.resolve("level.dat")));
    assertArrayEquals(new byte[]{4,5,6},Files.readAllBytes(end));assertArrayEquals(endPlayer,Files.readAllBytes(root.resolve("playerdata/end.dat")));assertArrayEquals(overworld,Files.readAllBytes(root.resolve("playerdata/overworld.dat")));
    for(NBTTagCompound p:new NBTTagCompound[]{read(root.resolve("playerdata/nether.dat")),read(root.resolve("level.dat")).getCompoundTag("Data").getCompoundTag("Player")}) {
      assertEquals(0,p.getInteger("Dimension"));assertEquals("kept",p.getString("InventoryProof"));assertEquals(27,p.getInteger("XpLevel"));
      assertEquals(13.5,p.getTagList("Pos",6).getDoubleAt(0),0);assertEquals(70,p.getTagList("Pos",6).getDoubleAt(1),0);assertEquals(-4.5,p.getTagList("Pos",6).getDoubleAt(2),0);assertFalse(p.hasKey("RootVehicle"));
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
}

package dev.legacyconsole.worldgen;
import com.google.gson.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.*;
import java.util.*;
import java.util.jar.*;
import net.minecraft.init.*;
import net.minecraft.world.*;
import net.minecraft.world.biome.*;
import net.minecraft.world.gen.*;
import net.minecraft.world.gen.structure.*;
import dev.legacyconsole.worldgen.ps4.Ps4Population.Structure;
import net.minecraft.util.math.*;
public class VillageAudit {
 static final Gson GSON=new Gson();
 static World world(BiomeProvider source) throws Exception {
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);
  sun.misc.Unsafe unsafe=(sun.misc.Unsafe)f.get(null);
  World world=(World)unsafe.allocateInstance(WorldServer.class);
  WorldProvider provider=new WorldProviderSurface();
  f=WorldProvider.class.getDeclaredField("biomeProvider");f.setAccessible(true);f.set(provider,source);
  f=World.class.getDeclaredField("provider");f.setAccessible(true);f.set(world,provider);return world;
 }
 static JsonObject piece(StructureComponent p) {
   JsonObject v=new JsonObject();v.addProperty("type",p.getClass().getSimpleName());StructureBoundingBox b=p.getBoundingBox();v.add("box",GSON.toJsonTree(new int[]{b.minX,b.minY,b.minZ,b.maxX,b.maxY,b.maxZ}));v.addProperty("direction",p.getCoordBaseMode().getIndex());v.addProperty("depth",p.getComponentType());return v;
 }
 static JsonArray graph(World world,long seed,int x,int z) {
  Random r=new Random();MapGenBase.setupChunkSeed(seed,r,x,z);r.nextInt();
  StructureStart start=new MapGenVillage.Start(world,r,x,z,0);
  JsonArray out=new JsonArray();for(StructureComponent p:start.getComponents()) {
   out.add(piece(p));
  }return out;
 }
 public static void main(String[] args) throws Exception {
  if(args[0].equals("transform")) {
   dev.legacyconsole.bootstrap.LegacyStructureTransformer transformer=new dev.legacyconsole.bootstrap.LegacyStructureTransformer();
   try(JarOutputStream output=new JarOutputStream(Files.newOutputStream(Paths.get(args[1])))) {
    for(String suffix:new String[]{"","$House4Garden","$Church","$House1","$WoodHut","$Hall","$Field1","$Field2","$House2","$House3","$Torch","$Path"}) {
     String name="net.minecraft.world.gen.structure.StructureVillagePieces"+suffix;
     JarEntry entry=new JarEntry(name.replace('.','/')+".class");
     java.io.ByteArrayOutputStream data=new java.io.ByteArrayOutputStream();java.io.InputStream stream=VillageAudit.class.getClassLoader().getResourceAsStream(entry.getName());byte[] b=new byte[8192];int n;while((n=stream.read(b))>=0)data.write(b,0,n);stream.close();
     output.putNextEntry(new JarEntry(entry.getName()));output.write(transformer.transform(name,name,data.toByteArray()));output.closeEntry();
    }
   }return;
  }
  Bootstrap.register();JsonArray cases=new JsonArray(),temples=new JsonArray();
  for(Ps4WorldSize size:Ps4WorldSize.values())for(Ps4BiomeScale scale:Ps4BiomeScale.values())for(long seed:new long[]{0,9,12345,-23456,82944867}) {
   LegacyBiomeProvider source=new LegacyBiomeProvider(seed,new LegacyWorldSettings(size,scale));
   Ps4StructurePlacement placement=new Ps4StructurePlacement(seed,size,source.layers());World world=world(source);
   int half=size.blocks/32,spacing=placement.spacing(Structure.VILLAGE);List<ChunkPos> starts=new ArrayList<>();
   for(int gx=Math.floorDiv(-half,spacing);gx<=Math.floorDiv(half-1,spacing);gx++)for(int gz=Math.floorDiv(-half,spacing);gz<=Math.floorDiv(half-1,spacing);gz++) {
    ChunkPos c=placement.cell(Structure.VILLAGE,gx,gz);if(c!=null)starts.add(c);
   }
   starts.sort(Comparator.comparingInt(c->Math.min(half-Math.abs(c.chunkXPos),half-Math.abs(c.chunkZPos))));
   // Include the four closest candidates to an edge and the four farthest from it.
   Set<ChunkPos> selected=new LinkedHashSet<>();for(int i=0;i<Math.min(4,starts.size());i++) {selected.add(starts.get(i));selected.add(starts.get(starts.size()-1-i));}
   for(ChunkPos c:selected) {
    JsonObject v=new JsonObject();v.addProperty("worldSeed",seed);v.addProperty("width",size.blocks/16);v.addProperty("scale",scale.ordinal());v.addProperty("x",c.chunkXPos);v.addProperty("z",c.chunkZPos);
    int qx=c.chunkXPos*4-48,qz=c.chunkZPos*4-48;v.addProperty("qx",qx);v.addProperty("qz",qz);v.addProperty("qw",100);
    v.add("quarts",GSON.toJsonTree(source.layers().quartArea(qx,qz,100,100)));v.add("java",graph(world,seed,c.chunkXPos,c.chunkZPos));cases.add(v);
   }
   for(int gx=Math.floorDiv(-half,spacing);gx<=Math.floorDiv(half-1,spacing);gx++)for(int gz=Math.floorDiv(-half,spacing);gz<=Math.floorDiv(half-1,spacing);gz++) {
    ChunkPos c=placement.cell(Structure.SCATTERED,gx,gz);if(c==null)continue;
    int id=source.layers().blockBiome(c.chunkXPos*16+8,c.chunkZPos*16+8);String kind;
    if(id==2 || id==17)kind="desert";else if(id==21 || id==22)kind="jungle";else if(id==6)kind="swamp";else continue;
    Random random=new Random();MapGenBase.setupChunkSeed(seed,random,c.chunkXPos,c.chunkZPos);random.nextInt();
    StructureComponent temple=kind.equals("desert")?new ComponentScatteredFeaturePieces.DesertPyramid(random,c.chunkXPos*16,c.chunkZPos*16):kind.equals("jungle")?new ComponentScatteredFeaturePieces.JunglePyramid(random,c.chunkXPos*16,c.chunkZPos*16):new ComponentScatteredFeaturePieces.SwampHut(random,c.chunkXPos*16,c.chunkZPos*16);
    JsonObject v=new JsonObject();v.addProperty("worldSeed",seed);v.addProperty("width",size.blocks/16);v.addProperty("scale",scale.ordinal());v.addProperty("x",c.chunkXPos);v.addProperty("z",c.chunkZPos);v.addProperty("kind",kind);
    JsonObject shape=piece(temple);shape.addProperty("type","temple");v.add("java",shape);temples.add(v);
   }
   System.out.println("AUDIT "+size+" "+scale+" "+seed+" starts="+starts.size()+" checked="+selected.size());
  }
  Files.write(Paths.get(args[1]),GSON.toJson(cases).getBytes(StandardCharsets.UTF_8));
  Files.write(Paths.get(args[1]).resolveSibling("temples.json"),GSON.toJson(temples).getBytes(StandardCharsets.UTF_8));
 }
}

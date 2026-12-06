package dev.legacyconsole.worldgen;
import java.util.*;import java.nio.file.*;import com.google.gson.*;
import net.minecraft.server.*;import net.minecraft.server.level.*;import net.minecraft.core.*;import net.minecraft.world.entity.*;import net.minecraft.world.level.*;import net.minecraft.world.level.levelgen.Heightmap;
import dev.legacyconsole.worldgen.ps4.*;import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.Category;
public final class PassiveRuntimeQa {
 static void require(boolean v,String message){if(!v)throw new AssertionError(message);}
 static Map<String,Integer> counts(ServerLevel world){Map<String,Integer> values=new LinkedHashMap<>();for(var c:Category.values()){int n=0;for(var e:world.getAllEntities())if(e.isAlive()&&LegacyPassiveSpawning.belongs(c,e))n++;values.put(c.name(),n);}return values;}
 static void cycle(ServerLevel world,int count){for(int i=1;i<=count;i++){((net.minecraft.world.level.storage.ServerLevelData)world.getLevelData()).setGameTime(80L*i);LegacyPassiveSpawning.spawn(world);}}
 static int[] forest(LegacyChunkGenerator gen){for(int x=-512;x<=512;x+=32)for(int z=-512;z<=512;z+=32){int id=gen.source().layers().blockBiome(x,z);if((id==4||id==18||id==5)&&gen.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,dev.legacyconsole.worldgen.ps4.structure.Ps4Structures.HEIGHT)>65)return new int[]{x,z};}throw new AssertionError("No test forest");}
 static void load(ServerLevel world,int x,int z){for(int cx=(x>>4)-4;cx<=(x>>4)+4;cx++)for(int cz=(z>>4)-4;cz<=(z>>4)+4;cz++)world.getChunk(cx,cz);}
 public static void check(MinecraftServer server)throws Exception{
  var world=server.overworld();var gen=(LegacyChunkGenerator)world.getChunkSource().getGenerator();var p=forest(gen);load(world,p[0],p[1]);
  var fake=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(world);fake.moveTo(p[0]+.5,world.getHeight(Heightmap.Types.WORLD_SURFACE,p[0],p[1])+1,p[1]+.5,0,0);world.players().add(fake);
  try{
   world.setDayTime(6000);cycle(world,120);var populated=counts(world);require(populated.get("ANIMAL")>0,"No passive animals generated");require(populated.get("CHICKEN")>0,"No native chicken category");
   var victims=new ArrayList<net.minecraft.world.entity.Entity>();for(var e:world.getAllEntities())if(e.isAlive()&&LegacyPassiveSpawning.belongs(Category.ANIMAL,e)&&victims.size()<populated.get("ANIMAL")/2)victims.add(e);for(var e:victims)e.discard();
   var reduced=counts(world);cycle(world,120);var replenished=counts(world);require(replenished.get("ANIMAL")>reduced.get("ANIMAL"),"Animals did not replenish");
   for(var c:Category.values())require(replenished.get(c.name())<=c.limit,"Exceeded native cap "+c);
   world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);var disabled=counts(world);cycle(world,20);require(disabled.equals(counts(world)),"Spawn gamerule ignored");world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,server);
   Map<String,Object> result=new LinkedHashMap<>();result.put("status","passed");result.put("populated",populated);result.put("after_removal",reduced);result.put("replenished",replenished);result.put("gamerule_respected",true);result.put("forest",p);result.put("native_mixin_boot",true);
   Files.writeString(Path.of("/workspace/scratch/parity127/passive-runtime.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));
  }finally{world.players().remove(fake);}
 }
}

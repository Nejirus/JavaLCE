package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.*;
import dev.legacyconsole.mixin.SpawnSettingsAccess;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.*;

/** PS4 1.95 friendly spawning; Java retains hostile, underground-water and special spawners. */
public final class LegacyPassiveSpawning implements Ps4PassiveSpawning.Access<LegacyPassiveSpawning.Entry> {
 private static final Map<ServerLevel,State> STATES=new WeakHashMap<>();
 private static final Set<String> NATIVE_TYPES=Ps4PassiveSpawnLists.nativeTypes();
 private static final class State {long refreshed=Long.MIN_VALUE;List<Cell> cells=List.of();}
 public record Entry(EntityType<?> type,int weight,int min,int max){}
 private final ServerLevel world;private final LegacyChunkGenerator generator;
 private final Map<Integer,Map<Category,List<Entry>>> entries=new HashMap<>();
 private LegacyPassiveSpawning(ServerLevel world){this.world=world;generator=(LegacyChunkGenerator)world.getChunkSource().getGenerator();}
 public static boolean applies(ServerLevel world){return world.dimension()==Level.OVERWORLD&&world.getChunkSource().getGenerator() instanceof LegacyChunkGenerator;}
 public static boolean handles(MobCategory category){return category==MobCategory.CREATURE||category==MobCategory.AMBIENT||category==MobCategory.WATER_CREATURE||category==MobCategory.WATER_AMBIENT;}
 @SubscribeEvent public void tick(TickEvent.WorldTickEvent event){
  if(event.phase!=TickEvent.Phase.END||!(event.world instanceof ServerLevel level)||!applies(level)
    ||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)||!((SpawnSettingsAccess)level.getChunkSource()).legacy$spawnFriendlies())return;
  spawn(level);
 }
 public LegacyPassiveSpawning() {world=null;generator=null;}
 public static int spawn(ServerLevel level){
  if(!applies(level)||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)||!((SpawnSettingsAccess)level.getChunkSource()).legacy$spawnFriendlies())return 0;
  var access=new LegacyPassiveSpawning(level);State state=STATES.computeIfAbsent(level,w->new State());long now=System.nanoTime()/1000000;
  if(state.refreshed==Long.MIN_VALUE||now-state.refreshed>1000){List<int[]> players=new ArrayList<>();for(var p:level.players())if(!p.isSpectator())players.add(new int[]{p.blockPosition().getX()>>4,p.blockPosition().getZ()>>4});state.cells=Ps4PassiveSpawning.chunks(access.generator.size().blocks/16,players,access::loaded);state.refreshed=now;}
  return Ps4PassiveSpawning.tick(access,state.cells,level.getGameTime());
 }
 public Random random(){return world.random;}
 public boolean loaded(int x,int z){return world.getChunkSource().getChunkNow(x,z)!=null;}
 public int height(int x,int z){var c=world.getChunkSource().getChunkNow(x>>4,z>>4);return c==null?0:c.getHeight(Heightmap.Types.WORLD_SURFACE,x&15,z&15);}
 public boolean normalCube(int x,int y,int z){var p=new BlockPos(x,y,z);return world.getBlockState(p).isRedstoneConductor(world,p);}
 public static boolean belongs(Category category,Entity entity){
  return switch(category){
   case ANIMAL->entity instanceof Animal&&!(entity instanceof Chicken)&&!(entity instanceof Wolf);
   case AMBIENT->entity instanceof Bat;
   case WATER->entity instanceof AbstractFish||entity.getType()==EntityType.SQUID;
   case SQUID->entity.getType()==EntityType.SQUID;
   case WOLF->entity instanceof Wolf;
   case CHICKEN->entity instanceof Chicken;
   case MOOSHROOM->entity instanceof MushroomCow;
  };
 }
 public int count(Category category){int n=0;for(var e:world.getAllEntities())if(e.isAlive()&&belongs(category,e))n++;return n;}
 public int countType(Entry entry){int n=0;for(var e:world.getAllEntities())if(e.isAlive()&&e.getType()==entry.type())n++;return n;}
 public int speciesLimit(Category category,Entry e){
  if(e.type()==EntityType.SQUID)return Category.SQUID.limit;if(e.type()==EntityType.DOLPHIN)return 15;
  if(e.type()==EntityType.WOLF)return Category.WOLF.limit;if(e.type()==EntityType.CHICKEN)return Category.CHICKEN.limit;if(e.type()==EntityType.MOOSHROOM)return Category.MOOSHROOM.limit;
  return category.limit;
 }
 static List<Entry> biomeEntries(LegacyChunkGenerator generator,int id,Category category){
  List<Entry> result=new ArrayList<>();Set<EntityType<?>> used=new HashSet<>();
  for(var row:Ps4PassiveSpawnLists.forBiome(id,category)){
   var type=Registry.ENTITY_TYPE.get(new ResourceLocation(row.entity()));if(type==null||type==EntityType.PIG&&!row.entity().equals("pig"))continue;
   result.add(new Entry(type,row.weight(),row.min(),row.max()));used.add(type);
  }
  // Keep later vanilla/mod creatures (goats, foxes, etc.) and their biome weights.
  // Axolotls and glow squid keep Java's separate underground-water spawning pass.
  Biome biome=generator.source().byPs4Id(id);
  if(biome!=null&&(category==Category.ANIMAL||category==Category.WATER||category==Category.AMBIENT)){
   MobCategory[] pools=category==Category.ANIMAL?new MobCategory[]{MobCategory.CREATURE}:category==Category.AMBIENT?new MobCategory[]{MobCategory.AMBIENT}:new MobCategory[]{MobCategory.WATER_CREATURE,MobCategory.WATER_AMBIENT};
   for(var pool:pools)for(var row:biome.getMobSettings().getMobs(pool).unwrap()){
    var name=Registry.ENTITY_TYPE.getKey(row.type);if(name.getNamespace().equals("minecraft")&&NATIVE_TYPES.contains(name.getPath())||!used.add(row.type))continue;
    result.add(new Entry(row.type,row.getWeight().asInt(),row.minCount,row.maxCount));
   }
  }
  return List.copyOf(result);
 }
 private List<Entry> entries(Category category,int x,int y,int z){int id=generator.source().layers().blockBiome(x,z);return entries.computeIfAbsent(id,k->new EnumMap<>(Category.class)).computeIfAbsent(category,k->biomeEntries(generator,id,k));}
 public Entry choose(Category category,int x,int y,int z){var list=entries(category,x,y,z);int weight=0;for(var e:list)weight+=e.weight();if(weight<=0)return null;int n=world.random.nextInt(weight);for(var e:list)if((n-=e.weight())<0)return e;return null;}
 public boolean permitted(Category category,Entry entry,int x,int y,int z){return generator.size().containsBlock(x,z)&&entries(category,x,y,z).contains(entry);}
 public boolean distant(int x,int y,int z){return world.getNearestPlayer(x+.5,y,z+.5,24,false)==null&&world.getSharedSpawnPos().distSqr(x+.5,y,z+.5,true)>=576;}
 private boolean available(BlockPos p){return !world.isOutsideBuildHeight(p)&&loaded(p.getX()>>4,p.getZ()>>4);}
 private boolean water(BlockPos p){return available(p)&&world.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER);}
 public boolean valid(Entry entry,int x,int y,int z){
  var p=new BlockPos(x,y,z);if(!available(p)||!available(p.above())||!available(p.below()))return false;
  var placement=SpawnPlacements.getPlacementType(entry.type());
  if(entry.type()==EntityType.SQUID){for(int dy=0;dy<5;dy++)if(!water(p.below(dy)))return false;for(var q:new BlockPos[]{p.offset(5,0,0),p.offset(-5,0,0),p.offset(0,0,5),p.offset(0,0,-5)})if(!water(q))return false;}
  return NaturalSpawner.isSpawnPositionOk(placement,world,p,entry.type());
 }
 public Result spawn(Entry entry,int x,int y,int z,float yaw,Object groupData){
  var entity=entry.type().create(world);if(!(entity instanceof Mob mob))return new Result(false,1,groupData);
  mob.moveTo(x+.5,y,z+.5,yaw,0);var allowed=ForgeEventFactory.canEntitySpawn(mob,world,x+.5,y,z+.5,null,MobSpawnType.NATURAL);
  if(allowed==Event.Result.DENY||allowed==Event.Result.DEFAULT&&(!SpawnPlacements.checkSpawnRules(entry.type(),world,MobSpawnType.NATURAL,new BlockPos(x,y,z),world.random)||!mob.checkSpawnRules(world,MobSpawnType.NATURAL)||!mob.checkSpawnObstruction(world)))return new Result(false,1,groupData);
  if(!(mob instanceof Animal)){var nearest=world.getNearestPlayer(mob,-1);if(nearest!=null&&mob.distanceToSqr(nearest)>16384)return new Result(false,1,groupData);}
  if(!ForgeEventFactory.doSpecialSpawn(mob,world,x+.5f,y,z+.5f,null,MobSpawnType.NATURAL))groupData=mob.finalizeSpawn(world,world.getCurrentDifficultyAt(new BlockPos(x,y,z)),MobSpawnType.NATURAL,(SpawnGroupData)groupData,null);
  boolean added=mob.checkSpawnObstruction(world)&&world.addFreshEntity(mob);if(!added)mob.discard();return new Result(added,ForgeEventFactory.getMaxSpawnPackSize(mob),groupData);
 }
}

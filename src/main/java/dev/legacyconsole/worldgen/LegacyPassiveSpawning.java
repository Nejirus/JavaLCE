package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.*;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.eventhandler.Event;

/** Server-only adapter; ordinary worlds and other dimensions keep the original spawner. */
public final class LegacyPassiveSpawning implements Ps4PassiveSpawning.Access<LegacyPassiveSpawning.Entry> {
  private static final Map<WorldServer,State> STATES=new WeakHashMap<>();
  private static final Map<Integer,Map<Category,List<Entry>>> ENTRIES=new HashMap<>();
  private static final class State {
    long refreshed=Long.MIN_VALUE;
    List<Cell> cells=Collections.emptyList();
  }
  static final class Entry {
    final Ps4PassiveSpawnLists.Entry source;
    final Class<? extends EntityLiving> type;
    final Biome.SpawnListEntry nativeEntry;
    Entry(Ps4PassiveSpawnLists.Entry source,Class<? extends EntityLiving> type) {
      this.source=source;this.type=type;
      nativeEntry=new Biome.SpawnListEntry(type,source.weight,source.min,source.max);
    }
  }
  private final WorldServer world;
  private final Ps4WorldSize size;
  private LegacyPassiveSpawning(WorldServer world) {
    this.world=world;size=LegacyWorldSettings.forWorld(world).size;
  }

  /** Replaces the native WorldServer call, preserving the Java hostile spawning pass. */
  public static int spawn(WorldEntitySpawner original,WorldServer world,boolean hostile,boolean friendly,boolean animalTick) {
    if(!LegacyWorldType.isOverworld(world))
      return original.findChunksForSpawning(world,hostile,friendly,animalTick);
    if(!world.getGameRules().getBoolean("doMobSpawning"))return 0;
    int count=original.findChunksForSpawning(world,hostile,false,false);
    if(!friendly)return count;
    LegacyPassiveSpawning access=new LegacyPassiveSpawning(world);
    State state=STATES.computeIfAbsent(world,w->new State());
    long now=System.nanoTime()/1000000;
    if(state.refreshed==Long.MIN_VALUE || now-state.refreshed>1000) {
      List<int[]> players=new ArrayList<>();
      for(EntityPlayer player:world.playerEntities) if(!player.isSpectator())
        players.add(new int[]{MathHelper.floor(player.posX/16),MathHelper.floor(player.posZ/16)});
      state.cells=Ps4PassiveSpawning.chunks(access.size.blocks/16,players,access::loaded);
      state.refreshed=now;
    }
    return count+Ps4PassiveSpawning.tick(access,state.cells,world.getTotalWorldTime());
  }

  public Random random(){return world.rand;}
  public boolean loaded(int x,int z){return world.getChunkProvider().getLoadedChunk(x,z)!=null;}
  public int height(int x,int z){
    Chunk chunk=world.getChunkProvider().getLoadedChunk(x>>4,z>>4);
    return chunk==null?0:chunk.getHeight(new BlockPos(x,0,z));
  }
  private boolean available(BlockPos p){return p.getY()>=0&&p.getY()<256&&loaded(p.getX()>>4,p.getZ()>>4);}
  public boolean normalCube(int x,int y,int z){return world.getBlockState(new BlockPos(x,y,z)).isNormalCube();}
  public static boolean belongs(Category category,Entity entity) {
    switch(category) {
      case ANIMAL:return entity instanceof EntityAnimal && !(entity instanceof EntityChicken) && !(entity instanceof EntityWolf);
      case AMBIENT:return entity instanceof EntityAmbientCreature;
      case WATER:return entity instanceof EntityWaterMob;
      case WOLF:return entity instanceof EntityWolf;
      case CHICKEN:return entity instanceof EntityChicken;
      case MOOSHROOM:return entity instanceof EntityMooshroom;
      default:return false;
    }
  }
  public int count(Category category) {
    int n=0;for(Entity e:world.loadedEntityList)if(!e.isDead&&belongs(category,e))n++;return n;
  }
  public int countType(Entry entry) {
    int n=0;for(Entity e:world.loadedEntityList)if(!e.isDead&&e.getClass()==entry.type)n++;return n;
  }
  static List<Entry> entriesForBiome(int biome,Category category) {
    Map<Category,List<Entry>> categories=ENTRIES.computeIfAbsent(biome,id->new EnumMap<>(Category.class));
    if(categories.containsKey(category))return categories.get(category);
    List<Entry> entries=new ArrayList<>();
    for(Ps4PassiveSpawnLists.Entry source:Ps4PassiveSpawnLists.forBiome(biome,category)) {
      Class<? extends Entity> type=EntityList.getClass(new ResourceLocation(source.entity));
      if(type!=null&&EntityLiving.class.isAssignableFrom(type))
        entries.add(new Entry(source,type.asSubclass(EntityLiving.class)));
    }
    List<Entry> result=Collections.unmodifiableList(entries);categories.put(category,result);return result;
  }
  private List<Entry> entries(Category category,int x,int y,int z) {
    return entriesForBiome(Biome.getIdForBiome(world.getBiome(new BlockPos(x,y,z))),category);
  }
  public Entry choose(Category category,int x,int y,int z) {
    List<Entry> list=entries(category,x,y,z);int total=0;
    for(Entry e:list)total+=e.source.weight;
    if(total==0)return null;
    int value=world.rand.nextInt(total);
    for(Entry e:list)if((value-=e.source.weight)<0)return e;
    return null;
  }
  public boolean permitted(Category category,Entry entry,int x,int y,int z) {
    return size.containsBlock(x,z)&&entries(category,x,y,z).contains(entry);
  }
  public boolean distant(int x,int y,int z) {
    return !world.isAnyPlayerWithinRangeAt(x+.5,y,z+.5,24)
        && world.getSpawnPoint().distanceSq(x+.5,y,z+.5)>=576;
  }
  public boolean valid(Entry entry,int x,int y,int z) {
    BlockPos pos=new BlockPos(x,y,z);
    if(!available(pos)||!available(pos.up())||!available(pos.down()))return false;
    if(entry.type==EntitySquid.class) {
      for(int dy=0;dy<5;dy++)if(!liquid(pos.down(dy)))return false;
      for(BlockPos side:new BlockPos[]{pos.add(5,0,0),pos.add(-5,0,0),pos.add(0,0,5),pos.add(0,0,-5)})
        if(!liquid(side))return false;
      return !world.getBlockState(pos.up()).isNormalCube()&&world.getWorldBorder().contains(pos);
    }
    return WorldEntitySpawner.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND,world,pos);
  }
  private boolean liquid(BlockPos pos){return available(pos)&&world.getBlockState(pos).getMaterial().isLiquid();}
  public Result spawn(Entry entry,int x,int y,int z,float yaw,Object groupData) {
    EntityLiving mob;
    try {mob=entry.nativeEntry.newInstance(world);} catch(Exception error) {
      org.apache.logging.log4j.LogManager.getLogger("legacyconsole").error("Cannot create passive mob "+entry.source.entity,error);
      return new Result(false,1,groupData);
    }
    mob.setLocationAndAngles(x+.5,y,z+.5,yaw,0);
    Event.Result allowed=ForgeEventFactory.canEntitySpawn(mob,world,x+.5f,y,z+.5f);
    if(allowed==Event.Result.DENY || allowed==Event.Result.DEFAULT&&(!mob.getCanSpawnHere()||!mob.isNotColliding()))
      return new Result(false,1,groupData);
    // Native checkDespawn runs before protection; ordinary land animals already
    // persist in Java. New bats/squid must not be added beyond the 128-block range.
    if(mob instanceof EntityAmbientCreature || mob instanceof EntityWaterMob) {
      EntityPlayer nearest=world.getClosestPlayerToEntity(mob,-1);
      if(nearest!=null&&mob.getDistanceSqToEntity(nearest)>16384)return new Result(false,1,groupData);
    }
    if(!ForgeEventFactory.doSpecialSpawn(mob,world,x+.5f,y,z+.5f))
      groupData=mob.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(mob)),(IEntityLivingData)groupData);
    boolean added=mob.isNotColliding()&&world.spawnEntity(mob);
    if(!added)mob.setDead();
    return new Result(added,ForgeEventFactory.getMaxSpawnPackSize(mob),groupData);
  }
}

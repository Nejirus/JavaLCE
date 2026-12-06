package dev.legacyconsole.worldgen.ps4;

import java.util.*;
import java.util.function.BiPredicate;

/** NaturalMobSpawner::tick (PS4 1.95, 0x4a3ce0), restricted to friendly categories. */
public final class Ps4PassiveSpawning {
  private Ps4PassiveSpawning() {}

  public enum Category {
    ANIMAL(50, true, false), AMBIENT(20, false, false), WATER(20, false, false), SQUID(8, false, true),
    WOLF(8, true, true), CHICKEN(8, true, true), MOOSHROOM(2, true, true);
    public final int limit;
    public final boolean animal, single;
    Category(int limit, boolean animal, boolean single) {
      this.limit = limit; this.animal = animal; this.single = single;
    }
    public boolean due(long time) { return time % (animal ? 80 : 40) == 0; }
    public int speciesLimit() { return limit; }
  }

  public static final class Cell {
    public final int x, z;
    public final boolean edge;
    public Cell(int x, int z, boolean edge) { this.x=x; this.z=z; this.edge=edge; }
    public long key() { return (long)x & 0xffffffffL | (long)z << 32; }
    public long hash() {
      long h=0xcbf29ce484222325L;
      for(int value:new int[]{x,z}) for(int shift=0;shift<32;shift+=8)
        h=(h ^ (value >>> shift & 255))*0x100000001b3L;
      return h ^ h >>> 32;
    }
  }

  /** Dinkumware's FNV chunk hash, bucket insertion and 8x/2x rehash order. */
  private static final class PollMap {
    List<Cell> order=new ArrayList<>();
    final Set<Long> keys=new HashSet<>();
    int buckets=8;
    void insert(Cell cell) {
      if(!keys.add(cell.key())) return;
      insertOrdered(order,cell);
      if(order.size()>buckets) {
        buckets *= buckets<512 ? 8 : 2;
        List<Cell> old=order;order=new ArrayList<>();
        for(Cell item:old) insertOrdered(order,item);
      }
    }
    void insertOrdered(List<Cell> list,Cell cell) {
      long bucket=cell.hash() & buckets-1;
      for(int i=0;i<list.size();i++) if((list.get(i).hash() & buckets-1)==bucket) {
        list.add(i,cell);return;
      }
      list.add(cell);
    }
  }

  /** Players are already filtered for spectators; coordinates are chunk coordinates. */
  public static List<Cell> chunks(int width,List<int[]> players,BiPredicate<Integer,Integer> loaded) {
    PollMap map=new PollMap();
    for(int[] p:players) add(map,width,loaded,p[0],p[1],false);
    for(int r=1;r<=8;r++) for(int l=0;l<r*2;l++) for(int[] p:players) {
      add(map,width,loaded,p[0]-r+l,p[1]-r,r==8);
      add(map,width,loaded,p[0]+r,p[1]-r+l,r==8);
      add(map,width,loaded,p[0]+r-l,p[1]+r,r==8);
      add(map,width,loaded,p[0]-r,p[1]+r-l,r==8);
    }
    return Collections.unmodifiableList(map.order);
  }
  private static void add(PollMap map,int width,BiPredicate<Integer,Integer> loaded,int x,int z,boolean edge) {
    int half=width/2;
    if(x>=-half && z>=-half && x<half && z<half && loaded.test(x,z))
      map.insert(new Cell(x,z,edge));
  }

  /** The source amortizes 289 * 12 attempts across the cached polling set. */
  public static int[] budget(int chunks) {
    int attempts=chunks==0?12:3468/chunks;
    int group=Math.max(1,Math.min(4,attempts/3));
    return new int[]{Math.max(1,Math.min(3,attempts/group)),group};
  }

  public interface Access<E> {
    Random random();
    boolean loaded(int chunkX,int chunkZ);
    int height(int x,int z);
    boolean normalCube(int x,int y,int z);
    int count(Category category);
    int countType(E entry);
    default int speciesLimit(Category category,E entry) { return category.limit; }
    E choose(Category category,int x,int y,int z);
    boolean permitted(Category category,E entry,int x,int y,int z);
    boolean distant(int x,int y,int z);
    boolean valid(E entry,int x,int y,int z);
    Result spawn(E entry,int x,int y,int z,float yaw,Object groupData);
  }
  public static final class Result {
    public final boolean added;
    public final int clusterLimit;
    public final Object groupData;
    public Result(boolean added,int clusterLimit,Object groupData) {
      this.added=added;this.clusterLimit=clusterLimit;this.groupData=groupData;
    }
  }

  public static <E> int tick(Access<E> world,List<Cell> cells,long time) {
    int spawned=0;int[] budget=budget(cells.size());Random random=world.random();
    for(Category category:Category.values()) {
      if(!category.due(time))continue;
      int count=world.count(category);
      if(count>=category.limit)continue;
      categoryLoop: for(Cell cell:cells) {
        if(cell.edge || !world.loaded(cell.x,cell.z))continue;
        int sx=cell.x*16+random.nextInt(16),sz=cell.z*16+random.nextInt(16);
        int ceiling=(world.height(sx,sz)+1+15)/16*16;
        int sy=random.nextInt(ceiling>0?ceiling:256);
        if(world.normalCube(sx,sy,sz))continue;
        int cluster=0;
        for(int group=0;group<budget[0];group++) {
          int x=sx,y=sy,z=sz;E entry=null;Object groupData=null;
          for(int attempt=0;attempt<budget[1];attempt++) {
            x+=random.nextInt(6)-random.nextInt(6);
            y+=random.nextInt(1)-random.nextInt(1);
            z+=random.nextInt(6)-random.nextInt(6);
            if(!world.loaded(x>>4,z>>4))continue;
            if(entry==null && (entry=world.choose(category,x,y,z))==null)break;
            if(!world.permitted(category,entry,x,y,z) || !world.distant(x,y,z)
                || !world.valid(entry,x,y,z) || world.countType(entry)>=world.speciesLimit(category,entry))continue;
            Result result=world.spawn(entry,x,y,z,random.nextFloat()*360,groupData);
            groupData=result.groupData;
            if(!result.added)continue;
            spawned++;count++;cluster++;
            if(count>=category.limit)break categoryLoop;
            if(cluster>=result.clusterLimit)continue categoryLoop;
          }
        }
      }
    }
    return spawned;
  }
}

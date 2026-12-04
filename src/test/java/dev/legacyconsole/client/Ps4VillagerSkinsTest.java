package dev.legacyconsole.client;
import static org.junit.Assert.*;import org.junit.Test;import java.util.*;
public class Ps4VillagerSkinsTest {
 @Test public void unrelatedOverlaysAndIncompletePacksDoNotReplaceTheirJavaSkin() {
  var listener=new Ps4VillagerSkins();UUID id=new UUID(1,195);
  for(String source:new String[]{"native","custom","missing"}) {
   var resources=(net.minecraft.server.packs.resources.ResourceManager)java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),new Class<?>[]{net.minecraft.server.packs.resources.ResourceManager.class},(proxy,method,args)->{
    var path=(net.minecraft.resources.ResourceLocation)args[0];boolean variant=path.getPath().contains("ps4/villager/");
    if(variant&&source.equals("missing"))throw new java.io.FileNotFoundException();
    return new net.minecraft.server.packs.resources.SimpleResource(variant?"native":source,path,new java.io.ByteArrayInputStream(new byte[0]),null);
   });
   listener.onResourceManagerReload(resources);
   if(source.equals("native"))assertNotNull(Ps4VillagerSkins.texture(id));else assertNull(Ps4VillagerSkins.texture(id));
  }
 }

 @Test public void sixNativeChoicesRemainStableAcrossEntityReloads() {
  Set<Integer> seen=new HashSet<>();Random ids=new Random(195);
  for(int i=0;i<1000;i++){UUID id=new UUID(ids.nextLong(),ids.nextLong());int skin=Ps4VillagerSkins.skin(id);assertTrue(skin>=0&&skin<6);assertEquals(skin,Ps4VillagerSkins.skin(UUID.fromString(id.toString())));seen.add(skin);}
  assertEquals(Set.of(0,1,2,3,4,5),seen);
 }
}

package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;
import com.google.gson.*;
import java.io.*;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.resources.ResourceLocation;
import org.junit.Test;

public class Ps4PackResourcesTest {
  static final String ROOT="/assets/legacyconsole/";
  static Map<String,byte[]> pack(String name)throws Exception {
    Map<String,byte[]> files=new HashMap<>();
    try(ZipInputStream zip=new ZipInputStream(Ps4PackResourcesTest.class.getResourceAsStream(ROOT+"packs/"+dev.legacyconsole.client.ConsoleBuiltinPacks.resource(name)))) {
      ZipEntry entry;while((entry=zip.getNextEntry())!=null)assertNull(entry.getName(),files.put(entry.getName(),zip.readAllBytes()));
    }
    return files;
  }
  static String hex(byte[] data){StringBuilder out=new StringBuilder();for(byte b:data)out.append(String.format("%02x",b&255));return out.toString();}
  static JsonObject json(byte[] bytes){return new JsonParser().parse(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();}
  static ResourceManager resources(byte[] bytes) {
    return (ResourceManager)Proxy.newProxyInstance(Ps4PackResourcesTest.class.getClassLoader(),new Class<?>[]{ResourceManager.class},(proxy,method,args)->{
      if(!method.getName().equals("getResource"))throw new AssertionError(method);
      if(bytes==null)throw new FileNotFoundException("Default pack");
      return new SimpleResource("fixture",(ResourceLocation)args[0],new ByteArrayInputStream(bytes),null);
    });
  }
  @Test public void allFivePacksUse195ArtAndResolvableNativeMenuSkins()throws Exception {
    for(String slug:new String[]{"plastic","littlebigplanet","festive","candy","halloween2015"}) {
      Map<String,byte[]> files=pack(slug);
      assertEquals(7,json(files.get("pack.mcmeta")).getAsJsonObject("pack").get("pack_format").getAsInt());
      assertFalse(files.keySet().stream().anyMatch(s->s.contains("panorama")||s.contains("shaders/")));
      JsonObject menu=json(files.get("assets/legacyconsole/ps4_pack_menus.json"));
      assertEquals("Nejirus/mcps4",menu.get("repository").getAsString());
      assertEquals("37e258085773f11599cf0ffe29119926769554b7",menu.get("revision").getAsString());
      for(var metadata:files.entrySet())if(metadata.getKey().endsWith(".png.mcmeta")) {
        JsonObject info=json(metadata.getValue());if(!info.has("animation"))continue;
        JsonObject animation=info.getAsJsonObject("animation");if(!animation.has("frames"))continue;
        byte[] png=files.get(metadata.getKey().substring(0,metadata.getKey().length()-7));assertNotNull(metadata.getKey(),png);
        var header=java.nio.ByteBuffer.wrap(png);int width=header.getInt(16),height=header.getInt(20);
        int fw=animation.has("width")?animation.get("width").getAsInt():Math.min(width,height),fh=animation.has("height")?animation.get("height").getAsInt():Math.min(width,height);
        int count=(width/fw)*(height/fh);
        for(JsonElement frame:animation.getAsJsonArray("frames")) {int index=frame.isJsonPrimitive()?frame.getAsInt():frame.getAsJsonObject().get("index").getAsInt();assertTrue(slug+":"+metadata.getKey()+":"+index,index>=0&&index<count);}
      }
      for(var scene:new String[]{"LoadCreateJoinMenu1080","CreateWorldMenu1080","LoadMenu1080","LaunchMoreOptionsMenu1080","JoinMenu1080"})assertTrue(scene,menu.getAsJsonObject("scenes").has(scene));
      for(var entry:menu.getAsJsonObject("widgets").entrySet())checkTextures(entry.getValue(),files);
      JsonObject audit;try(InputStream in=getClass().getResourceAsStream(ROOT+slug+"_pack.json")){audit=json(in.readAllBytes());}
      for(var texture:audit.getAsJsonObject("textures").entrySet()) {
        String path=texture.getKey();assertNotNull(path,files.get(path));
        String digest=hex(MessageDigest.getInstance("SHA-256").digest(files.get(path)));
        assertEquals(path,texture.getValue().getAsJsonObject().get("sha256").getAsString(),digest);
      }
      if(slug.equals("littlebigplanet")||slug.equals("festive")||slug.equals("halloween2015")) {
        JsonObject information=json(files.get("assets/legacyconsole/pack_information.json"));
        JsonObject sounds=json(files.get("assets/legacyconsole/sounds.json"));
        for(var pool:information.getAsJsonObject("music").getAsJsonObject("pools").entrySet())for(JsonElement track:pool.getValue().getAsJsonArray()) {
          JsonObject event=sounds.getAsJsonObject(track.getAsString());assertNotNull(track.toString(),event);
          String asset=event.getAsJsonArray("sounds").get(0).getAsJsonObject().get("name").getAsString().replace("legacyconsole:","assets/legacyconsole/sounds/")+".ogg";
          assertNotNull(asset,files.get(asset));
        }
      }
    }
  }
  static void checkTextures(JsonElement node,Map<String,byte[]> files) {
    if(node.isJsonObject())for(var entry:node.getAsJsonObject().entrySet()) {
      if(entry.getKey().equals("texture"))assertNotNull(entry.getValue().getAsString(),files.get("assets/legacyconsole/textures/ps4/menus/"+entry.getValue().getAsString()+".png"));
      else checkTextures(entry.getValue(),files);
    } else if(node.isJsonArray())for(var entry:node.getAsJsonArray())checkTextures(entry,files);
  }
  @Test public void nativePackLabelsAndDefaultRestorationFollowResourceReload()throws Exception {
    ConsolePackPalette palette=new ConsolePackPalette();Ps4MenuArt art=new Ps4MenuArt();
    try {
      int i=0;for(String slug:new String[]{"festive","littlebigplanet","halloween2015"}) {
        Map<String,byte[]> files=pack(slug);palette.onResourceManagerReload(resources(files.get("assets/legacyconsole/plastic_ui_style.json")));art.onResourceManagerReload(resources(files.get("assets/legacyconsole/ps4_pack_menus.json")));
        assertEquals(new int[]{0xffb9c6e8,0xff92d143,0xff0f0f0f}[i++],ConsolePackPalette.color("FJ_Label_Black",0));
        assertTrue(ConsolePackPalette.active());assertNotNull(new Ps4MenuArt("JoinMenu",640,360));
      }
      palette.onResourceManagerReload(resources(null));art.onResourceManagerReload(resources(null));
      assertFalse(ConsolePackPalette.active());assertEquals(123,ConsolePackPalette.color("FJ_Label_Black",123));assertNotNull(new Ps4MenuArt("CreateWorldMenu",640,360));
    } finally {palette.onResourceManagerReload(resources(null));art.onResourceManagerReload(resources(null));}
  }
  @Test public void originalMobsAndAllChestShapesUseNativePackArtwork()throws Exception {
    for(String slug:new String[]{"plastic","littlebigplanet","festive","candy","halloween2015"}) {
      var files=pack(slug);
      for(String path:new String[]{"creeper/creeper","zombie/zombie","zombie/husk","spider/spider","spider/cave_spider","cow/cow","cow/brown_mooshroom","pig/pig","sheep/sheep","sheep/sheep_fur","wolf/wolf","chicken","skeleton/skeleton","enderman/enderman","blaze","ghast/ghast","slime/slime","iron_golem/iron_golem","chest/normal","chest/normal_left","chest/normal_right","chest/trapped","chest/trapped_left","chest/trapped_right","chest/ender"})
        assertNotNull(slug+":"+path,files.get("assets/minecraft/textures/entity/"+path+".png"));
      JsonObject audit;try(var in=getClass().getResourceAsStream(ROOT+slug+"_entities.json")){audit=json(in.readAllBytes());}
      for(var texture:audit.getAsJsonObject("textures").entrySet())
        assertEquals(slug+":"+texture.getKey(),texture.getValue().getAsJsonObject().get("sha256").getAsString(),hex(MessageDigest.getInstance("SHA-256").digest(files.get(texture.getKey()))));
      try(var in=getClass().getResourceAsStream(ROOT+slug+"_entity_supplement.json")) {
        for(var texture:json(in.readAllBytes()).getAsJsonObject("textures").entrySet())
          assertEquals(slug+":"+texture.getKey(),texture.getValue().getAsJsonObject().get("sha256").getAsString(),hex(MessageDigest.getInstance("SHA-256").digest(files.get(texture.getKey()))));
      }
      var brown=javax.imageio.ImageIO.read(new ByteArrayInputStream(files.get("assets/minecraft/textures/entity/cow/brown_mooshroom.png")));
      assertEquals(brown.getWidth(),2*brown.getHeight());
      var zombie=javax.imageio.ImageIO.read(new ByteArrayInputStream(files.get("assets/minecraft/textures/entity/zombie/zombie.png")));
      assertEquals(zombie.getWidth(),zombie.getHeight());
      int scale=zombie.getWidth()/64;
      // The new left leg uses the original mirrored right leg, including HD packs.
      for(int y=0;y<12*scale;y++)for(int x=0;x<4*scale;x++)
        assertEquals(zombie.getRGB(4*scale+x,20*scale+y),zombie.getRGB(24*scale-1-x,52*scale+y));
    }
  }
  @Test public void nativeAnimationArmorAndVillagerLayersAreComplete()throws Exception {
    for(String slug:new String[]{"plastic","littlebigplanet","festive","candy","halloween2015"}) {
      var files=pack(slug);JsonObject audit;
      try(var in=getClass().getResourceAsStream(ROOT+slug+"_completion23.json")){audit=json(in.readAllBytes());}
      for(var patch:audit.getAsJsonObject("patches").entrySet())assertEquals(slug+":"+patch.getKey(),patch.getValue().getAsJsonObject().get("sha256").getAsString(),hex(MessageDigest.getInstance("SHA-256").digest(files.get(patch.getKey()))));
      for(int layer=1;layer<=2;layer++)assertNotNull(files.get("assets/minecraft/textures/models/armor/netherite_layer_"+layer+".png"));
      Set<String> skins=new HashSet<>();for(int i=0;i<6;i++)skins.add(hex(MessageDigest.getInstance("SHA-256").digest(files.get("assets/legacyconsole/textures/ps4/villager/base_"+i+".png"))));
      if(slug.equals("littlebigplanet"))assertEquals(6,skins.size());
      for(String crop:new String[]{"carrots","potatoes","beetroots"})for(int stage=0;stage<4;stage++) {
        var image=javax.imageio.ImageIO.read(new ByteArrayInputStream(files.get("assets/minecraft/textures/block/"+crop+"_stage"+stage+".png")));boolean visible=false;
        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)visible|=(image.getRGB(x,y)>>>24)>127;
        assertTrue(slug+":"+crop+":"+stage,visible);
      }
      if(slug.equals("halloween2015"))for(String block:new String[]{"pink_wool","green_wool","poppy","dandelion","glowstone","cactus_side"})assertTrue(json(files.get("assets/minecraft/textures/block/"+block+".png.mcmeta")).getAsJsonObject("animation").getAsJsonArray("frames").size()>1);
    }
  }
  @Test public void suppliedModernContentIncludesNewBlocksItemsMobsAndIsolatedSmithingArt()throws Exception {
    for(String slug:new String[]{"candy","festive","plastic","littlebigplanet","halloween2015"}) {
      var files=pack(slug);
      for(String path:new String[]{"block/copper_block.png","block/amethyst_block.png","item/netherite_ingot.png","item/spyglass.png","entity/axolotl/axolotl_blue.png","entity/piglin/piglin.png","entity/piglin/zombified_piglin.png"})assertNotNull(slug+":"+path,files.get("assets/minecraft/textures/"+path));
      assertTrue(json(files.get("assets/legacyconsole/ps4_pack_menus.json")).getAsJsonObject("widgets").has("skinHDGraphics:FJ_Panel9Grid"));assertNotNull(files.get("assets/legacyconsole/textures/modern/smithing/slot.png"));
    }
  }
}

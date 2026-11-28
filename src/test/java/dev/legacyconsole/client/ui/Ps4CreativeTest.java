package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.world.*;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import org.junit.*;
import static org.junit.Assert.*;

public class Ps4CreativeTest {
 @BeforeClass public static void bootstrap(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
 private JsonObject data()throws Exception{
  try(var r=new InputStreamReader(getClass().getResourceAsStream("/ps4/creative114-native.json"),StandardCharsets.UTF_8)){return new JsonParser().parse(r).getAsJsonObject();}
 }
 private ItemStack item(JsonArray values,Item type){
  if(values.get(0).getAsInt()==0)return ItemStack.EMPTY;
  var s=new ItemStack(values.get(0).getAsInt()==2?Items.DIRT:type,values.get(1).getAsInt());
  int tag=values.get(3).getAsInt();if(tag!=0)s.getOrCreateTag().putInt("native_identity",tag);return s;
 }
 @Test public void destinationsMatchTheOriginalPs4Search()throws Exception{
  var rows=data().getAsJsonArray("destinations");assertEquals(32,rows.size());
  for(var node:rows){var r=node.getAsJsonObject();var taken=r.getAsJsonArray("taken");Item type=taken.get(2).getAsInt()==16?Items.SNOWBALL:Items.STONE;
   var bar=new ArrayList<ItemStack>();for(var b:r.getAsJsonArray("bar"))bar.add(item(b.getAsJsonArray(),type));
   int actual=Ps4CreativeHotbar.findRoom(bar,item(taken,type));
   assertEquals(r.toString(),r.get("found").getAsBoolean()?r.get("target").getAsInt():-1,actual);
   if(!r.get("found").getAsBoolean())assertEquals(r.get("previous"),r.get("target"));
  }
 }
 @Test public void creativeOverrideMatchesNativeContextDecisions()throws Exception{
  var rows=data().getAsJsonArray("footers");assertEquals(24,rows.size());
  for(var node:rows){var r=node.getAsJsonObject();var a=Ps4CreativePrompts.override(r.get("section").getAsInt(),r.get("item").getAsBoolean(),r.get("stackable").getAsBoolean(),r.get("base_cross").getAsInt());
   assertEquals(r.get("cross").getAsInt(),a.cross());assertEquals(r.get("square").getAsInt(),a.square());assertEquals(r.get("triangle").getAsInt(),a.triangle());
  }
 }
 @Test public void labelsComeFromThePs4TooltipEnumTable()throws Exception{
  for(var row:data().getAsJsonObject("labels").entrySet())assertEquals(row.getValue().getAsString(),Ps4CreativePrompts.label(Integer.parseInt(row.getKey())));
 }
 @Test public void takingCopiesTagsAndHonorsOneSixteenAndSixtyFourLimits(){
  for(Item type:List.of(Items.STONE,Items.SNOWBALL,Items.DIAMOND_SWORD)){
   var icon=new ItemStack(type);icon.getOrCreateTag().putString("custom","preserved");
   var one=Ps4CreativeHotbar.take(icon,false);var all=Ps4CreativeHotbar.take(icon,true);
   assertEquals(1,one.getCount());assertEquals(type.getMaxStackSize(),all.getCount());assertTrue(ItemStack.tagMatches(icon,all));
   all.getOrCreateTag().putString("custom","changed");assertEquals("preserved",icon.getTag().getString("custom"));
  }
 }
 @Test public void fullBarSearchNeverReplacesAnyItem(){
  var bar=new ArrayList<ItemStack>();for(int i=0;i<9;i++){var s=new ItemStack(Items.DIRT,64);s.getOrCreateTag().putInt("slot",i);bar.add(s);}
  var before=bar.stream().map(s->s.save(new net.minecraft.nbt.CompoundTag()).toString()).toList();
  assertEquals(-1,Ps4CreativeHotbar.findRoom(bar,new ItemStack(Items.STONE,64)));
  assertEquals(before,bar.stream().map(s->s.save(new net.minecraft.nbt.CompoundTag()).toString()).toList());
 }
 @Test public void hotbarAndOutsideActionsFollowTheCarriedStack(){
  var storage=new SimpleContainer(2);var hotbar=new Slot(storage,0,0,0);hotbar.index=50;
  assertEquals(-1,Ps4CreativePrompts.actions(null,ItemStack.EMPTY,null,true).cross());
  assertEquals(-1,Ps4CreativePrompts.actions(hotbar,ItemStack.EMPTY,null,false).cross());
  storage.setItem(0,new ItemStack(Items.STONE,3));assertEquals(3,Ps4CreativePrompts.actions(hotbar,ItemStack.EMPTY,null,false).cross());
  assertEquals(12,Ps4CreativePrompts.actions(hotbar,new ItemStack(Items.DIRT),null,false).cross());
  assertEquals(8,Ps4CreativePrompts.actions(hotbar,new ItemStack(Items.STONE,10),null,false).cross());
  storage.setItem(0,new ItemStack(Items.STONE,63));assertEquals(6,Ps4CreativePrompts.actions(hotbar,new ItemStack(Items.STONE,10),null,false).cross());
  storage.setItem(0,new ItemStack(Items.STONE,64));assertEquals(-1,Ps4CreativePrompts.actions(hotbar,new ItemStack(Items.STONE),null,false).cross());
  assertEquals(9,Ps4CreativePrompts.actions(null,new ItemStack(Items.STONE),null,true).cross());
  assertEquals(11,Ps4CreativePrompts.actions(null,new ItemStack(Items.STONE,64),null,true).cross());
  assertEquals(-1,Ps4CreativePrompts.actions(null,new ItemStack(Items.STONE,64),null,false).cross());
 }
}

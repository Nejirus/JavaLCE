package dev.legacyconsole.client.ui;
import com.google.gson.*;import java.nio.file.*;import java.util.*;import java.security.*;import java.io.*;
import net.minecraft.client.*;import net.minecraft.client.gui.screens.*;import net.minecraft.client.gui.screens.inventory.InventoryScreen;import net.minecraft.client.resources.PackResourcesAdapterV4;import net.minecraft.resources.ResourceLocation;import net.minecraft.core.*;import net.minecraft.world.*;import net.minecraft.world.entity.*;import net.minecraft.world.level.*;import net.minecraft.world.level.levelgen.*;import net.minecraft.world.level.levelgen.flat.*;import net.minecraft.world.item.*;import net.minecraft.network.chat.*;import com.mojang.blaze3d.platform.NativeImage;import com.mojang.blaze3d.vertex.PoseStack;
import dev.legacyconsole.client.*;import dev.legacyconsole.client.loading.ConsoleStartup;
import net.minecraftforge.fml.common.Mod;import net.minecraftforge.event.TickEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="legacyconsole") public final class MobAudit22Qa {
 static final MobAudit22Qa INSTANCE=new MobAudit22Qa();static final Path OUT=Path.of("/workspace/scratch/entities22/all-mobs");
 static final String[] TITLES={"Plastic","LittleBigPlanet","Halloween2015","Candy","Festive"};static final String[] SLUGS={"plastic","littlebigplanet","halloween2015","candy","festive"};
 final List<Map<String,String>> records=new ArrayList<>();int typeCount,sampleCount;

 int stage,ticks,frames,pack,page,verified,chests;boolean done;java.util.concurrent.CompletableFuture<Void> reload;final List<String> captures=new ArrayList<>();
 static void check(boolean b,String text){if(!b)throw new AssertionError(text);}
 static String hash(byte[] bytes)throws Exception {var d=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder out=new StringBuilder();for(byte b:d)out.append(String.format("%02x",b&255));return out.toString();}
 byte[] resource(Minecraft mc,String path)throws Exception {try(var res=mc.getResourceManager().getResource(path.startsWith("assets/")?new ResourceLocation(path.split("/",3)[1],path.split("/",3)[2]):new ResourceLocation("minecraft",path));var in=res.getInputStream()){return in.readAllBytes();}}
 void verify(Minecraft mc)throws Exception {
  for(String suffix:new String[]{"_entities.json","_entity_supplement.json"})try(var in=getClass().getResourceAsStream("/assets/legacyconsole/"+SLUGS[pack]+suffix)) {
   var json=new JsonParser().parse(new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures");
   for(var entry:json.entrySet()){check(hash(resource(mc,entry.getKey())).equals(entry.getValue().getAsJsonObject().get("sha256").getAsString()),"Active resource mismatch "+SLUGS[pack]+":"+entry.getKey());verified++;}
  }
  for(String kind:new String[]{"normal","trapped","ender"})for(String half:kind.equals("ender")?new String[]{"single"}:new String[]{"single","left","right"}) {
   String src=kind.equals("normal")?(half.equals("single")?"chest":"largechest"):kind.equals("ender")?"enderchest":half.equals("single")?"trapped":"trapped_double";
   try(var in=Files.newInputStream(Path.of("/workspace/scratch/entities22/native/"+SLUGS[pack]+"-"+src+".png"));var fixed=half.equals("single")?PackResourcesAdapterV4.fixSingleChest(in):half.equals("left")?PackResourcesAdapterV4.fixLeftChest(in):PackResourcesAdapterV4.fixRightChest(in);var expected=NativeImage.read(fixed);var actual=NativeImage.read(new ByteArrayInputStream(resource(mc,"textures/entity/chest/"+kind+(half.equals("single")?"":"_"+half)+".png")))) {
    check(expected.getWidth()==actual.getWidth()&&expected.getHeight()==actual.getHeight(),"Chest dimensions");for(int y=0;y<actual.getHeight();y++)for(int x=0;x<actual.getWidth();x++)check(expected.getPixelRGBA(x,y)==actual.getPixelRGBA(x,y),"Chest UV differs from vanilla adapter "+SLUGS[pack]+":"+kind+":"+half+":"+x+":"+y);chests++;
   }
  }
 }
 void create(Minecraft mc){var registries=RegistryAccess.builtin();Properties props=new Properties();props.setProperty("level-seed","22");props.setProperty("generate-structures","false");var gen=WorldGenSettings.create(registries,props);var flat=FlatLevelGeneratorSettings.getDefault(registries.ownedRegistryOrThrow(Registry.BIOME_REGISTRY)).withStructureSettings(new StructureSettings(Optional.empty(),Map.of()));gen=new WorldGenSettings(22,false,false,WorldGenSettings.withOverworld(registries.ownedRegistryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),gen.dimensions(),new FlatLevelSource(flat)));mc.createLevel("entities22",new LevelSettings("Entity texture QA",GameType.CREATIVE,false,Difficulty.PEACEFUL,true,new GameRules(),DataPackConfig.DEFAULT),registries,gen);}
 void choose(Minecraft mc){mc.setScreen(null);var repo=mc.getResourcePackRepository();repo.reload();List<String> ids=new ArrayList<>();for(var p:repo.getSelectedPacks())if(p.isRequired())ids.add(p.getId());ids.add("file/"+ConsoleBuiltinPacks.filename(TITLES[pack]));repo.setSelected(ids);mc.options.resourcePacks.clear();mc.options.resourcePacks.addAll(ids.stream().filter(s->s.startsWith("file/")).toList());mc.options.save();reload=mc.reloadResourcePacks();stage=4;ticks=0;}
 void show(Minecraft mc)throws Exception {org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(),2,2);verify(mc);page=0;mc.setScreen(new Preview(mc));frames=ticks=0;stage=2;}
 final class Preview extends Screen {
  final List<LivingEntity> entities=new ArrayList<>();final List<String> labels=new ArrayList<>();
  void add(Minecraft mc,EntityType<?> type,String label,net.minecraft.nbt.CompoundTag tag){
   var e=type.create(mc.level);if(!(e instanceof Mob mob))return;
   if(tag!=null)mob.readAdditionalSaveData(tag);
   entities.add(mob);labels.add(label);
  }
  net.minecraft.nbt.CompoundTag tag(String key,int value){var tag=new net.minecraft.nbt.CompoundTag();tag.putInt(key,value);return tag;}
  net.minecraft.nbt.CompoundTag tag(String key,String value){var tag=new net.minecraft.nbt.CompoundTag();tag.putString(key,value);return tag;}
  Preview(Minecraft mc){super(new TextComponent("All mobs QA"));
   for(var type:Registry.ENTITY_TYPE)if(type!=EntityType.PLAYER&&type!=EntityType.FISHING_BOBBER)add(mc,type,Registry.ENTITY_TYPE.getKey(type).getPath(),null);
   typeCount=entities.size();
   for(int i=0;i<11;i++)add(mc,EntityType.CAT,"cat type "+i,tag("CatType",i));
   for(int i=0;i<7;i++)add(mc,EntityType.HORSE,"horse coat "+i,tag("Variant",i));
   for(int i=1;i<5;i++)add(mc,EntityType.HORSE,"horse markings "+i,tag("Variant",i<<8));
   for(int i=0;i<5;i++)add(mc,EntityType.AXOLOTL,"axolotl "+i,tag("Variant",i));
   for(int i=0;i<4;i++)add(mc,EntityType.LLAMA,"llama "+i,tag("Variant",i));
   for(int i:new int[]{0,1,2,3,4,5,99})add(mc,EntityType.RABBIT,"rabbit "+i,tag("RabbitType",i));
   add(mc,EntityType.RABBIT,"rabbit Toast",null);entities.get(entities.size()-1).setCustomName(new TextComponent("Toast"));
   for(String type:new String[]{"red","snow"})add(mc,EntityType.FOX,"fox "+type,tag("Type",type));
   add(mc,EntityType.MOOSHROOM,"brown mooshroom",tag("Type","brown"));
   for(String gene:new String[]{"normal","lazy","worried","playful","brown","weak","aggressive"}){var tag=tag("MainGene",gene);tag.putString("HiddenGene",gene);add(mc,EntityType.PANDA,"panda "+gene,tag);}
   for(var color:DyeColor.values()){var tag=new net.minecraft.nbt.CompoundTag();tag.putByte("Color",(byte)color.getId());add(mc,EntityType.SHEEP,"sheep "+color.getName(),tag);}
   add(mc,EntityType.WOLF,"wolf tame",null);((net.minecraft.world.entity.animal.Wolf)entities.get(entities.size()-1)).setTame(true);
   add(mc,EntityType.WOLF,"wolf angry",null);((net.minecraft.world.entity.animal.Wolf)entities.get(entities.size()-1)).setRemainingPersistentAngerTime(1000);
   add(mc,EntityType.WITHER,"wither invulnerable",tag("Invul",100));
   for(int i=0;i<3;i++)add(mc,EntityType.PUFFERFISH,"pufferfish "+i,tag("PuffState",i));
   for(int shape=0;shape<2;shape++)for(int pattern=0;pattern<6;pattern++)add(mc,EntityType.TROPICAL_FISH,"fish "+shape+"/"+pattern,tag("Variant",shape|(pattern<<8)|(14<<16)|(4<<24)));
   for(var type:new EntityType<?>[]{EntityType.VILLAGER,EntityType.ZOMBIE_VILLAGER}) {
    for(var profession:Registry.VILLAGER_PROFESSION){var tag=new net.minecraft.nbt.CompoundTag();var data=tag("type","minecraft:plains");data.putString("profession",Registry.VILLAGER_PROFESSION.getKey(profession).toString());data.putInt("level",1);tag.put("VillagerData",data);add(mc,type,Registry.ENTITY_TYPE.getKey(type).getPath()+" "+Registry.VILLAGER_PROFESSION.getKey(profession).getPath(),tag);}
    for(var biome:Registry.VILLAGER_TYPE){var tag=new net.minecraft.nbt.CompoundTag();var data=tag("type",Registry.VILLAGER_TYPE.getKey(biome).toString());data.putString("profession","minecraft:farmer");data.putInt("level",5);tag.put("VillagerData",data);add(mc,type,"villager biome "+Registry.VILLAGER_TYPE.getKey(biome).getPath(),tag);}
   }
   sampleCount=entities.size();
   try {for(int i=0;i<entities.size();i++){var e=entities.get(i);var path=mc.getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);try(var resource=mc.getResourceManager().getResource(path)){records.add(Map.of("pack",SLUGS[pack],"mob",labels.get(i),"type",Registry.ENTITY_TYPE.getKey(e.getType()).toString(),"texture",path.toString(),"resource_pack",resource.getSourceName()));}}}catch(Exception error){throw new RuntimeException(error);}
  }

  @Override public void render(PoseStack pose,int mx,int my,float delta){fill(pose,0,0,width,height,0xff334444);drawCenteredString(pose,font,TITLES[pack]+" — PS4 mob and chest textures",width/2,12,0xffffffff);
   for(int i=0;i<8;i++){int index=page*8+i;if(index>=entities.size())break;var e=entities.get(index);int x=width/8+(i%4)*width/4,y=45+(i/4)*120;String path=Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e).toString();drawCenteredString(pose,font,labels.get(index),x,y,0xffffffff);int size=Math.max(3,Math.min(38,(int)(64/Math.max(e.getBbHeight(),e.getBbWidth()))));InventoryScreen.renderEntityInInventory(x,y+95,size,-15,0,e);}
   for(int i=0;i<3;i++){int x=width/2-80+i*80;var item=new ItemStack(new Item[]{Items.CHEST,Items.TRAPPED_CHEST,Items.ENDER_CHEST}[i]);minecraft.getItemRenderer().renderAndDecorateItem(item,x,height-32);}super.render(pose,mx,my,delta);
  }
 }
 @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)INSTANCE.frames++;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){INSTANCE.run(e);}
 void run(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;Minecraft mc=Minecraft.getInstance();if(ConsoleStartup.active())return;try {ticks++;
  if(stage==0&&mc.getOverlay()==null&&mc.screen instanceof ConsoleMainMenu&&ticks>20){Files.createDirectories(OUT);if(mc.getWindow().isFullscreen())mc.getWindow().toggleFullScreen();mc.getWindow().setWindowed(1280,720);mc.options.guiScale=2;mc.options.renderDistance=3;mc.resizeDisplay();create(mc);stage=1;ticks=0;}
  else if(stage==1&&mc.level!=null&&mc.player!=null&&mc.getOverlay()==null&&ticks>40)show(mc);
  else if(stage==2&&mc.getOverlay()==null&&frames>10&&ticks>15){String name=TITLES[pack]+"-all-mobs-"+(page+1)+".png";try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(OUT.resolve(name));}captures.add(name);if(++page<(sampleCount+7)/8){frames=ticks=0;}else if(++pack<TITLES.length)choose(mc);else{Files.writeString(OUT.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","passed","active_texture_hashes_verified",verified,"chest_layouts_compared_pixel_for_pixel",chests,"mob_types_per_pack",typeCount,"samples_per_pack",sampleCount,"texture_bindings",records,"packs",5,"captures",captures)));done=true;mc.stop();}}
  else if(stage==4&&reload.isDone()&&mc.getOverlay()==null&&ticks>10){reload.join();show(mc);}
 }catch(Throwable t){done=true;t.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("failure.txt"),t.toString());}catch(Exception ignored){}mc.stop();}}
}

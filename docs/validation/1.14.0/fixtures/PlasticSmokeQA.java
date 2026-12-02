package dev.legacyqa;
import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.client.ui.*;
import dev.legacyconsole.crafting.*;
import java.nio.file.*;
import java.util.*;
import java.lang.reflect.*;
import javax.imageio.ImageIO;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.*;
import net.minecraft.entity.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.init.*;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.potion.Potion;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.village.*;
import net.minecraft.world.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
@Mod(modid="legacyqa",name="Private menu QA",version="1",clientSideOnly=true)
public final class PlasticSmokeQA {
 private final Path out=Paths.get("/workspace/qa1112/plastic1140-smoke-results");
 private final int only=9;
 private int stage,ticks,wait,profile,menu=only<0?0:only,frames,startFrame,mx,my;private boolean done,look;
 private boolean detailOpened; private boolean restart; private volatile BlockPos smokeFoot; private int tradingTooltips;
 private int[][] profiles={{1280,720,0}};
 private String[] names={"crafting-table","personal-crafting","banners","fireworks","dye-armor","enchanting","anvil","beacon","brewing","inventory","chest","double-chest","trading","crafting-description","crafting-ingredients","inventory-description","inventory-effects","opacity","furnace","shulker","creative","trading-right"};
 private final List<Map<String,Object>> cases=new ArrayList<>();
 @Mod.EventHandler public void init(FMLInitializationEvent e){MinecraftForge.EVENT_BUS.register(this); try { Files.createDirectories(out); restart=Files.exists(out.resolve("report.json")); } catch(Exception error) { throw new RuntimeException(error); }}
 private Object field(Object o,String name)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
 private Object call(Object o,String name)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}catch(NoSuchMethodException ignored){}throw new NoSuchMethodException(name);}
 private void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
 private void next(int stage){this.stage=stage;wait=0;startFrame=frames;}
 private void shader(boolean value)throws Exception{look=value;Class<?> c=Class.forName("net.optifine.shaders.Shaders");c.getMethod("setShaderPack",String.class).invoke(null,value?"LCE-Look-1.11.2-1.1.3.zip":"OFF");c.getMethod("uninit").invoke(null);}
 private static class Fields extends InventoryBasic {final int[] fields;Fields(String name,int count,int... fields){super(name,false,count);this.fields=fields;}@Override public int getField(int i){return fields[i];}@Override public void setField(int i,int n){fields[i]=n;}@Override public int getFieldCount(){return fields.length;}}

 private void pack(Minecraft mc, boolean plastic)throws Exception {
  Class<?> c=Class.forName("dev.legacyconsole.client.ui.ConsolePacks$Selection");Constructor<?> ctor=c.getDeclaredConstructor();ctor.setAccessible(true);Object selection=ctor.newInstance();
  int choice=0;List<net.minecraft.client.resources.ResourcePackRepository.Entry> entries=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(selection,"entries");
  for(int i=0;i<entries.size();i++)if(ConsoleBuiltinPacks.PLASTIC_FILE.equals(entries.get(i).getResourcePackName()))choice=i+1;
  check(choice>0,"Bundled Plastic missing from horizontal selector");Field preview=c.getDeclaredField("preview");preview.setAccessible(true);preview.setInt(selection,plastic?choice:0);
  Method name=c.getDeclaredMethod("name");name.setAccessible(true);check(name.invoke(selection).equals(plastic?"Plastic":"Default"),"Selector label incorrect");
  Method activate=c.getDeclaredMethod("activate",GuiScreen.class);activate.setAccessible(true);activate.invoke(selection,mc.currentScreen);
 }
 private void resources(Minecraft mc)throws Exception {
  String[] paths={"minecraft:textures/entity/shulker/shulker_purple.png","minecraft:mcpatcher/colormap/birch.png","minecraft:mcpatcher/colormap/pine.png","minecraft:textures/blocks/stone.png","minecraft:textures/items/bed.png","minecraft:textures/blocks/plastic_red_bed.png","legacyconsole:textures/lce/hud/hud_crosshair.png","legacyconsole:textures/ps4/maps/additionalmapicons.png","legacyconsole:textures/lce/widgets/hd/menu_button.png"};
  java.util.zip.ZipFile z=new java.util.zip.ZipFile(new java.io.File(mc.mcDataDir,"resourcepacks/"+ConsoleBuiltinPacks.PLASTIC_FILE));
  for(String path:paths){net.minecraft.util.ResourceLocation id=new net.minecraft.util.ResourceLocation(path);String key="assets/"+id.getResourceDomain()+"/"+id.getResourcePath();try(java.io.InputStream a=mc.getResourceManager().getResource(id).getInputStream();java.io.InputStream b=z.getInputStream(z.getEntry(key))){check(Arrays.equals(com.google.common.io.ByteStreams.toByteArray(a),com.google.common.io.ByteStreams.toByteArray(b)),"Active pack resource differs: "+path);}}
  z.close();check(ConsolePackPalette.color("FJ_LabelBlack",0)==0xff9debeb,"Native Plastic label palette not loaded");
  check(mc.gameSettings.resourcePacks.contains(ConsoleBuiltinPacks.PLASTIC_FILE),"Native pack preference not saved");
 }
 private void bed(Minecraft mc)throws Exception {
  for(net.minecraft.block.BlockBed.EnumPartType part:net.minecraft.block.BlockBed.EnumPartType.values())for(net.minecraft.util.EnumFacing facing:net.minecraft.util.EnumFacing.HORIZONTALS){
   net.minecraft.block.state.IBlockState state=Blocks.BED.getDefaultState().withProperty(net.minecraft.block.BlockBed.PART,part).withProperty(net.minecraft.block.BlockBed.FACING,facing);
   net.minecraft.client.renderer.block.model.IBakedModel model=mc.getBlockRendererDispatcher().getModelForState(state);List<net.minecraft.client.renderer.block.model.BakedQuad> quads=new ArrayList<>(model.getQuads(state,null,0));for(net.minecraft.util.EnumFacing side:net.minecraft.util.EnumFacing.values())quads.addAll(model.getQuads(state,side,0));check(quads.size()>=12,"Bed cuboids missing "+part+facing);for(net.minecraft.client.renderer.block.model.BakedQuad q:quads)check(q.getSprite().getIconName().equals("minecraft:blocks/plastic_red_bed"),"Bed using wrong material "+q.getSprite().getIconName());
  }
 }
 private GuiScreen make(Minecraft mc,int menu){
  tradingTooltips=0;ControllerCursor.mouse();
  mc.player.inventory.setItemStack(ItemStack.EMPTY);mc.player.experienceLevel=40;
  for(int i=0;i<36;i++)mc.player.inventory.mainInventory.set(i,ItemStack.EMPTY);
  ItemStack[] stock={new ItemStack(Items.DIAMOND,64),new ItemStack(Items.EMERALD,64),new ItemStack(Items.DYE,64,4),new ItemStack(Items.IRON_PICKAXE),new ItemStack(Blocks.PLANKS,64),new ItemStack(Items.BANNER,1,15),new ItemStack(Items.GUNPOWDER,64),new ItemStack(Items.PAPER,64),new ItemStack(Items.LEATHER_CHESTPLATE)};
  for(int i=0;i<stock.length;i++)mc.player.inventory.mainInventory.set(i,stock[i]);
  if(menu==13||menu==14){ConsoleCraftingScreen screen=new ConsoleCraftingScreen(new ConsoleContainer(mc.player,true,new BlockPos(mc.player)));try{java.lang.reflect.Field tab=ConsoleCraftingScreen.class.getDeclaredField("tab");tab.setAccessible(true);tab.setInt(screen,3);}catch(Exception e){throw new RuntimeException(e);}screen.controllerButton(PadState.SQUARE);if(menu==14)screen.controllerButton(PadState.SQUARE);return screen;}
  if(menu==15||menu==16){mc.player.inventory.mainInventory.set(0,new ItemStack(Items.LEATHER_CHESTPLATE));if(menu==16){mc.player.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.SPEED,600,1));mc.player.addPotionEffect(new net.minecraft.potion.PotionEffect(MobEffects.RESISTANCE,1200,0));}return new ConsoleInventory(mc.player);}
  if(menu==17)return new Ps4ChestScreen(new GuiChest(mc.player.inventory,new InventoryBasic("Opacity check",false,27)));
  if(menu==18){Fields inv=new Fields("Furnace",3,80,160,80,200);inv.setInventorySlotContents(0,new ItemStack(Blocks.SAND));inv.setInventorySlotContents(1,new ItemStack(Items.COAL));inv.setInventorySlotContents(2,new ItemStack(Blocks.GLASS));return new Ps4FurnaceScreen(new GuiFurnace(mc.player.inventory,inv));}
  if(menu==19){InventoryBasic inv=new InventoryBasic("Shulker Box",false,27);inv.setInventorySlotContents(0,new ItemStack(Items.DIAMOND,64));return new Ps4ChestScreen(new GuiShulkerBox(mc.player.inventory,inv));}
  if(menu==20){ConsoleCreativeScreen screen=new ConsoleCreativeScreen(mc.player);mc.player.inventory.setItemStack(new ItemStack(Blocks.STONE));return screen;}
  if(menu<5){ConsoleContainer c=new ConsoleContainer(mc.player,menu!=1,new BlockPos(mc.player));return menu<2?new ConsoleCraftingScreen(c):new ConsoleSpecialCrafting(c,menu-1);}
  if(menu==5){GuiEnchantment source=new GuiEnchantment(mc.player.inventory,mc.world,new InventoryBasic("Enchantment",false,2));ContainerEnchantment c=(ContainerEnchantment)source.inventorySlots;c.getSlot(0).putStack(new ItemStack(Items.DIAMOND_PICKAXE));c.getSlot(1).putStack(new ItemStack(Items.DYE,64,4));for(int i=0;i<3;i++){c.enchantLevels[i]=(i+1)*10;c.enchantClue[i]=Enchantment.getEnchantmentID(Enchantments.EFFICIENCY);c.worldClue[i]=i+1;}return new Ps4EnchantingScreen(source);}
  if(menu==6){GuiRepair source=new GuiRepair(mc.player.inventory,mc.world);source.inventorySlots.getSlot(0).putStack(new ItemStack(Items.IRON_PICKAXE));((ContainerRepair)source.inventorySlots).maximumCost=5;return new Ps4AnvilScreen(source);}
  if(menu==7){Fields inv=new Fields("Beacon",1,4,Potion.getIdFromPotion(MobEffects.SPEED),0);inv.setInventorySlotContents(0,new ItemStack(Items.EMERALD));return new Ps4BeaconScreen(new GuiBeacon(mc.player.inventory,inv));}
  if(menu==8){Fields inv=new Fields("Brewing Stand",5,260,15);inv.setInventorySlotContents(0,new ItemStack(Items.POTIONITEM));inv.setInventorySlotContents(3,new ItemStack(Items.NETHER_WART));inv.setInventorySlotContents(4,new ItemStack(Items.BLAZE_POWDER));return new ConsoleBrewingScreen(new GuiBrewingStand(mc.player.inventory,inv));}
  if(menu==9)return new ConsoleInventory(mc.player);
  if(menu==10||menu==11){InventoryBasic inv=new InventoryBasic(menu==10?"Chest":"Large Chest",false,menu==10?27:54);inv.setInventorySlotContents(0,new ItemStack(Items.DIAMOND,64));return new Ps4ChestScreen(new GuiChest(mc.player.inventory,inv));}
  NpcMerchant m=new NpcMerchant(mc.player,new TextComponentString("Librarian"));MerchantRecipeList recipes=new MerchantRecipeList();for(int i=0;i<12;i++){ItemStack result=Items.ENCHANTED_BOOK.getEnchantedItemStack(new net.minecraft.enchantment.EnchantmentData(Enchantments.PROTECTION,4));Items.ENCHANTED_BOOK.addEnchantment(result,new net.minecraft.enchantment.EnchantmentData(Enchantments.UNBREAKING,3));recipes.add(new MerchantRecipe(new ItemStack(Items.EMERALD,i+1),result));}m.setRecipes(recipes);ConsoleMerchantScreen screen=new ConsoleMerchantScreen(new GuiMerchant(mc.player.inventory,m,mc.world));ControllerCursor.controller(false);if(menu==21||(only==12&&profile%2==1))try{java.lang.reflect.Field f=ConsoleMerchantScreen.class.getDeclaredField("column");f.setAccessible(true);f.setInt(screen,6);}catch(Exception error){throw new RuntimeException(error);}return screen;
 }
 private void capture(Minecraft mc)throws Exception{
  GuiScreen screen=mc.currentScreen;check(screen instanceof GuiContainer,"Missing menu");GuiContainer gui=(GuiContainer)screen;
  int left=gui.getGuiLeft(),top=gui.getGuiTop();Map<String,Object> row=new LinkedHashMap<>();row.put("profile",profile);row.put("menu",names[menu]);row.put("framebuffer",new int[]{mc.displayWidth,mc.displayHeight});row.put("gui",new int[]{screen.width,screen.height});row.put("ui_size",ClientConfig.consoleUiSize);row.put("shader",look?"LCE Look":"OFF");
  row.put("host_window",new int[]{Display.getWidth(),Display.getHeight()});check(mc.getFramebuffer().framebufferWidth==profiles[profile][0]&&mc.getFramebuffer().framebufferHeight==profiles[profile][1],"Unexpected framebuffer dimensions "+mc.displayWidth+"x"+mc.displayHeight);check(Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded").getBoolean(null)==look,"Shader state mismatch");
  if(menu>=5&&menu<=11||menu>=15&&menu<=19){Object art=field(screen,"art");float x=((Number)field(art,"x")).floatValue(),y=((Number)field(art,"y")).floatValue(),scale=((Number)field(art,"scale")).floatValue();row.put("art_scale",scale);Map<Integer,Object> holders=(Map<Integer,Object>)field(screen,"holders");check(holders.size()>=36,"Missing inventory holders");for(Map.Entry<Integer,Object> e:holders.entrySet()){Object rect=e.getValue();float rx=((Number)field(rect,"x")).floatValue()+left,ry=((Number)field(rect,"y")).floatValue()+top,w=((Number)field(rect,"w")).floatValue(),h=((Number)field(rect,"h")).floatValue();check(rx>=-1&&ry>=-1&&rx+w<=screen.width+1&&ry+h<=screen.height+1,"Clipped slot "+e.getKey());}
   row.put("holders",holders.size());row.put("prompts",call(screen,"actionPrompts"));
  }
  if(menu==0){int wildcard=0;List<String> missing=new ArrayList<>();for(RecipeCatalog.Entry entry:RecipeCatalog.entries())for(RecipeCatalog.Ingredient ingredient:entry.cells)for(ItemStack choice:ingredient.alternatives){ItemStack display=Ps4IngredientDisplay.concrete(choice);if(choice.getMetadata()==net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE){wildcard++;check(display.getMetadata()!=32767,"Unresolved wildcard");}if(mc.getRenderItem().getItemModelMesher().getItemModel(display)==mc.getRenderItem().getItemModelMesher().getModelManager().getMissingModel())missing.add(display.toString());}row.put("wildcards_resolved",wildcard);row.put("missing_ingredient_models",missing);check(missing.isEmpty(),"Missing ingredient models "+missing);}
  if(menu==18){check(net.minecraft.client.resources.I18n.format("legacyconsole.ps4.ingredient").equals("Ingredient"),"Untranslated ingredient caption");check(net.minecraft.client.resources.I18n.format("legacyconsole.ps4.fuel").equals("Fuel"),"Untranslated fuel caption");}
  if(screen instanceof ConsoleMerchantScreen){check(!((ControllerScreen)screen).controllerPointer(),"Trading exposed a free controller cursor");check(tradingTooltips==0,"Trading inventory produced hover information");float[] selector=(float[])call(screen,"selectorPosition");int column=((Number)field(screen,"column")).intValue();check(selector[0]==134+80*column&&selector[1]==96,"Trading selector not centered "+Arrays.toString(selector));row.put("selector_position",selector);row.put("column",column);row.put("inventory_tooltip_events",tradingTooltips);row.put("free_cursor",false);}
  if(menu==17)row.put("pack", "Plastic");
  int gl=org.lwjgl.opengl.GL11.glGetError();check(gl==0,"OpenGL error "+gl);
  // Keep representative originals; record every framebuffer/layout check.
  if((profile==1)||(profile==5)||(menu==15)){
   String name=names[menu]+"-"+profiles[profile][0]+"x"+profiles[profile][1]+"-"+profiles[profile][2]+(look?"-look":"")+".png";
   ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve(name).toFile());row.put("screenshot",name);
  }
  cases.add(row);System.out.println("QA1112 CASE "+profile+" "+names[menu]);
 }
 private float opacity(Minecraft mc)throws Exception{
  net.minecraft.client.shader.Framebuffer target=new net.minecraft.client.shader.Framebuffer(128,64,true);target.setFramebufferColor(.2f,.2f,.2f,1);target.framebufferClear();target.bindFramebuffer(true);
  net.minecraft.client.renderer.GlStateManager.matrixMode(org.lwjgl.opengl.GL11.GL_PROJECTION);net.minecraft.client.renderer.GlStateManager.pushMatrix();net.minecraft.client.renderer.GlStateManager.loadIdentity();net.minecraft.client.renderer.GlStateManager.ortho(0,64,32,0,1000,3000);
  net.minecraft.client.renderer.GlStateManager.matrixMode(org.lwjgl.opengl.GL11.GL_MODELVIEW);net.minecraft.client.renderer.GlStateManager.pushMatrix();net.minecraft.client.renderer.GlStateManager.loadIdentity();net.minecraft.client.renderer.GlStateManager.translate(0,0,-2000);
  net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();net.minecraft.item.ItemStack item=new ItemStack(Items.PAPER);
  float previous=Ps4GuiItemOpacity.push(1);mc.getRenderItem().renderItemAndEffectIntoGUI(item,4,8);Ps4GuiItemOpacity.push(16f/31);mc.getRenderItem().renderItemAndEffectIntoGUI(item,36,8);Ps4GuiItemOpacity.pop(previous);
  java.nio.ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(128*64*4);org.lwjgl.opengl.GL11.glReadPixels(0,0,128,64,org.lwjgl.opengl.GL11.GL_RGBA,org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,pixels);
  int a=(32*128+24)*4,b=(32*128+88)*4;float sum=0;int channels=0;for(int i=0;i<3;i++){int full=pixels.get(a+i)&255,half=pixels.get(b+i)&255;if(Math.abs(full-51)>30){sum+=(half-51f)/(full-51f);channels++;}}
  net.minecraft.client.renderer.GlStateManager.popMatrix();net.minecraft.client.renderer.GlStateManager.matrixMode(org.lwjgl.opengl.GL11.GL_PROJECTION);net.minecraft.client.renderer.GlStateManager.popMatrix();net.minecraft.client.renderer.GlStateManager.matrixMode(org.lwjgl.opengl.GL11.GL_MODELVIEW);target.deleteFramebuffer();mc.getFramebuffer().bindFramebuffer(true);mc.entityRenderer.setupOverlayRendering();
  check(channels>0,"Opacity pixel samples missed item");float ratio=sum/channels;check(Math.abs(ratio-16f/31)<.06f,"Unavailable icon opacity wrong: "+ratio);return ratio;
 }
 private void fail(Throwable e){done=true;e.printStackTrace();try{Files.write(out.resolve("failure.txt"),("profile="+profile+" menu="+menu+" stage="+stage+" "+e).getBytes("UTF-8"));}catch(Exception ignored){}}
 @SubscribeEvent public void tooltip(net.minecraftforge.client.event.RenderTooltipEvent.Pre e){if(Minecraft.getMinecraft().currentScreen instanceof ConsoleMerchantScreen)tradingTooltips++;}
 @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public void draw(GuiScreenEvent.DrawScreenEvent.Pre e){if(done||stage<11)return;try{GuiScreen s=e.getGui();Minecraft game=Minecraft.getMinecraft();int[] requested=profiles[profile];
   if(game.displayWidth!=requested[0]||game.displayHeight!=requested[1]){game.resize(requested[0],requested[1]);game.getFramebuffer().bindFramebuffer(true);game.entityRenderer.setupOverlayRendering();}
   mx=8;my=8;if(s instanceof ConsoleMerchantScreen){java.lang.reflect.Method im=ConsoleMerchantScreen.class.getDeclaredMethod("inventory",int.class);im.setAccessible(true);Object r=im.invoke(s,0);mx=Math.round(((Number)field(r,"x")).floatValue()+((Number)field(r,"w")).floatValue()/2);my=Math.round(((Number)field(r,"y")).floatValue()+((Number)field(r,"h")).floatValue()/2);}
   if(menu>=5&&menu<=11||menu>=15&&menu<=19){GuiContainer g=(GuiContainer)s;Slot slot=g.inventorySlots.getSlot(menu==9||menu==15||menu==16?36:0);if(slot.xPos>=0){mx=g.getGuiLeft()+slot.xPos+8;my=g.getGuiTop()+slot.yPos+8;}}e.setCanceled(true);s.drawScreen(mx,my,e.getRenderPartialTicks());}catch(Throwable error){fail(error);}}
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
  check(ticks<15000,"Timeout");
  if(stage==0&&ticks>100&&mc.currentScreen instanceof GuiMainMenu){dev.legacyconsole.client.loading.ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=30;mc.gameSettings.renderDistanceChunks=2;mc.gameSettings.guiScale=0;mc.gameSettings.fullScreen=false;mc.gameSettings.fancyGraphics=true;if(mc.isFullScreen())mc.toggleFullscreen();shader(false);if(restart){resources(mc);Files.write(out.resolve("restart.json"),"{\"status\":\"passed\",\"pack_selection_survived_restart\":true}".getBytes("UTF-8"));done=true;mc.displayGuiScreen(new ConsoleCreateWorld(new GuiMainMenu()));System.out.println("PLASTIC1140 RESTART PASSED");return;}pack(mc,true);resources(mc);WorldSettings settings=new WorldSettings(12345,GameType.SURVIVAL,false,false,WorldType.FLAT);settings.enableCommands();mc.launchIntegratedServer("qa1112-plastic1140-smoke","Private menu QA",settings);next(1);}
  if(stage==1&&mc.player!=null&&mc.world!=null&&wait>80){mc.getIntegratedServer().addScheduledTask(()->{{net.minecraft.world.WorldServer world=mc.getIntegratedServer().worldServerForDimension(0);mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID()).setEntityInvulnerable(true);world.getWorldInfo().setDifficulty(net.minecraft.world.EnumDifficulty.PEACEFUL);world.getGameRules().setOrCreateGameRule("doMobSpawning","false");}});next(10);}
  if(stage==20&&wait>60){mc.player.rotationYaw=180;mc.player.rotationPitch=25;next(21);}
  if(stage==21&&wait>20){for(int i=0;i<16;i++)check(mc.world.getBlockState(smokeFoot.add(i%4-5,0,-i/4-2)).getBlock().getRegistryName().getResourcePath().endsWith("shulker_box"),"Unloaded shulker world model");Files.write(out.resolve("materials.json"),"{\"status\":\"passed\",\"shulker_colors\":16,\"world_bed\":true,\"shader\":\"OFF\"}".getBytes("UTF-8"));ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve("world-red-bed-hud-look.png").toFile());done=true;System.out.println("QA1112 ALL CHECKS PASSED");}
  if(stage==10){int[] p=profiles[profile];ClientConfig.consoleUiSize=p[2];if(look!=(profile>=5))shader(profile>=5);Display.setDisplayMode(new DisplayMode(p[0],p[1]));mc.resize(p[0],p[1]);mc.displayGuiScreen(make(mc,menu));next(11);}
  if(stage==11&&wait>8&&frames-startFrame>=3){if(menu==15&&!detailOpened){check(((ConsoleContainerScreen)mc.currentScreen).descriptionButton(PadState.R2),"R2 description did not open");detailOpened=true;next(11);return;}capture(mc);detailOpened=false;if(++menu<names.length&&only<0){mc.displayGuiScreen(make(mc,menu));next(11);}else if(++profile<profiles.length){menu=only<0?0:only;next(10);}else{bed(mc);Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);pack(mc,false);check(ConsolePackPalette.color("FJ_LabelBlack",12345)==12345,"Default retained Plastic palette");pack(mc,true);resources(mc);Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("pack_reload_default_reset",true);report.put("native_selector",true);report.put("bed_models_all_directions",true);report.put("forge",net.minecraftforge.common.ForgeVersion.getVersion());report.put("mod_version",LegacyConsole.VERSION);report.put("optifine",Class.forName("Config").getMethod("getVersion").invoke(null));report.put("cases",cases);Files.write(out.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));mc.resize(Display.getWidth(),Display.getHeight());mc.displayGuiScreen(null);mc.getIntegratedServer().addScheduledTask(()->{net.minecraft.entity.player.EntityPlayerMP player=mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());net.minecraft.world.WorldServer w=player.getServerWorld();BlockPos foot=w.getTopSolidOrLiquidBlock(new BlockPos(player.posX,0,player.posZ));smokeFoot=foot;for(int i=0;i<16;i++){net.minecraft.block.Block block=net.minecraft.block.Block.getBlockFromName(net.minecraft.item.EnumDyeColor.byMetadata(i).getName()+"_shulker_box");check(block!=null,"Missing shulker block");w.setBlockState(foot.add(i%4-5,0,-i/4-2),block.getDefaultState());}w.setBlockState(foot,Blocks.BED.getDefaultState().withProperty(net.minecraft.block.BlockBed.FACING,net.minecraft.util.EnumFacing.NORTH).withProperty(net.minecraft.block.BlockBed.PART,net.minecraft.block.BlockBed.EnumPartType.FOOT));w.setBlockState(foot.north(),Blocks.BED.getDefaultState().withProperty(net.minecraft.block.BlockBed.FACING,net.minecraft.util.EnumFacing.NORTH).withProperty(net.minecraft.block.BlockBed.PART,net.minecraft.block.BlockBed.EnumPartType.HEAD));player.setPositionAndUpdate(foot.getX()-1.5,foot.getY()+1.5,foot.getZ()+4.5);player.inventory.setInventorySlotContents(0,new ItemStack(Items.BED));player.inventory.currentItem=0;w.setWorldTime(6000);w.getGameRules().setOrCreateGameRule("doDaylightCycle","false");});next(20);}}
 }catch(Throwable error){fail(error);}}
}

package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.input.*;

/** mcps4155 SuperFlatMenu1080 layer, biome and property lists over Java's flat generator. */
public final class ConsoleFlatWorld extends ConsolePanelScreen implements ControllerScreen {
  private static final String[] TABS={"Layers","Biomes","Properties"};
  private static final String[] FEATURES={"decoration","lake","lava_lake","village","biome_1","mineshaft","stronghold","dungeon","oceanmonument"};
  private static final String[] FEATURE_NAMES={"Decorations","Water Lakes","Lava Lakes","Villages","Temples","Mineshafts","Strongholds","Dungeons","Ocean Monuments"};
  final FlatWorldModel model;
  private final Consumer<String> apply;
  private final List<Biome> biomes=new ArrayList<>();
  private final int[] selected=new int[3],first=new int[3];
  private int tab,rows;
  private boolean moving;
  private Ps4MenuArt art;
  private float[] list;

  public ConsoleFlatWorld(GuiCreateWorld create,String preset) {
    this(create,preset,value->create.chunkProviderSettingsJson=value);
  }
  public ConsoleFlatWorld(GuiScreen parent,String preset,Consumer<String> apply) {
    super(parent,"Customize Superflat");this.apply=apply;model=new FlatWorldModel(preset);
    for(Biome biome:Biome.REGISTRY)biomes.add(biome);
  }
  public String preset() {return model.preset();}
  public void preset(String value) {model.preset(value);selected[0]=first[0]=0;}
  private int count() {return tab==0?model.size():tab==1?biomes.size():FEATURES.length;}
  private int pitch() {return Math.max(1,Math.round((tab==2?45:90)*art.scale));}
  @Override public void initGui() {
    art=new Ps4MenuArt("SuperFlatMenu",width,height);
    panelW=Math.round(930*art.scale);panelH=Math.round(740*art.scale);
    panelX=Math.round(art.rootX());panelY=Math.round(art.rootY()+76*art.scale);
    rebuild();
  }
  private void rebuild() {
    buttonList.clear();selected[tab]=Math.max(0,Math.min(selected[tab],count()-1));
    list=art.control(new String[]{"LayersList","BiomesList","PropertiesList"}[tab],50,50);
    rows=Math.max(1,(int)(list[3]/pitch()));
    first[tab]=Math.max(0,Math.min(first[tab],Math.max(0,count()-rows)));
    if(selected[tab]<first[tab])first[tab]=selected[tab];
    if(selected[tab]>=first[tab]+rows)first[tab]=selected[tab]-rows+1;
    for(int i=first[tab];i<Math.min(count(),first[tab]+rows);i++) {
      GuiButton b;
      if(tab==2) {
        ConsoleButton box=new ConsoleButton(100+i,Math.round(list[0]),Math.round(list[1]+(i-first[tab])*pitch()),Math.round(list[2]),Math.round(36*art.scale),
            FEATURE_NAMES[i]+": "+(model.info.getWorldFeatures().containsKey(FEATURES[i])?"On":"Off"));
        box.allowCheckbox=true;b=box;
      } else b=new Row(i,Math.round(list[0]),Math.round(list[1]+(i-first[tab])*pitch()));
      buttonList.add(b);
    }
    MenuFocus.set(this,100+selected[tab]);
  }
  private void select(int index) {
    int previous=selected[tab];selected[tab]=moving?Math.max(0,Math.min(index,model.size()-2)):Math.floorMod(index,Math.max(1,count()));
    if(moving && tab==0)model.move(previous,selected[tab]);
    rebuild();ControllerMenus.focus(this,100+selected[tab]);
    if(previous!=selected[tab])ConsoleAudio.play("focus");
  }
  private void changeTab(int direction) {
    if(moving)return;tab=Math.floorMod(tab+direction,3);rebuild();ControllerMenus.focus(this,100+selected[tab]);ConsoleAudio.play("tab");
  }
  private void activate() {
    if(tab==0) {
      if(moving) {moving=false;return;}
      // UIScene_SuperFlatMenu 0x933750: the fixed bottom layer offers Add Layer only.
      if(selected[0]==model.size()-1)editLayer(false);
      else mc.displayGuiScreen(new LayerOptions(selected[0]));return;
    } else if(tab==1)model.info.setBiome(Biome.getIdForBiome(biomes.get(selected[1])));
    else model.toggle(FEATURES[selected[2]]);
    rebuild();
  }
  private void editLayer(boolean edit) {
    int index=selected[0];
    if(!edit && model.height()>=256)return;
    mc.displayGuiScreen(new ConsoleFlatLayerSelector(this,model.layer(index),model.available(index,edit),edit,
        (block,metadata,height)->model.put(index,edit,height,block,metadata)));
  }
  private void toggleMove() {
    // 0x9343cd rejects the final layer before entering the move state.
    if(moving || selected[0]<model.size()-1)moving=!moving;
  }
  private void presets() {if(!moving)mc.displayGuiScreen(new ConsolePresetScreen(this,true,this::preset));}
  @Override protected void actionPerformed(GuiButton button) {
    selected[tab]=button.id-100;activate();
  }
  @Override protected void back() {apply.accept(model.preset());super.back();}
  @Override protected void keyTyped(char c,int key) throws IOException {
    if(key==Keyboard.KEY_UP || key==Keyboard.KEY_DOWN)select(selected[tab]+(key==Keyboard.KEY_UP?-1:1));
    else if(key==Keyboard.KEY_RETURN) {ConsoleAudio.play("confirm");activate();}
    else if(key==Keyboard.KEY_LBRACKET || key==Keyboard.KEY_RBRACKET)changeTab(key==Keyboard.KEY_LBRACKET?-1:1);
    else if(key==Keyboard.KEY_X && tab==0)toggleMove();
    else if(key==Keyboard.KEY_O)presets();
    else super.keyTyped(c,key);
  }
  @Override public void handleMouseInput() throws IOException {
    super.handleMouseInput();int wheel=Mouse.getEventDWheel();if(wheel!=0)select(selected[tab]+(wheel>0?-1:1));
  }
  @Override protected void mouseClicked(int x,int y,int button) throws IOException {
    if(button==0 && y>=art.rootY() && y<art.rootY()+76*art.scale && x>=panelX && x<panelX+panelW) {
      tab=Math.min(2,(int)((x-art.rootX())/(310*art.scale)));moving=false;rebuild();return;
    }
    super.mouseClicked(x,y,button);
  }
  @Override public void drawScreen(int mx,int my,float partial) {
    Ps4MenuArt.backdrop(width,height);
    // Native back tabs sit beneath the selected tab and its main body.
    for(int i=0;i<3;i++)if(i!=tab)art.widget("skinHDGraphics:LargeTabOff",180+i*310,145,310,159);
    art.group(new String[]{"Layers","Biomes","Properties"}[tab]);
    for(int i=0;i<3;i++)art.centeredLabel(TABS[i],180+i*310,i==tab?135:145,
        310,i==tab?76:68,"FJ_Label_Black",ConsoleTheme.DARK);
    String description=tab==0?rowName(selected[0]):tab==1?biomes.get(selected[1]).getBiomeName():FEATURE_NAMES[selected[2]];
    art.label(description,1120,237,580,"FJ_Label",ConsoleTheme.TEXT);
    if(tab==0)art.label("Height: "+model.layer(selected[0]).getLayerCount(),1120,311,580,"FJ_Label",ConsoleTheme.TEXT);
    for(GuiButton button:buttonList)button.drawButton(mc,mx,my);
    if(first[tab]>0)Ps4MenuArt.widgetAt("skinHDGraphics:scrollUp",list[0]+list[2]-48*art.scale,list[1]-25*art.scale,48*art.scale,33*art.scale);
    if(first[tab]+rows<count())Ps4MenuArt.widgetAt("skinHDGraphics:scrollDown",list[0]+list[2]-48*art.scale,list[1]+list[3],48*art.scale,33*art.scale);
    List<String> hints=new ArrayList<>(Arrays.asList("cross",tab==0?(moving?"Place":selected[0]==model.size()-1?"Add Layer":"Layer Options"):"Select","circle","Back"));
    if(tab==0 && !moving && selected[0]<model.size()-1)Collections.addAll(hints,"square","Move Layer");
    if(!moving)Collections.addAll(hints,"triangle","Presets","left_bumper","","right_bumper","Select Tab");
    ConsoleTheme.footer(width,height,hints.toArray(new String[0]));
  }
  private String rowName(int index) {
    FlatLayerInfo layer=model.layer(index);ItemStack stack=new ItemStack(layer.getLayerMaterial().getBlock(),1,
        layer.getLayerMaterial().getBlock().getMetaFromState(layer.getLayerMaterial()));
    return stack.isEmpty()?layer.getLayerMaterial().getBlock().getLocalizedName():stack.getDisplayName();
  }
  private void icon(ItemStack stack,float x,float y) {
    if(stack.isEmpty())return;GlStateManager.pushMatrix();GlStateManager.translate(x,y,0);GlStateManager.scale(4f/3,4f/3,1);ConsoleTheme.item(stack,0,0);GlStateManager.popMatrix();
  }
  private final class Row extends GuiButton {
    final int index;
    Row(int index,int x,int y) {super(100+index,x,y,Math.round(list[2]),pitch(),"");this.index=index;}
    @Override public void drawButton(net.minecraft.client.Minecraft game,int mx,int my) {
      hovered=ConsoleTheme.buttonHover(this,mx,my);boolean focus=MenuFocus.focused(this,hovered);
      float[] r=LceWidgets.bounds(this);art.listButton(r,focus);
      float f=art.scale*3;
      GlStateManager.pushMatrix();GlStateManager.translate(xPosition,yPosition,0);GlStateManager.scale(f,f,1);
      int color=ConsolePackPalette.color(focus?"FJ_Label_Selected":"FJ_Label",focus?0xffffff00:ConsoleTheme.TEXT);
      // Native SetLabel vertically centers the rendered line. Java's font has
      // a different line height from the original 37-source-pixel text field.
      float textY=(30-mc.fontRendererObj.FONT_HEIGHT)/2f;
      if(tab==0) {
        FlatLayerInfo layer=model.layer(index);
        ItemStack stack=new ItemStack(layer.getLayerMaterial().getBlock(),1,layer.getLayerMaterial().getBlock().getMetaFromState(layer.getLayerMaterial()));
        // FJ_ListButtonLayerIcon_Normal: 70-wide count field starting at x=15,
        // centered by FJ_Button::SetText2 (0x614e90), icon (85,13),
        // 64x64 icon, and block name (149,26), in original HD coordinates.
        icon(stack,85f/3,13f/3);
        String count=String.valueOf(layer.getLayerCount());
        GlStateManager.pushMatrix();GlStateManager.translate(
            50f/3-mc.fontRendererObj.getStringWidth(count)/2f,textY,0);
        ConsoleTheme.rawText(count,0,0,color);GlStateManager.popMatrix();
        // The authored container starts at 149; its text field adds 2 pixels.
        GlStateManager.pushMatrix();GlStateManager.translate(151f/3,textY,0);
        ConsoleTheme.rawText(ConsoleTheme.fit(rowName(index),225),0,0,color);
        GlStateManager.popMatrix();
      } else {
        Biome biome=biomes.get(index);
        ConsoleTheme.spriteAt(LceWidgets.path(focus?"checkbox_selected":"checkbox"),5,9,12,12);
        if(model.info.getBiome()==Biome.getIdForBiome(biome))ConsoleTheme.spriteAt(LceWidgets.path("tick"),5,9,14,12);
        icon(new ItemStack(biome.topBlock.getBlock(),1,biome.topBlock.getBlock().getMetaFromState(biome.topBlock)),20,13f/3);
        GlStateManager.pushMatrix();GlStateManager.translate(126f/3,textY,0);
        ConsoleTheme.rawText(ConsoleTheme.fit(biome.getBiomeName(),225),0,0,color);
        GlStateManager.popMatrix();
      }
      GlStateManager.popMatrix();
    }
    @Override public void playPressSound(net.minecraft.client.audio.SoundHandler handler) {ConsoleAudio.play("confirm");}
  }
  private final class LayerOptions extends ConsolePanelScreen {
    final int index;
    private Ps4MenuArt popup;
    LayerOptions(int index) {super(ConsoleFlatWorld.this,"Layer Options");this.index=index;panelH=150;}
    @Override public void initGui() {
      super.initGui();addRow(0,0,"Edit Layer");addRow(1,1,"Add Layer");addRow(2,2,"Delete Layer");addRow(3,3,"Back");
      popup=new Ps4MenuArt("MessageBox",width,height);
      for(int i=0;i<buttonList.size();i++)popup.place(buttonList.get(i),"Button"+i,600,60);
      buttonList.get(1).enabled=model.height()<256;buttonList.get(2).enabled=model.size()>1;
    }
    @Override protected void shell() {
      Ps4MenuArt.backdrop(width,height);popup.group("BackgroundPanel");
      popup.label(title,660,260,600,"FJ_Label_Black",ConsoleTheme.DARK);
      popup.label("Add, edit or delete a layer.",660,312,600,"FJ_Label_Black",ConsoleTheme.DARK);
    }
    @Override protected void actionPerformed(GuiButton b) {
      if(b.id==0 || b.id==1)mc.displayGuiScreen(new ConsoleFlatLayerSelector(ConsoleFlatWorld.this,model.layer(index),model.available(index,b.id==0),b.id==0,(block,metadata,height)->model.put(index,b.id==0,height,block,metadata)));
      else if(b.id==2) {model.remove(index);back();}
      else back();
    }
  }
  @Override public void controllerOpened() {rebuild();ControllerMenus.focus(this,100+selected[tab]);}
  @Override public boolean controllerDirection(int direction) {
    if(direction==PadState.UP || direction==PadState.DOWN)select(selected[tab]+(direction==PadState.UP?-1:1));return true;
  }
  @Override public boolean controllerButton(int button) {
    if(button==PadState.CROSS) {ConsoleAudio.play("confirm");activate();return true;}
    if(button==PadState.SQUARE && tab==0) {toggleMove();return true;}
    if(button==PadState.TRIANGLE) {presets();return true;}
    if(button==PadState.L1 || button==PadState.R1) {changeTab(button==PadState.L1?-1:1);return true;}
    return false;
  }
}

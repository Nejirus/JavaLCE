package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.util.NonNullList;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.input.*;

/** mcps4155 SuperFlatEditLayerMenu1080 block grid, preview and height control. */
final class ConsoleFlatLayerSelector extends ConsolePanelScreen implements ControllerScreen {
  interface Apply {void layer(Block block,int metadata,int height);}
  private static final class Entry {
    final Block block;final int metadata;final ItemStack stack;
    Entry(Block block,int metadata,ItemStack stack) {this.block=block;this.metadata=metadata;this.stack=stack;}
    String name() {return stack.isEmpty()?block.getLocalizedName():stack.getDisplayName();}
  }
  private final List<Entry> entries=new ArrayList<>();
  private final Apply apply;
  private final int maxHeight;
  private int selected,heightValue=1,page,gridRows=5,pageSize=50;
  private int sliderY,detailY,okY;
  private boolean dragging;
  private Ps4MenuArt art;
  private float cellSize;
  private float[] grid;

  ConsoleFlatLayerSelector(GuiScreen parent,FlatLayerInfo layer,int maxHeight,boolean edit,Apply apply) {
    super(parent,edit?"Edit Layer":"Add Layer");this.apply=apply;this.maxHeight=maxHeight;
    entries.add(new Entry(Blocks.AIR,0,ItemStack.EMPTY));
    entries.add(new Entry(Blocks.WATER,0,new ItemStack(Items.WATER_BUCKET)));
    entries.add(new Entry(Blocks.LAVA,0,new ItemStack(Items.LAVA_BUCKET)));
    for(Block block:Block.REGISTRY) {
      if(block instanceof BlockLiquid)continue;
      Item item=Item.getItemFromBlock(block);if(item==Items.AIR)continue;
      NonNullList<ItemStack> variants=NonNullList.create();block.getSubBlocks(item,CreativeTabs.SEARCH,variants);
      if(variants.isEmpty())variants.add(new ItemStack(item));
      for(ItemStack stack:variants)entries.add(new Entry(block,stack.getMetadata(),stack));
    }
    if(edit) {
      heightValue=layer.getLayerCount();Block block=layer.getLayerMaterial().getBlock();
      int metadata=block.getMetaFromState(layer.getLayerMaterial());
      for(int i=0;i<entries.size();i++)if(entries.get(i).block==block && entries.get(i).metadata==metadata) {selected=i;break;}
    }
  }
  @Override public void initGui() {
    art=new Ps4MenuArt("SuperFlatEditLayerMenu",width,height);
    panelX=Math.round(art.rootX());panelY=Math.round(art.rootY());
    panelW=Math.round(950*art.scale);panelH=Math.round(755*art.scale);
    grid=art.control("containerList",50,50);cellSize=81*art.scale;
    gridRows=5;pageSize=50;
    sliderY=Math.round(art.control("LayerHeight",900,48)[1]);
    detailY=Math.round(art.py(art.scene.root[1]+578));
    okY=Math.round(art.control("ConfirmLayer",600,60)[1]);
    page=selected/pageSize;rebuild();
  }
  private int pages() {return Math.max(1,(entries.size()+pageSize-1)/pageSize);}
  private void rebuild() {
    buttonList.clear();
    for(int i=0;i<pageSize;i++)
      buttonList.add(new Cell(i,Math.round(grid[0]+i%10*cellSize),Math.round(grid[1]+i/10*cellSize)));
    ConsoleSlider height=new ConsoleSlider(100,0,0,220,
        ()->maxHeight==1?0:(heightValue-1)/(double)(maxHeight-1),
        v->heightValue=1+(int)Math.round(v*(maxHeight-1)),()->"Layer Height: "+heightValue);
    art.place(height,"LayerHeight",900,48);buttonList.add(height);
    buttonList.add(art.place(new ConsoleButton(101,0,0,200,20,"OK"),"ConfirmLayer",600,60));
  }
  private void page(int value) {
    int next=Math.max(0,Math.min(pages()-1,value));
    if(page==next)return;page=next;rebuild();ControllerMenus.focus(this,0);ConsoleAudio.play("focus");
  }
  private void scrollAt(int y) {page((int)Math.round((pages()-1)*(y-grid[1])/(double)Math.max(1,405*art.scale-1)));}
  @Override protected void actionPerformed(GuiButton b) {
    if(b.id<100) {selected=page*pageSize+b.id;}
    else if(b.id==101) {Entry entry=entries.get(selected);apply.layer(entry.block,entry.metadata,heightValue);back();}
  }
  @Override public void drawScreen(int mx,int my,float partial) {
    Ps4MenuArt.backdrop(width,height);art.group("MainPanel");
    float rx=art.scene.root[0],ry=art.scene.root[1];
    art.label(title,rx+31,ry+31,850,"FJ_Label_Black",ConsoleTheme.DARK);
    Entry selected=entries.get(this.selected);
    art.label(heightValue+"",rx+48,ry+600,100,"FJ_Label",ConsoleTheme.TEXT);
    icon(selected.stack,art.px(rx+130),art.py(ry+586));
    art.label(selected.name(),rx+196,ry+600,650,"FJ_Label",ConsoleTheme.TEXT);
    float thumb=pages()==1?0:page*(405-48f)/(pages()-1);
    art.widget("skinHDGraphics:FJ_panel9Grid_16",rx+863,ry+86+thumb,48,48);
    for(GuiButton b:buttonList)b.drawButton(mc,mx,my);
    ConsoleTheme.footer(width,height,"cross","Select","circle","Back","left_trigger","Page Up","right_trigger","Page Down");
  }
  private void icon(ItemStack stack,float x,float y) {
    if(stack.isEmpty())return;GlStateManager.pushMatrix();GlStateManager.translate(x,y,0);GlStateManager.scale(art.scale*4,art.scale*4,1);ConsoleTheme.item(stack,0,0);GlStateManager.popMatrix();
  }
  private final class Cell extends GuiButton {
    Cell(int id,int x,int y) {super(id,x,y,Math.round(cellSize),Math.round(cellSize),"");enabled=page*pageSize+id<entries.size();}
    @Override public void drawButton(Minecraft mc,int mx,int my) {
      hovered=ConsoleTheme.buttonHover(this,mx,my);
      Ps4MenuArt.widgetAt("skinHDGraphics:IconHolder_1x1border",xPosition,yPosition,cellSize,cellSize);
      if(!enabled)return;
      if(MenuFocus.focused(this,hovered))Ps4MenuArt.widgetAt("skinHDGraphicsInGame:SlotHighlight",xPosition+4*art.scale,yPosition+4*art.scale,cellSize-8*art.scale,cellSize-8*art.scale);
      GlStateManager.pushMatrix();GlStateManager.translate(xPosition+4*art.scale,yPosition+4*art.scale,0);GlStateManager.scale((cellSize-8*art.scale)/16,(cellSize-8*art.scale)/16,1);
      ConsoleTheme.item(entries.get(page*pageSize+id).stack,0,0);GlStateManager.popMatrix();
    }
    @Override public void playPressSound(net.minecraft.client.audio.SoundHandler handler) {ConsoleAudio.play("focus");}
  }
  @Override public void handleMouseInput() throws IOException {
    super.handleMouseInput();int wheel=Mouse.getEventDWheel();if(wheel!=0)page(page+(wheel>0?-1:1));
  }
  @Override protected void mouseClicked(int x,int y,int button) throws IOException {
    if(button==0 && x>=art.px(art.scene.root[0]+863) && x<art.px(art.scene.root[0]+911) && y>=grid[1] && y<grid[1]+405*art.scale) {dragging=true;scrollAt(y);return;}
    super.mouseClicked(x,y,button);
  }
  @Override protected void mouseClickMove(int x,int y,int button,long elapsed) {if(dragging)scrollAt(y);else super.mouseClickMove(x,y,button,elapsed);}
  @Override protected void mouseReleased(int x,int y,int button) {dragging=false;super.mouseReleased(x,y,button);}
  @Override protected void keyTyped(char c,int key) throws IOException {
    if(key==Keyboard.KEY_PRIOR || key==Keyboard.KEY_NEXT)page(page+(key==Keyboard.KEY_PRIOR?-1:1));
    else if(key==Keyboard.KEY_RETURN) {GuiButton b=MenuFocus.button(this);if(b!=null)actionPerformed(b);}
    else if(key==Keyboard.KEY_UP || key==Keyboard.KEY_DOWN || key==Keyboard.KEY_LEFT || key==Keyboard.KEY_RIGHT)
      controllerDirection(key==Keyboard.KEY_UP?PadState.UP:key==Keyboard.KEY_DOWN?PadState.DOWN:key==Keyboard.KEY_LEFT?PadState.LEFT:PadState.RIGHT);
    else super.keyTyped(c,key);
  }
  @Override public void controllerOpened() {ControllerMenus.focus(this,selected%pageSize);}
  @Override public boolean controllerDirection(int direction) {
    int id=MenuFocus.id(this),next=id;
    if(id==100 && (direction==PadState.LEFT || direction==PadState.RIGHT)) {
      heightValue=Math.max(1,Math.min(maxHeight,heightValue+(direction==PadState.LEFT?-1:1)));return true;
    }
    if(direction==PadState.DOWN)next=id<100?(id+10>=Math.min(pageSize,entries.size()-page*pageSize)?100:id+10):101;
    if(direction==PadState.UP)next=id==101?100:id==100?Math.min(pageSize,entries.size()-page*pageSize)-1:Math.max(0,id-10);
    if(direction==PadState.LEFT && id<100)next=Math.max(0,id-1);
    if(direction==PadState.RIGHT && id<100)next=Math.min(Math.min(pageSize,entries.size()-page*pageSize)-1,id+1);
    ControllerMenus.focus(this,next);if(next!=id)ConsoleAudio.play("focus");return true;
  }
  @Override public boolean controllerButton(int button) {
    if(button==PadState.L2 || button==PadState.R2) {page(page+(button==PadState.L2?-1:1));return true;}
    if(button==PadState.CROSS) {GuiButton b=MenuFocus.button(this);if(b!=null && b.id!=100) {b.playPressSound(mc.getSoundHandler());actionPerformed(b);}return true;}
    return false;
  }
}

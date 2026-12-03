package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.ControllerCursor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

/** FJ_TexturePackList: fixed-size horizontal slots, active preview, and confirm-to-apply. */
final class ConsolePackSelector extends GuiButton {
  final ConsolePacks.Selection selection;
  ConsolePackSelector(int id,ConsolePacks.Selection selection) {
    super(id,0,0,220,36,"");this.selection=selection;
  }

  boolean focused(int mx,int my) {
    return ControllerCursor.active() ? MenuFocus.focused(this,false) : ConsoleTheme.buttonHover(this,mx,my);
  }

  @Override public void drawButton(Minecraft mc,int mx,int my) {
    if (!visible) return;
    float[] r=LceWidgets.bounds(this);
    boolean focus=focused(mx,my);
    hovered=ConsoleTheme.buttonHover(this,mx,my);
    selection.focus(focus);
    LceWidgets.label("Texture Packs",r[0],r[1]-37f/3,focus?0xffffff00:ConsoleTheme.DARK);
    Ps4MenuArt.widgetAt("skinHDGraphics:FJ_PanelRecess",r[0],r[1],r[2],r[3]);
    int count=selection.visibleSlots(r[2]);
    float inset=(r[2]-count*30)/2;
    for(int i=0;i<count && selection.first+i<selection.size();i++) {
      int index=selection.first+i;
      float x=r[0]+inset+i*30,y=r[1]+(r[3]-30)/2;
      selection.icon(index,x+1,y+1,28,28);
      if(index==selection.preview)
        ConsoleTheme.spriteAt(LceWidgets.path("pack_outline"),x,y,30,30);
    }
    if(selection.first>0) arrow(r[0]+inset/2,r[1]+r[3]/2,true);
    if(selection.first+count<selection.size()) arrow(r[0]+r[2]-inset/2,r[1]+r[3]/2,false);
    GlStateManager.color(1,1,1,1);
  }

  private void arrow(float x,float y,boolean left) {
    GlStateManager.pushMatrix();
    GlStateManager.translate(x,y,0);
    if(left)GlStateManager.scale(-1,1,1);
    ConsoleTheme.spriteAt(LceWidgets.path("scroll_arrow"),-3,-5.5f,6,11);
    GlStateManager.popMatrix();
  }

  @Override public boolean mousePressed(Minecraft mc,int mx,int my) {
    if(!enabled || !visible || !ConsoleTheme.buttonHover(this,mx,my)) return false;
    // Controller confirm uses the list's focused entry. Its synthetic click is at
    // the widget center, which must not select a different visible mouse slot.
    if(ControllerCursor.active() && !ControllerCursor.pointerMode()
        && MenuFocus.id(mc.currentScreen)==id) return true;
    float[]r=LceWidgets.bounds(this);
    int count=selection.visibleSlots(r[2]);float inset=(r[2]-count*30)/2;
    if(mx<r[0]+inset) {selection.move(-1,count);return false;}
    if(mx>=r[0]+r[2]-inset) {selection.move(1,count);return false;}
    int index=selection.first+(int)((mx-r[0]-inset)/30);
    if(index>=selection.size())return false;
    selection.select(index,count);
    return true;
  }

  @Override public void playPressSound(net.minecraft.client.audio.SoundHandler handler) {
    ConsoleAudio.play("confirm");
  }
}

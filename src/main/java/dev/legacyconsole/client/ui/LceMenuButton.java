package dev.legacyconsole.client.ui;

import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StringUtils;

/** FJ_MenuButton / FJ_Button timelines and original skinGraphics pixels. */
final class LceMenuButton {
  private static final float[] FIRST = {1,.921875f,.8515625f,.78125f,.71875f,.6484375f,
      .6015625f,.6484375f,.7109375f,.76171875f,.8203125f,.859375f,.91015625f,.94921875f,1};
  private static final WeakHashMap<GuiScreen, State> STATES = new WeakHashMap<>();

  private static final class State {
    final long entered = System.nanoTime();
    int initial = Integer.MIN_VALUE, pressed = Integer.MIN_VALUE;
    long pressedAt;
  }

  private LceMenuButton() {}

  static void enter(GuiScreen screen) { STATES.put(screen,new State()); }

  static void press(GuiButton button) {
    GuiScreen screen=Minecraft.getMinecraft().currentScreen;
    if(screen==null)return;
    State state=STATES.computeIfAbsent(screen,s->new State());
    state.pressed=button.id;state.pressedAt=System.nanoTime();
  }

  static void draw(GuiButton button,float[] r,boolean focused) {
    Minecraft mc=Minecraft.getMinecraft();
    State state=STATES.computeIfAbsent(mc.currentScreen,s->new State());
    if(focused && state.initial==Integer.MIN_VALUE)state.initial=button.id;
    long now=System.nanoTime();
    // Active_Pressed occupies eleven frames of the original 30 Hz timeline.
    boolean pressed=button.enabled && state.pressed==button.id
        && now-state.pressedAt<11_000_000_000L/30;
    boolean key=button instanceof ConsoleButton && ((ConsoleButton)button).keyboardKey;
    if(key) {
      // FJ_KeyboardButtons uses TextInputBG and LayoutButton_Outline, not the wide menu face.
      if(focused)ConsoleTheme.spriteAt(LceWidgets.path("key_outline"),r[0]-1,r[1]-1,r[2]+2,r[3]+2);
      float inset=pressed?1:0;
      ConsoleTheme.spriteAt(LceWidgets.path(((ConsoleButton)button).keyboardControl
          ?"text_border":"text_background"),r[0]+inset,r[1]+inset,r[2]-2*inset,r[3]-2*inset);
    } else ConsoleTheme.spriteAt(LceWidgets.path("menu_button"),r[0],r[1],r[2],r[3]);
    if(focused && !pressed && !key) {
      int frame=(int)((now-state.entered)*30/1_000_000_000L);
      float alpha=button.enabled?1:.6484375f;
      if(button.enabled && state.initial==button.id && frame>=0 && frame<FIRST.length)
        alpha=FIRST[frame];
      ConsoleTheme.regionSprite(LceWidgets.path("menu_button_selected"),r[0],r[1],r[2],r[3],
          0,0,1,1,alpha);
    }
    int color=button.enabled?(focused&&!pressed?0xffffff00:0xffffffff)
        :(focused?0xffffffa0:0xffcccccc);
    String label=StringUtils.stripControlCodes(button.displayString);
    float textScale=button instanceof ConsoleButton?((ConsoleButton)button).textScale:1;
    net.minecraft.client.renderer.GlStateManager.pushMatrix();
    net.minecraft.client.renderer.GlStateManager.translate(r[0],r[1],0);
    net.minecraft.client.renderer.GlStateManager.scale(textScale,textScale,1);
    float textWidth=r[2]/textScale,textHeight=r[3]/textScale;
    LcePromptFont font=LcePromptFont.INSTANCE;
    label=font.fit(label,Math.max(0,(int)textWidth-8));
    // FJ_MenuButton::Init requests centered labels; use the installed runtime bitmap font.
    float[] ink=font.ink(label);
    float x=(textWidth-ink[0]-ink[1])/2;
    float y=(textHeight-7)/2-4;
    float units=mc.displayHeight>=1080?3:2;
    // FJ_Label's zero-blur, black DropShadowFilter: distance 1, angle 0.785385.
    ConsoleTheme.promptLabel(label,x+(float)Math.cos(.7853851318359375)/units,
        y+(float)Math.sin(.7853851318359375)/units,0xff000000,false);
    ConsoleTheme.promptLabel(label,x,y,color,false);
    net.minecraft.client.renderer.GlStateManager.popMatrix();
  }
}

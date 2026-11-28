package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.GuiButton;

/** The original fully-open 1080p create/load scenes, converted to the 640x360 canvas. */
final class ConsoleLaunchLayout {
  final float x,y,w=245,h,sidebarX,sidebarY,sidebarW=167,sidebarH=216;
  private final boolean create;

  ConsoleLaunchLayout(int width,int height,boolean create) {
    this.create=create;
    float dx=(width-640)/2f,dy=(height-360)/2f;
    x=dx+(create?355:340)/3f;
    y=dy+(create?225:255)/3f;
    h=(create?675:682)/3f;
    sidebarX=dx+(create?1068:1053)/3f;
    sidebarY=dy+(create?237:270)/3f;
  }

  <T extends GuiButton> T place(T button,String control) {
    float rx,ry,rw=220,rh=20;
    if (create) {
      switch(control) {
        case "name":rx=38;ry=69;rw=218;rh=18;break;
        case "mode":rx=36;ry=143;break;
        case "difficulty":rx=38;ry=221;rw=.72845458984375f*300;rh=16;break;
        case "packs":rx=36;ry=324;rh=35.333f;break;
        case "online":rx=41;ry=447;rh=12;break;
        case "more":rx=36;ry=501;break;
        case "launch":rx=36;ry=578;break;
        default:throw new IllegalArgumentException(control);
      }
    } else {
      switch(control) {
        case "mode":rx=37;ry=185;break;
        case "difficulty":rx=39;ry=258;rw=.728485107421875f*300;rh=16;break;
        case "packs":rx=37;ry=356;rh=35.333f;break;
        case "online":rx=42;ry=472;rh=12;break;
        case "more":rx=37;ry=519;break;
        case "launch":rx=37;ry=589;break;
        default:throw new IllegalArgumentException(control);
      }
    }
    return LceWidgets.place(button,x+rx/3,y+ry/3,rw,rh);
  }

  void render(ConsolePacks.Selection packs) {
    // Source depth order: the description is below the main form. It starts open.
    packs.sidebar(sidebarX,sidebarY,sidebarW,sidebarH,create);
    LceWidgets.panel("panel",x,y,w,h);
  }
}

package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.GuiButton;

/** Original mcps4155 create/load controls and their expanded texture-pack description. */
final class ConsoleLaunchLayout {
  final float x,y,w,h,sidebarX,sidebarY,sidebarW,sidebarH;
  final Ps4MenuArt art;
  private final boolean create;
  ConsoleLaunchLayout(int width,int height,boolean create) {
    this.create=create;
    art=new Ps4MenuArt(create?"CreateWorldMenu":"LoadMenu",width,height);
    x=art.rootX();y=art.rootY();
    w=735*art.scale;h=(create?675:682)*art.scale;
    sidebarX=art.px(art.scene.root[0]+710);
    sidebarY=art.py(art.scene.root[1]+(create?12:13));
    sidebarW=501*art.scale;sidebarH=(create?648:660)*art.scale;
  }
  <T extends GuiButton> T place(T button,String control) {
    String name;
    float width=600,height=60;
    switch(control) {
      case "name":name="EditWorldName";width=660;height=54;break;
      case "mode":name="GameModeToggle";width=900;height=48;break;
      case "difficulty":name="Difficulty";width=900;height=48;break;
      case "packs":name="TexturePackSelector";width=660;height=106;break;
      case "online":name="CheckboxOnline";width=660;height=36;break;
      case "more":name="MoreOptions";break;
      case "launch":name=create?"NewWorld":"LoadSettings";break;
      default:throw new IllegalArgumentException(control);
    }
    return art.place(button,name,width,height);
  }
  void render(ConsolePacks.Selection packs) {
    art.group("MainPanel");
    packs.sidebarContents(sidebarX,sidebarY,sidebarW,sidebarH,create);
  }
}

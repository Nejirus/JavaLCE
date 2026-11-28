package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.ControllerScreen;
import dev.legacyconsole.client.input.PadState;
import dev.legacyconsole.port.*;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Original PS4 MessageBox1080, with Java's actual network failure text. */
public final class Ps4DisconnectedScreen extends LegacyScreen implements ControllerScreen {
  private final Component heading,reason;
  private final ConsoleMainMenu background=new ConsoleMainMenu();
  private Ps4UiArt art;
  private Ps4MessageBoxLayout.Flow flow;
  private List<FormattedCharSequence> lines;
  private int scroll;
  private static final int VISIBLE_LINES=12;

  public Ps4DisconnectedScreen(DisconnectedScreen original) {
    this(original.getTitle(),((dev.legacyconsole.mixin.DisconnectedScreenAccess)original).legacy$reason());
  }
  public Ps4DisconnectedScreen(Component heading,Component reason){this.heading=heading;this.reason=reason.copy();}
  @Override public void initGui() {
    background.setWorldAndResolution(mc,width,height);
    art=new Ps4UiArt("MessageBox",width,height);
    float textWidth=(Ps4UiArt.DATA.label.bounds[1]-Ps4UiArt.DATA.label.bounds[0])*art.matrix("Content")[0];
    lines=mc.font.split(reason,(int)(textWidth/3));
    float[] content=art.matrix("Content"),button=art.matrix("Button3");
    float buttonHeight=Ps4UiArt.DATA.sprites.get("FJ_MainMenuButton_Norm").size[1]*button[3];
    flow=Ps4MessageBoxLayout.reflow(content[5],37*Math.max(1,Math.min(VISIBLE_LINES,lines.size())),button[5],buttonHeight);
    scroll=Math.min(scroll,Math.max(0,lines.size()-VISIBLE_LINES));
    // The console keeps Button3 for a one-button message (0x8273e0).
    var r=art.rect(button[4],button[5]+flow.delta()+flow.shift(),600,buttonHeight);
    buttonList.add(new GuiButton(0,(int)r.x(),(int)r.y(),(int)Math.ceil(r.w()),(int)Math.ceil(r.h()),Ps4UiArt.text("b9a1bf4d")) {
      @Override public void drawButton(Minecraft game,int mx,int my) {
        boolean selected=ConsoleTheme.buttonHover(this,mx,my)||dev.legacyconsole.client.input.ControllerCursor.active();
        art.image(selected?"MainMenuButton_Over":"FJ_MainMenuButton_Norm",r);
        art.text(displayString,art.rect(button[4]+2,button[5]+flow.delta()+flow.shift()+15,596,30),
            selected?0xffffff00:0xffffffff,true,3);
      }
    });
  }
  @Override public void drawScreen(int mx,int my,float partial) {
    background.drawMenu(-10000,-10000,partial,false);
    var node=art.scene.background.get(0);var panel=Ps4UiArt.DATA.panels.get(node.symbol);
    float[] end=panel.pieces.get(8).rect,m=node.matrix;float sourceHeight=end[1]+end[3];
    art.panel(node.symbol,m[4],m[5]+flow.shift(),m[0],m[3]+flow.delta()/sourceHeight);
    float[] title=art.matrix("Title"),content=art.matrix("Content");
    String titleText=heading.getString();
    if(heading instanceof net.minecraft.network.chat.TranslatableComponent translated)
      titleText=switch(translated.getKey()) {
        case "connect.failed"->Ps4UiArt.text("4bb9d6ae");
        case "disconnect.lost"->Ps4UiArt.text("f1c0f3d9");
        default->titleText;
      };
    art.textAt(titleText,title[4],title[5]+flow.shift(),600,ConsoleTheme.DARK,false);
    GlStateManager.pushMatrix();GlStateManager.translate(art.x+content[4]*art.scale,
        art.y+(content[5]+flow.shift())*art.scale,0);GlStateManager.scale(art.scale*3,art.scale*3,1);
    for(int i=scroll;i<Math.min(lines.size(),scroll+VISIBLE_LINES);i++)
      mc.font.draw(PortGraphics.pose,lines.get(i),0,(i-scroll)*37f/3,ConsoleTheme.DARK);
    GlStateManager.popMatrix();
    super.drawScreen(mx,my,partial);ConsoleTheme.footer(width,height,"cross",Ps4UiArt.text("8d6323ed"));
  }
  @Override protected void actionPerformed(GuiButton button){onClose();}
  @Override public void onClose(){mc.setScreen(new ConsoleMainMenu());}
  @Override protected void keyTyped(char c,int key) {
    if(key==Keyboard.KEY_RETURN||key==Keyboard.KEY_ESCAPE)onClose();
    else if(key==Keyboard.KEY_DOWN||key==Keyboard.KEY_NEXT)scroll(1);
    else if(key==Keyboard.KEY_UP||key==Keyboard.KEY_PRIOR)scroll(-1);
  }
  private void scroll(int n){scroll=Math.max(0,Math.min(Math.max(0,lines.size()-VISIBLE_LINES),scroll+n));}
  @Override public void handleMouseInput(){int wheel=Mouse.getEventDWheel();if(wheel!=0)scroll(wheel>0?-1:1);}
  @Override public boolean controllerPointer(){return false;}
  @Override public boolean controllerDirection(int d){scroll(d==PadState.UP?-1:d==PadState.DOWN?1:0);return true;}
  @Override public boolean controllerButton(int b){if(b==PadState.CROSS){onClose();return true;}return false;}
}

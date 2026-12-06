package dev.legacyconsole.client.ui;

import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import dev.legacyconsole.port.GuiButton;

/** Console LoadMenu reset choices, ported from 1.11.2; Back cancels launch. */
public final class ConsoleResetNetherScreen extends ConsolePanelScreen {
  private final Consumer<Boolean> launch;
  private static final String WARNING = "Are you sure you want to reset the Nether in this savegame to its default state? You will lose anything you have built in the Nether!";
  ConsoleResetNetherScreen(Screen parent,Consumer<Boolean> launch) {super(parent,"Reset Nether");this.launch=launch;panelH=176;}
  @Override public void initGui() {
    super.initGui();
    buttonList.add(new ConsoleButton(0,panelX+18,panelY+118,panelW-36,20,"Don't Reset Nether"));
    buttonList.add(new ConsoleButton(1,panelX+18,panelY+142,panelW-36,20,"Reset Nether"));
  }
  @Override protected void actionPerformed(GuiButton b) {launch.accept(b.id==1);}
  @Override public void drawScreen(int x,int y,float partial) {
    super.drawScreen(x,y,partial);fontRendererObj.drawSplitString(WARNING,panelX+18,panelY+36,panelW-36,ConsolePackPalette.confirmationText());
  }
  static final class Failure extends ConsolePanelScreen {
    private final String message;
    Failure(Screen parent,String message) {super(parent,"Nether Reset Failed");this.message=message==null?"The Nether could not be reset. See the log for details.":message;panelH=176;}
    @Override public void initGui() {super.initGui();buttonList.add(new ConsoleButton(0,panelX+18,panelY+142,panelW-36,20,"Back"));}
    @Override protected void actionPerformed(GuiButton b) {back();}
    @Override public void drawScreen(int x,int y,float partial) {super.drawScreen(x,y,partial);fontRendererObj.drawSplitString(message,panelX+18,panelY+36,panelW-36,ConsolePackPalette.confirmationText());}
  }
}

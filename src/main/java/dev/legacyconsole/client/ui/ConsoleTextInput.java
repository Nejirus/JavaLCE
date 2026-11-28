package dev.legacyconsole.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

/** Original LCE text input presentation; activation opens the existing controller keyboard. */
final class ConsoleTextInput extends GuiButton {
  ConsoleTextInput(int id,int x,int y,int w,int h,String text) {
    super(id,x,y,w,h,text);
  }

  @Override public void drawButton(Minecraft mc,int mx,int my) {
    if (!visible) return;
    hovered=ConsoleTheme.buttonHover(this,mx,my);
    float[] r=LceWidgets.bounds(this);
    LceWidgets.textInput(r[0],r[1],r[2],r[3],displayString,
        enabled && MenuFocus.focused(this,hovered),enabled);
  }

  @Override public boolean mousePressed(Minecraft mc,int x,int y) {
    return enabled && visible && ConsoleTheme.buttonHover(this,x,y);
  }

  @Override public void playPressSound(net.minecraft.client.audio.SoundHandler sounds) {
    dev.legacyconsole.client.ConsoleAudio.play("confirm");
  }
}

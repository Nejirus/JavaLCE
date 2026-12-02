package dev.legacyconsole.client.ui;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.gui.*;
import net.minecraft.world.gen.ChunkProviderSettings;

/** The game's complete preset data, displayed with the reference console widgets. */
public final class ConsolePresetScreen extends ConsolePanelScreen implements dev.legacyconsole.client.input.ControllerScreen {
  private final List<String> names = new ArrayList<>(), values = new ArrayList<>();
  private final Consumer<String> accept;
  private int page;
  private final boolean flat;
  private Ps4MenuArt art;
  private int rows=5;

  public ConsolePresetScreen(GuiScreen parent, boolean flat, Consumer<String> accept) {
    super(parent, flat ? "Superflat Presets" : "World Presets");
    this.accept = accept;
    this.flat = flat;
    panelW = 300;
    panelH = 202;
    Class<?> type = flat ? GuiFlatPresets.class : GuiScreenCustomizePresets.class;
    try {
      Class.forName(type.getName(), true, type.getClassLoader());
      for (Field f : type.getDeclaredFields())
        if (Modifier.isStatic(f.getModifiers()) && List.class.isAssignableFrom(f.getType())) {
          f.setAccessible(true);
          for (Object entry : (List<?>) f.get(null)) {
            String name = null, value = null;
            for (Field v : entry.getClass().getDeclaredFields()) {
              v.setAccessible(true);
              Object o = v.get(entry);
              if (o instanceof String) {
                String s = (String) o;
                if (flat && s.contains(";")) value = s;
                else name = s;
              } else if (o instanceof ChunkProviderSettings.Factory) value = o.toString();
            }
            if (name != null && value != null) {
              names.add(name);
              values.add(value);
            }
          }
          break;
        }
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Cannot read native presets", e);
    }
  }

  @Override
  public void initGui() {
    super.initGui();
    if(flat) {
      art=new Ps4MenuArt("SuperFlatPresets",width,height);
      rows=7;
    }
    rebuild();
  }

  private void rebuild() {
    buttonList.clear();
    for(int i=0;i<rows && page*rows+i<names.size();i++) {
      if(flat) {
        final int id=i;
        GuiButton button=new GuiButton(i,0,0,200,30,names.get(page*rows+i)) {
          @Override public void drawButton(net.minecraft.client.Minecraft mc,int mx,int my) {
            hovered=ConsoleTheme.buttonHover(this,mx,my);
            float[] r=LceWidgets.bounds(this);
            boolean focus=MenuFocus.focused(this,hovered);art.listButton(r,focus);
            String text=names.get(page*rows+id);
            art.label(text,(r[0]-art.x)/art.scale+80,(r[1]-art.y)/art.scale+26,
                740,focus?"FJ_Label_Selected":"FJ_Label",focus?0xffffff00:ConsoleTheme.TEXT);
          }
        };
        buttonList.add(LceWidgets.place(button,art.px(535.5f),art.py(229.1f+i*90),850*art.scale,90*art.scale));
      } else addRow(i,i,names.get(page*rows+i));
    }
    if(flat)return;
    buttonList.add(new ConsoleButton(10, panelX + 18, panelY + 173, 40, 20, "<"));
    buttonList.add(new ConsoleButton(11, panelX + 62, panelY + 173, 40, 20, ">"));
    buttonList.add(
        new ConsoleButton(12, panelX + 106, panelY + 173, panelW - 124, 20, "Enter Preset Code"));
  }

  @Override public void drawScreen(int mx,int my,float partial) {
    if(!flat){super.drawScreen(mx,my,partial);return;}
    Ps4MenuArt.backdrop(width,height);
    art.background();
    art.label(title,500,170,850,"FJ_Label_Black",ConsoleTheme.DARK);
    for(GuiButton button:buttonList)button.drawButton(mc,mx,my);
    if(page>0)art.widget("skinHDGraphics:scrollUp",1350,198,48,33);
    if((page+1)*rows<names.size())art.widget("skinHDGraphics:scrollDown",1350,890,48,33);
    ConsoleTheme.footer(width,height,"cross","Select","circle","Back","left_trigger","Page Up","right_trigger","Page Down");
  }

  @Override public void handleMouseInput() throws java.io.IOException {
    super.handleMouseInput();
    if(!flat)return;
    int wheel=org.lwjgl.input.Mouse.getEventDWheel();
    if(wheel!=0) {
      page=Math.max(0,Math.min(page+(wheel>0?-1:1),(names.size()-1)/rows));rebuild();
    }
  }

  @Override public boolean controllerDirection(int direction) {return false;}
  @Override public boolean controllerButton(int button) {
    if(flat && (button==dev.legacyconsole.client.input.PadState.L2 || button==dev.legacyconsole.client.input.PadState.R2)) {
      page=Math.max(0,Math.min(page+(button==dev.legacyconsole.client.input.PadState.L2?-1:1),(names.size()-1)/rows));
      rebuild();dev.legacyconsole.client.input.ControllerMenus.focus(this,0);return true;
    }
    return false;
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id < rows) {
      accept.accept(values.get(page * rows + b.id));
      mc.displayGuiScreen(parent);
    } else if (b.id == 10 || b.id == 11) {
      page = Math.floorMod(page + (b.id == 10 ? -1 : 1), Math.max(1, (names.size()+rows-1)/rows));
      rebuild();
    } else
      mc.displayGuiScreen(
          new ConsoleKeyboard(parent, "Preset Code", "", value -> accept.accept(value)));
  }
}

package dev.legacyconsole.client.ui;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.player.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.server.*;
import net.minecraft.client.resources.language.*;
import net.minecraft.client.sounds.*;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.model.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.vehicle.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.saveddata.maps.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.flat.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.*;
import net.minecraft.resources.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.server.IntegratedServer;
import dev.legacyconsole.port.*;
import dev.legacyconsole.port.Gui;
import dev.legacyconsole.port.GlStateManager;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import dev.legacyconsole.port.ReflectionHelper;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.LceActionPrompts;
import dev.legacyconsole.client.input.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;





import net.minecraft.server.packs.resources.*;
import net.minecraft.server.packs.*;
import com.google.gson.*;
import java.nio.charset.StandardCharsets;
/** The original HD LaunchMoreOptionsMenu tabs, seed input, checkboxes, and description panel. */
public final class ConsoleWorldSettings extends ConsolePanelScreen implements ControllerScreen {
  private final ConsoleCreateWorld create;
  private final ConsoleLoadWorld load;
  private int section;
  private final int[] focusIds = {101, 11};
  private float left, top;
  private Ps4MenuArt art;

  public ConsoleWorldSettings(ConsoleCreateWorld create) {
    super(create, "More World Options");
    this.create = create;
    this.load = null;
  }

  public ConsoleWorldSettings(ConsoleLoadWorld load) {
    super(load, "World Options");
    this.load = load;
    this.create = null;
    section = 0;
    focusIds[0] = 11;
  }

  @Override
  public void initGui() {
    super.initGui();
    art=new Ps4MenuArt("LaunchMoreOptionsMenu",width,height);
    left = art.rootX();
    top = art.rootY();
    panelX = Math.round(left);
    panelY = Math.round(top + 26);
    panelW = 249;
    panelH = 169;
    rebuild();
  }

  private void add(int id, float rx, float ry, float w, float h, String text, boolean enabled) {
    GuiButton b =
        id == 101
            ? new ConsoleTextInput(id, 0, 0, 220, 18, text)
            : new ConsoleButton(id, 0, 0, 220, 20, text);
    if (b instanceof ConsoleButton)
      ((ConsoleButton) b).allowCheckbox =
          id == 4 || id == 7 || id == 10 || id == 11 || id == 6 || id == 13 || id == 15;
    b.enabled = enabled;
    buttonList.add(LceWidgets.place(b, left + rx * art.scale, top + ry * art.scale, w*3*art.scale, h*3*art.scale));
  }

  private String toggle(int id, String caption) {
    LceWidgets.Toggle state = LceWidgets.toggle(create.option(id).displayString);
    return caption + ": " + (state != null && state.checked ? "On" : "Off");
  }

  private void rebuild() {
    buttonList.clear();
    if (load != null) {
      add(
          11,
          39,
          102,
          220,
          12,
          "Fire Spreads: " + (load.fireSpreads() ? "On" : "Off"),
          !load.hostLocked());
      add(
          6,
          39,
          147,
          220,
          12,
          "Host Privileges: "
              + (load.hostPrivileges() ? "On" : "Off")
              + (load.hostLocked() ? " (Locked)" : ""),
          !load.hostLocked());
      add(15,39,192,220,12,"Reset Nether: "+(load.resetNether()?"On":"Off"),true);
      return;
    }
    if (section == 0 && create.legacyWorld()) {
      add(101, 41, 132, 218, 18, create.seedText(), true);
      add(
          13,
          39,
          192,
          220,
          12,
          "Find Balanced Seed: " + (create.findBalancedSeed() ? "On" : "Off"),
          create.balancedSeedAvailable());
      add(5, 40, 240, 220, 20, create.terrainLabel(), true);
      ConsoleSlider size =
          new ConsoleSlider(
              12,
              0,
              0,
              220,
              () -> create.legacyWorldSize().ordinal() / 3.0,
              value -> create.legacyWorldSize((int) Math.round(value * 3)),
              () -> "World Size: " + create.legacyWorldSize().label);
      buttonList.add(LceWidgets.place(size, left+40*art.scale,top+312*art.scale,660*art.scale,60*art.scale));
      ConsoleSlider scale =
          new ConsoleSlider(
              14,
              0,
              0,
              220,
              () -> create.legacyBiomeScale().ordinal() / 2.0,
              value -> create.legacyBiomeScale((int) Math.round(value * 2)),
              () -> "Biome Scale: " + create.legacyBiomeScale().label);
      buttonList.add(LceWidgets.place(scale, left+40*art.scale,top+384*art.scale,660*art.scale,60*art.scale));
      add(4, 39, 453, 220, 12, toggle(4, "Generate Structures"), create.option(4).enabled);
      add(7, 39, 498, 220, 12, toggle(7, "Bonus Chest"), create.option(7).enabled);
    } else if (section == 0) {
      add(101, 41, 152, 218, 18, create.seedText(), true);
      String type = create.option(5).displayString;
      int colon = type.indexOf(':');
      if (colon >= 0) type = type.substring(colon + 1).trim();
      add(
          create.flatWorld() ? 8 : 5,
          40,
          302,
          220,
          20,
          create.flatWorld() ? "Customize Superflat" : create.terrainLabel(),
          true);
      add(4, 39, 372, 220, 12, toggle(4, "Generate Structures"), create.option(4).enabled);
      add(7, 39, 418, 220, 12, toggle(7, "Bonus Chest"), create.option(7).enabled);
      add(10, 39, 464, 220, 12, "Superflat World: " + (create.flatWorld() ? "On" : "Off"), true);
      if (!create.flatWorld() && create.option(8).visible)
        add(8, 39, 510, 220, 20, create.option(8).displayString, create.option(8).enabled);
    } else {
      // Collapse absent online/PVP/trust controls, retaining the source 45px checkbox pitch.
      add(11, 39, 102, 220, 12, "Fire Spreads: " + (create.fireSpreads ? "On" : "Off"), true);
      add(
          6,
          39,
          147,
          220,
          12,
          toggle(6, "Host Privileges"),
          !create.hardcore() && create.option(6).enabled);
    }
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    focusIds[section] = button.id;
    if (load != null) {
      if (button.id == 6) load.toggleHostPrivileges();
      else if (button.id == 11) load.toggleFireSpreads();
      else if (button.id == 15) load.toggleResetNether();
      rebuild();
      ControllerMenus.focus(this, button.id);
      return;
    }
    if (button.id == 12 || button.id == 14) return;
    if (button.id == 13) {
      create.toggleBalancedSeed();
      rebuild();
      ControllerMenus.focus(this, 13);
      return;
    }
    if (button.id == 101) {
      create.editSeed(this);
      return;
    }
    if (button.id == 10) create.toggleFlat();
    else if (button.id == 11) create.fireSpreads = !create.fireSpreads;
    else if (button.id == 5) create.cycleTerrainType();
    else if (button.id == 8) create.customize(this);
    else create.nativeAction(button.id);
    if (mc.screen == this) {
      rebuild();
      ControllerMenus.focus(this, button.id);
    }
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    Ps4MenuArt.backdrop(width, height);
    if (load != null) {
      art.group("TextPanelBackground");
      art.group("WorldOptions");
      tabLabel("World Options",left,true);
      int focused=MenuFocus.id(this);
      for(GuiButton button:buttonList)if(!ControllerCursor.active()&&ConsoleTheme.buttonHover(button,mx,my))focused=button.id;
      String help=focused==15?"RESET_NETHER":focused==6?"HOST_PRIVILEGES":focused==11?"FIRE_SPREADS":null;
      if(help!=null)description(LceActionPrompts.source("IDS_GAMEOPTION_"+help));
      for(GuiButton button:buttonList)button.drawButton(mc,mx,my);
      ConsoleTheme.footer(width,height,"cross","Select","circle","Back");return;
    }
    art.group("BackTabs");
    art.group("TextPanelBackground");
    art.group(section==0?"WorldOptions":"GameOptions");
    tabLabel("World Options",left,section==0);
    tabLabel("Game Options",left+373*art.scale,section==1);
    if (section == 0) {
      art.label("Seed",art.scene.root[0]+38,art.scene.root[1]+(create.legacyWorld()?92:112),660,"FJ_Label_Black",ConsoleTheme.DARK);
      if (!create.legacyWorld()) {
        art.label("Leave blank for a random seed",art.scene.root[0]+39,art.scene.root[1]+209,660,"FJ_Label_Black",ConsoleTheme.DARK);
        art.label(create.flatWorld()?"Superflat Options":"World Type",art.scene.root[0]+38,
            art.scene.root[1]+262,660,"FJ_Label_Black",ConsoleTheme.DARK);
      }
    }
    int id = MenuFocus.id(this);
    for (GuiButton b : buttonList)
      if (!ControllerCursor.active() && ConsoleTheme.buttonHover(b, mx, my)) id = b.id;
    String key =
        id == 4
            ? "STRUCTURES"
            : id == 7
                ? "BONUS_CHEST"
                : id == 10
                    ? "SUPERFLAT"
                    : id == 6 ? "HOST_PRIVILEGES" : id == 11 ? "FIRE_SPREADS" : null;
    String description = key == null ? "" : LceActionPrompts.source("IDS_GAMEOPTION_" + key);
    if (id == 12) description = "Choose the size of the finite Legacy Overworld and Nether. The End uses Minecraft 1.17.1 generation.";
    if (id == 14) description = "Choose the scale of the Overworld and Nether biomes. Large uses Minecraft's normal Nether biome size.";
    if (id == 13)
      description =
          "Search for a random seed with a balanced mix of biomes. Explicit seeds are used unchanged.";
    if (id == 5 && create.legacyWorld()) description = "Legacy: a finite console world.";
    description(description);
    for (GuiButton b : buttonList) b.drawButton(mc, mx, my);
    ConsoleTheme.footer(
        width,
        height,
        "cross",
        "Select",
        "circle",
        "Back",
        "left_bumper",
        "",
        "right_bumper",
        section == 0 ? "Game Options" : "World Options");
  }

  private void description(String text){
    if(text==null)return;float y=art.scene.root[1]+106;
    for(String line:fontRendererObj.listFormattedStringToWidth(text,176)){
      if(y+27>art.scene.root[1]+486)break;
      art.label(line,art.scene.root[0]+755,y,528,"FJ_Html_Label",0xffffffff);y+=27;
    }
  }

  private void tabLabel(String text, float x, boolean selected) {
    float sourceX=(x-left)/art.scale+art.scene.root[0];
    art.centeredLabel(text,sourceX,art.scene.root[1]+(selected?12:20),373,54,
        "FJ_Label_Black",ConsoleTheme.DARK);
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws java.io.IOException {
    if (load == null && button == 0 && y >= top && y < top + 78*art.scale && x >= left && x < left + 747*art.scale) {
      focusIds[section] = MenuFocus.id(this);
      section = x < left + 373*art.scale ? 0 : 1;
      rebuild();
      ControllerMenus.reset();
      return;
    }
    super.mouseClicked(x, y, button);
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (create != null && (direction == PadState.LEFT || direction == PadState.RIGHT)) {
      int delta = direction == PadState.LEFT ? -1 : 1, id = MenuFocus.id(this);
      if (id == 12) {
        create.legacyWorldSize(create.legacyWorldSize().ordinal() + delta);
        return true;
      }
      if (id == 14) {
        create.legacyBiomeScale(create.legacyBiomeScale().ordinal() + delta);
        return true;
      }
    }
    return false;
  }

  @Override
  public void controllerOpened() {
    int id = focusIds[section];
    for (GuiButton button : buttonList)
      if (button.id == id && button.enabled) {
        ControllerMenus.focus(this, id);
        return;
      }
  }

  @Override
  public boolean controllerButton(int button) {
    if (button == PadState.L1 || button == PadState.R1) {
      if (load != null) return true;
      focusIds[section] = MenuFocus.id(this);
      section = 1 - section;
      rebuild();
      ControllerMenus.reset();
      return true;
    }
    if (button == PadState.SQUARE && section == 0 && MenuFocus.id(this) == 101) {
      create.editSeed(this);
      return true;
    }
    return false;
  }
}

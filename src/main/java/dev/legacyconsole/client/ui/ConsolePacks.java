package dev.legacyconsole.client.ui;

import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.ResourceLocation;

final class ConsolePacks {
  private static ResourceLocation defaultIcon;

  private ConsolePacks() {}

  private static String[] bindCurrentIcon() {
    Minecraft mc = Minecraft.getMinecraft();
    List<ResourcePackRepository.Entry> entries =
        mc.getResourcePackRepository().getRepositoryEntries();
    if (!entries.isEmpty()) {
      ResourcePackRepository.Entry e = entries.get(entries.size() - 1);
      e.bindTexturePackIcon(mc.getTextureManager());
      return new String[] {dev.legacyconsole.client.ConsoleBuiltinPacks.name(e), e.getTexturePackDescription()};
    }
    try {
      if (defaultIcon == null)
        defaultIcon =
            mc.getTextureManager()
                .getDynamicTextureLocation(
                    "console_default_pack",
                    new DynamicTexture(
                        mc.getResourcePackRepository().rprDefaultResourcePack.getPackImage()));
      mc.getTextureManager().bindTexture(defaultIcon);
    } catch (IOException e) {
      mc.getTextureManager().bindTexture(new ResourceLocation("textures/misc/unknown_pack.png"));
    }
    return new String[] {"Default", "The classic look of Minecraft."};
  }

  /** Assort.Selector.renderTooltipBox: adjacent pointer panel, icon/name, then description. */
  static void sidebar(int x, int y, int w, int h) {
    ConsoleTheme.sprite("gui/sprites/tiles/pointer_panel", x, y, w, h);
    String[] info = bindCurrentIcon();
    GlStateManager.color(1, 1, 1, 1);
    Gui.drawModalRectWithCustomSizedTexture(x + 7, y + 5, 0, 0, 32, 32, 32, 32);
    Minecraft.getMinecraft()
        .fontRendererObj
        .drawSplitString(info[0], x + 43, y + 8, w - 52, ConsoleTheme.TEXT);
    Minecraft.getMinecraft()
        .fontRendererObj
        .drawSplitString(info[1], x + 8, y + 43, w - 16, ConsoleTheme.TEXT);
  }

  static GuiButton selector(int id, int x, int y, int w, int h) {
    return new GuiButton(id, x, y, w, h, "") {
      @Override
      public void drawButton(Minecraft mc, int mx, int my) {
        hovered =
            mx >= xPosition && mx < xPosition + width && my >= yPosition && my < yPosition + height;
        boolean focus = MenuFocus.focused(this, hovered);
        ConsoleTheme.text(
            "Texture Packs", xPosition + 2, yPosition, focus ? 0xffffff00 : ConsoleTheme.DARK);
        String[] info = bindCurrentIcon();
        int size = Math.min(32, height - 11);
        GlStateManager.color(1, 1, 1, 1);
        Gui.drawModalRectWithCustomSizedTexture(
            xPosition + 10, yPosition + 11, 0, 0, size, size, size, size);
        ConsoleTheme.text(
            ConsoleTheme.fit(info[0], width - size - 28),
            xPosition + size + 20,
            yPosition + height / 2 + 2,
            ConsoleTheme.DARK);
        if (focus)
          ConsoleTheme.sprite(
              "gui/sprites/container/select_icon_highlight",
              xPosition + 8,
              yPosition + 9,
              size + 4,
              size + 4);
      }

      @Override
      public void playPressSound(net.minecraft.client.audio.SoundHandler h) {
        dev.legacyconsole.client.ConsoleAudio.play("confirm");
      }
    };
  }

  /** Native resource packs replace the console DLC catalog; preview never reloads resources. */
  static final class Selection {
    final java.util.List<ResourcePackRepository.Entry> entries;
    int applied,preview,first;
    private boolean focused;
    private final java.util.Map<Integer,ConsolePackInfo> information=new java.util.HashMap<>();
    private final java.util.Map<Integer,ResourceLocation> comparisons=new java.util.HashMap<>();
    private ConsolePackInfo info() {
      return information.computeIfAbsent(preview,index->ConsolePackInfo.read(entries.get(index-1).getResourcePack()));
    }
    void close() {
      for(ResourceLocation texture:comparisons.values())Minecraft.getMinecraft().getTextureManager().deleteTexture(texture);
      comparisons.clear();
    }
    private String nativeText(String key,String fallback) {
      return preview==0?fallback:info().text(Minecraft.getMinecraft().gameSettings.language,key,fallback);
    }
    Selection() {
      dev.legacyconsole.client.ConsoleBuiltinPacks.install();
      Minecraft mc=Minecraft.getMinecraft();
      ResourcePackRepository repository=mc.getResourcePackRepository();
      repository.updateRepositoryEntriesAll();
      entries=new java.util.ArrayList<>(repository.getRepositoryEntriesAll());
      entries.removeIf(dev.legacyconsole.client.ConsoleBuiltinPacks::superseded);
      java.util.List<ResourcePackRepository.Entry> current=repository.getRepositoryEntries();
      String active=current.isEmpty()?null:current.get(current.size()-1).getResourcePackName();
      for(int i=0;i<entries.size();i++)if(entries.get(i).getResourcePackName().equals(active))applied=i+1;
      preview=applied;
      first=Math.max(0,applied-5);
    }
    int size() {return entries.size()+1;}
    int visibleSlots(float width) {return Math.max(1,(int)(width/30)-1);}
    void focus(boolean focus) {
      if(focused && !focus) {preview=applied;first=Math.max(0,Math.min(first,applied));}
      focused=focus;
    }
    void move(int delta,int visible) {
      select(preview+delta,visible);
    }
    void select(int index,int visible) {
      int old=preview;preview=Math.max(0,Math.min(size()-1,index));
      if(preview<first)first=preview;
      if(preview>=first+visible)first=preview-visible+1;
      if(old!=preview)dev.legacyconsole.client.ConsoleAudio.play("pack_scroll");
    }
    String name() {return nativeText("IDS_DISPLAY_NAME",preview==0?"Default":dev.legacyconsole.client.ConsoleBuiltinPacks.name(entries.get(preview-1)));}
    String description() {return nativeText("IDS_TP_DESCRIPTION",preview==0?"The classic Minecraft textures, icons and user interface!":entries.get(preview-1).getTexturePackDescription());}
    void icon(int index,float x,float y,float width,float height) {
      Minecraft mc=Minecraft.getMinecraft();
      if(index==0) {
        try {
          if(defaultIcon==null)defaultIcon=mc.getTextureManager().getDynamicTextureLocation(
              "console_default_pack",new DynamicTexture(mc.getResourcePackRepository().rprDefaultResourcePack.getPackImage()));
          mc.getTextureManager().bindTexture(defaultIcon);
        } catch(IOException error) {
          mc.getTextureManager().bindTexture(new ResourceLocation("textures/misc/unknown_pack.png"));
        }
      } else entries.get(index-1).bindTexturePackIcon(mc.getTextureManager());
        GlStateManager.color(1,1,1,1);
        GlStateManager.pushMatrix();GlStateManager.translate(x,y,0);
        GlStateManager.scale(width,height,1);
        Gui.drawModalRectWithCustomSizedTexture(0,0,0,0,1,1,1,1);
        GlStateManager.popMatrix();
    }
    void sidebar(float x,float y,float width,float height,boolean create) {
      Ps4MenuArt.widgetAt("skinHDGraphics:FJ_PointerTextPanel",x,y,width,height);
      sidebarContents(x,y,width,height,create);
    }
    void sidebarContents(float x,float y,float width,float height,boolean create) {
      float factor=width/167f;
      GlStateManager.pushMatrix();GlStateManager.translate(x,y,0);GlStateManager.scale(factor,factor,1);
      sidebarInfo(0,0,167,height/factor,create);
      GlStateManager.popMatrix();
    }
    private void sidebarInfo(float x,float y,float width,float height,boolean create) {
      // Bind after panel construction so the very first frame cannot sample the panel texture.
      icon(preview,x+13,y+7,32,32);
      Minecraft mc=Minecraft.getMinecraft();
      float ty=y+7;
      for(String line:mc.fontRendererObj.listFormattedStringToWidth(name(),(int)width-61)) {
        if(ty>=y+39)break;
        ConsoleTheme.rawText(line,Math.round(x+48),Math.round(ty),ConsolePackPalette.color("FJ_Label_White",ConsoleTheme.TEXT));ty+=9;
      }
      ty=y+43;
      float comparison=create?134:128;
      for(String line:mc.fontRendererObj.listFormattedStringToWidth(description(),(int)width-26)) {
        if(ty+9>y+comparison-4)break;
        ConsoleTheme.rawText(line,Math.round(x+13),Math.round(ty),ConsolePackPalette.color("FJ_Label_White",ConsoleTheme.TEXT));ty+=9;
      }
      if(preview==0)ConsoleTheme.spriteAt("lce/widgets/default_pack_comparison",x+13,y+comparison,145,72);
      else if(info().comparison!=null) {
        ResourceLocation texture=comparisons.computeIfAbsent(preview,index->mc.getTextureManager()
            .getDynamicTextureLocation("console_pack_comparison",new DynamicTexture(info().comparison)));
        mc.getTextureManager().bindTexture(texture);
        GlStateManager.color(1,1,1,1);
        GlStateManager.pushMatrix();GlStateManager.translate(x+13,y+comparison,0);GlStateManager.scale(145,72,1);
        Gui.drawModalRectWithCustomSizedTexture(0,0,0,0,1,1,1,1);GlStateManager.popMatrix();
      }
    }
    void activate(GuiScreen parent) {
      final int choice=preview;
      if(choice==applied)return;
      Runnable apply=()-> {
        Minecraft mc=Minecraft.getMinecraft();
        java.util.List<ResourcePackRepository.Entry> active=choice==0?java.util.Collections.emptyList():java.util.Collections.singletonList(entries.get(choice-1));
        mc.getResourcePackRepository().setRepositories(active);
        mc.gameSettings.resourcePacks.clear();mc.gameSettings.incompatibleResourcePacks.clear();
        for(ResourcePackRepository.Entry entry:active) {
          mc.gameSettings.resourcePacks.add(entry.getResourcePackName());
          if(entry.getPackFormat()!=3)mc.gameSettings.incompatibleResourcePacks.add(entry.getResourcePackName());
        }
        applied=preview=choice;
        mc.gameSettings.saveOptions();mc.refreshResources();
        if(mc.currentScreen!=parent)mc.displayGuiScreen(parent);
      };
      if(choice>0 && entries.get(choice-1).getPackFormat()!=3)
        Minecraft.getMinecraft().displayGuiScreen(new ConsoleConfirmScreen(parent,"Texture Pack Version",
            "This pack targets another Minecraft resource format. Apply it?",apply));
      else apply.run();
    }
  }

  static void preview(int x, int y, int w, int h) {
    Minecraft mc = Minecraft.getMinecraft();
    ConsoleTheme.sprite("gui/sprites/tiles/panel_recess", x, y, w, h);
    List<ResourcePackRepository.Entry> entries =
        mc.getResourcePackRepository().getRepositoryEntries();
    String name = "Default", description = "The classic look of Minecraft.";
    if (!entries.isEmpty()) {
      ResourcePackRepository.Entry entry = entries.get(entries.size() - 1);
      entry.bindTexturePackIcon(mc.getTextureManager());
      name = dev.legacyconsole.client.ConsoleBuiltinPacks.name(entry);
      description = entry.getTexturePackDescription();
    } else {
      try {
        if (defaultIcon == null)
          defaultIcon =
              mc.getTextureManager()
                  .getDynamicTextureLocation(
                      "console_default_pack",
                      new DynamicTexture(
                          mc.getResourcePackRepository().rprDefaultResourcePack.getPackImage()));
        mc.getTextureManager().bindTexture(defaultIcon);
      } catch (IOException e) {
        mc.getTextureManager().bindTexture(new ResourceLocation("textures/misc/unknown_pack.png"));
      }
    }
    GlStateManager.color(1, 1, 1, 1);
    Gui.drawModalRectWithCustomSizedTexture(x + (w - 32) / 2, y + 7, 0, 0, 32, 32, 32, 32);
    ConsoleTheme.centered(ConsoleTheme.fit(name, w - 10), x + w / 2, y + 46, ConsoleTheme.DARK);
    mc.fontRendererObj.drawSplitString(description, x + 7, y + 61, w - 14, ConsoleTheme.DARK);
  }
}

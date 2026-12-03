package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import net.minecraft.client.gui.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;

/** LCE LoadMenu: launch settings on the left and texture-pack preview on the right. */
public final class ConsoleLoadWorld extends ConsolePanelScreen implements ControllerScreen {
  private final ConsolePlayScreen play;
  private final WorldSummary world;
  private WorldInfo info;
  private boolean changed;
  private boolean resetNether;
  private Boolean onlineGame;
  private ConsoleLaunchLayout layout;
  private ConsolePacks.Selection packs;
  private ConsolePackSelector packSelector;
  private net.minecraft.util.ResourceLocation icon;
  private dev.legacyconsole.world.WorldPolicy origin;
  private java.io.File saveFolder;

  public ConsoleLoadWorld(ConsolePlayScreen play, WorldSummary world) {
    super(play, world.getDisplayName());
    this.play = play;
    this.world = world;
    panelW = 245;
    panelH = 233;
  }

  @Override
  public void onGuiClosed() {
    if(packs!=null)packs.close();
    super.onGuiClosed();
  }

  @Override
  public void initGui() {
    super.initGui();
    if (info == null) info = mc.getSaveLoader().getWorldInfo(world.getFileName());
    saveFolder = mc.getSaveLoader().getFile(world.getFileName(), "");
    if (onlineGame == null)
      onlineGame = dev.legacyconsole.world.WorldOnlineGame.read(saveFolder.toPath());
    if (origin == null && info != null)
      origin = dev.legacyconsole.world.WorldPolicy.read(saveFolder, info);
    if (survivalLocked() && info != null) {
      origin.enforce(info);
      changed = true;
    }
    layout = new ConsoleLaunchLayout(width, height, false);
    panelX = Math.round(layout.x);
    panelY = Math.round(layout.y);
    panelW = Math.round(layout.w);
    panelH = Math.round(layout.h);
    if (packs == null) packs = new ConsolePacks.Selection();
    ConsoleSlider mode =
        layout.place(new ConsoleSlider(2,0,0,220,
            () -> info!=null && info.getGameType()==GameType.CREATIVE?1:0,
            value -> {if(info!=null && (value>=.5)!=(info.getGameType()==GameType.CREATIVE))cycleMode();},
            () -> "Game Mode: "+modeName()), "mode");
    mode.enabled = info != null && !info.isHardcoreModeEnabled() && !survivalLocked();
    buttonList.add(mode);
    ConsoleSlider difficulty =
        layout.place(
            new ConsoleSlider(
                3,
                0,
                0,
                220,
                () -> info == null ? 0 : info.getDifficulty().getDifficultyId() / 3.0,
                value -> {
                  if (info != null
                      && !info.isHardcoreModeEnabled()
                      && !info.isDifficultyLocked()
                      && !survivalLocked()) {
                    info.setDifficulty(
                        EnumDifficulty.getDifficultyEnum((int) Math.round(value * 3)));
                    changed = true;
                  }
                },
                () ->
                    "Difficulty: "
                        + (info == null
                            ? "Unknown"
                            : info.isHardcoreModeEnabled()
                                ? net.minecraft.client.resources.I18n.format("gameMode.hardcore")
                                : net.minecraft.client.resources.I18n.format(
                                    info.getDifficulty().getDifficultyResourceKey()))),
            "difficulty");
    difficulty.enabled =
        info != null
            && !info.isHardcoreModeEnabled()
            && !info.isDifficultyLocked()
            && !survivalLocked();
    buttonList.add(difficulty);
    packSelector = layout.place(new ConsolePackSelector(5, packs), "packs");
    buttonList.add(packSelector);
    ConsoleButton online =
        layout.place(
            new ConsoleButton(6, 0, 0, 220, 12, "Online Game: " + (onlineGame ? "On" : "Off")),
            "online");
    online.allowCheckbox = true;
    buttonList.add(online);
    buttonList.add(
        layout.place(new ConsoleButton(4, 0, 0, 220, 20, "More World Options..."), "more"));
    buttonList.add(layout.place(new ConsoleButton(0, 0, 0, 220, 20, "Load Game"), "launch"));
  }

  private String modeName() {
    return info == null
        ? world.getEnumGameType().getName()
        : info.isHardcoreModeEnabled()
            ? "Survival"
            : net.minecraft.client.resources.I18n.format(
                "gameMode." + info.getGameType().getName());
  }

  private boolean survivalLocked() {
    return origin != null && origin.locked();
  }

  private void add(int id, int y, int w, String label) {
    buttonList.add(new ConsoleButton(id, panelX + 14, panelY + y, w, 20, label));
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 0) {
      if (resetNether) mc.displayGuiScreen(new ConsoleResetNetherScreen(this,reset -> {resetNether=reset;launch();}));
      else launch();
    }
    else if (b.id == 6) {
      dev.legacyconsole.world.WorldOnlineGame.write(saveFolder.toPath(), !onlineGame);
      onlineGame = !onlineGame;
      b.displayString = "Online Game: " + (onlineGame ? "On" : "Off");
    } else if (b.id == 4) mc.displayGuiScreen(new ConsoleWorldSettings(this));
    else if (b.id == 5) packs.activate(this);
    else if (b.id == 2) cycleMode();
  }

  private void launch() {
      play.loadWorldIf(
          world,
          () -> {
            try {
            if (resetNether && (mc.world != null || mc.getIntegratedServer() != null))
              throw new java.io.IOException("Close the running world before resetting its Nether.");
            if (origin != null) dev.legacyconsole.world.WorldPolicy.preserve(saveFolder, origin);
            if (survivalLocked() && info != null) {
              origin.enforce(info);
              changed = true;
            }
            if (changed && info != null) {
              ISaveHandler handler = mc.getSaveLoader().getSaveLoader(world.getFileName(), false);
              handler.saveWorldInfo(info);
              mc.getSaveLoader().flushCache();
            }
            if (resetNether) {
              mc.getSaveLoader().flushCache();
              net.minecraft.world.chunk.storage.RegionFileCache.clearRegionFileReferences();
              java.nio.file.Path backup=dev.legacyconsole.world.ConsoleNetherReset.reset(saveFolder.toPath());
              dev.legacyconsole.LegacyConsole.log.info("Nether reset backup: {}",backup);
              resetNether=false;
            }
            if (info != null)
              ConsoleWorldLaunch.prepare(
                  world.getFileName(), info.getGameType(), info.getDifficulty(), null, onlineGame);
            return true;
            } catch (java.io.IOException error) {
              dev.legacyconsole.LegacyConsole.log.error("Cannot reset Nether",error);
              mc.displayGuiScreen(new ConsoleResetNetherScreen.Failure(this,error.getMessage()));
              return false;
            }
          });
  }

  boolean resetNether() {return resetNether;}
  void toggleResetNether() {resetNether=!resetNether;}

  @Override
  public void drawScreen(int mx, int my, float partial) {
    Ps4MenuArt.backdrop(width, height);
    packs.focus(packSelector.focused(mx, my));
    layout.render(packs);
    net.minecraft.client.renderer.GlStateManager.pushMatrix();
    net.minecraft.client.renderer.GlStateManager.translate(layout.x,layout.y,0);
    net.minecraft.client.renderer.GlStateManager.scale(layout.art.scale*3,layout.art.scale*3,1);
    float x = 0, y = 0;
    if (icon == null)
      try {
        java.io.File file = mc.getSaveLoader().getFile(world.getFileName(), "icon.png");
        if (file.isFile())
          icon =
              mc.getTextureManager()
                  .getDynamicTextureLocation(
                      "legacy_launch_world",
                      new net.minecraft.client.renderer.texture.DynamicTexture(
                          javax.imageio.ImageIO.read(file)));
      } catch (java.io.IOException ignored) {
      }
    if (icon != null) {
      mc.getTextureManager().bindTexture(icon);
      net.minecraft.client.renderer.GlStateManager.color(1, 1, 1, 1);
      net.minecraft.client.renderer.GlStateManager.pushMatrix();
      net.minecraft.client.renderer.GlStateManager.translate(x + 14, y + 31f / 3, 0);
      net.minecraft.client.renderer.GlStateManager.scale(88f / 3, 88f / 3, 1);
      drawModalRectWithCustomSizedTexture(0, 0, 0, 0, 1, 1, 1, 1);
      net.minecraft.client.renderer.GlStateManager.popMatrix();
    } else
      ConsoleTheme.spriteAt("lce/widgets/default_pack_icon", x + 14, y + 31f / 3, 88f / 3, 88f / 3);
    LceWidgets.label(
        ConsoleTheme.fit(world.getDisplayName(), 180),
        x + 139f / 3,
        y + 26f / 3,
        ConsoleTheme.DARK);
    LceWidgets.label(
        "Created in " + (origin == null ? world.getEnumGameType() : origin.createdMode()).getName(),
        x + 139f / 3,
        y + 77f / 3,
        ConsoleTheme.DARK);
    LceWidgets.label(
        ConsoleTheme.fit("Seed: " + (info == null ? "Unknown" : info.getSeed()), 220),
        x + 37f / 3,
        y + 130f / 3,
        ConsoleTheme.DARK);
    net.minecraft.client.renderer.GlStateManager.popMatrix();
    for (GuiButton button : buttonList)
      if (button.id == 2) button.displayString = "Game Mode: " + modeName();
    for (GuiButton b : buttonList) b.drawButton(mc, mx, my);
    ConsoleTheme.footer(width, height, "cross", "Select", "circle", "Back");
  }

  private void cycleMode() {
    if (info != null && !info.isHardcoreModeEnabled() && !survivalLocked()) {
      info.setGameType(
          info.getGameType() == GameType.CREATIVE ? GameType.SURVIVAL : GameType.CREATIVE);
      changed = true;
    }
  }

  boolean hostLocked() {
    return info == null || survivalLocked() || info.isHardcoreModeEnabled();
  }

  boolean hostPrivileges() {
    return info != null && info.areCommandsAllowed();
  }

  boolean fireSpreads() {
    return info != null && info.getGameRulesInstance().getBoolean("doFireTick");
  }

  void toggleHostPrivileges() {
    if (hostLocked()) return;
    info.setAllowCommands(!info.areCommandsAllowed());
    changed = true;
  }

  void toggleFireSpreads() {
    if (hostLocked()) return;
    info.getGameRulesInstance().setOrCreateGameRule("doFireTick", String.valueOf(!fireSpreads()));
    changed = true;
  }

  @Override
  public boolean controllerDirection(int d) {
    if (MenuFocus.id(this) == 5 && (d == PadState.LEFT || d == PadState.RIGHT)) {
      packs.move(d == PadState.LEFT ? -1 : 1, packs.visibleSlots(220));
      return true;
    }
    if (MenuFocus.id(this) == 2 && (d == PadState.LEFT || d == PadState.RIGHT)) {
      cycleMode();
      return true;
    }
    if (MenuFocus.id(this) == 3 && (d == PadState.LEFT || d == PadState.RIGHT)) {
      if (info != null
          && !info.isHardcoreModeEnabled()
          && !info.isDifficultyLocked()
          && !survivalLocked()) {
        info.setDifficulty(
            EnumDifficulty.getDifficultyEnum(
                Math.max(
                    0,
                    Math.min(
                        3,
                        info.getDifficulty().getDifficultyId() + (d == PadState.LEFT ? -1 : 1)))));
        changed = true;
      }
      return true;
    }
    return false;
  }

  @Override
  public boolean controllerButton(int button) {
    // The source difficulty control responds to Left/Right, not confirm-to-cycle.
    return button == PadState.CROSS && MenuFocus.id(this) == 3;
  }

  private final class Options extends ConsolePanelScreen {
    Options() {
      super(ConsoleLoadWorld.this, "World Options");
      panelH = 152;
    }

    @Override
    public void initGui() {
      super.initGui();
      addToggleRow(
          0, 0, "Host Privileges: " + (info != null && info.areCommandsAllowed() ? "On" : "Off"));
      if (survivalLocked()) {
        buttonList.get(0).enabled = false;
        buttonList.get(0).displayString = "Host Privileges: Off (Locked)";
      }
      addToggleRow(
          1,
          1,
          "Fire Spreads: "
              + (info != null && info.getGameRulesInstance().getBoolean("doFireTick")
                  ? "On"
                  : "Off"));
      if (survivalLocked()) buttonList.get(buttonList.size() - 1).enabled = false;
      addRow(2, 3, "Back");
    }

    @Override
    protected void actionPerformed(GuiButton b) {
      if (b.id == 2) {
        back();
        return;
      }
      if (info == null || survivalLocked()) return;
      if (b.id == 0) {
        if (survivalLocked()) return;
        info.setAllowCommands(!info.areCommandsAllowed());
      } else
        info.getGameRulesInstance()
            .setOrCreateGameRule(
                "doFireTick",
                String.valueOf(!info.getGameRulesInstance().getBoolean("doFireTick")));
      changed = true;
      initGui();
    }
  }
}

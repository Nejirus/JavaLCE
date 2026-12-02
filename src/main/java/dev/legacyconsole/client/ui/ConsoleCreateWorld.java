package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import dev.legacyconsole.worldgen.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

/**
 * LCE CreateWorldMenu's name/seed, mode, difficulty and texture-pack columns over native world
 * creation.
 */
public final class ConsoleCreateWorld extends GuiCreateWorld implements ControllerScreen {
  private final Map<Integer, GuiButton> models = new HashMap<>();
  private static final Method SAVE_NAME =
      ReflectionHelper.findMethod(GuiCreateWorld.class, "calcSaveDirName", "func_146314_g");
  private ConsolePacks.Selection packs;
  private ConsolePackSelector packSelector;
  private boolean onlineGame;
  private int edit = 100;
  private final Map<Integer, String> terrainSettings = new HashMap<>();
  private int nonFlatIndex;
  private LegacyWorldSettings legacySettings = LegacyWorldSettings.defaults();
  private boolean balanced = true;
  private boolean launched;

  boolean fireSpreads = true;
  private ConsoleLaunchLayout layout;

  public ConsoleCreateWorld(GuiScreen parent) {
    super(parent);
    ReflectionHelper.setPrivateValue(
        GuiCreateWorld.class,
        this,
        LegacyWorldType.INSTANCE.getWorldTypeID(),
        "selectedIndex",
        "field_146331_K");
    nonFlatIndex = LegacyWorldType.INSTANCE.getWorldTypeID();
    chunkProviderSettingsJson = legacySettings.toJson();
  }

  ConsoleCreateWorld(GuiScreen parent,int texturePack) {
    this(parent);
    packs=new ConsolePacks.Selection();
    packs.preview=Math.max(0,Math.min(packs.size()-1,texturePack));
  }

  @Override
  public void recreateFromExistingWorld(WorldInfo info) {
    super.recreateFromExistingWorld(info);
    if (info.getTerrainType() == LegacyWorldType.INSTANCE)
      legacySettings = LegacyWorldSettings.parse(info.getGeneratorOptions());
  }

  boolean legacyWorld() {
    return net.minecraft.world.WorldType.WORLD_TYPES[terrainIndex()] == LegacyWorldType.INSTANCE;
  }

  Ps4WorldSize legacyWorldSize() {
    return legacySettings.size;
  }

  Ps4BiomeScale legacyBiomeScale() {
    return legacySettings.scale;
  }

  void legacyWorldSize(int index) {
    legacySettings =
        new LegacyWorldSettings(
            Ps4WorldSize.values()[Math.max(0, Math.min(3, index))], legacySettings.scale);
    saveLegacySettings();
  }

  void legacyBiomeScale(int index) {
    legacySettings =
        new LegacyWorldSettings(
            legacySettings.size, Ps4BiomeScale.values()[Math.max(0, Math.min(2, index))]);
    saveLegacySettings();
  }

  private void saveLegacySettings() {
    if (legacyWorld()) chunkProviderSettingsJson = legacySettings.toJson();
  }

  boolean balancedSeedAvailable() {
    return seedText().isEmpty();
  }

  boolean findBalancedSeed() {
    return dev.legacyconsole.worldgen.ps4.Ps4BalancedSeed.shouldSearch(
        legacyWorld(), balanced, seedText());
  }

  void toggleBalancedSeed() {
    balanced = !balanced;
  }

  void balancedSeed(String value) {
    seed().setText(value);
    ReflectionHelper.setPrivateValue(
        GuiCreateWorld.class, this, value, "worldSeed", "field_146329_I");
  }

  private GuiTextField name() {
    return ReflectionHelper.getPrivateValue(
        GuiCreateWorld.class, this, "worldNameField", "field_146333_g");
  }

  private GuiTextField seed() {
    return ReflectionHelper.getPrivateValue(
        GuiCreateWorld.class, this, "worldSeedField", "field_146335_h");
  }

  private String mode() {
    return ReflectionHelper.getPrivateValue(
        GuiCreateWorld.class, this, "gameMode", "field_146342_r");
  }

  public GuiButton option(int id) {
    return models.get(id);
  }

  public void nativeAction(int id) {
    try {
      super.actionPerformed(models.get(id));
    } catch (IOException e) {
      throw new IllegalStateException("World option failed", e);
    }
  }

  @Override
  public void onGuiClosed() {
    if(packs!=null)packs.close();
    super.onGuiClosed();
  }

  @Override
  public void initGui() {
    super.initGui();
    models.clear();
    for (GuiButton b : buttonList) models.put(b.id, b);
    boolean more =
        ReflectionHelper.getPrivateValue(
            GuiCreateWorld.class, this, "inMoreWorldOptionsDisplay", "field_146344_y");
    if (!more) nativeAction(3);
    layout = new ConsoleLaunchLayout(width, height, true);
    if (packs == null) packs = new ConsolePacks.Selection();
    rebuild();
  }

  private void rebuild() {
    buttonList.clear();
    buttonList.add(
        layout.place(new ConsoleTextInput(100, 0, 0, 220, 18, name().getText()), "name"));
    buttonList.add(
        layout.place(new ConsoleSlider(2,0,0,220,
            () -> "creative".equals(mode())?1:0,
            value -> {String wanted=value>=.5?"creative":"survival";if(!wanted.equals(mode())){setMode(wanted);rebuild();}},
            () -> "Game Mode: "+("creative".equals(mode())?"Creative":"Survival")), "mode"));
    buttonList.add(
        layout.place(
            new ConsoleSlider(
                102,
                0,
                0,
                220,
                () -> difficultyChoice() / 4.0,
                value -> difficultyChoice((int) Math.round(value * 4)),
                () ->
                    "Difficulty: "
                        + (hardcore()
                            ? net.minecraft.client.resources.I18n.format("gameMode.hardcore")
                            : net.minecraft.client.resources.I18n.format(
                                mc.gameSettings.difficulty.getDifficultyResourceKey()))),
            "difficulty"));
    packSelector = layout.place(new ConsolePackSelector(103, packs), "packs");
    buttonList.add(packSelector);
    ConsoleButton online =
        layout.place(
            new ConsoleButton(104, 0, 0, 220, 12, "Online Game: " + (onlineGame ? "On" : "Off")),
            "online");
    online.allowCheckbox = true;
    buttonList.add(online);
    buttonList.add(
        layout.place(new ConsoleButton(3, 0, 0, 220, 20, "More World Options..."), "more"));
    ConsoleButton create =
        layout.place(new ConsoleButton(0, 0, 0, 220, 20, "Create New World"), "launch");
    create.enabled = !name().getText().trim().isEmpty();
    buttonList.add(create);
  }

  private void setMode(String target) {
    for (int i = 0; i < 3 && !mode().equals(target); i++) nativeAction(2);
  }

  private void cycleMode() {
    setMode("creative".equals(mode()) ? "survival" : "creative");
    rebuild();
  }

  boolean hardcore() {
    return "hardcore".equals(mode());
  }

  int difficultyChoice() {
    return hardcore() ? 4 : mc.gameSettings.difficulty.getDifficultyId();
  }

  void difficultyChoice(int value) {
    value = Math.max(0, Math.min(4, value));
    if (value == 4) setMode("hardcore");
    else if (hardcore()) setMode("survival");
    mc.gameSettings.difficulty =
        value == 4 ? EnumDifficulty.HARD : EnumDifficulty.getDifficultyEnum(value);
    mc.gameSettings.saveOptions();
  }

  String seedText() {
    return seed().getText();
  }

  private int terrainIndex() {
    return ReflectionHelper.getPrivateValue(
        GuiCreateWorld.class, this, "selectedIndex", "field_146331_K");
  }

  boolean flatWorld() {
    return net.minecraft.world.WorldType.WORLD_TYPES[terrainIndex()]
        == net.minecraft.world.WorldType.FLAT;
  }

  String terrainLabel() {
    return net.minecraft.client.resources.I18n.format(
        net.minecraft.world.WorldType.WORLD_TYPES[terrainIndex()].getTranslateName());
  }

  void cycleTerrainType() {
    terrainSettings.put(terrainIndex(), chunkProviderSettingsJson);
    do {
      nativeAction(5);
    } while (flatWorld());
    nonFlatIndex = terrainIndex();
    chunkProviderSettingsJson = terrainSettings.getOrDefault(terrainIndex(), "");
    saveLegacySettings();
  }

  void toggleFlat() {
    if (legacyWorld()) return;
    terrainSettings.put(terrainIndex(), chunkProviderSettingsJson);
    int target = flatWorld() ? nonFlatIndex : net.minecraft.world.WorldType.FLAT.getWorldTypeID();
    if (!flatWorld()) nonFlatIndex = terrainIndex();
    for (int i = 0; i < 32 && terrainIndex() != target; i++) nativeAction(5);
    chunkProviderSettingsJson = terrainSettings.getOrDefault(terrainIndex(), "");
  }

  void customize(GuiScreen returnScreen) {
    if (flatWorld())
      mc.displayGuiScreen(
          new ConsoleFlatWorld(
              returnScreen,
              chunkProviderSettingsJson,
              value -> {
                chunkProviderSettingsJson = value;
                terrainSettings.put(terrainIndex(), value);
              }));
    else nativeAction(8);
  }

  void editSeed(GuiScreen returnScreen) {
    edit(101, returnScreen);
  }

  private void edit(int id) {
    edit(id, this);
  }

  private void edit(int id, GuiScreen returnScreen) {
    edit = id;
    GuiTextField field = id == 100 ? name() : seed();
    mc.displayGuiScreen(
        new ConsoleKeyboard(
            returnScreen,
            id == 100 ? "World Name" : "World Seed",
            field.getText(),
            value -> {
              field.setText(value);
              ReflectionHelper.setPrivateValue(
                  GuiCreateWorld.class,
                  this,
                  value,
                  id == 100 ? "worldName" : "worldSeed",
                  id == 100 ? "field_146330_J" : "field_146329_I");
              if (id == 100)
                try {
                  SAVE_NAME.invoke(this);
                } catch (ReflectiveOperationException e) {
                  throw new IllegalStateException(e);
                }
            }));
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 100 || b.id == 101) edit(b.id);
    else if (b.id == 2) cycleMode();
    else if (b.id == 104) {
      onlineGame = !onlineGame;
      rebuild();
    } else if (b.id == 103) packs.activate(this);
    else if (b.id == 3) mc.displayGuiScreen(new ConsoleWorldSettings(this));
    else if (b.id == 0) {
      if (name().getText().trim().isEmpty()) return;
      if (findBalancedSeed()) {
        mc.displayGuiScreen(new ConsoleBalancedSeed(this, this));
        return;
      }
      launchWorld();
    }
  }

  void launchWorld() {
    if (launched) return;
    try {
      SAVE_NAME.invoke(this);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
    String folder =
        ReflectionHelper.getPrivateValue(
            GuiCreateWorld.class, this, "saveDirName", "field_146336_i");
    ConsoleWorldLaunch.prepare(
        folder,
        "creative".equals(mode()) ? GameType.CREATIVE : GameType.SURVIVAL,
        "hardcore".equals(mode()) ? EnumDifficulty.HARD : mc.gameSettings.difficulty,
        fireSpreads,
        onlineGame);
    boolean privileges =
        ReflectionHelper.getPrivateValue(
            GuiCreateWorld.class, this, "allowCheats", "field_146340_t");
    dev.legacyconsole.world.WorldPolicy.prepareCreation(
        folder,
        "creative".equals(mode()) ? GameType.CREATIVE : GameType.SURVIVAL,
        !hardcore() && privileges,
        hardcore(),
        hardcore() ? EnumDifficulty.HARD : mc.gameSettings.difficulty,
        fireSpreads);
    launched = true;
    if (legacyWorld()) {
      long seedValue =
          seedText().isEmpty()
              ? new Random().nextLong()
              : LegacyWorldSettings.explicitSeed(seedText());
      boolean structures =
          ReflectionHelper.getPrivateValue(
              GuiCreateWorld.class, this, "generateStructuresEnabled", "field_146341_s");
      boolean bonus =
          ReflectionHelper.getPrivateValue(
              GuiCreateWorld.class, this, "bonusChestEnabled", "field_146338_v");
      WorldSettings settings =
          new WorldSettings(
                  seedValue,
                  "creative".equals(mode()) ? GameType.CREATIVE : GameType.SURVIVAL,
                  structures,
                  hardcore(),
                  LegacyWorldType.INSTANCE)
              .setGeneratorOptions(legacySettings.toJson());
      if (privileges && !hardcore()) settings.enableCommands();
      if (bonus && !hardcore()) settings.enableBonusChest();
      mc.displayGuiScreen(null);
      mc.launchIntegratedServer(folder, name().getText().trim(), settings);
    } else nativeAction(0);
  }

  @Override
  public void updateScreen() {}

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_ESCAPE) {
      nativeAction(1);
      return;
    }
    if (key == Keyboard.KEY_RETURN) {
      actionPerformed(new GuiButton(0, 0, 0, "Create"));
      return;
    }
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    Ps4MenuArt.backdrop(width, height);
    packs.focus(packSelector.focused(mx, my));
    layout.render(packs);
    layout.art.label("World Name",layout.art.scene.root[0]+35.05f,
        layout.art.scene.root[1]+31,660,"FJ_Label_Black",ConsoleTheme.DARK);
    for (GuiButton b : buttonList)
      if (b.id == 2)
        b.displayString = hardcore() ? "Game Mode: Survival" : models.get(2).displayString;
    for (GuiButton b : buttonList) b.drawButton(mc, mx, my);
    ConsoleTheme.footer(width, height, "cross", "Select", "square", "Enter Text", "circle", "Back");
  }

  @Override
  public boolean controllerDirection(int d) {
    if (MenuFocus.id(this) == 103 && (d == PadState.LEFT || d == PadState.RIGHT)) {
      packs.move(d == PadState.LEFT ? -1 : 1, packs.visibleSlots(220));
      return true;
    }
    if (MenuFocus.id(this) == 2 && (d == PadState.LEFT || d == PadState.RIGHT)) {
      cycleMode();
      return true;
    }
    if (MenuFocus.id(this) == 102 && (d == PadState.LEFT || d == PadState.RIGHT)) {
      difficultyChoice(difficultyChoice() + (d == PadState.LEFT ? -1 : 1));
      return true;
    }
    return false;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == PadState.CROSS && MenuFocus.id(this) == 102) return true;
    if (b == PadState.SQUARE) {
      int focus = MenuFocus.id(this);
      if (focus == 100) edit(100);
      return true;
    }
    return false;
  }
}

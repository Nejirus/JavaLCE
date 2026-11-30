package dev.legacyconsole.client;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public final class ClientConfig {
  private static Configuration config;
  private static boolean resolutionDefaultsPending;
  public static boolean controller = true, consoleMenus = true, consoleHud = true;
  public static boolean crouchShield = false;
  public static boolean animatedCharacter = true;
  public static boolean noSprintStrafe = true,
      invertY = false,
      menuSounds = true,
      menuMusic = true,
      coordinates = false;
  public static float deadzone = .18f, sensitivity = 170f, cursorSpeed = 210f, musicVolume = .55f;
  public static int controllerIndex = -1, musicMode = 0, cursorStick = 0;
  public static int consoleUiSize = 1;
  public static final float buttonScale = 1f, buttonBrightness = .67f;
  public static int glyphStyle = 0;
  public static int hudLift = 0;
  public static int hudSize = 1;

  private ClientConfig() {}

  public static void load(File directory) {
    config = new Configuration(new File(directory, "legacyconsole-client.cfg"));
    controller = config.getBoolean("enabled", "controller", true, "Enable SDL2 gamepad input.");
    controllerIndex =
        config.getInt(
            "index", "controller", -1, -1, 3, "-1 selects the first connected controller.");
    glyphStyle =
        config.getInt(
            "glyphStyle",
            "controller",
            0,
            0,
            4,
            "0 automatic; 1 PlayStation 4, 2 PlayStation 3, 3 Xbox 360, 4 Xbox One.");
    deadzone = config.getFloat("deadzone", "controller", .18f, .05f, .6f, "Radial stick deadzone.");
    sensitivity =
        config.getFloat(
            "sensitivity",
            "controller",
            170f,
            40f,
            400f,
            "Camera degrees per second at full stick.");
    consoleUiSize =
        config.getInt("consoleUiSize", "ui", 1, 0, 2, "PS4 menu size: small, normal, large.");
    cursorSpeed =
        config.getFloat(
            "cursorSpeed", "controller", 210f, 80f, 600f, "Menu cursor pixels per second.");
    cursorStick =
        config.getInt(
            "cursorStick",
            "controller",
            0,
            0,
            2,
            "Inventory pointer: 0 left stick (console), 1 right stick, 2 both.");
    invertY = config.getBoolean("invertY", "controller", false, "Invert camera vertical input.");
    crouchShield =
        config.getBoolean(
            "crouchShield",
            "controller",
            false,
            "Raise shields only by crouching; attacks and item use take priority.");
    consoleMenus =
        config.getBoolean(
            "consoleMenus", "ui", true, "Console title, pause and inventory appearance.");
    consoleHud =
        config.getBoolean("consoleHud", "ui", true, "Original LCE HUD and controller prompts.");
    coordinates = config.getBoolean("coordinates", "ui", false, "Show player position.");
    animatedCharacter =
        config.getBoolean(
            "animatedCharacter",
            "ui",
            true,
            "LCE animated player while sneaking, sprinting or flying.");
    noSprintStrafe =
        config.getBoolean(
            "noSprintStrafe",
            "movement",
            true,
            "Use the LCE stick dead zone on each movement axis, including boat steering.");
    menuSounds =
        config.getBoolean("menuSounds", "audio", true, "Original LCE console interface sounds.");
    menuMusic =
        config.getBoolean(
            "menuMusic",
            "audio",
            true,
            "LCE shared menu/Survival/Creative music selection and original 60 Hz audio timing.");
    musicMode =
        config.getInt(
            "musicMode",
            "audio",
            0,
            0,
            2,
            "0: LCE track pool; optional menu overrides 1: Moog City 2; 2: Beginning 2.");
    musicVolume =
        config.getFloat(
            "musicVolume", "audio", .55f, 0f, 1f, "Relative to the Minecraft Music slider.");
    config.getCategory("ui").remove("buttonScale");
    config.getCategory("ui").remove("buttonBrightness");
    resolutionDefaultsPending = !config.get("ui", "consoleResolutionDefaults", false).getBoolean();
    if (resolutionDefaultsPending) {
      config.get("ui", "hudLift", 0).set(0);
    }
    hudLift =
        config.getInt("hudLift", "ui", 0, 0, 50, "Extra lift above LCE's original HUD position.");
    hudSize =
        config.getInt(
            "hudSize",
            "ui",
            1,
            0,
            2,
            "LCE HUD size: 0 Small, 1 Normal, 2 Large (the source's three HUD scenes).");
    if (config.hasChanged()) config.save();
  }

  /** Forge ignores saveOptions during loading; commit the migration at the first real menu. */
  public static boolean applyResolutionDefaults() {
    if (!resolutionDefaultsPending
        || net.minecraftforge.fml.client.FMLClientHandler.instance().isLoading()) return false;
    net.minecraft.client.Minecraft game = net.minecraft.client.Minecraft.getMinecraft();
    game.gameSettings.guiScale = 0;
    game.gameSettings.saveOptions();
    config.get("ui", "consoleResolutionDefaults", false).set(true);
    config.save();
    resolutionDefaultsPending = false;
    return true;
  }

  /** LCE's confirmed profile reset, limited to the console mod's persisted options. */
  public static void resetDefaults() {
    controller = consoleMenus = consoleHud = noSprintStrafe = menuSounds = menuMusic = true;
    animatedCharacter = true;
    invertY = coordinates = crouchShield = false;
    deadzone = .18f;
    sensitivity = 170f;
    cursorSpeed = 210f;
    musicVolume = .55f;
    controllerIndex = -1;
    musicMode = cursorStick = 0;
    consoleUiSize = 1;
    glyphStyle = 0;
    net.minecraft.client.Minecraft.getMinecraft().gameSettings.guiScale = 0;
    net.minecraft.client.Minecraft.getMinecraft().gameSettings.saveOptions();
    hudLift = 0;
    hudSize = 1;
    if (config != null) save();
  }

  public static void save() {
    config.get("controller", "enabled", true).set(controller);
    config.get("controller", "index", -1).set(controllerIndex);
    config.get("controller", "glyphStyle", 0).set(glyphStyle);
    config.get("controller", "deadzone", .18).set((double) deadzone);
    config.get("controller", "sensitivity", 170).set((double) sensitivity);
    config.get("ui", "consoleUiSize", 1).set(consoleUiSize);
    config.get("controller", "cursorSpeed", 210).set((double) cursorSpeed);
    config.get("controller", "cursorStick", 0).set(cursorStick);
    config.get("controller", "invertY", false).set(invertY);
    config.get("controller", "crouchShield", false).set(crouchShield);
    config.get("ui", "consoleMenus", true).set(consoleMenus);
    config.get("ui", "consoleHud", true).set(consoleHud);
    config.get("ui", "animatedCharacter", true).set(animatedCharacter);
    config.get("ui", "coordinates", false).set(coordinates);
    config.get("movement", "noSprintStrafe", true).set(noSprintStrafe);
    config.get("audio", "menuSounds", true).set(menuSounds);
    config.get("audio", "menuMusic", true).set(menuMusic);
    config.get("audio", "musicMode", 0).set(musicMode);
    config.get("audio", "musicVolume", .55).set((double) musicVolume);
    config.getCategory("ui").remove("buttonScale");
    config.getCategory("ui").remove("buttonBrightness");
    config.get("ui", "hudLift", 0).set(hudLift);
    config.get("ui", "hudSize", 1).set(hudSize);
    config.save();
  }
}

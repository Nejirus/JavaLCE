package dev.legacyconsole.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.*;

/**
 * Apply LCE's selected launch mode to the local player, including saves with a previous player
 * mode.
 */
public final class ConsoleWorldLaunch {
  private static String folder;
  private static GameType mode;
  private static EnumDifficulty difficulty;
  private static Boolean fireSpreads;
  private static boolean online;

  private ConsoleWorldLaunch() {}

  public static void prepare(String save, GameType type, EnumDifficulty level) {
    folder = save;
    mode = type;
    difficulty = level;
    fireSpreads = null;
    online = false;
  }

  public static void prepare(String save, GameType type, EnumDifficulty level, boolean fire) {
    prepare(save, type, level);
    fireSpreads = fire;
  }

  public static void prepare(
      String save, GameType type, EnumDifficulty level, Boolean fire, boolean share) {
    prepare(save, type, level);
    fireSpreads = fire;
    online = share;
  }

  public static void clear() {
    folder = null;
    fireSpreads = null;
    online = false;
  }

  public static void tick(Minecraft game) {
    if (folder == null || game.world == null || game.player == null) return;
    IntegratedServer server = game.getIntegratedServer();
    if (server == null) return;
    if (!folder.equals(server.getFolderName())) {
      clear();
      return;
    }
    dev.legacyconsole.world.WorldPolicy policy =
        dev.legacyconsole.world.WorldPolicy.get(server.getEntityWorld());
    GameType targetMode = policy.locked() ? GameType.SURVIVAL : mode;
    EnumDifficulty targetDifficulty = policy.locked() ? policy.difficulty() : difficulty;
    if (policy.locked()) game.world.getWorldInfo().setDifficultyLocked(true);
    Boolean targetFireSpreads = fireSpreads;
    boolean share = online;
    java.nio.file.Path save = game.getSaveLoader().getFile(server.getFolderName(), "").toPath();
    // IntegratedServer.tick mirrors this client WorldInfo just like GuiOptions.
    // Set the mirror before queuing the server task so its next tick cannot
    // overwrite the selected launch difficulty with the initial join value.
    game.world.getWorldInfo().setDifficulty(targetDifficulty);
    game.gameSettings.difficulty = targetDifficulty;
    java.util.UUID owner = game.player.getUniqueID();
    clear();
    server.addScheduledTask(
        () -> {
          dev.legacyconsole.world.WorldOnlineGame.write(save, share);
          EntityPlayerMP player = server.getPlayerList().getPlayerByUUID(owner);
          if (player != null) {
            if (!(policy.hardcore() && player.isSpectator())) player.setGameType(targetMode);
            if (targetFireSpreads != null)
              player
                  .world
                  .getGameRules()
                  .setOrCreateGameRule("doFireTick", targetFireSpreads.toString());
          }
          server.setDifficultyForAllWorlds(targetDifficulty);
          if (share && player != null)
            game.addScheduledTask(
                () -> {
                  if (game.getIntegratedServer() != server
                      || game.player == null
                      || !owner.equals(game.player.getUniqueID())
                      || server.getPublic()) return;
                  String port =
                      server.shareToLAN(
                          targetMode, server.getEntityWorld().getWorldInfo().areCommandsAllowed());
                  game.ingameGUI
                      .getChatGUI()
                      .printChatMessage(
                          new net.minecraft.util.text.TextComponentTranslation(
                              port == null ? "commands.publish.failed" : "commands.publish.started",
                              port));
                });
        });
  }
}

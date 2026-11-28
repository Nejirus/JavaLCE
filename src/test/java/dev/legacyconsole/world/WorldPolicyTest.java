package dev.legacyconsole.world;

import static org.junit.Assert.*;

import java.io.File;
import net.minecraft.world.*;
import net.minecraft.world.storage.WorldInfo;
import net.minecraft.nbt.*;
import java.io.*;
import org.junit.*;
import org.junit.rules.TemporaryFolder;

public class WorldPolicyTest {
  @Rule public TemporaryFolder files = new TemporaryFolder();

  private WorldInfo info(GameType type, boolean cheats) {
    WorldInfo info =
        new WorldInfo(new WorldSettings(1, type, false, false, WorldType.FLAT), "test");
    info.setAllowCommands(cheats);
    return info;
  }

  @Test
  public void survivalWithoutPrivilegesStaysLockedAfterEditsAndReload() throws Exception {
    File folder = files.newFolder();
    WorldInfo info = info(GameType.SURVIVAL, false);
    WorldPolicy origin = WorldPolicy.read(folder, info);
    assertTrue(origin.locked());
    WorldPolicy.preserve(folder, origin);
    info.setGameType(GameType.CREATIVE);
    info.setAllowCommands(true);
    WorldPolicy loaded = WorldPolicy.read(folder, info);
    assertTrue(loaded.locked());
    assertEquals(GameType.SURVIVAL, loaded.createdMode());
    WorldPolicy.preserve(folder, WorldPolicy.read(files.newFolder(), info));
    assertTrue(WorldPolicy.read(folder, info).locked());
  }

  @Test
  public void creativeOriginsRemainUnlockedWhenLaterSavedInSurvival() throws Exception {
    File folder = files.newFolder();
    WorldInfo info = info(GameType.CREATIVE, true);
    WorldPolicy.preserve(folder, WorldPolicy.read(folder, info));
    info.setGameType(GameType.SURVIVAL);
    info.setAllowCommands(false);
    assertFalse(WorldPolicy.read(folder, info).locked());
    assertEquals(GameType.CREATIVE, WorldPolicy.read(folder, info).createdMode());
  }

  @Test
  public void survivalCreatedWithPrivilegesIsNotRetroactivelyLocked() throws Exception {
    File folder = files.newFolder();
    WorldInfo info = info(GameType.SURVIVAL, true);
    WorldPolicy.preserve(folder, WorldPolicy.read(folder, info));
    info.setAllowCommands(false);
    assertFalse(WorldPolicy.read(folder, info).locked());
  }

  @Test public void hardcoreForcesSurvivalHardAndRemovesPrivilegesAcrossReload() throws Exception {
    File folder=files.newFolder();WorldInfo info=info(GameType.CREATIVE,true);
    info.setHardcore(true);info.setDifficulty(EnumDifficulty.EASY);
    WorldPolicy policy=WorldPolicy.read(folder,info);assertTrue(policy.locked());
    WorldPolicy.preserve(folder,policy);info.setHardcore(false);info.setDifficulty(EnumDifficulty.PEACEFUL);
    WorldPolicy.read(folder,info).enforce(info);
    assertTrue(info.isHardcoreModeEnabled());assertEquals(GameType.SURVIVAL,info.getGameType());
    assertEquals(EnumDifficulty.HARD,info.getDifficulty());assertTrue(info.isDifficultyLocked());assertFalse(info.areCommandsAllowed());
  }

  @Test public void lockedSurvivalRetainsItsDifficultyAndHostRule() throws Exception {
    File folder=files.newFolder();WorldInfo info=info(GameType.SURVIVAL,false);
    info.setDifficulty(EnumDifficulty.EASY);info.getGameRulesInstance().setOrCreateGameRule("doFireTick","false");
    WorldPolicy.preserve(folder,WorldPolicy.read(folder,info));
    info.setDifficulty(EnumDifficulty.HARD);info.setAllowCommands(true);
    info.getGameRulesInstance().setOrCreateGameRule("doFireTick","true");
    WorldPolicy.read(folder,info).enforce(info);
    assertEquals(EnumDifficulty.EASY,info.getDifficulty());assertTrue(info.isDifficultyLocked());
    assertFalse(info.areCommandsAllowed());assertFalse(info.getGameRulesInstance().getBoolean("doFireTick"));
  }

  @Test public void versionOneMigrationCapturesCurrentDifficultyOnceWithoutChangingOrigin() throws Exception {
    File folder=files.newFolder();File target=new File(folder,"data/"+WorldPolicy.ID+".dat");target.getParentFile().mkdirs();
    NBTTagCompound old=new NBTTagCompound();old.setInteger("Version",1);old.setInteger("CreatedGameType",0);old.setBoolean("CreatedWithHostPrivileges",false);
    NBTTagCompound root=new NBTTagCompound();root.setTag("data",old);
    try(OutputStream out=new FileOutputStream(target)) {CompressedStreamTools.writeCompressed(root,out);}
    WorldInfo info=info(GameType.SURVIVAL,false);info.setDifficulty(EnumDifficulty.EASY);
    WorldPolicy policy=WorldPolicy.read(folder,info);WorldPolicy.preserve(folder,policy);
    info.setDifficulty(EnumDifficulty.HARD);WorldPolicy loaded=WorldPolicy.read(folder,info);
    assertTrue(loaded.locked());assertEquals(GameType.SURVIVAL,loaded.createdMode());assertEquals(EnumDifficulty.EASY,loaded.difficulty());
  }
}

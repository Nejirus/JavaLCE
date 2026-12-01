package dev.legacyconsole.bootstrap;

import static org.junit.Assert.*;

import java.io.*;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

public class ConsoleTransformerTest {
  @Test
  public void multiplayerAndExhaustionHooksVerifyOnNativeBytecode() throws Exception {
    String[][] hooks = {
      {"net.minecraft.world.storage.MapData", "dev/legacyconsole/world/MapPlayerColors", "packet"},
      {
        "net.minecraft.client.gui.MapItemRenderer$Instance",
        "dev/legacyconsole/client/Ps4MapDraw",
        "render"
      },
      {
        "net.minecraft.client.renderer.entity.Render",
        "dev/legacyconsole/client/Ps4NameTagBorder",
        "drawNameplate"
      },
      {
        "net.minecraft.entity.player.EntityPlayer",
        "dev/legacyconsole/world/HostOptions",
        "noExhaustion"
      }
    };
    for (String[] hook : hooks) {
      ClassNode node = transformed(hook[0]);
      int count = 0;
      for (MethodNode method : node.methods)
        if (calls(method, hook[1], hook[2]) > 0) {
          new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
          count += calls(method, hook[1], hook[2]);
        }
      assertTrue(hook[0] + " missing hook", count > 0);
    }
  }

  @Test
  public void itemOpacityHooksVerifyBothForgeQuadsAndTheVanillaFallback() throws Exception {
    for (String name :
        new String[] {
          "net.minecraftforge.client.ForgeHooksClient", "net.minecraft.client.renderer.RenderItem"
        }) {
      ClassNode node = transformed(name);
      int hooks = 0;
      for (MethodNode method : node.methods) {
        int count = calls(method, "dev/legacyconsole/client/Ps4GuiItemOpacity", "tint");
        if (count > 0) {
          new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
          hooks += count;
        }
      }
      assertTrue(name + " has no scoped alpha hook", hooks > 0);
    }
    float previous = dev.legacyconsole.client.Ps4GuiItemOpacity.push(16f / 31);
    assertEquals(0x8488aacc, dev.legacyconsole.client.Ps4GuiItemOpacity.tint(0xff88aacc));
    dev.legacyconsole.client.Ps4GuiItemOpacity.push(previous);
    assertEquals(0xff88aacc, dev.legacyconsole.client.Ps4GuiItemOpacity.tint(0xff88aacc));
  }

  @Test
  public void worldLoadingKeepsConsoleMusicWithoutChangingResourceReloadOrShutdown()
      throws Exception {
    ClassNode node = transformed("net.minecraft.client.Minecraft");
    int hooks = 0;
    for (MethodNode method : node.methods)
      if (method.name.equals("loadWorld")) {
        hooks += calls(method, "dev/legacyconsole/client/ConsoleAudio", "worldTransition");
        assertEquals(0, calls(method, "net/minecraft/client/audio/SoundHandler", "stopSounds"));
      }
    assertEquals(1, hooks);
    assertEquals(
        0,
        calls(
            method(node, "shutdownMinecraftApplet"),
            "dev/legacyconsole/client/ConsoleAudio",
            "worldTransition"));
  }

  @Test
  public void musicPauseFilterKeepsTheNativePauseResumeAndChannelBookkeeping() throws Exception {
    ClassNode node = transformed("net.minecraft.client.audio.SoundManager");
    MethodNode pause = method(node, "pauseAllSounds");
    assertEquals(1, calls(pause, "dev/legacyconsole/client/ConsoleAudio", "pauseWithWorld"));
    assertEquals(0, calls(pause, node.name, "isSoundPlaying"));
    assertEquals(1, calls(pause, "java/util/List", "add"));
    assertEquals(1, calls(method(node, "resumeAllSounds"), "java/util/List", "clear"));
    assertEquals(
        0,
        calls(
            method(node, "resumeAllSounds"),
            "dev/legacyconsole/client/ConsoleAudio",
            "pauseWithWorld"));
    assertTrue(
        calls(
                method(node, "updateAllSounds"),
                "dev/legacyconsole/client/ConsoleAudio",
                "pauseWithWorld")
            == 0);
  }

  @Test
  public void productionSrgMusicPauseHookIsAppliedAndVerifies() throws Exception {
    String name = "net.minecraft.client.audio.SoundManager";
    ClassNode original = transformed(name);
    MethodNode pause = method(original, "pauseAllSounds");
    pause.name = "func_148610_e";
    for (AbstractInsnNode insn : pause.instructions.toArray())
      if (insn instanceof MethodInsnNode) {
        MethodInsnNode call = (MethodInsnNode) insn;
        if (call.owner.equals("dev/legacyconsole/client/ConsoleAudio")
            && call.name.equals("pauseWithWorld")) {
          call.setOpcode(Opcodes.INVOKEVIRTUAL);
          call.owner = original.name;
          call.name = "func_148597_a";
          call.desc = "(Lnet/minecraft/client/audio/ISound;)Z";
        }
      }
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    original.accept(writer);
    byte[] result = new ConsoleTransformer().transform(name, name, writer.toByteArray());
    ClassNode node = new ClassNode();
    new ClassReader(result).accept(node, 0);
    MethodNode patched = method(node, "func_148610_e");
    new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, patched);
    assertEquals(1, calls(patched, "dev/legacyconsole/client/ConsoleAudio", "pauseWithWorld"));
    assertEquals(0, calls(patched, node.name, "func_148597_a"));
  }

  @Test
  public void soundDefinitionRefreshKeepsTheBootStreamWithDevelopmentAndSrgNames()
      throws Exception {
    String name = "net.minecraft.client.audio.SoundHandler";
    ClassNode original = transformed(name);
    MethodNode reload = method(original, "onResourceManagerReload");
    assertEquals(1, calls(reload, "dev/legacyconsole/client/ConsoleAudio", "reloadForStartup"));
    assertEquals(0, calls(reload, "net/minecraft/client/audio/SoundManager", "reloadSoundSystem"));
    reload.name = "func_110549_a";
    for (AbstractInsnNode insn : reload.instructions.toArray())
      if (insn instanceof MethodInsnNode) {
        MethodInsnNode call = (MethodInsnNode) insn;
        if (call.owner.equals("dev/legacyconsole/client/ConsoleAudio")
            && call.name.equals("reloadForStartup")) {
          call.setOpcode(Opcodes.INVOKEVIRTUAL);
          call.owner = "net/minecraft/client/audio/SoundManager";
          call.name = "func_148596_a";
          call.desc = "()V";
        }
      }
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    original.accept(writer);
    byte[] result = new ConsoleTransformer().transform(name, name, writer.toByteArray());
    ClassNode node = new ClassNode();
    new ClassReader(result).accept(node, 0);
    MethodNode patched = method(node, "func_110549_a");
    new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, patched);
    assertEquals(1, calls(patched, "dev/legacyconsole/client/ConsoleAudio", "reloadForStartup"));
    assertEquals(0, calls(patched, "net/minecraft/client/audio/SoundManager", "func_148596_a"));
  }

  @Test
  public void consoleScaleIsAppliedAfterTheNativeResolutionConstructor() throws Exception {
    MethodNode init = method(transformed("net.minecraft.client.gui.ScaledResolution"), "<init>");
    assertEquals(1, calls(init, "dev/legacyconsole/client/ui/ConsoleDisplayScale", "apply"));
  }

  @Test
  public void structureRulesTransformTheNativeClassesOnBothServerTypes() throws Exception {
    String[] names = {
      "net.minecraft.world.gen.structure.StructureVillagePieces",
      "net.minecraft.world.gen.structure.WoodlandMansion$Start",
      "net.minecraft.world.gen.structure.WoodlandMansionPieces$Grid",
      "net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentBuilding"
    };
    for (String name : names) {
      byte[] bytes;
      try (InputStream in = getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) >= 0) out.write(buffer, 0, read);
        bytes = out.toByteArray();
      }
      byte[] result = new LegacyStructureTransformer().transform(name, name, bytes);
      ClassNode node = new ClassNode();
      new ClassReader(result).accept(node, 0);
      int hooks = 0;
      for (MethodNode method : node.methods) {
        if ((method.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) == 0)
          new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode
              && ((MethodInsnNode) insn).owner.equals("dev/legacyconsole/worldgen/LegacyStructureHooks"))
            hooks++;
      }
      assertEquals(name, name.endsWith("$MonumentBuilding") || name.endsWith("$Start") ? 1 : 2, hooks);
    }
  }

  @Test
  public void everyVillageFactoryTestsFiniteBoundsBeforeAcceptingACandidate() throws Exception {
    for (String piece : new String[] {"House4Garden", "Church", "House1", "WoodHut", "Hall",
        "Field1", "Field2", "House2", "House3", "Torch", "Path"}) {
      String name = "net.minecraft.world.gen.structure.StructureVillagePieces$" + piece;
      byte[] bytes;
      try (InputStream in = getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) >= 0) out.write(buffer, 0, read);
        bytes = out.toByteArray();
      }
      ClassNode node = new ClassNode();
      new ClassReader(new LegacyStructureTransformer().transform(name, name, bytes)).accept(node, 0);
      int hooks = 0;
      for (MethodNode method : node.methods) {
        if ((method.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) == 0)
          new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode && ((MethodInsnNode) insn).name.equals("villageIntersection"))
            hooks++;
      }
      assertEquals(piece, 1, hooks);
    }
  }

  private ClassNode transformed(String name) throws Exception {
    byte[] source;
    try (InputStream in =
        getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
      assertNotNull(name, in);
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buf = new byte[8192];
      int n;
      while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
      source = out.toByteArray();
    }
    byte[] result = new ConsoleTransformer().transform(name, name, source);
    ClassNode node = new ClassNode();
    new ClassReader(result).accept(node, 0);
    for (MethodNode method : node.methods)
      if ((method.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) == 0)
        new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
    return node;
  }

  private MethodNode method(ClassNode node, String name) {
    for (MethodNode method : node.methods) if (method.name.equals(name)) return method;
    throw new AssertionError(name);
  }

  private int calls(MethodNode method, String owner, String name) {
    int count = 0;
    for (AbstractInsnNode insn : method.instructions.toArray())
      if (insn instanceof MethodInsnNode) {
        MethodInsnNode call = (MethodInsnNode) insn;
        if (call.owner.equals(owner) && call.name.equals(name)) count++;
      }
    return count;
  }

  @Test
  public void splashCanvasKeepsForgeDisplayAndThreadSynchronization() throws Exception {
    ClassNode node = transformed("net.minecraftforge.fml.client.SplashProgress$2");
    MethodNode run = method(node, "run");
    assertEquals(1, calls(run, "dev/legacyconsole/client/loading/ConsoleStartup", "frame"));
    assertEquals(0, calls(run, node.name, "drawMemoryBar"));
    assertEquals(1, calls(run, "org/lwjgl/opengl/Display", "update"));
    assertEquals(1, calls(run, "java/util/concurrent/Semaphore", "acquireUninterruptibly"));
    assertEquals(2, calls(run, node.name, "clearGL"));
  }

  @Test
  public void finishRetainsNativeCleanupAndWaitsForIntro() throws Exception {
    MethodNode finish =
        method(transformed("net.minecraftforge.fml.client.SplashProgress"), "finish");
    assertEquals(1, calls(finish, "dev/legacyconsole/client/loading/ConsoleStartup", "awaitIntro"));
    AbstractInsnNode first = finish.instructions.getFirst();
    while (!(first instanceof MethodInsnNode)) first = first.getNext();
    assertEquals("awaitIntro", ((MethodInsnNode) first).name);

    assertEquals(1, calls(finish, "java/lang/Thread", "join"));
    assertTrue(calls(finish, "dev/legacyconsole/client/loading/ConsoleStartup", "finish") > 0);
  }

  @Test
  public void fullscreenIsSelectedBeforeDisplayCreationAndF11Remains() throws Exception {
    ClassNode node = transformed("net.minecraft.client.Minecraft");
    MethodNode mode = method(node, "setInitialDisplayMode");
    boolean set = false;
    for (AbstractInsnNode insn : mode.instructions.toArray())
      if (insn instanceof FieldInsnNode
          && insn.getOpcode() == Opcodes.PUTFIELD
          && ((FieldInsnNode) insn).name.equals("fullscreen")) set = true;
    assertTrue(set);
    assertEquals(
        1,
        calls(
            method(node, "createDisplay"),
            "dev/legacyconsole/client/loading/ConsoleStartup",
            "begin"));
    assertEquals(
        1,
        calls(
            method(node, "drawSplashScreen"),
            "dev/legacyconsole/client/loading/ConsoleStartup",
            "fallback"));
    assertEquals(
        0,
        calls(
            method(node, "toggleFullscreen"),
            "dev/legacyconsole/client/loading/ConsoleStartup",
            "fallback"));
  }

  @Test
  public void shieldHooksKeepNativeBlockUseAndUpdateAfterHotbarInputs() throws Exception {
    ClassNode node = transformed("net.minecraft.client.Minecraft");
    MethodNode keys = method(node, "processKeyBinds");
    MethodNode use = method(node, "rightClickMouse");
    String owner = "dev/legacyconsole/client/input/ConsoleShield";
    assertEquals(1, calls(keys, owner, "tick"));
    assertEquals(1, calls(keys, owner, "stopUsing"));
    assertEquals(1, calls(use, owner, "manualUse"));
    assertEquals(
        1,
        calls(
            use, "net/minecraft/client/multiplayer/PlayerControllerMP", "processRightClickBlock"));
    boolean updated = false;
    for (AbstractInsnNode insn : keys.instructions.toArray()) {
      if (!(insn instanceof MethodInsnNode)) continue;
      MethodInsnNode invoke = (MethodInsnNode) insn;
      if (invoke.owner.equals(owner) && invoke.name.equals("tick")) updated = true;
      if (invoke.name.equals("isHandActive")) {
        assertTrue(updated);
        break;
      }
    }
  }

  @Test
  public void boatHookRetainsTheNativeKeyboardControlPath() throws Exception {
    ClassNode node = transformed("net.minecraft.entity.item.EntityBoat");
    MethodNode control = method(node, "controlBoat");
    assertEquals(1, calls(control, "dev/legacyconsole/client/input/ConsoleBoat", "analog"));
    assertEquals(1, calls(control, node.name, "setPaddleState"));
  }
}

package testpad;

import java.io.*;
import java.lang.instrument.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.security.ProtectionDomain;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Development-only raw SDL state fixture. Never bundled with the released mod. */
public final class FakePadAgent implements ClassFileTransformer {
  public static void premain(String args, Instrumentation instrumentation) {
    instrumentation.addTransformer(new FakePadAgent());
  }

  @Override
  public byte[] transform(
      ClassLoader loader, String name, Class<?> type, ProtectionDomain domain, byte[] bytes) {
    if ("dev/legacyconsole/client/input/ControllerInput".equals(name)) {
      ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
      for(Object method:node.methods) {
        MethodNode m=(MethodNode)method;
        if(m.name.equals("blockAfterMenu") || m.name.equals("framePresented"))
          for(AbstractInsnNode instruction:m.instructions.toArray())if(instruction.getOpcode()==Opcodes.RETURN) {
            InsnList trace=new InsnList();trace.add(new VarInsnNode(Opcodes.ALOAD,0));
            trace.add(new InsnNode(m.name.equals("blockAfterMenu")?Opcodes.ICONST_1:Opcodes.ICONST_0));
            trace.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"testpad/FakePadAgent","observeMenuFrame","(Ljava/lang/Object;Z)V",false));
            m.instructions.insertBefore(instruction,trace);
          }
      }
      ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(out);return out.toByteArray();
    }
    if ("dev/legacyconsole/client/loading/ConsoleStartup".equals(name)) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      for (Object method : node.methods) {
        MethodNode m = (MethodNode) method;
        if (m.name.equals("awaitIntro")) {
          m.instructions.insert(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "delayStartupForTest",
                  "()V",
                  false));
        }
        if (m.name.equals("frame")) {
          for (AbstractInsnNode insn : m.instructions.toArray()) {
            if (insn.getOpcode() == Opcodes.RETURN) {
              InsnList observe = new InsnList();
              observe.add(new LdcInsnNode(org.objectweb.asm.Type.getObjectType(name)));
              observe.add(
                  new MethodInsnNode(
                      Opcodes.INVOKESTATIC,
                      "testpad/FakePadAgent",
                      "observeStartup",
                      "(Ljava/lang/Class;)V",
                      false));
              m.instructions.insertBefore(insn, observe);
            }
          }
        }
      }
      ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
      node.accept(out);
      return out.toByteArray();
    }
    if ("net/minecraft/client/gui/FontRenderer".equals(name)) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      for (Object method : node.methods) {
        MethodNode m = (MethodNode) method;
        if ((m.name.equals("drawSplitString") || m.name.equals("func_78279_b"))
            && m.desc.equals("(Ljava/lang/String;IIII)V")) {
          InsnList observe = new InsnList();
          observe.add(new VarInsnNode(Opcodes.ALOAD, 0));
          observe.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observeFont",
                  "(Ljava/lang/Object;)V",
                  false));
          m.instructions.insert(observe);
        }
      }
      ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
      node.accept(out);
      return out.toByteArray();
    }
    if ("dev/legacyconsole/client/ui/ConsoleTheme".equals(name)) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      for (Object method : node.methods) {
        MethodNode m = (MethodNode) method;
        InsnList observation = new InsnList();
        if (m.name.equals("footer")) {
          observation.add(new VarInsnNode(Opcodes.ILOAD, 0));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 1));
          observation.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC, "testpad/FakePadAgent", "observeFooter", "(II)V", false));
        } else if (m.name.equals("hint")) {
          observation.add(new VarInsnNode(Opcodes.ALOAD, 0));
          observation.add(new VarInsnNode(Opcodes.ALOAD, 1));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 2));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 3));
          observation.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observeHint",
                  "(Ljava/lang/String;Ljava/lang/String;II)V",
                  false));
        } else if (m.name.equals("glyph")
            && m.desc.startsWith("(Ldev/legacyconsole/client/ui/LceGlyphLayout$Family;")) {
          observation.add(new VarInsnNode(Opcodes.ALOAD, 0));
          observation.add(new VarInsnNode(Opcodes.ALOAD, 1));
          observation.add(new VarInsnNode(Opcodes.FLOAD, 2));
          observation.add(new VarInsnNode(Opcodes.FLOAD, 3));
          observation.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observeLceGlyph",
                  "(Ljava/lang/Object;Ljava/lang/String;FF)V",
                  false));
        } else if (m.name.equals("glyph") && m.desc.equals("(Ljava/lang/String;III)V")) {
          observation.add(new VarInsnNode(Opcodes.ALOAD, 0));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 1));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 2));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 3));
          observation.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observeGlyph",
                  "(Ljava/lang/String;III)V",
                  false));
        } else if (m.name.equals("promptLabel")) {
          observation.add(new VarInsnNode(Opcodes.ALOAD, 0));
          observation.add(new VarInsnNode(Opcodes.FLOAD, 1));
          observation.add(new VarInsnNode(Opcodes.FLOAD, 2));
          observation.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observePromptLabel",
                  "(Ljava/lang/String;FF)V",
                  false));
        } else if (m.name.equals("text")) {
          observation.add(new VarInsnNode(Opcodes.ALOAD, 0));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 1));
          observation.add(new VarInsnNode(Opcodes.ILOAD, 2));
          observation.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observeText",
                  "(Ljava/lang/String;II)V",
                  false));
        }
        m.instructions.insert(observation);
      }
      ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
      node.accept(out);
      return out.toByteArray();
    }
    if ("net/minecraft/client/network/NetHandlerPlayClient".equals(name)
        || "dev/legacyconsole/client/ConsoleMapRenderer".equals(name)) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      for (Object method : node.methods) {
        MethodNode m = (MethodNode) method;
        InsnList observe = new InsnList();
        if ((m.name.equals("sendPacket") || m.name.equals("func_147297_a"))
            && m.desc.equals("(Lnet/minecraft/network/Packet;)V")) {
          observe.add(new VarInsnNode(Opcodes.ALOAD, 1));
          observe.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observePacket",
                  "(Ljava/lang/Object;)V",
                  false));
        } else if ((m.name.equals("renderMap") || m.name.equals("func_148250_a"))
            && m.desc.equals("(Lnet/minecraft/world/storage/MapData;Z)V")) {
          observe.add(new VarInsnNode(Opcodes.ILOAD, 2));
          observe.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC, "testpad/FakePadAgent", "observeMap", "(Z)V", false));
        }
        if (m.name.equals("coordinates") && m.desc.equals("(DDD)Ljava/lang/String;")) {
          for (AbstractInsnNode insn : m.instructions.toArray())
            if (insn.getOpcode() == Opcodes.ARETURN) {
              InsnList caption = new InsnList();
              caption.add(new InsnNode(Opcodes.DUP));
              caption.add(
                  new MethodInsnNode(
                      Opcodes.INVOKESTATIC,
                      "testpad/FakePadAgent",
                      "observeCoordinates",
                      "(Ljava/lang/String;)V",
                      false));
              m.instructions.insertBefore(insn, caption);
            }
        }
        m.instructions.insert(observe);
      }
      ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
      node.accept(out);
      return out.toByteArray();
    }
    if ("net/minecraft/client/audio/SoundHandler".equals(name)) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      for (Object method : node.methods) {
        MethodNode m = (MethodNode) method;
        if ((m.name.equals("playSound") || m.name.equals("func_147682_a"))
            && m.desc.equals("(Lnet/minecraft/client/audio/ISound;)V")) {
          InsnList observe = new InsnList();
          observe.add(new VarInsnNode(Opcodes.ALOAD, 1));
          observe.add(
              new MethodInsnNode(
                  Opcodes.INVOKESTATIC,
                  "testpad/FakePadAgent",
                  "observeSound",
                  "(Ljava/lang/Object;)V",
                  false));
          m.instructions.insert(observe);
        }
      }
      ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
      node.accept(out);
      return out.toByteArray();
    }
    if (!"com/studiohartman/jamepad/ControllerManager".equals(name)) return null;
    ClassNode node = new ClassNode();
    new ClassReader(bytes).accept(node, 0);
    for (Object method : node.methods) {
      MethodNode m = (MethodNode) method;
      if (m.name.equals("getState")
          && m.desc.equals("(I)Lcom/studiohartman/jamepad/ControllerState;")) {
        m.instructions.clear();
        m.tryCatchBlocks.clear();
        if (m.localVariables != null) m.localVariables.clear();
        m.instructions.add(
            new LdcInsnNode(
                org.objectweb.asm.Type.getObjectType("com/studiohartman/jamepad/ControllerState")));
        m.instructions.add(new VarInsnNode(Opcodes.ILOAD, 1));
        m.instructions.add(
            new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                "testpad/FakePadAgent",
                "state",
                "(Ljava/lang/Class;I)Ljava/lang/Object;",
                false));
        m.instructions.add(
            new TypeInsnNode(Opcodes.CHECKCAST, "com/studiohartman/jamepad/ControllerState"));
        m.instructions.add(new InsnNode(Opcodes.ARETURN));
        m.maxStack = 2;
        m.maxLocals = 2;
      }
    }
    ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    node.accept(out);
    return out.toByteArray();
  }

  private static long lastSnapshot;
  private static String previousPulse = "";
  private static boolean startupDelayed;

  public static void delayStartupForTest() {
    if (startupDelayed) return;
    startupDelayed = true;
    int delay = Integer.getInteger("testpad.loadingDelayMs", 0);
    if (delay <= 0) return;
    try {
      Thread.sleep(delay);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
    }
  }

  private static final Map<Object, Integer> fontDraws =
      new java.util.concurrent.ConcurrentHashMap<>();

  public static void observeFont(Object renderer) {
    fontDraws.merge(renderer, 1, Integer::sum);
  }

  private static final Map<String, String> hints = new java.util.concurrent.ConcurrentHashMap<>();
  private static final Map<String, String> glyphs = new java.util.concurrent.ConcurrentHashMap<>();
  private static int footerWidth, footerY;
  private static volatile int[] inventoryLabel;
  private static final Map<String, int[]> metadata = new java.util.concurrent.ConcurrentHashMap<>();

  public static void observeFooter(int width, int y) {
    footerWidth = width;
    footerY = y;
    hints.clear();
    glyphs.clear();
  }

  public static void observeLceGlyph(Object family, String name, float x, float y) {
    try {
      float units = family.getClass().getField("units").getFloat(family);
      Object glyph =
          ((java.util.Map<?, ?>) family.getClass().getField("glyphs").get(family)).get(name);
      float[] bounds = (float[]) glyph.getClass().getField("bounds").get(glyph);
      glyphs.put(
          name,
          x
              + ","
              + y
              + ","
              + (bounds[1] - bounds[0]) / units
              + ","
              + (bounds[3] - bounds[2]) / units);
    } catch (Exception error) {
      throw new RuntimeException(error);
    }
  }

  public static void observeGlyph(String glyph, int x, int y, int size) {
    glyphs.put(glyph, x + "," + y + "," + size);
  }

  public static void observeHint(String glyph, String label, int x, int y) {
    hints.put(glyph + "." + label, x + "," + y);
  }

  public static void observePromptLabel(String text, float x, float y) {
    hints.put("label." + text, x + "," + y);
  }

  public static void observeText(String text, int x, int y) {
    if (text.equals("Inventory")) inventoryLabel = new int[] {x, y};
    if (text.startsWith("Minecraft 1.11.2 | Legacy Console ") || text.equals("Copyright Mojang AB"))
      metadata.put(text, new int[] {x, y});
  }

  private static final Map<String, Integer> sounds = new java.util.concurrent.ConcurrentHashMap<>();
  private static final java.util.concurrent.atomic.AtomicInteger signPackets =
      new java.util.concurrent.atomic.AtomicInteger();
  private static final java.util.concurrent.atomic.AtomicInteger heldMaps =
      new java.util.concurrent.atomic.AtomicInteger();
  private static final java.util.concurrent.atomic.AtomicInteger framedMaps =
      new java.util.concurrent.atomic.AtomicInteger();
  private static volatile Object lastSignPos;
  private static volatile String[] lastSignLines;
  private static volatile String lastCoordinates = "";
  private static final Map<String, Integer> packets =
      new java.util.concurrent.ConcurrentHashMap<>();
  private static final java.util.concurrent.atomic.AtomicInteger coordinateDraws =
      new java.util.concurrent.atomic.AtomicInteger();

  public static void observeCoordinates(String caption) {
    lastCoordinates = caption;
    coordinateDraws.incrementAndGet();
  }

  public static void observePacket(Object packet) {
    String packetName = packet.getClass().getSimpleName();
    packets.merge(packetName, 1, Integer::sum);
    if (packetName.equals("CPacketHeldItemChange")) {
      try {
        hotbarChanges.add(
            System.nanoTime() / 1000000 + "," + nativeCall(packet, "getSlotId", "func_149614_c"));
        while (hotbarChanges.size() > 64) hotbarChanges.pollFirst();
      } catch (Exception ex) {
        ex.printStackTrace();
      }
    }
    for (Method method : packet.getClass().getMethods())
      if (method.getParameterTypes().length == 0 && method.getReturnType().isEnum())
        try {
          packets.merge(packetName + "." + method.invoke(packet), 1, Integer::sum);
        } catch (Exception ignored) {
        }
    if (!packet.getClass().getSimpleName().equals("CPacketUpdateSign")) return;
    try {
      for (Method m : packet.getClass().getMethods()) {
        if (m.getParameterTypes().length != 0) continue;
        if (m.getReturnType() == String[].class) lastSignLines = (String[]) m.invoke(packet);
        if (m.getReturnType().getName().equals("net.minecraft.util.math.BlockPos"))
          lastSignPos = m.invoke(packet);
      }
      signPackets.incrementAndGet();
    } catch (Exception ignored) {
    }
  }

  public static void observeMap(boolean inFrame) {
    (inFrame ? framedMaps : heldMaps).incrementAndGet();
  }

  /** Observe actual sound-handler dispatch without changing the sound or its playback. */
  public static void observeSound(Object sound) {
    try {
      String id = String.valueOf(nativeCall(sound, "getSoundLocation", "func_147650_b"));
      sounds.merge(id, 1, Integer::sum);
    } catch (Exception ignored) {
    }
  }

  private static String openedHelpToken = "";
  private static String audioFixtureToken = "";
  private static Object worldLoop;

  /** Audio fixture dispatches the production cue/stream code; excluded from release classes. */
  private static void audioFixture(ClassLoader loader, Properties p) throws Exception {
    String token = p.getProperty("audioFixture", "");
    if (token.isEmpty() || token.equals(audioFixtureToken)) return;
    audioFixtureToken = token;
    if (p.containsKey("playCue"))
      Class.forName("dev.legacyconsole.client.ConsoleAudio", false, loader)
          .getMethod("play", String.class)
          .invoke(null, p.getProperty("playCue"));
    Object proxy =
        Class.forName("dev.legacyconsole.LegacyConsole", false, loader).getField("proxy").get(null);
    Object audio = field(proxy, "audio");
    if (p.containsKey("musicVolume")) {
      Class.forName("dev.legacyconsole.client.ClientConfig", false, loader)
          .getField("musicVolume")
          .setFloat(null, Float.parseFloat(p.getProperty("musicVolume")));
    }
    if (p.containsKey("playWorldLoop")) {
      Class<?> id = Class.forName("net.minecraft.util.ResourceLocation", false, loader);
      Class<?> category = Class.forName("net.minecraft.util.SoundCategory", false, loader);
      Class<?> attenuation =
          Class.forName("net.minecraft.client.audio.ISound$AttenuationType", false, loader);
      worldLoop =
          Class.forName("net.minecraft.client.audio.PositionedSoundRecord", false, loader)
              .getConstructor(
                  id,
                  category,
                  float.class,
                  float.class,
                  boolean.class,
                  int.class,
                  attenuation,
                  float.class,
                  float.class,
                  float.class)
              .newInstance(
                  id.getConstructor(String.class).newInstance("block.note.harp"),
                  Enum.valueOf((Class) category, "BLOCKS"),
                  .3f,
                  1f,
                  true,
                  0,
                  Enum.valueOf((Class) attenuation, "NONE"),
                  0f,
                  0f,
                  0f);
      Class<?> game = Class.forName("net.minecraft.client.Minecraft", false, loader);
      Object mc = null;
      for (Method m : game.getDeclaredMethods())
        if (Modifier.isStatic(m.getModifiers())
            && m.getReturnType() == game
            && m.getParameterTypes().length == 0) {
          m.setAccessible(true);
          mc = m.invoke(null);
          break;
        }
      Object handler = nativeCall(mc, "getSoundHandler", "func_147118_V");
      for (Method m : handler.getClass().getMethods())
        if ((m.getName().equals("playSound") || m.getName().equals("func_147682_a"))
            && m.getParameterTypes().length == 1) {
          m.invoke(handler, worldLoop);
          break;
        }
    }
    if (p.containsKey("endMusic")) {
      Object music = field(audio, "music");
      Class<?> game = Class.forName("net.minecraft.client.Minecraft", false, loader);
      Object mc = null;
      for (Method m : game.getDeclaredMethods())
        if (Modifier.isStatic(m.getModifiers())
            && m.getReturnType() == game
            && m.getParameterTypes().length == 0) {
          m.setAccessible(true);
          mc = m.invoke(null);
          break;
        }
      Object handler = nativeCall(mc, "getSoundHandler", "func_147118_V");
      for (Method m : handler.getClass().getMethods())
        if ((m.getName().equals("stopSound") || m.getName().equals("func_147683_b"))
            && m.getParameterTypes().length == 1) {
          m.invoke(handler, music);
          break;
        }
    }
    if (p.containsKey("skipMusicDelay") || p.containsKey("musicDelayFrames")) {
      Object playlist = field(audio, "playlist");
      Field delay = playlist.getClass().getDeclaredField("delay");
      delay.setAccessible(true);
      delay.setInt(playlist, Integer.parseInt(p.getProperty("musicDelayFrames", "0")));
    }
  }

  /** Visual fixture: opens the real help screen on the client thread; never in the mod JAR. */
  private static void openHelp(ClassLoader loader, String token) throws Exception {
    if (token.isEmpty() || token.equals(openedHelpToken)) return;
    openedHelpToken = token;
    Class<?> game = Class.forName("net.minecraft.client.Minecraft", false, loader);
    Object mc = null;
    for (Method method : game.getDeclaredMethods())
      if (Modifier.isStatic(method.getModifiers())
          && method.getReturnType() == game
          && method.getParameterTypes().length == 0) {
        method.setAccessible(true);
        mc = method.invoke(null);
        break;
      }
    Class<?> gui = Class.forName("net.minecraft.client.gui.GuiScreen", false, loader);
    Object help =
        Class.forName("dev.legacyconsole.client.ui.ConsoleHelpScreen", false, loader)
            .getConstructor(gui)
            .newInstance(field(mc, "currentScreen", "field_71462_r"));
    for (Method method : game.getMethods())
      if ((method.getName().equals("displayGuiScreen") || method.getName().equals("func_147108_a"))
          && Arrays.equals(method.getParameterTypes(), new Class<?>[] {gui})) {
        method.invoke(mc, help);
        return;
      }
    throw new IllegalStateException("Help visual fixture cannot find displayGuiScreen");
  }

  private static int menuTraceId,menuTraceFrame;
  private static boolean menuTraceActive;
  private static Object staticField(Class<?> type,String name)throws Exception {
    Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(null);
  }
  public static void observeMenuFrame(Object input,boolean arm) {
    try {
      if(arm) {
        menuTraceId++;menuTraceFrame=0;menuTraceActive=true;
        Path statePath=Paths.get("/workspace/work/fake-pad.properties");Properties state=new Properties();
        try(InputStream stream=Files.newInputStream(statePath)){state.load(stream);}
        if("1".equals(state.getProperty("nextCloseForward"))) {
          state.remove("nextCloseForward");state.setProperty("leftStickY","-1");
          state.setProperty("a","true");state.remove("pulse");
          try(OutputStream stream=Files.newOutputStream(statePath)){state.store(stream,"");}
        }
      }
      if(!menuTraceActive)return;
      Object buffer=field(input,"menuBuffer");
      boolean blocked=(Boolean)field(input,"menuInputBlocked");
      if(!arm)menuTraceFrame++;
      String line=menuTraceId+"\t"+menuTraceFrame+"\t"+System.nanoTime()+"\t"+field(buffer,"remaining")+"\t"+blocked+"\n";
      Files.write(Paths.get("/workspace/work/v194-menu-frames.tsv"),line.getBytes("UTF-8"),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
      if(!blocked)menuTraceActive=false;
    } catch(Throwable error){error.printStackTrace();}
  }

  public static Object state(Class<?> stateType, int index) {
    try {
      Properties p = new Properties();
      try (InputStream in =
          Files.newInputStream(
              Paths.get(
                  System.getProperty("testpad.state", "/workspace/work/fake-pad.properties")))) {
        p.load(in);
      } catch (IOException ignored) {
      }
      if (index == 0) openHelp(stateType.getClassLoader(), p.getProperty("openHelp", ""));
      if (index == 0) audioFixture(stateType.getClassLoader(), p);
      if (index == 0) qaCommand(stateType.getClassLoader(),p);
      String pulse = p.getProperty("pulse", "");
      boolean pulseActive = pulse.isEmpty() || !pulse.equals(previousPulse);
      if (index == 0 && !pulse.isEmpty()) previousPulse = pulse;
      Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
      unsafeField.setAccessible(true);
      sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
      Object state = unsafe.allocateInstance(stateType);
      for (Field f : stateType.getFields())
        if (!Modifier.isStatic(f.getModifiers())) {
          f.setAccessible(true);
          if (f.getType() == boolean.class)
            f.setBoolean(
                state,
                index == 0
                    && (f.getName().equals("isConnected")
                        ? Boolean.parseBoolean(p.getProperty("connected", "true"))
                        : pulseActive
                            && Boolean.parseBoolean(p.getProperty(f.getName(), "false"))));
          else if (f.getType() == float.class)
            f.setFloat(
                state,
                index == 0 && pulseActive ? Float.parseFloat(p.getProperty(f.getName(), "0")) : 0);
          else if (f.getType() == String.class)
            f.set(state, p.getProperty("name", "DualSense SDL test fixture"));
        }
      if (index == 0 && System.currentTimeMillis() - lastSnapshot > 150) {
        lastSnapshot = System.currentTimeMillis();
        snapshot(stateType.getClassLoader());
      }
      return state;
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  private static Object field(Object o, String... names) throws Exception {
    for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass())
      for (String name : names)
        try {
          Field f = c.getDeclaredField(name);
          f.setAccessible(true);
          return f.get(o);
        } catch (NoSuchFieldException ignored) {
        }
    throw new NoSuchFieldException(Arrays.toString(names));
  }

  private static Object nativeCall(Object owner, String... names) throws Exception {
    for (String name : names)
      try {
        Method method = owner.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(owner);
      } catch (NoSuchMethodException ignored) {
      }
    throw new NoSuchMethodException();
  }

  private static void observeWorld(Properties p, String prefix, Object world, ClassLoader loader) {
    try {
      Object info=nativeCall(world,"getWorldInfo","func_72912_H");
      for(String[] names:new String[][]{{"hardcore","isHardcoreModeEnabled","func_76093_s"},{"difficulty","getDifficulty","func_176130_y"},{"difficultyLocked","isDifficultyLocked","func_176123_z"},{"commands","areCommandsAllowed","func_76086_u"},{"mode","getGameType","func_76077_q"},{"generator","getGeneratorOptions","func_82571_y"}})
        p.setProperty(prefix+".world."+names[0],String.valueOf(nativeCall(info,names[1],names[2])));
      Object pos=nativeCall(world,"getSpawnPoint","func_175694_M");
      int x=((Number)nativeCall(pos,"getX","func_177958_n")).intValue(),z=((Number)nativeCall(pos,"getZ","func_177952_p")).intValue();
      Class<?> columnPosType=Class.forName("net.minecraft.util.math.BlockPos",false,loader);
      for(Method method:world.getClass().getMethods())if((method.getName().equals("getBlockState") || method.getName().equals("func_180495_p")) && method.getParameterTypes().length==1) {
        for(int y=0;y<16;y++)p.setProperty(prefix+".column."+y,String.valueOf(method.invoke(world,columnPosType.getConstructor(int.class,int.class,int.class).newInstance(x,y,z))));break;
      }
      Object storage = nativeCall(world, "getMapStorage", "func_175693_T");
      java.util.Map<?, ?> loaded =
          (java.util.Map<?, ?>) field(storage, "loadedDataMap", "field_75749_b");
      for (java.util.Map.Entry<?, ?> entry : new java.util.HashMap<>(loaded).entrySet()) {
        Object data = entry.getValue();
        if (!data.getClass().getName().equals("net.minecraft.world.storage.MapData")) continue;
        p.setProperty(
            prefix + "Map." + entry.getKey(),
            field(data, "scale", "field_76197_d")
                + ","
                + field(data, "xCenter", "field_76201_a")
                + ","
                + field(data, "zCenter", "field_76199_b")
                + ","
                + java.util.Arrays.hashCode((byte[]) field(data, "colors", "field_76198_e")));
        java.util.Map<?, ?> decorations =
            (java.util.Map<?, ?>) field(data, "mapDecorations", "field_76203_h");
        for (java.util.Map.Entry<?, ?> decoration : new java.util.HashMap<>(decorations).entrySet())
          p.setProperty(
              prefix + "MapIcon." + entry.getKey() + "." + decoration.getKey(),
              String.valueOf(field(decoration.getValue(), "type", "field_191181_a")));
      }
      if (lastSignPos != null) {
        Class<?> posType = Class.forName("net.minecraft.util.math.BlockPos", false, loader);
        Method tileMethod = null;
        for (String n : new String[] {"getTileEntity", "func_175625_s"})
          try {
            tileMethod = world.getClass().getMethod(n, posType);
            break;
          } catch (NoSuchMethodException ignored) {
          }
        Object sign = tileMethod == null ? null : tileMethod.invoke(world, lastSignPos);
        if (sign != null && sign.getClass().getSimpleName().equals("TileEntitySign")) {
          p.setProperty(
              prefix + "Sign.editable",
              String.valueOf(field(sign, "isEditable", "field_145916_j")));
          Object[] text = (Object[]) field(sign, "signText", "field_145915_a");
          for (int i = 0; i < 4; i++)
            p.setProperty(
                prefix + "Sign." + i,
                String.valueOf(nativeCall(text[i], "getUnformattedText", "func_150260_c")));
        }
      }
    } catch (Exception ignored) {
    }
  }

  private static String qaCommandToken="";
  private static void qaCommand(ClassLoader loader,Properties state) throws Exception {
    String token=state.getProperty("qaCommandToken","");
    if(token.isEmpty() || token.equals(qaCommandToken))return;
    Class<?> type=Class.forName("net.minecraft.client.Minecraft",false,loader);Object game=null;
    for(Method method:type.getDeclaredMethods())if(Modifier.isStatic(method.getModifiers()) && method.getReturnType()==type && method.getParameterTypes().length==0) {method.setAccessible(true);game=method.invoke(null);break;}
    final Object server=nativeCall(game,"getIntegratedServer","func_71401_C");if(server==null)return;
    final String command=state.getProperty("qaCommand","");qaCommandToken=token;
    Runnable task=()->{try {
      Object manager=nativeCall(server,"getCommandManager","func_71187_D");
      for(Method method:manager.getClass().getMethods())if((method.getName().equals("executeCommand") || method.getName().equals("func_71556_a")) && method.getParameterTypes().length==2) {method.invoke(manager,server,command);break;}
    }catch(Exception error){throw new RuntimeException(error);}};
    for(Method method:server.getClass().getMethods())if((method.getName().equals("addScheduledTask") || method.getName().equals("func_152344_a")) && java.util.Arrays.equals(method.getParameterTypes(),new Class<?>[]{Runnable.class})) {method.invoke(server,task);return;}
  }

  private static long startupObserved;

  public static void observeStartup(Class<?> startup) {
    if (System.currentTimeMillis() - startupObserved < 100) return;
    startupObserved = System.currentTimeMillis();
    try {
      Properties p = new Properties();
      for (String name : new String[] {"stage", "started", "frames", "fallback"}) {
        Field f = startup.getDeclaredField(name);
        f.setAccessible(true);
        p.setProperty(name, String.valueOf(f.get(null)));
      }
      long elapsed = (System.nanoTime() - Long.parseLong(p.getProperty("started"))) / 1000000;
      p.setProperty("elapsed", String.valueOf(elapsed));
      Class<?> sequence =
          Class.forName(
              "dev.legacyconsole.client.loading.StartupSequence", false, startup.getClassLoader());
      p.setProperty(
          "opacity",
          String.valueOf(sequence.getMethod("opacity", long.class).invoke(null, elapsed)));
      Class<?> display = Class.forName("org.lwjgl.opengl.Display", false, startup.getClassLoader());
      for (String[] names :
          new String[][] {
            {"width", "getWidth"}, {"height", "getHeight"}, {"fullscreen", "isFullscreen"}
          }) {
        p.setProperty(names[0], String.valueOf(display.getMethod(names[1]).invoke(null)));
      }
      try {
        ClassLoader loader = startup.getClassLoader();
        Class<?> audioType = Class.forName("dev.legacyconsole.client.ConsoleAudio", false, loader);
        Field current = audioType.getDeclaredField("current");
        current.setAccessible(true);
        Object audio = current.get(null);
        if (audio != null) {
          Object music = field(audio, "music");
          if (music != null) {
            p.setProperty("music.instance", String.valueOf(System.identityHashCode(music)));
            p.setProperty(
                "music.id", String.valueOf(nativeCall(music, "getSoundLocation", "func_147650_b")));
            Class<?> game = Class.forName("net.minecraft.client.Minecraft", false, loader);
            Object mc = null;
            for (Method m : game.getDeclaredMethods())
              if (Modifier.isStatic(m.getModifiers())
                  && m.getReturnType() == game
                  && m.getParameterTypes().length == 0) {
                m.setAccessible(true);
                mc = m.invoke(null);
                break;
              }
            observeAudio(p, mc, loader);
          }
        }
      } catch (Exception ignored) {
      }
      p.setProperty("snapshotTime", String.valueOf(startupObserved));
      try (OutputStream out =
          Files.newOutputStream(Paths.get("/workspace/work/startup-snapshot.properties"))) {
        p.store(out, "Read-only startup observations");
      }
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  private static final java.util.concurrent.ConcurrentLinkedDeque<String> hotbarChanges =
      new java.util.concurrent.ConcurrentLinkedDeque<>();

  private static void observeControls(Properties p, String prefix, Object player) {
    try {
      p.setProperty(
          prefix + ".handActive",
          String.valueOf(nativeCall(player, "isHandActive", "func_184587_cr")));
      p.setProperty(
          prefix + ".blocking",
          String.valueOf(nativeCall(player, "isActiveItemStackBlocking", "func_184585_cz")));
      p.setProperty(
          prefix + ".activeHand",
          String.valueOf(nativeCall(player, "getActiveHand", "func_184600_cs")));
      p.setProperty(
          prefix + ".activeItem",
          String.valueOf(nativeCall(player, "getActiveItemStack", "func_184607_cu")));
      Object inventory = field(player, "inventory", "field_71071_by");
      p.setProperty(
          prefix + ".selectedSlot",
          String.valueOf(field(inventory, "currentItem", "field_70461_c")));
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  private static void snapshot(ClassLoader loader) {
    try {
      Properties p = new Properties();
      p.setProperty("signPackets", String.valueOf(signPackets.get()));
      p.setProperty("coordinates", lastCoordinates);
      p.setProperty("coordinateDraws", String.valueOf(coordinateDraws.get()));
      p.setProperty("heldMapRenders", String.valueOf(heldMaps.get()));
      p.setProperty("framedMapRenders", String.valueOf(framedMaps.get()));
      if (lastSignLines != null)
        for (int i = 0; i < 4; i++) p.setProperty("sentSign." + i, lastSignLines[i]);
      p.setProperty("snapshotTime", String.valueOf(System.currentTimeMillis()));
      int hotbarIndex = 0;
      for (String change : hotbarChanges) p.setProperty("hotbarChange." + hotbarIndex++, change);
      Class<?> display = Class.forName("org.lwjgl.opengl.Display", false, loader);
      p.setProperty("fullscreen", String.valueOf(display.getMethod("isFullscreen").invoke(null)));
      for (Map.Entry<String, Integer> packet : packets.entrySet())
        p.setProperty("packet." + packet.getKey(), String.valueOf(packet.getValue()));
      p.setProperty("footerWidth", String.valueOf(footerWidth));
      p.setProperty("footerY", String.valueOf(footerY));
      for (Map.Entry<String, String> hint : hints.entrySet())
        p.setProperty("hint." + hint.getKey(), hint.getValue());
      for (Map.Entry<String, String> glyph : glyphs.entrySet())
        p.setProperty("glyph." + glyph.getKey(), glyph.getValue());
      if (inventoryLabel != null)
        p.setProperty("inventoryLabel", inventoryLabel[0] + "," + inventoryLabel[1]);
      for (Map.Entry<String, Integer> sound : sounds.entrySet())
        p.setProperty("sound." + sound.getKey(), String.valueOf(sound.getValue()));
      Class<?> cursor =
          Class.forName("dev.legacyconsole.client.input.ControllerCursor", false, loader);
      p.setProperty("controller", String.valueOf(cursor.getMethod("active").invoke(null)));
      Class<?> glyph =
          Class.forName("dev.legacyconsole.client.input.ControllerGlyphs", false, loader);
      Object glyphStyle = glyph.getMethod("current").invoke(null);
      p.setProperty("glyphStyle", String.valueOf(glyphStyle));
      for (String n : new String[] {"hidden", "pointer"}) {
        Field f = cursor.getDeclaredField(n);
        f.setAccessible(true);
        p.setProperty(n, String.valueOf(f.get(null)));
      }
      Class<?> minecraft = Class.forName("net.minecraft.client.Minecraft", false, loader);
      Object mc = null;
      for (Method m : minecraft.getDeclaredMethods())
        if (Modifier.isStatic(m.getModifiers())
            && m.getReturnType() == minecraft
            && m.getParameterTypes().length == 0) {
          m.setAccessible(true);
          mc = m.invoke(null);
          break;
        }
      Object screen = field(mc, "currentScreen", "field_71462_r");
      Object font = field(mc, "fontRendererObj", "field_71466_p");
      Object galactic = field(mc, "standardGalacticFontRenderer", "field_71464_q");
      p.setProperty("galacticDraws", String.valueOf(fontDraws.getOrDefault(galactic, 0)));
      Method textWidth = null;
      for (Method method : font.getClass().getMethods())
        if ((method.getName().equals("getStringWidth") || method.getName().equals("func_78256_a"))
            && Arrays.equals(method.getParameterTypes(), new Class<?>[] {String.class}))
          textWidth = method;
      for (String label :
          new String[] {" ", "Craft", "Back", "Craft All", "Craftable", "", "Change Group"})
        p.setProperty("fontWidth." + label, String.valueOf(textWidth.invoke(font, label)));
      for (Map.Entry<String, int[]> entry : metadata.entrySet()) {
        int[] xy = entry.getValue();
        p.setProperty(
            "metadata." + entry.getKey(),
            xy[0] + "," + xy[1] + "," + textWidth.invoke(font, entry.getKey()));
      }
      observeAudio(p, mc, loader);
      Class<?> mod = Class.forName("dev.legacyconsole.LegacyConsole", false, loader);
      p.setProperty("modVersion", String.valueOf(mod.getField("VERSION").get(null)));
      Class<?> config = Class.forName("dev.legacyconsole.client.ClientConfig", false, loader);
      for (String name :
          new String[] {
            "cursorSpeed",
            "cursorStick",
            "deadzone",
            "glyphStyle",
            "buttonScale",
            "buttonBrightness",
            "hudLift", "hudSize"
          }) p.setProperty("client." + name, String.valueOf(config.getField(name).get(null)));
      try {
        Object audio = field(mod.getField("proxy").get(null), "audio");
        Object music = field(audio, "music");
        p.setProperty("music.delay", String.valueOf(field(field(audio, "playlist"), "delay")));
        p.setProperty(
            "paperDoll",
            String.valueOf(
                Class.forName("dev.legacyconsole.client.LcePaperDoll", false, loader)
                    .getMethod("visible")
                    .invoke(null)));
        if (music != null) {
          p.setProperty(
              "music.id", String.valueOf(nativeCall(music, "getSoundLocation", "func_147650_b")));
          p.setProperty("music.instance", String.valueOf(System.identityHashCode(music)));
          p.setProperty(
              "music.volume", String.valueOf(nativeCall(music, "getVolume", "func_147653_e")));
          Object sound = nativeCall(music, "getSound", "func_184364_b");
          if (sound != null)
            p.setProperty(
                "menuMusicFile",
                String.valueOf(nativeCall(sound, "getSoundLocation", "func_188719_a")));
        }
      } catch (Exception ignored) {
      }
      p.setProperty("screen", screen == null ? "game" : screen.getClass().getSimpleName());
      if (screen != null) {
        if (screen.getClass().getSimpleName().equals("ConsolePauseMenu")) {
          for (String n : new String[] {"first", "selected", "visibleRows"})
            p.setProperty("pause." + n, String.valueOf(field(screen, n)));
          p.setProperty(
              "pause.count", String.valueOf(((java.util.List<?>) field(screen, "entries")).size()));
        }
        p.setProperty("width", String.valueOf(field(screen, "width", "field_146294_l")));
        p.setProperty("height", String.valueOf(field(screen, "height", "field_146295_m")));
      }
      Object player = field(mc, "player", "field_71439_g");
      if (player != null) {
        Class<?> actions = Class.forName("dev.legacyconsole.client.LceActionPrompts", false, loader);
        p.setProperty("actionPrompts", java.util.Arrays.toString((String[]) actions.getMethod("actions", minecraft).invoke(null, mc)));
      }
      if (screen != null && (screen.getClass().getSimpleName().equals("ConsoleCreateWorld")
          || screen.getClass().getSimpleName().equals("ConsoleLoadWorld"))) {
        Object selection = field(screen, "packs");
        for (String n : new String[] {"applied", "preview", "first"})
          p.setProperty("packs." + n, String.valueOf(field(selection, n)));
      }
      if (player != null) {
        observeControls(p, "client", player);
        p.setProperty(
            "sleeping", String.valueOf(nativeCall(player, "isPlayerSleeping", "func_70608_bn")));
        p.setProperty("health", String.valueOf(nativeCall(player, "getHealth", "func_110143_aJ")));
        p.setProperty("deathTime", String.valueOf(field(player, "deathTime", "field_70725_aQ")));
        p.setProperty("onGround", String.valueOf(field(player, "onGround", "field_70122_E")));
        p.setProperty(
            "playerTicks", String.valueOf(field(player, "ticksExisted", "field_70173_aa")));
        p.setProperty(
            "experienceLevel", String.valueOf(field(player, "experienceLevel", "field_71068_ca")));
        Object movement = field(player, "movementInput", "field_71158_b");
        p.setProperty("jumpInput", String.valueOf(field(movement, "jump", "field_78901_c")));
        p.setProperty(
            "strafeInput", String.valueOf(field(movement, "moveStrafe", "field_78902_a")));
        p.setProperty(
            "forwardInput", String.valueOf(field(movement, "moveForward", "field_78900_b")));
        Object riding = nativeCall(player, "getRidingEntity", "func_184187_bx");
        p.setProperty("riding", riding == null ? "none" : riding.getClass().getSimpleName());
        if (riding != null && riding.getClass().getSimpleName().equals("EntityBoat")) {
          for (String[] names :
              new String[][] {
                {"posX", "field_70165_t"},
                {"posY", "field_70163_u"},
                {"posZ", "field_70161_v"},
                {"rotationYaw", "field_70177_z"},
                {"motionX", "field_70159_w"},
                {"motionZ", "field_70179_y"},
                {"deltaRotation", "field_184475_as"}
              }) p.setProperty("boat." + names[0], String.valueOf(field(riding, names)));
          p.setProperty(
              "boat.passengers",
              String.valueOf(
                  ((List<?>) nativeCall(riding, "getPassengers", "func_184188_bt")).size()));
          for (String methodName : new String[] {"getPaddleState", "func_184457_a"}) {
            try {
              Method method = riding.getClass().getMethod(methodName, int.class);
              for (int i = 0; i < 2; i++)
                p.setProperty("boat.paddle" + i, String.valueOf(method.invoke(riding, i)));
              break;
            } catch (NoSuchMethodException ignored) {
            }
          }
        }
      }
      Object world = field(mc, "world", "field_71441_e");
      if (player != null && world != null) {
        int entityId = ((Number) nativeCall(player, "getEntityId", "func_145782_y")).intValue();
        for (String name : new String[] {"getEntityByID", "func_73045_a"})
          try {
            Object mapped = world.getClass().getMethod(name, int.class).invoke(world, entityId);
            p.setProperty("clientPlayerMapped", String.valueOf(mapped == player));
            break;
          } catch (NoSuchMethodException ignored) {
          }
      }
      if (world != null) observeWorld(p, "client", world, loader);
      try {
        Object server = nativeCall(mc, "getIntegratedServer", "func_71401_C");
        if (server != null) {
          Object list = nativeCall(server, "getPlayerList", "func_184103_al");
          for (Object serverPlayer :
              (java.util.List<?>) nativeCall(list, "getPlayers", "func_181057_v")) {
            observeControls(p, "server", serverPlayer);
            p.setProperty("server.spectator",String.valueOf(nativeCall(serverPlayer,"isSpectator","func_175149_v")));
            p.setProperty(
                "serverSleeping",
                String.valueOf(nativeCall(serverPlayer, "isPlayerSleeping", "func_70608_bn")));
          }
          Method getWorld = null;
          for (Method m : server.getClass().getMethods())
            if ((m.getName().equals("worldServerForDimension")
                    || m.getName().equals("func_71218_a"))
                && m.getParameterTypes().length == 1) getWorld = m;
          if (getWorld != null) observeWorld(p, "server", getWorld.invoke(server, 0), loader);
        }
        Object renderer = field(mc, "entityRenderer", "field_71460_t");
        p.setProperty(
            "mapRenderer",
            nativeCall(renderer, "getMapItemRenderer", "func_147701_i").getClass().getSimpleName());
      } catch (Exception ignored) {
      }
      if (player != null)
        for (String[] names :
            new String[][] {
              {"posX", "field_70165_t"},
              {"posY", "field_70163_u"},
              {"posZ", "field_70161_v"},
              {"rotationYaw", "field_70177_z"},
              {"rotationPitch", "field_70125_A"}
            }) p.setProperty(names[0], String.valueOf(field(player, names)));
      Class<?> menus =
          Class.forName("dev.legacyconsole.client.input.ControllerMenus", false, loader);
      for (String n : new String[] {"pointerX", "pointerY"}) {
        Field f = menus.getDeclaredField(n);
        f.setAccessible(true);
        p.setProperty(n, String.valueOf(f.get(null)));
      }
      if (screen != null) {
        if (screen.getClass().getSimpleName().equals("ConsoleOptifineScreen")) {
          Object delegate = field(screen, "delegate");
          p.setProperty("optifine.screen", delegate.getClass().getSimpleName());
          for (String n :
              new String[] {
                "first", "selected", "visibleRows", "panelX", "panelY", "panelW", "panelH"
              }) p.setProperty("settings." + n, String.valueOf(field(screen, n)));
          java.util.List<?> entries = (java.util.List<?>) field(screen, "entries");
          p.setProperty("settings.count", String.valueOf(entries.size()));
          for (int i = 0; i < entries.size(); i++) {
            Object entry = entries.get(i);
            Method label = entry.getClass().getDeclaredMethod("label");
            label.setAccessible(true);
            p.setProperty("optifine.entry." + i, String.valueOf(label.invoke(entry)));
            Method enabled = entry.getClass().getDeclaredMethod("enabled");
            enabled.setAccessible(true);
            p.setProperty("optifine.enabled." + i, String.valueOf(enabled.invoke(entry)));
            Object button = field(entry, "button");
            if (button != null)
              p.setProperty(
                  "optifine.nativeId." + i, String.valueOf(field(button, "id", "field_146127_k")));
          }
        }
        if (screen.getClass().getSimpleName().equals("ConsoleSettingsScreen")) {
          for (String n : new String[] {"section", "first", "selected", "visibleRows"})
            p.setProperty("settings." + n, String.valueOf(field(screen, n)));
          p.setProperty(
              "settings.count",
              String.valueOf(((java.util.List<?>) field(screen, "entries")).size()));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleSignScreen")) {
          String[] lines = (String[]) field(screen, "lines");
          for (int i = 0; i < 4; i++) p.setProperty("signDraft." + i, lines[i]);
          p.setProperty("signSelected", String.valueOf(field(screen, "selected")));
        }
        String guiName=screen.getClass().getSimpleName();
        if(guiName.equals("ConsoleCreateWorld")) {
          p.setProperty("create.mode",String.valueOf(field(screen,"gameMode","field_146342_r")));
          p.setProperty("create.hardcore",String.valueOf(field(screen,"hardCoreMode","field_146337_w")));
        }
        if(guiName.equals("ConsoleWorldSettings"))p.setProperty("worldOptions.section",String.valueOf(field(screen,"section")));
        if(guiName.equals("ConsoleLoadWorld")) {
          Object info=field(screen,"info");
          p.setProperty("load.difficulty",String.valueOf(nativeCall(info,"getDifficulty","func_176130_y")));
          p.setProperty("load.hardcore",String.valueOf(nativeCall(info,"isHardcoreModeEnabled","func_76093_s")));
        }
        if(guiName.equals("ConsoleFlatWorld")) {
          p.setProperty("flat.preset",String.valueOf(nativeCall(screen,"preset")));
          for(String name:new String[]{"tab","selected","first","moving"}) {
            Object value=field(screen,name);p.setProperty("flat."+name,value instanceof int[]?java.util.Arrays.toString((int[])value):String.valueOf(value));
          }
        }
        if(guiName.equals("ConsoleFlatLayerSelector")) {
          for(String name:new String[]{"selected","heightValue","page","pageSize","maxHeight"})p.setProperty("layer."+name,String.valueOf(field(screen,name)));
          java.util.List<?> entries=(java.util.List<?>)field(screen,"entries");
          for(int i=0;i<entries.size();i++)p.setProperty("layer.entry."+i,String.valueOf(field(entries.get(i),"block"))+","+field(entries.get(i),"metadata"));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleKeyboard"))
          p.setProperty("keyboardValue", String.valueOf(field(screen, "value")));
        Class<?> focus = Class.forName("dev.legacyconsole.client.ui.MenuFocus", false, loader);
        for (Method m : focus.getDeclaredMethods())
          if (m.getName().equals("id"))
            p.setProperty("focus", String.valueOf(m.invoke(null, screen)));
        Object buttons = field(screen, "buttonList", "field_146292_n");
        for (Object button : (java.util.List<?>) buttons) {
          String id = String.valueOf(field(button, "id", "field_146127_k"));
          p.setProperty(
              "buttonEnabled." + id, String.valueOf(field(button, "enabled", "field_146124_l")));
          try {
            p.setProperty("buttonWarning." + id, String.valueOf(field(button, "warning")));
          } catch (NoSuchFieldException ignored) {
          }
          p.setProperty(
              "button." + id,
              field(button, "xPosition", "field_146128_h")
                  + ","
                  + field(button, "yPosition", "field_146129_i")
                  + ","
                  + field(button, "width", "field_146120_f")
                  + ","
                  + field(button, "height", "field_146121_g")
                  + ","
                  + field(button, "displayString", "field_146126_j"));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleCreativeScreen")) {
          p.setProperty("creativeTab", String.valueOf(field(screen, "tab")));
          p.setProperty("creativePage", String.valueOf(field(screen, "page")));
          p.setProperty(
              "creativeItems",
              String.valueOf(((java.util.List<?>) field(screen, "displayItems")).size()));
          int tabIndex = 0;
          Object mesher =
              nativeCall(
                  nativeCall(mc, "getRenderItem", "func_175599_af"),
                  "getItemModelMesher",
                  "func_175037_a");
          Object manager = nativeCall(mesher, "getModelManager", "func_178083_a");
          Object missing = nativeCall(manager, "getMissingModel", "func_174951_a");
          Method modelMethod = null;
          for (Method method : mesher.getClass().getMethods())
            if ((method.getName().equals("getItemModel")
                    || method.getName().equals("func_178089_a"))
                && method.getParameterTypes().length == 1) modelMethod = method;
          int checkedModels = 0, missingModels = 0;
          for (Object tab : (java.util.List<?>) field(screen, "tabs")) {
            StringBuilder items = new StringBuilder();
            for (Object item : (java.util.List<?>) field(tab, "items")) {
              items.append(nativeCall(item, "serializeNBT")).append('\n');
              checkedModels++;
              if (modelMethod.invoke(mesher, item) == missing) missingModels++;
            }
            p.setProperty("catalog." + tabIndex++, items.toString());
          }
          p.setProperty("catalog.checkedModels", String.valueOf(checkedModels));
          p.setProperty("catalog.missingModels", String.valueOf(missingModels));
        }
        if (screen.getClass().getSimpleName().equals("ConsolePlayScreen")) {
          Object navigation=field(screen,"navigation");
          p.setProperty("play.column",String.valueOf(field(navigation,"column")));
          for(String n:new String[]{"count","first","selected"})
            p.setProperty("play."+n,java.util.Arrays.toString((int[])field(navigation,n)));
          Object layout=field(screen,"layout");
          p.setProperty("play.rows",String.valueOf(field(layout,"rows")));
          p.setProperty("play.background",java.util.Arrays.toString((float[])field(layout,"background")));
          for(String n:new String[]{"panels","lists","titles"}) {
            float[][] rectangles=(float[][])field(layout,n);
            for(int col=0;col<2;col++)p.setProperty("play."+n+"."+col,java.util.Arrays.toString(rectangles[col]));
          }
          Class<?> theme = Class.forName("dev.legacyconsole.client.ui.ConsoleTheme", false, loader);
          Method bounds =
              theme.getMethod(
                  "buttonBounds",
                  Class.forName("net.minecraft.client.gui.GuiButton", false, loader));
          for (Object button : (java.util.List<?>) buttons) {
            int[] r = (int[]) bounds.invoke(null, button);
            p.setProperty(
                "buttonBounds." + field(button, "id", "field_146127_k"),
                r[0] + "," + r[1] + "," + r[2] + "," + r[3]);
          }
        }
        if (screen.getClass().getSimpleName().equals("ConsoleStorageScreen")
            && Boolean.TRUE.equals(field(screen, "furnace"))) {
          Object storage = field(screen, "storage");
          for (Method method : storage.getClass().getMethods())
            if ((method.getName().equals("getField") || method.getName().equals("func_174887_a_"))
                && Arrays.equals(method.getParameterTypes(), new Class<?>[] {int.class}))
              for (int i = 0; i < 4; i++)
                p.setProperty("furnaceField." + i, String.valueOf(method.invoke(storage, i)));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleSettingsScreen")) {
          for (String n :
              new String[] {
                "first", "selected", "visibleRows", "panelX", "panelY", "panelW", "panelH"
              }) p.setProperty("settings." + n, String.valueOf(field(screen, n)));
          p.setProperty(
              "settings.count",
              String.valueOf(((java.util.List<?>) field(screen, "entries")).size()));
        }
        if (screen.getClass().getSuperclass().getSimpleName().equals("ConsoleVerticalList")) {
          for (String n :
              new String[] {
                "first", "selected", "visibleRows", "panelX", "panelY", "panelW", "panelH"
              }) p.setProperty("settings." + n, String.valueOf(field(screen, n)));
          Method count = screen.getClass().getDeclaredMethod("itemCount");
          count.setAccessible(true);
          p.setProperty("settings.count", String.valueOf(count.invoke(screen)));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleServerEditor")) {
          p.setProperty("serverName", String.valueOf(field(screen, "savedName")));
          p.setProperty("serverAddress", String.valueOf(field(screen, "savedAddress")));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleSpecialCrafting")) {
          p.setProperty("craftingType", String.valueOf(field(screen, "type")));
          p.setProperty("craftingMode", String.valueOf(field(screen, "mode")));
          p.setProperty("craftingSelected", String.valueOf(field(screen, "selected")));
          p.setProperty("bannerPatterns", String.valueOf(field(screen, "bannerPatterns")));
          int selectorIndex = 0;
          for (Object selector : (java.util.List<?>) field(screen, "selectors")) {
            p.setProperty(
                "selector." + selectorIndex,
                String.valueOf(nativeCall(field(selector, "current"), "serializeNBT")));
            p.setProperty(
                "added." + selectorIndex++,
                String.valueOf(((java.util.List<?>) field(selector, "added")).size()));
          }
          StringBuilder grid = new StringBuilder();
          for (Object item : (java.util.List<?>) field(screen, "grid"))
            grid.append(nativeCall(item, "serializeNBT")).append('\n');
          p.setProperty("craftingGrid", grid.toString());
          Object recipe = field(screen, "recipe");
          if (recipe != null)
            p.setProperty(
                "craftingOutput",
                String.valueOf(nativeCall(field(recipe, "output"), "serializeNBT")));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleCraftingScreen")) {
          Method index = screen.getClass().getDeclaredMethod("tabIndex");
          Method tabs = screen.getClass().getDeclaredMethod("tabs");
          index.setAccessible(true);
          tabs.setAccessible(true);
          p.setProperty("craftingTabIndex", String.valueOf(index.invoke(screen)));
          p.setProperty("craftingTabCount", String.valueOf(((int[]) tabs.invoke(screen)).length));
          p.setProperty(
              "craftingTable", String.valueOf(field(field(screen, "container"), "table")));
          StringBuilder outputs = new StringBuilder();
          for (Object group : (java.util.List<?>) field(screen, "groups")) {
            Object recipe = ((java.util.List<?>) field(group, "recipes")).get(0);
            outputs
                .append(field(group, "id"))
                .append(':')
                .append(nativeCall(field(recipe, "output"), "serializeNBT"))
                .append('\n');
          }
          p.setProperty("craftingDefaults", outputs.toString());
        }
        if (screen.getClass().getSimpleName().equals("ConsoleUtilityScreen")) {
          p.setProperty("utilityKind", String.valueOf(field(screen, "kind")));
          if ("1".equals(p.getProperty("utilityKind"))) {
            Object container = field(screen, "inventorySlots", "field_147002_h");
            p.setProperty(
                "enchantLevels",
                Arrays.toString((int[]) field(container, "enchantLevels", "field_75167_g")));
            p.setProperty(
                "enchantClues",
                Arrays.toString((int[]) field(container, "enchantClue", "field_185001_h")));
            Object book = field(screen, "enchanting");
            p.setProperty("bookOpen", String.valueOf(field(book, "open", "field_147080_z")));
            p.setProperty("bookFlip", String.valueOf(field(book, "flip", "field_147071_v")));
            p.setProperty(
                "enchantNames", Arrays.toString((String[]) field(screen, "enchantNames")));
          }
        }
        if (screen.getClass().getSimpleName().equals("ConsoleBrewingScreen")) {
          Object data = field(screen, "stand");
          for (int index = 0; index < 2; index++)
            for (String name : new String[] {"getField", "func_174887_a_"})
              try {
                Method getField = data.getClass().getMethod(name, int.class);
                p.setProperty("brewing." + index, String.valueOf(getField.invoke(data, index)));
                break;
              } catch (NoSuchMethodException ignored) {
              }
          p.setProperty("brewingRenderer", "Legacy4J");
        }
        if (screen.getClass().getSimpleName().equals("ConsoleJoinGame")) {
          Object server = field(screen, "server");
          p.setProperty("serverMotd", String.valueOf(field(server, "serverMOTD", "field_78843_d")));
          p.setProperty(
              "serverPing", String.valueOf(field(server, "pingToServer", "field_78844_e")));
          p.setProperty(
              "serverPopulation", String.valueOf(field(server, "populationInfo", "field_78846_c")));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleMerchantScreen")) {
          p.setProperty("tradingDescription", String.valueOf(field(screen, "description")));
          p.setProperty("tradingSelected", String.valueOf(field(screen, "selected")));
          Object hover = field(screen, "hoveredSlot", "field_147006_u");
          p.setProperty(
              "tradingHoveredSlot",
              hover == null ? "none" : String.valueOf(field(hover, "slotNumber", "field_75222_d")));
        }
        try {
          p.setProperty("guiLeft", String.valueOf(field(screen, "guiLeft", "field_147003_i")));
          p.setProperty("guiTop", String.valueOf(field(screen, "guiTop", "field_147009_r")));
          p.setProperty("xSize", String.valueOf(field(screen, "xSize", "field_146999_f")));
          p.setProperty("ySize", String.valueOf(field(screen, "ySize", "field_147000_g")));
          Object container = field(screen, "inventorySlots", "field_147002_h");
          Class<?> console =
              Class.forName("dev.legacyconsole.client.ui.ConsoleContainerScreen", false, loader);
          Method itemBounds =
              console.getDeclaredMethod(
                  "itemDisplayBounds",
                  Class.forName("net.minecraft.inventory.Slot", false, loader));
          itemBounds.setAccessible(true);
          java.util.List<?> slots =
              (java.util.List<?>) field(container, "inventorySlots", "field_75151_b");
          Method slotBounds = null;
          Method exactBounds = null;
          try {
            slotBounds =
                screen
                    .getClass()
                    .getMethod(
                        "controllerSlotBounds",
                        Class.forName("net.minecraft.inventory.Slot", false, loader));
            exactBounds =
                screen
                    .getClass()
                    .getMethod(
                        "controllerSlotBoundsExact",
                        Class.forName("net.minecraft.inventory.Slot", false, loader));
          } catch (NoSuchMethodException ignored) {
          }
          p.setProperty("slotCount", String.valueOf(slots.size()));
          for (int i = 0; i < slots.size(); i++) {
            Object slot = slots.get(i);
            if (console.isInstance(screen)) {
              float[] face = (float[]) itemBounds.invoke(screen, slot);
              if (face != null)
                p.setProperty(
                    "itemBounds." + i, face[0] + "," + face[1] + "," + face[2] + "," + face[3]);
            }
            if (i < 5
                && (screen.getClass().getSimpleName().equals("ConsoleUtilityScreen")
                    || screen.getClass().getSimpleName().equals("ConsoleBrewingScreen")))
              p.setProperty(
                  "slotNbt." + i,
                  String.valueOf(
                      nativeCall(nativeCall(slot, "getStack", "func_75211_c"), "serializeNBT")));
            if (slotBounds != null) {
              int[] r = (int[]) slotBounds.invoke(screen, slot);
              p.setProperty("slotBounds." + i, r[0] + "," + r[1] + "," + r[2] + "," + r[3]);
            }
            if (exactBounds != null) {
              float[] r = (float[]) exactBounds.invoke(screen, slot);
              p.setProperty("exactBounds." + i, r[0] + "," + r[1] + "," + r[2] + "," + r[3]);
            }
            p.setProperty(
                "slot." + i,
                field(slot, "xPos", "field_75223_e")
                    + ","
                    + field(slot, "yPos", "field_75221_f")
                    + ","
                    + nativeCall(slot, "getStack", "func_75211_c"));
          }
          Class<?> mouse = Class.forName("org.lwjgl.input.Mouse", false, loader);
          p.setProperty("mouseX", String.valueOf(mouse.getMethod("getX").invoke(null)));
          p.setProperty("mouseY", String.valueOf(mouse.getMethod("getY").invoke(null)));
        } catch (NoSuchFieldException ignored) {
        }
        if (screen.getClass().getSimpleName().equals("ConsoleChatScreen")) {
          Object text = field(screen, "inputField", "field_146415_a");
          p.setProperty("chatInput", String.valueOf(nativeCall(text, "getText", "func_146179_b")));
        }
        if (screen.getClass().getSimpleName().equals("ConsoleCustomizedWorld"))
          p.setProperty(
              "worldJson", String.valueOf(nativeCall(screen, "saveValues", "func_175323_a")));
        if (screen.getClass().getSimpleName().equals("ConsoleCreateWorld"))
          p.setProperty(
              "worldJson",
              String.valueOf(field(screen, "chunkProviderSettingsJson", "field_146334_a")));
      }
      Object settings = field(mc, "gameSettings", "field_71474_y");
      p.setProperty("resourcePacks", String.valueOf(field(settings, "resourcePacks", "field_151453_l")));
      Object useKey = field(settings, "keyBindUseItem", "field_74313_G");
      p.setProperty("useKeyDown", String.valueOf(nativeCall(useKey, "isKeyDown", "func_151470_d")));
      p.setProperty("crouchShield", String.valueOf(config.getField("crouchShield").get(null)));
      p.setProperty("view", String.valueOf(field(settings, "thirdPersonView", "field_74320_O")));
      if (player != null) {
        Object inv = field(player, "inventory", "field_71071_by");
        java.util.List<?> stacks = (java.util.List<?>) field(inv, "mainInventory", "field_70462_a");
        StringBuilder nbt = new StringBuilder();
        for (Object stack : stacks) nbt.append(nativeCall(stack, "serializeNBT")).append('\n');
        p.setProperty("inventoryNbt", nbt.toString());
        p.setProperty("inventory", String.valueOf(field(inv, "mainInventory", "field_70462_a")));
        p.setProperty("offhand", String.valueOf(field(inv, "offHandInventory", "field_184439_c")));
        p.setProperty(
            "sprinting", String.valueOf(nativeCall(player, "isSprinting", "func_70051_ag")));
        p.setProperty(
            "sneaking", String.valueOf(nativeCall(player, "isSneaking", "func_70093_af")));
        Object abilities = field(player, "capabilities", "field_71075_bZ");
        p.setProperty("flying", String.valueOf(field(abilities, "isFlying", "field_75100_b")));
        p.setProperty(
            "creativeMode", String.valueOf(field(abilities, "isCreativeMode", "field_75098_d")));
        p.setProperty("carried", String.valueOf(nativeCall(inv, "getItemStack", "func_70445_o")));
        p.setProperty("spectator",String.valueOf(nativeCall(player,"isSpectator","func_175149_v")));
      }
      p.setProperty("displayWidth", String.valueOf(field(mc, "displayWidth", "field_71443_c")));
      p.setProperty("displayHeight", String.valueOf(field(mc, "displayHeight", "field_71440_d")));
      Object input =
          Class.forName("dev.legacyconsole.client.input.ControllerInput", false, loader)
              .getField("INSTANCE")
              .get(null);
      Object state = input.getClass().getField("state").get(input);
      p.setProperty("useBlocked", String.valueOf(field(input, "useBlocked")));
      Class<?> gamma=Class.forName("dev.legacyconsole.client.ConsoleDisplayGamma",false,loader);
      p.setProperty("displayGamma.percent",String.valueOf(gamma.getMethod("percent").invoke(null)));
      p.setProperty("displayGamma.program",String.valueOf(staticField(gamma,"program")));
      p.setProperty("displayGamma.delegated",String.valueOf(staticField(gamma,"pack")!=null && staticField(gamma,"pack")==staticField(gamma,"delegatedPack")));
      p.setProperty("menuBufferFrames", String.valueOf(field(field(input,"menuBuffer"),"remaining")));
      p.setProperty("menuInputBlocked", String.valueOf(field(input, "menuInputBlocked")));
      p.setProperty(
          "menuBufferTicks", String.valueOf(field(field(input, "menuBuffer"), "remaining")));
      p.setProperty(
          "useBufferTicks", String.valueOf(field(field(input, "useBuffer"), "remaining")));
      for (String n : new String[] {"lx", "ly", "rx", "ry"})
        p.setProperty(n, String.valueOf(state.getClass().getField(n).get(state)));
      if (screen != null && screen.getClass().getSimpleName().equals("ConsoleCraftingScreen")) {
        p.setProperty("craftingView", String.valueOf(field(screen, "view")));
        Object entry = null;
        Method em = screen.getClass().getDeclaredMethod("entry");
        em.setAccessible(true);
        entry = em.invoke(screen);
        if (entry != null) {
          Object output = field(entry, "output");
          p.setProperty("recipe", output.toString());
        }
      }
      Path destination =
          Paths.get(
              System.getProperty("testpad.snapshot", "/workspace/work/pad-snapshot.properties"));
      Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
      try (OutputStream out = Files.newOutputStream(temporary)) {
        p.store(out, "Controller integration fixture");
      }
      Files.move(
          temporary,
          destination,
          StandardCopyOption.REPLACE_EXISTING,
          StandardCopyOption.ATOMIC_MOVE);
    } catch (Exception ignored) {
    }
  }

  private static void observeAudio(Properties p, Object mc, ClassLoader loader) {
    try {
      Object codec =
          Class.forName("paulscode.sound.SoundSystemConfig", false, loader)
              .getMethod("getCodec", String.class)
              .invoke(null, "test.ogg");
      p.setProperty("audio.codec", codec.getClass().getSimpleName());
      Object handler = nativeCall(mc, "getSoundHandler", "func_147118_V");
      Object manager = field(handler, "sndManager", "field_147694_f");
      Object system = field(manager, "sndSystem", "field_148620_e");
      Object library = field(system, "soundLibrary");
      try {
        Class<?> mod = Class.forName("dev.legacyconsole.LegacyConsole", false, loader);
        Object audio = field(mod.getField("proxy").get(null), "audio");
        Object music = field(audio, "music");
        Map<?, ?> playing = (Map<?, ?>) field(manager, "playingSounds", "field_148629_h");
        java.util.List<?> paused =
            (java.util.List<?>) field(manager, "pausedChannels", "field_189000_p");
        p.setProperty("audio.pausedChannels", String.valueOf(paused.size()));
        for (Map.Entry<?, ?> entry : new ArrayList<>(playing.entrySet())) {
          if (entry.getValue() != music && entry.getValue() != worldLoop) continue;
          String prefix = entry.getValue() == music ? "music." : "worldLoop.";
          String name = String.valueOf(entry.getKey());
          p.setProperty(prefix + "source", name);
          p.setProperty(prefix + "inPausedChannels", String.valueOf(paused.contains(name)));
          Map<?, ?> sources = (Map<?, ?>) field(library, "sourceMap");
          Object source = sources.get(name);
          if (source == null) continue;
          p.setProperty(
              prefix + "sourcePaused",
              String.valueOf(source.getClass().getMethod("paused").invoke(source)));
          p.setProperty(
              prefix + "milliseconds",
              String.valueOf(source.getClass().getMethod("millisecondsPlayed").invoke(source)));
          Object channel = field(source, "channel");
          if (channel == null) continue;
          java.nio.IntBuffer alSource = (java.nio.IntBuffer) field(channel, "ALSource");
          p.setProperty(
              prefix + "nativeGain",
              String.valueOf(
                  Class.forName("org.lwjgl.openal.AL10", false, loader)
                      .getMethod("alGetSourcef", int.class, int.class)
                      .invoke(null, alSource.get(0), 0x100A)));
          p.setProperty(prefix + "nativeSource", String.valueOf(alSource.get(0)));
          p.setProperty(
              prefix + "nativeState",
              String.valueOf(
                  Class.forName("org.lwjgl.openal.AL10", false, loader)
                      .getMethod("alGetSourcei", int.class, int.class)
                      .invoke(null, alSource.get(0), 0x1010)));
        }
      } catch (Exception error) {
        p.setProperty("music.observationError", error.getClass().getSimpleName());
      }
      Map<?, ?> buffers = (Map<?, ?>) field(library, "bufferMap");
      Map<?, ?> nativeBuffers = (Map<?, ?>) field(library, "ALBufferMap");
      Method channels =
          Class.forName("org.lwjgl.openal.AL10", false, loader)
              .getMethod("alGetBufferi", int.class, int.class);
      for (Map.Entry<?, ?> entry : new ArrayList<>(buffers.entrySet())) {
        String name = String.valueOf(entry.getKey());
        if (!name.startsWith("legacyconsole:sounds/ui/")) continue;
        javax.sound.sampled.AudioFormat format =
            (javax.sound.sampled.AudioFormat) field(entry.getValue(), "audioFormat");
        byte[] bytes = (byte[]) field(entry.getValue(), "audioData");
        boolean balanced = format.getChannels() == 2 && bytes != null && bytes.length % 4 == 0;
        if (balanced)
          for (int i = 0; i < bytes.length; i += 4)
            if (bytes[i] != bytes[i + 2] || bytes[i + 1] != bytes[i + 3]) {
              balanced = false;
              break;
            }
        java.nio.IntBuffer al = (java.nio.IntBuffer) nativeBuffers.get(name);
        Object nativeChannels = al == null ? "pending" : channels.invoke(null, al.get(0), 0x2003);
        p.setProperty(
            "audio.buffer." + name, format.getChannels() + "," + nativeChannels + "," + balanced);
        if (name.endsWith("/focus.ogg") && bytes != null) {
          byte[] hash = java.security.MessageDigest.getInstance("SHA-256").digest(bytes);
          StringBuilder hex = new StringBuilder();
          for (byte value : hash) hex.append(String.format("%02x", value & 255));
          p.setProperty("audio.focus.pcmSha256", hex.toString());
          p.setProperty("audio.focus.frames", String.valueOf(bytes.length / format.getFrameSize()));
          p.setProperty(
              "audio.focus.lastLeft",
              String.valueOf(
                  (short) ((bytes[bytes.length - 4] & 255) | bytes[bytes.length - 3] << 8)));
          p.setProperty(
              "audio.focus.lastRight",
              String.valueOf(
                  (short) ((bytes[bytes.length - 2] & 255) | bytes[bytes.length - 1] << 8)));
          if (al != null) {
            p.setProperty(
                "audio.focus.nativeBytes",
                String.valueOf(channels.invoke(null, al.get(0), 0x2004)));
            p.setProperty(
                "audio.focus.nativeRate", String.valueOf(channels.invoke(null, al.get(0), 0x2001)));
          }
        }
      }
    } catch (Exception error) {
      p.setProperty("audio.observation", error.getClass().getSimpleName());
    }
  }
}

package dev.legacyconsole.bootstrap;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Narrow hooks: display creation, splash canvas, and analog boat input. */
public final class ConsoleTransformer implements IClassTransformer, Opcodes {
  private static final String STARTUP = "dev/legacyconsole/client/loading/ConsoleStartup";
  private static final String SPLASH = "net/minecraftforge/fml/client/SplashProgress";

  @Override
  public byte[] transform(String name, String transformedName, byte[] bytes) {
    if (bytes == null) return null;
    if (transformedName.equals("net.minecraft.world.gen.structure.WoodlandMansionPieces$Grid")
        || transformedName.equals("net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentBuilding"))
      return transformRoomOrder(bytes, transformedName.endsWith("$Grid"));
    if (transformedName.equals("net.minecraft.world.gen.structure.StructureVillagePieces")
        || transformedName.equals("net.minecraft.world.gen.structure.WoodlandMansion$Start"))
      return transformStructurePieces(transformedName, bytes);
    boolean quadColor = transformedName.equals("net.minecraftforge.client.ForgeHooksClient");
    boolean renderItem = transformedName.equals("net.minecraft.client.renderer.RenderItem");
    boolean guiColor = transformedName.equals("net.minecraft.client.renderer.GlStateManager");
    boolean minecraft = transformedName.equals("net.minecraft.client.Minecraft");
    boolean soundManager = transformedName.equals("net.minecraft.client.audio.SoundManager");
    boolean soundHandler = transformedName.equals("net.minecraft.client.audio.SoundHandler");
    boolean playerList = transformedName.equals("net.minecraft.server.management.PlayerList");
    boolean loadingRenderer = transformedName.equals("net.minecraft.client.LoadingScreenRenderer");
    boolean clientNetwork =
        transformedName.equals("net.minecraft.client.network.NetHandlerPlayClient");
    boolean worldServer = transformedName.equals("net.minecraft.world.WorldServer");
    boolean itemMap = transformedName.equals("net.minecraft.item.ItemMap");
    boolean emptyMap = transformedName.equals("net.minecraft.item.ItemEmptyMap");
    boolean worldRender = transformedName.equals("net.minecraft.client.renderer.RenderGlobal");
    boolean mapData = transformedName.equals("net.minecraft.world.storage.MapData");
    boolean mapInstance =
        transformedName.equals("net.minecraft.client.gui.MapItemRenderer$Instance");
    boolean labelRender = transformedName.equals("net.minecraft.client.renderer.entity.Render");
    boolean player = transformedName.equals("net.minecraft.entity.player.EntityPlayer");
    boolean boat = transformedName.equals("net.minecraft.entity.item.EntityBoat");
    boolean scale = transformedName.equals("net.minecraft.client.gui.ScaledResolution");
    boolean shaderMacros = transformedName.equals("net.optifine.shaders.config.ShaderMacros");
    boolean splash = transformedName.equals(SPLASH.replace('/', '.'));
    boolean canvas = transformedName.startsWith(SPLASH.replace('/', '.') + "$");
    boolean progress =
        transformedName.equals("net.minecraftforge.fml.common.ProgressManager")
            || transformedName.equals("net.minecraftforge.fml.common.ProgressManager$ProgressBar");
    if (!quadColor
        && !renderItem
        && !guiColor
        && !minecraft
        && !soundManager
        && !soundHandler
        && !playerList
        && !loadingRenderer
        && !clientNetwork
        && !worldServer
        && !itemMap
        && !emptyMap
        && !worldRender
        && !mapData
        && !mapInstance
        && !labelRender
        && !player
        && !boat
        && !scale
        && !shaderMacros
        && !splash
        && !canvas
        && !progress) return bytes;
    ClassNode node = new ClassNode();
    new ClassReader(bytes).accept(node, 0);
    boolean changed = false, frames = false;
    for (MethodNode method : node.methods) {
      if (loadingRenderer && matches(method, "setLoadingProgress", "func_73718_a")) {
        method.instructions.insert(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/client/loading/ConsoleLoading",
                "beginFrame",
                "()V",
                false));
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == RETURN)
            method.instructions.insertBefore(
                insn,
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/client/loading/ConsoleLoading",
                    "endFrame",
                    "()V",
                    false));
        changed = true;
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof LdcInsnNode && Long.valueOf(100L).equals(((LdcInsnNode) insn).cst)) {
            method.instructions.set(
                insn,
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/client/loading/ConsoleLoading",
                    "frameInterval",
                    "()J",
                    false));
            changed = true;
          }
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode invoke = (MethodInsnNode) insn;
            if (invoke.owner.equals("net/minecraft/client/Minecraft")
                && (invoke.name.equals("updateDisplay") || invoke.name.equals("func_175601_h"))
                && invoke.desc.equals("()V")) {
              // The native loader swaps outside RenderTick.END. Correct its final window image
              // after the loading framebuffer blit, before that swap, exactly once.
              method.instructions.insertBefore(
                  invoke,
                  new MethodInsnNode(
                      INVOKESTATIC,
                      "dev/legacyconsole/client/loading/ConsoleLoading",
                      "presentFrame",
                      "()V",
                      false));
              changed = true;
            } else if (invoke.owner.equals("net/minecraftforge/fml/client/FMLClientHandler")
                && invoke.name.equals("handleLoadingScreen")) {
              InsnList state = new InsnList();
              state.add(new VarInsnNode(ALOAD, 0));
              state.add(new VarInsnNode(ILOAD, 1));
              method.instructions.insertBefore(invoke, state);
              invoke.setOpcode(INVOKESTATIC);
              invoke.owner = "dev/legacyconsole/client/loading/ConsoleLoading";
              invoke.name = "loadingFrame";
              invoke.desc =
                  "(Lnet/minecraftforge/fml/client/FMLClientHandler;Lnet/minecraft/client/gui/ScaledResolution;Lnet/minecraft/client/LoadingScreenRenderer;I)Z";
              changed = true;
            } else if (invoke.owner.equals("net/optifine/reflect/Reflector")
                && invoke.name.equals("callBoolean")
                && invoke.desc.equals(
                    "(Ljava/lang/Object;Lnet/optifine/reflect/ReflectorMethod;[Ljava/lang/Object;)Z")
                && loadingHandlerOperand(invoke)) {
              InsnList state = new InsnList();
              state.add(new VarInsnNode(ALOAD, 0));
              state.add(new VarInsnNode(ILOAD, 1));
              state.add(
                  new MethodInsnNode(
                      INVOKESTATIC,
                      "dev/legacyconsole/client/loading/ConsoleLoading",
                      "optifineFrame",
                      "(ZLnet/minecraft/client/LoadingScreenRenderer;I)Z",
                      false));
              method.instructions.insert(invoke, state);
              changed = true;
            }
          }
      }
      if (clientNetwork && matches(method, "handleSetPassengers", "func_184328_a")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode call = (MethodInsnNode) insn;
            if (call.owner.equals("net/minecraft/client/gui/GuiIngame")
                && (call.name.equals("setOverlayMessage") || call.name.equals("func_110326_a"))
                && call.desc.equals("(Ljava/lang/String;Z)V")) {
              call.setOpcode(INVOKESTATIC);
              call.owner = "dev/legacyconsole/client/ConsoleMountHints";
              call.name = "overlay";
              call.desc = "(Lnet/minecraft/client/gui/GuiIngame;Ljava/lang/String;Z)V";
              changed = true;
            }
          }
      }
      if (worldServer && matches(method, "updateAllPlayersSleepingFlag", "func_72854_c")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == RETURN) {
            InsnList announcement = new InsnList();
            announcement.add(new VarInsnNode(ALOAD, 0));
            announcement.add(
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/world/LceSleepAnnouncements",
                    "update",
                    "(Lnet/minecraft/world/WorldServer;)V",
                    false));
            method.instructions.insertBefore(insn, announcement);
            changed = true;
          }
      }
      if (minecraft
          && (matches(method, "launchIntegratedServer", "func_71371_a")
              || matches(method, "loadWorld", "func_71353_a"))) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode call = (MethodInsnNode) insn;
            if (call.owner.equals("java/lang/Thread")
                && call.name.equals("sleep")
                && call.desc.equals("(J)V")) {
              call.owner = "dev/legacyconsole/client/loading/ConsoleLoading";
              call.name = "waitForServer";
              changed = true;
            }
          }
      }
      if (minecraft
          && matches(method, "loadWorld", "func_71353_a")
          && method.desc.equals(
              "(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V")) {
        InsnList marker = new InsnList();
        marker.add(new VarInsnNode(ALOAD, 1));
        marker.add(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/client/loading/ConsoleLoading",
                "worldChanging",
                "(Lnet/minecraft/client/multiplayer/WorldClient;)V",
                false));
        method.instructions.insert(marker);
        changed = true;
      }
      if (minecraft && matches(method, "refreshResources", "func_110436_a")) {
        method.instructions.insert(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/client/loading/ConsoleLoading",
                "beginRefresh",
                "()V",
                false));
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == RETURN)
            method.instructions.insertBefore(
                insn,
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/client/loading/ConsoleLoading",
                    "endRefresh",
                    "()V",
                    false));
        changed = true;
      }
      if (playerList && matches(method, "updateTimeAndWeatherForPlayer", "func_72354_b")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode call = (MethodInsnNode) insn;
            if (call.owner.equals("net/minecraft/world/WorldServer")
                && call.desc.equals("()Lnet/minecraft/world/border/WorldBorder;")) {
              InsnList hook = new InsnList();
              hook.add(new VarInsnNode(ALOAD, 2));
              hook.add(
                  new MethodInsnNode(
                      INVOKESTATIC,
                      "dev/legacyconsole/worldgen/LegacyWorldEvents",
                      "playerBorder",
                      "(Lnet/minecraft/world/border/WorldBorder;Lnet/minecraft/world/WorldServer;)Lnet/minecraft/world/border/WorldBorder;",
                      false));
              method.instructions.insert(call, hook);
              changed = true;
            }
          }
      }
      if (itemMap) {
        int worldLocal =
            matches(method, "setupNewMap", "func_190906_a")
                ? 0
                : matches(method, "getMapData", "func_77873_a")
                    ? 2
                    : matches(method, "scaleMap", "func_185063_a") ? 1 : -1;
        if (worldLocal >= 0)
          for (AbstractInsnNode insn : method.instructions.toArray())
            if (insn instanceof MethodInsnNode) {
              MethodInsnNode call = (MethodInsnNode) insn;
              if (call.owner.equals("net/minecraft/world/storage/MapData")
                  && call.desc.equals("(DDI)V")) {
                method.instructions.insertBefore(call, new VarInsnNode(ALOAD, worldLocal));
                call.setOpcode(INVOKESTATIC);
                call.owner = "dev/legacyconsole/crafting/LegacyMaps";
                call.name = "calculateCenter";
                call.desc =
                    "(Lnet/minecraft/world/storage/MapData;DDILnet/minecraft/world/World;)V";
                changed = true;
              }
            }
      }
      if (emptyMap && matches(method, "onItemRightClick", "func_77659_a")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode call = (MethodInsnNode) insn;
            if (call.owner.equals("net/minecraft/item/ItemMap")
                && call.desc.equals(
                    "(Lnet/minecraft/world/World;DDBZZ)Lnet/minecraft/item/ItemStack;")) {
              method.instructions.insertBefore(call, new VarInsnNode(ALOAD, 2));
              call.setOpcode(INVOKESTATIC);
              call.owner = "dev/legacyconsole/crafting/LegacyMaps";
              call.name = "open";
              call.desc =
                  "(Lnet/minecraft/world/World;DDBZZLnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;";
              changed = true;
            }
          }
      }
      if (itemMap && matches(method, "updateMapData", "func_77872_a")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode call = (MethodInsnNode) insn;
            if (call.owner.equals("net/minecraft/world/World")
                && (call.name.equals("getChunkFromBlockCoords")
                    || call.name.equals("func_175726_f"))) {
              call.setOpcode(INVOKESTATIC);
              call.owner = "dev/legacyconsole/crafting/LegacyMaps";
              call.name = "sample";
              call.desc =
                  "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/chunk/Chunk;";
              changed = true;
            }
          }
      }
      if (worldRender && matches(method, "renderWorldBorder", "func_180449_a")) {
        LabelNode original = new LabelNode();
        InsnList hook = new InsnList();
        hook.add(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/client/LegacyWorldPresentation",
                "finiteOverworld",
                "()Z",
                false));
        hook.add(new JumpInsnNode(IFEQ, original));
        hook.add(new InsnNode(RETURN));
        hook.add(original);
        hook.add(new FrameNode(F_SAME, 0, null, 0, null));
        method.instructions.insert(hook);
        changed = true;
      }
      if (mapData && matches(method, "getMapPacket", "func_176052_a")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == ARETURN) {
            InsnList sync = new InsnList();
            sync.add(new VarInsnNode(ALOAD, 0));
            sync.add(new VarInsnNode(ALOAD, 1));
            sync.add(new VarInsnNode(ALOAD, 3));
            sync.add(
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/world/MapPlayerColors",
                    "packet",
                    "(Lnet/minecraft/network/Packet;Lnet/minecraft/world/storage/MapData;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/network/Packet;",
                    false));
            method.instructions.insertBefore(insn, sync);
          }
        changed = true;
      }
      if (mapInstance && matches(method, "render", "func_148237_a") && method.desc.equals("(Z)V")) {
        boolean srg = method.name.startsWith("func_");
        method.instructions.clear();
        method.tryCatchBlocks.clear();
        if (method.localVariables != null) method.localVariables.clear();
        method.instructions.add(new VarInsnNode(ALOAD, 0));
        method.instructions.add(
            new FieldInsnNode(
                GETFIELD,
                node.name,
                srg ? "field_148242_b" : "mapData",
                "Lnet/minecraft/world/storage/MapData;"));
        method.instructions.add(new VarInsnNode(ALOAD, 0));
        method.instructions.add(
            new FieldInsnNode(
                GETFIELD,
                node.name,
                srg ? "field_148240_d" : "location",
                "Lnet/minecraft/util/ResourceLocation;"));
        method.instructions.add(new VarInsnNode(ILOAD, 1));
        method.instructions.add(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/client/Ps4MapDraw",
                "render",
                "(Lnet/minecraft/world/storage/MapData;Lnet/minecraft/util/ResourceLocation;Z)V",
                false));
        method.instructions.add(new InsnNode(RETURN));
        changed = true;
      }
      if (labelRender)
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode invoke = (MethodInsnNode) insn;
            if (invoke.owner.equals("net/minecraft/client/renderer/EntityRenderer")
                && (invoke.name.equals("drawNameplate") || invoke.name.equals("func_189692_a"))
                && invoke.desc.equals(
                    "(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;FFFIFFZZ)V")) {
              method.instructions.insertBefore(invoke, new VarInsnNode(ALOAD, 1));
              invoke.owner = "dev/legacyconsole/client/Ps4NameTagBorder";
              invoke.name = "drawNameplate";
              invoke.desc =
                  "(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;FFFIFFZZLnet/minecraft/entity/Entity;)V";
              changed = true;
            }
          }
      if (player
          && matches(method, "addExhaustion", "func_71020_j")
          && method.desc.equals("(F)V")) {
        InsnList gate = new InsnList();
        LabelNode vanilla = new LabelNode();
        gate.add(new VarInsnNode(ALOAD, 0));
        gate.add(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/world/HostOptions",
                "noExhaustion",
                "(Lnet/minecraft/entity/player/EntityPlayer;)Z",
                false));
        gate.add(new JumpInsnNode(IFEQ, vanilla));
        gate.add(new InsnNode(RETURN));
        gate.add(vanilla);
        method.instructions.insert(gate);
        changed = true;
        frames = true;
      }

      if (quadColor && method.name.equals("putQuadColor") && method.desc.endsWith(";I)V")) {
        InsnList tint = new InsnList();
        tint.add(new VarInsnNode(ILOAD, 2));
        tint.add(
            new MethodInsnNode(
                INVOKESTATIC, "dev/legacyconsole/client/Ps4GuiItemOpacity", "tint", "(I)I", false));
        tint.add(new VarInsnNode(ISTORE, 2));
        method.instructions.insert(tint);
        changed = true;
      }
      if (renderItem)
        for (AbstractInsnNode instruction : method.instructions.toArray())
          if (instruction instanceof MethodInsnNode) {
            MethodInsnNode call = (MethodInsnNode) instruction;
            if (call.owner.equals("net/minecraft/client/renderer/VertexBuffer")
                && (call.name.equals("putColor4") || call.name.equals("func_178968_d"))
                && call.desc.equals("(I)V")) {
              method.instructions.insertBefore(
                  call,
                  new MethodInsnNode(
                      INVOKESTATIC,
                      "dev/legacyconsole/client/Ps4GuiItemOpacity",
                      "tint",
                      "(I)I",
                      false));
              changed = true;
            }
          }
      if (guiColor
          && (matches(method, "color", "func_179131_c"))
          && method.desc.equals("(FFFF)V")) {
        InsnList alpha = new InsnList();
        alpha.add(new VarInsnNode(FLOAD, 3));
        alpha.add(
            new MethodInsnNode(
                INVOKESTATIC, "dev/legacyconsole/client/Ps4GuiItemOpacity", "value", "()F", false));
        alpha.add(new InsnNode(FMUL));
        alpha.add(new VarInsnNode(FSTORE, 3));
        method.instructions.insert(alpha);
        changed = true;
      }

      if (shaderMacros
          && method.name.equals("getFixedMacroLines")
          && method.desc.equals("()Ljava/lang/String;")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == ARETURN)
            method.instructions.insertBefore(
                insn,
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/client/ConsoleDisplayGamma",
                    "shaderHeader",
                    "(Ljava/lang/String;)Ljava/lang/String;",
                    false));
        changed = true;
      }
      if (soundHandler && matches(method, "onResourceManagerReload", "func_110549_a")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode invoke = (MethodInsnNode) insn;
          if (invoke.owner.equals("net/minecraft/client/audio/SoundManager")
              && (invoke.name.equals("reloadSoundSystem") || invoke.name.equals("func_148596_a"))
              && invoke.desc.equals("()V")) {
            invoke.setOpcode(INVOKESTATIC);
            invoke.owner = "dev/legacyconsole/client/ConsoleAudio";
            invoke.name = "reloadForStartup";
            invoke.desc = "(Lnet/minecraft/client/audio/SoundManager;)V";
            invoke.itf = false;
            changed = true;
          }
        }
      }
      if (soundManager && matches(method, "pauseAllSounds", "func_148610_e")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode invoke = (MethodInsnNode) insn;
          if (invoke.owner.equals("net/minecraft/client/audio/SoundManager")
              && (invoke.name.equals("isSoundPlaying") || invoke.name.equals("func_148597_a"))
              && invoke.desc.equals("(Lnet/minecraft/client/audio/ISound;)Z")) {
            invoke.setOpcode(INVOKESTATIC);
            invoke.owner = "dev/legacyconsole/client/ConsoleAudio";
            invoke.name = "pauseWithWorld";
            invoke.desc =
                "(Lnet/minecraft/client/audio/SoundManager;Lnet/minecraft/client/audio/ISound;)Z";
            invoke.itf = false;
            changed = true;
          }
        }
      }
      if (scale
          && method.name.equals("<init>")
          && method.desc.equals("(Lnet/minecraft/client/Minecraft;)V")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (insn.getOpcode() != RETURN) continue;
          InsnList resize = new InsnList();
          resize.add(new VarInsnNode(ALOAD, 0));
          resize.add(new VarInsnNode(ALOAD, 1));
          resize.add(
              new MethodInsnNode(
                  INVOKESTATIC,
                  "dev/legacyconsole/client/ui/ConsoleDisplayScale",
                  "apply",
                  "(Lnet/minecraft/client/gui/ScaledResolution;Lnet/minecraft/client/Minecraft;)V",
                  false));
          method.instructions.insertBefore(insn, resize);
        }
        changed = true;
      }
      if (minecraft && matches(method, "setInitialDisplayMode", "func_175605_an")) {
        boolean srg = method.name.startsWith("func_");
        InsnList force = new InsnList();
        force.add(new VarInsnNode(ALOAD, 0));
        force.add(new InsnNode(ICONST_1));
        force.add(
            new FieldInsnNode(PUTFIELD, node.name, srg ? "field_71431_Q" : "fullscreen", "Z"));
        force.add(new VarInsnNode(ALOAD, 0));
        force.add(
            new FieldInsnNode(
                GETFIELD,
                node.name,
                srg ? "field_71474_y" : "gameSettings",
                "Lnet/minecraft/client/settings/GameSettings;"));
        force.add(new InsnNode(ICONST_1));
        force.add(
            new FieldInsnNode(
                PUTFIELD,
                "net/minecraft/client/settings/GameSettings",
                srg ? "field_74353_u" : "fullScreen",
                "Z"));
        method.instructions.insert(force);
        changed = true;
      }
      if (minecraft && matches(method, "drawSplashScreen", "func_180510_a")) {
        method.instructions.clear();
        method.tryCatchBlocks.clear();
        if (method.localVariables != null) method.localVariables.clear();
        method.instructions.add(call("fallback"));
        method.instructions.add(new InsnNode(RETURN));
        changed = true;
      }
      if (minecraft && matches(method, "createDisplay", "func_175609_am")) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == RETURN) method.instructions.insertBefore(insn, call("begin"));
        changed = true;
      }
      if (minecraft && matches(method, "processKeyBinds", "func_184117_aA")) {
        boolean inserted = false;
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode invoke = (MethodInsnNode) insn;
          if (!inserted
              && (invoke.name.equals("isHandActive") || invoke.name.equals("func_184587_cr"))) {
            method.instructions.insertBefore(
                insn,
                new MethodInsnNode(
                    INVOKESTATIC,
                    "dev/legacyconsole/client/input/ConsoleShield",
                    "tick",
                    "()V",
                    false));
            inserted = true;
          }
          if (invoke.name.equals("onStoppedUsingItem") || invoke.name.equals("func_78766_c")) {
            invoke.setOpcode(INVOKESTATIC);
            invoke.owner = "dev/legacyconsole/client/input/ConsoleShield";
            invoke.name = "stopUsing";
            invoke.desc =
                "(Lnet/minecraft/client/multiplayer/PlayerControllerMP;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;)V";
            invoke.itf = false;
          }
        }
        changed = true;
      }
      if (minecraft && matches(method, "rightClickMouse", "func_147121_ag")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode invoke = (MethodInsnNode) insn;
          if (invoke.name.equals("processRightClick") || invoke.name.equals("func_187101_a")) {
            invoke.setOpcode(INVOKESTATIC);
            invoke.owner = "dev/legacyconsole/client/input/ConsoleShield";
            invoke.name = "manualUse";
            invoke.desc =
                "(Lnet/minecraft/client/multiplayer/PlayerControllerMP;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/EnumActionResult;";
            invoke.itf = false;
          }
        }
        changed = true;
      }
      if (minecraft && matches(method, "loadWorld", "func_71353_a")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode invoke = (MethodInsnNode) insn;
          if (invoke.owner.equals("net/minecraft/client/audio/SoundHandler")
              && (invoke.name.equals("stopSounds") || invoke.name.equals("func_147690_c"))) {
            invoke.setOpcode(INVOKESTATIC);
            invoke.owner = "dev/legacyconsole/client/ConsoleAudio";
            invoke.name = "worldTransition";
            invoke.desc = "(Lnet/minecraft/client/audio/SoundHandler;)V";
            invoke.itf = false;
            changed = true;
          }
        }
      }
      if (boat && matches(method, "controlBoat", "func_184443_x")) {
        InsnList gate = new InsnList();
        LabelNode vanilla = new LabelNode();
        gate.add(new VarInsnNode(ALOAD, 0));
        gate.add(
            new MethodInsnNode(
                INVOKESTATIC,
                "dev/legacyconsole/client/input/ConsoleBoat",
                "analog",
                "(Ljava/lang/Object;)Z",
                false));
        gate.add(new JumpInsnNode(IFEQ, vanilla));
        gate.add(new InsnNode(RETURN));
        gate.add(vanilla);
        gate.add(new FrameNode(F_SAME, 0, null, 0, null));
        method.instructions.insert(gate);
        changed = true;
      }
      if (canvas && method.name.equals("run") && method.desc.equals("()V")) {
        AbstractInsnNode start = null, end = null;
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn instanceof MethodInsnNode) {
            MethodInsnNode invoke = (MethodInsnNode) insn;
            if (start == null
                && invoke.owner.equals("org/lwjgl/opengl/GL11")
                && invoke.name.equals("glClear")) start = insn.getPrevious();
            if (start != null
                && invoke.owner.equals("java/util/concurrent/Semaphore")
                && invoke.name.equals("acquireUninterruptibly")) {
              end = insn.getPrevious();
              break;
            }
          }
        if (start != null && end != null) {
          method.instructions.insertBefore(start, call("frame"));
          while (start != end) {
            AbstractInsnNode next = start.getNext();
            method.instructions.remove(start);
            start = next;
          }
          if (method.localVariables != null) method.localVariables.clear();
          changed = frames = true;
        }
      }
      if (splash && method.name.equals("finish")) {
        method.instructions.insert(call("awaitIntro"));
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (insn.getOpcode() == RETURN) method.instructions.insertBefore(insn, call("finish"));
        }
        changed = true;
      }
      if (progress
          && (method.name.equals("step")
              || method.name.equals("push")
              || method.name.equals("pop"))) {
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == RETURN || insn.getOpcode() == ARETURN)
            method.instructions.insertBefore(insn, call("progressTick"));
        changed = true;
      }
    }
    if (!changed) return bytes;
    ClassWriter writer =
        new ClassWriter(frames ? ClassWriter.COMPUTE_FRAMES : ClassWriter.COMPUTE_MAXS) {
          @Override
          protected String getCommonSuperClass(String a, String b) {
            return a.equals(b) ? a : "java/lang/Object";
          }
        };
    node.accept(writer);
    return writer.toByteArray();
  }

  private static byte[] transformRoomOrder(byte[] bytes, boolean mansion) {
    ClassNode node = new ClassNode();
    new ClassReader(bytes).accept(node, 0);
    String hooks = "dev/legacyconsole/worldgen/LegacyStructureHooks";
    int edits = 0;
    for (MethodNode method : node.methods) {
      if (mansion && method.name.equals("<init>") && method.desc.equals("(Ljava/util/Random;)V")) {
        InsnList copy = new InsnList();
        copy.add(new VarInsnNode(ALOAD, 1));
        copy.add(new MethodInsnNode(INVOKESTATIC, hooks, "mansionGridRandom",
            "(Ljava/util/Random;)Ljava/util/Random;", false));
        copy.add(new VarInsnNode(ASTORE, 1));
        method.instructions.insert(copy);
        edits++;
      }
      for (AbstractInsnNode insn : method.instructions.toArray())
        if (insn instanceof MethodInsnNode) {
          MethodInsnNode call = (MethodInsnNode) insn;
          if (call.owner.equals("java/util/Collections") && call.name.equals("shuffle")
              && call.desc.equals("(Ljava/util/List;Ljava/util/Random;)V")) {
            method.instructions.set(call,
                new MethodInsnNode(INVOKESTATIC, hooks, "shuffleRooms", call.desc, false));
            edits++;
          }
        }
    }
    if (edits != (mansion ? 2 : 1)) throw new IllegalStateException("Missing room layout hooks in " + node.name);
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    node.accept(writer);
    return writer.toByteArray();
  }

  private static byte[] transformStructurePieces(String className, byte[] bytes) {
    ClassNode node = new ClassNode();
    new ClassReader(bytes).accept(node, 0);
    String hooks = "dev/legacyconsole/worldgen/LegacyStructureHooks";
    int edits = 0;
    boolean village = className.endsWith("StructureVillagePieces");
    for (MethodNode method : node.methods) {
      if (village && (matches(method, "generateAndAddComponent", "func_176066_d")
          || matches(method, "generateAndAddRoadPiece", "func_176069_e"))) {
        // Branch to the method's existing no-piece return before either list is changed.
        LabelNode reject = null;
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == ACONST_NULL && insn.getNext().getOpcode() == ARETURN) {
            AbstractInsnNode label = insn.getPrevious();
            while (label != null && label.getOpcode() < 0 && !(label instanceof LabelNode))
              label = label.getPrevious();
            if (label instanceof LabelNode) reject = (LabelNode) label;
          }
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode call = (MethodInsnNode) insn;
          if (!call.owner.equals("java/util/List") || !call.name.equals("add")) continue;
          AbstractInsnNode piece = insn.getPrevious(), list = piece.getPrevious();
          if (reject == null || !(piece instanceof VarInsnNode) || list.getOpcode() != ALOAD
              || ((VarInsnNode) list).var != 1) break;
          InsnList check = new InsnList();
          check.add(new VarInsnNode(ALOAD, 0));
          check.add(new VarInsnNode(ALOAD, ((VarInsnNode) piece).var));
          check.add(new MethodInsnNode(INVOKESTATIC, hooks, "allowVillagePiece",
              "(Ljava/lang/Object;Ljava/lang/Object;)Z", false));
          check.add(new JumpInsnNode(IFEQ, reject));
          method.instructions.insertBefore(list, check);
          edits++;
          break;
        }
      } else if (!village && method.desc.endsWith("Ljava/util/Random;II)V")
          && !method.name.equals("<init>")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
          if (!(insn instanceof MethodInsnNode)) continue;
          MethodInsnNode call = (MethodInsnNode) insn;
          if (!call.owner.equals("java/util/Random") || !call.name.equals("nextInt")) continue;
          InsnList args = new InsnList();
          args.add(new VarInsnNode(ALOAD, 1));
          args.add(new VarInsnNode(ILOAD, 4));
          args.add(new VarInsnNode(ILOAD, 5));
          method.instructions.insertBefore(insn, args);
          method.instructions.set(insn, new MethodInsnNode(INVOKESTATIC, hooks, "mansionRotation",
              "(Ljava/util/Random;ILjava/lang/Object;II)I", false));
          edits++;
          break;
        }
      }
    }
    if (edits != (village ? 2 : 1))
      throw new IllegalStateException("Could not apply Legacy structure rules to " + className);
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    node.accept(writer);
    return writer.toByteArray();
  }

  private static boolean loadingHandlerOperand(AbstractInsnNode invoke) {
    AbstractInsnNode previous = invoke.getPrevious();
    for (int i = 0; previous != null && i < 10; i++, previous = previous.getPrevious()) {
      if (previous instanceof FieldInsnNode) {
        FieldInsnNode field = (FieldInsnNode) previous;
        return field.owner.equals("net/optifine/reflect/Reflector")
            && field.name.equals("FMLClientHandler_handleLoadingScreen");
      }
    }
    return false;
  }

  private static boolean matches(MethodNode method, String mcp, String srg) {
    return method.name.equals(mcp) || method.name.equals(srg);
  }

  private static MethodInsnNode call(String name) {
    return new MethodInsnNode(INVOKESTATIC, STARTUP, name, "()V", false);
  }
}

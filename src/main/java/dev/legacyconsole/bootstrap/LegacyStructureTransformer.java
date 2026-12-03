package dev.legacyconsole.bootstrap;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** PS4 world-generation rules shared by integrated and dedicated servers. */
public final class LegacyStructureTransformer implements IClassTransformer, Opcodes {
  private static final String VILLAGE = "net.minecraft.world.gen.structure.StructureVillagePieces$";

  @Override
  public byte[] transform(String name, String transformedName, byte[] bytes) {
    if (bytes == null) return null;
    if (transformedName.equals("net.minecraft.item.ItemEnderEye"))
      return transformPortalSounds(bytes);
    if (transformedName.equals("net.minecraft.world.WorldProviderHell"))
      return transformNetherGenerator(bytes);
    if (transformedName.startsWith("net.minecraft.world.gen.structure.StructureNetherBridgePieces$"))
      return transformNetherPieces(bytes);
    if (transformedName.equals("net.minecraft.world.WorldServer"))
      return transformPassiveSpawning(bytes);
    if (transformedName.equals("net.minecraft.world.WorldProvider"))
      return transformMovementFactor(bytes);
    if (transformedName.equals("net.minecraft.world.gen.structure.WoodlandMansionPieces$Grid")
        || transformedName.equals("net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentBuilding"))
      return transformRoomOrder(bytes, transformedName.endsWith("$Grid"));
    if (transformedName.equals("net.minecraft.world.gen.structure.StructureVillagePieces")
        || transformedName.equals("net.minecraft.world.gen.structure.WoodlandMansion$Start"))
      return transformStructurePieces(transformedName, bytes);
    if (transformedName.startsWith(VILLAGE)) {
      String piece = transformedName.substring(VILLAGE.length());
      if (piece.equals("House4Garden") || piece.equals("Church") || piece.equals("House1")
          || piece.equals("WoodHut") || piece.equals("Hall") || piece.equals("Field1")
          || piece.equals("Field2") || piece.equals("House2") || piece.equals("House3")
          || piece.equals("Torch") || piece.equals("Path"))
        return transformVillageBounds(bytes);
    }
    return bytes;
  }

  private static byte[] transformNetherGenerator(byte[] bytes) {
    ClassNode node = new ClassNode();new ClassReader(bytes).accept(node, 0);int edits = 0;
    for (MethodNode method : node.methods)
      if (matches(method, "createChunkGenerator", "func_186060_c"))
        for (AbstractInsnNode insn : method.instructions.toArray()) if (insn.getOpcode() == ARETURN) {
          InsnList hook = new InsnList();hook.add(new VarInsnNode(ALOAD, 0));
          hook.add(new MethodInsnNode(INVOKESTATIC, "dev/legacyconsole/worldgen/LegacyNetherChunkGenerator",
              "select", "(Lnet/minecraft/world/chunk/IChunkGenerator;Lnet/minecraft/world/WorldProvider;)Lnet/minecraft/world/chunk/IChunkGenerator;", false));
          method.instructions.insertBefore(insn, hook);edits++;
        }
    if (edits != 1) throw new IllegalStateException("Missing Legacy Nether generator hook");
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
  }

  private static byte[] transformNetherPieces(byte[] bytes) {
    ClassNode node = new ClassNode();new ClassReader(bytes).accept(node, 0);int edits = 0;
    for (MethodNode method : node.methods) {
      if (node.name.endsWith("$Start") && method.name.equals("<init>")
          && method.desc.equals("(Ljava/util/Random;II)V")) {
        for (AbstractInsnNode insn : method.instructions.toArray()) if (insn.getOpcode() == RETURN) {
          InsnList hook = new InsnList();hook.add(new VarInsnNode(ALOAD, 0));
          hook.add(new MethodInsnNode(INVOKESTATIC, "dev/legacyconsole/worldgen/Ps4NetherStructures",
              "configure", "(Lnet/minecraft/world/gen/structure/StructureNetherBridgePieces$Start;)V", false));
          method.instructions.insertBefore(insn, hook);edits++;
        }
      }
      for (AbstractInsnNode insn : method.instructions.toArray()) if (insn instanceof MethodInsnNode) {
        MethodInsnNode call = (MethodInsnNode) insn;
        if (matchesCall(call, "isAboveGround", "func_74964_a")
            && call.desc.equals("(Lnet/minecraft/world/gen/structure/StructureBoundingBox;)Z")) {
          call.owner = "dev/legacyconsole/worldgen/Ps4NetherStructures";call.name = "bounds";edits++;
        }
      }
    }
    if (edits == 0) return bytes;
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
  }

  private static boolean matchesCall(MethodInsnNode call, String mcp, String srg) {
    return call.name.equals(mcp) || call.name.equals(srg);
  }

  private static byte[] transformPortalSounds(byte[] bytes) {
    ClassNode node = new ClassNode();new ClassReader(bytes).accept(node, 0);int edits = 0;
    for (MethodNode method : node.methods)
      if (matches(method, "onItemUse", "func_180614_a")) {
        // The last return is the server's successful insertion. Permission failures,
        // occupied frames and the client prediction all return earlier.
        AbstractInsnNode end = method.instructions.getLast();
        while (end != null && end.getOpcode() != ARETURN) end = end.getPrevious();
        if (end == null) continue;
        InsnList hook = new InsnList();
        hook.add(new VarInsnNode(ALOAD, 2));
        hook.add(new VarInsnNode(ALOAD, 3));
        hook.add(new MethodInsnNode(INVOKESTATIC, "dev/legacyconsole/world/ConsolePortalSounds",
            "inserted", "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V", false));
        method.instructions.insertBefore(end, hook);edits++;
      }
    if (edits != 1) throw new IllegalStateException("Missing End portal insertion sound hook");
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
  }

  private static byte[] transformPassiveSpawning(byte[] bytes) {
    ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);int edits=0;
    for(MethodNode method:node.methods) for(AbstractInsnNode insn:method.instructions.toArray())
      if(insn instanceof MethodInsnNode) {
        MethodInsnNode call=(MethodInsnNode)insn;
        if(call.owner.equals("net/minecraft/world/WorldEntitySpawner")
            && (call.name.equals("findChunksForSpawning")||call.name.equals("func_77192_a"))
            && call.desc.equals("(Lnet/minecraft/world/WorldServer;ZZZ)I")) {
          method.instructions.set(call,new MethodInsnNode(INVOKESTATIC,
              "dev/legacyconsole/worldgen/LegacyPassiveSpawning","spawn",
              "(Lnet/minecraft/world/WorldEntitySpawner;Lnet/minecraft/world/WorldServer;ZZZ)I",false));
          edits++;
        }
      }
    if(edits!=1)throw new IllegalStateException("Missing passive mob spawning hook");
    ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
  }

  private static byte[] transformMovementFactor(byte[] bytes) {
    ClassNode node = new ClassNode();
    new ClassReader(bytes).accept(node, 0);
    int edits = 0;
    for (MethodNode method : node.methods)
      if (method.name.equals("getMovementFactor") && method.desc.equals("()D"))
        for (AbstractInsnNode insn : method.instructions.toArray())
          if (insn.getOpcode() == DRETURN) {
            InsnList hook = new InsnList();
            hook.add(new VarInsnNode(ALOAD, 0));
            hook.add(new MethodInsnNode(INVOKESTATIC,
                "dev/legacyconsole/worldgen/LegacyNetherBorder", "movementFactor",
                "(DLnet/minecraft/world/WorldProvider;)D", false));
            method.instructions.insertBefore(insn, hook);
            edits++;
          }
    if (edits == 0) throw new IllegalStateException("Missing Nether portal scale hook");
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    node.accept(writer);
    return writer.toByteArray();
  }

  private static byte[] transformVillageBounds(byte[] bytes) {
    ClassNode node = new ClassNode();
    new ClassReader(bytes).accept(node, 0);
    int edits = 0;
    for (MethodNode method : node.methods) {
      if ((method.access & ACC_STATIC) == 0) continue;
      for (AbstractInsnNode insn : method.instructions.toArray()) {
        if (!(insn instanceof MethodInsnNode)) continue;
        MethodInsnNode call = (MethodInsnNode) insn;
        if (!call.name.equals("findIntersecting") && !call.name.equals("func_74883_a")) continue;
        InsnList root = new InsnList();
        root.add(new VarInsnNode(ALOAD, 0));
        method.instructions.insertBefore(call, root);
        method.instructions.insert(call,
            new TypeInsnNode(CHECKCAST, Type.getReturnType(call.desc).getInternalName()));
        method.instructions.set(call, new MethodInsnNode(INVOKESTATIC,
            "dev/legacyconsole/worldgen/LegacyStructureHooks", "villageIntersection",
            "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false));
        edits++;
      }
    }
    if (edits != 1) throw new IllegalStateException("Missing PS4 village bounds hook in " + node.name);
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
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

  private static boolean matches(MethodNode method, String mcp, String srg) {
    return method.name.equals(mcp) || method.name.equals(srg);
  }
}

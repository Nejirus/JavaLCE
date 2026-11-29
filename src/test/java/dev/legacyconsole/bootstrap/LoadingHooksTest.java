package dev.legacyconsole.bootstrap;

import static org.junit.Assert.*;

import java.io.InputStream;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Verify the actual 1.11.2 classes, including the native exception and completion paths. */
public class LoadingHooksTest {
  private static final String OWNER = "dev/legacyconsole/client/loading/ConsoleLoading";

  @Test
  public void optifineG5ReflectiveHookRetainsTheNativeResultAndBranches() throws Exception {
    ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
    writer.visit(
        Opcodes.V1_8,
        Opcodes.ACC_PUBLIC,
        "net/minecraft/client/LoadingScreenRenderer",
        null,
        "java/lang/Object",
        null);
    MethodVisitor method =
        writer.visitMethod(Opcodes.ACC_PUBLIC, "func_73718_a", "(I)V", null, null);
    method.visitCode();
    method.visitInsn(Opcodes.ACONST_NULL);
    method.visitFieldInsn(
        Opcodes.GETSTATIC,
        "net/optifine/reflect/Reflector",
        "FMLClientHandler_handleLoadingScreen",
        "Lnet/optifine/reflect/ReflectorMethod;");
    method.visitInsn(Opcodes.ICONST_1);
    method.visitTypeInsn(Opcodes.ANEWARRAY, "java/lang/Object");
    method.visitInsn(Opcodes.DUP);
    method.visitInsn(Opcodes.ICONST_0);
    method.visitInsn(Opcodes.ACONST_NULL);
    method.visitInsn(Opcodes.AASTORE);
    method.visitMethodInsn(
        Opcodes.INVOKESTATIC,
        "net/optifine/reflect/Reflector",
        "callBoolean",
        "(Ljava/lang/Object;Lnet/optifine/reflect/ReflectorMethod;[Ljava/lang/Object;)Z",
        false);
    Label exit = new Label();
    method.visitJumpInsn(Opcodes.IFEQ, exit);
    method.visitInsn(Opcodes.NOP);
    method.visitLabel(exit);
    method.visitInsn(Opcodes.RETURN);
    method.visitMaxs(0, 0);
    method.visitEnd();
    writer.visitEnd();
    String name = "net.minecraft.client.LoadingScreenRenderer";
    ClassNode node = new ClassNode();
    new ClassReader(new ConsoleTransformer().transform(name, name, writer.toByteArray()))
        .accept(node, 0);
    int nativeCalls = 0, hooks = 0, branches = 0;
    for (MethodNode m : node.methods) {
      new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, m);
      for (AbstractInsnNode n : m.instructions.toArray()) {
        if (n instanceof JumpInsnNode) branches++;
        if (n instanceof MethodInsnNode) {
          MethodInsnNode call = (MethodInsnNode) n;
          if (call.owner.equals("net/optifine/reflect/Reflector")
              && call.name.equals("callBoolean")) nativeCalls++;
          if (call.owner.equals(OWNER) && call.name.equals("optifineFrame")) hooks++;
        }
      }
    }
    assertEquals(1, nativeCalls);
    assertEquals(1, hooks);
    assertEquals(1, branches);
  }

  @Test
  public void nativeProgressKeepsItsFramebufferSwapAndExceptionHandler() throws Exception {
    ClassNode node = transformed("net.minecraft.client.LoadingScreenRenderer");
    int hooks = 0, swaps = 0, handlers = 0, presentations = 0;
    for (MethodNode method : node.methods) {
      if (!method.name.equals("setLoadingProgress") && !method.name.equals("func_73718_a"))
        continue;
      for (TryCatchBlockNode block : method.tryCatchBlocks)
        if ("java/io/IOException".equals(block.type)) handlers++;
      for (AbstractInsnNode insn : method.instructions.toArray())
        if (insn instanceof MethodInsnNode) {
          MethodInsnNode call = (MethodInsnNode) insn;
          if (call.owner.equals(OWNER) && call.name.equals("loadingFrame")) {
            assertEquals(Opcodes.INVOKESTATIC, call.getOpcode());
            hooks++;
          }
          if (call.owner.equals("net/minecraft/client/Minecraft")
              && (call.name.equals("updateDisplay") || call.name.equals("func_175601_h"))) {
            swaps++;
            assertTrue(call.getPrevious() instanceof MethodInsnNode);
            MethodInsnNode presentation = (MethodInsnNode) call.getPrevious();
            assertEquals(OWNER, presentation.owner);
            assertEquals("presentFrame", presentation.name);
            assertEquals("()V", presentation.desc);
          }
          if (call.owner.equals(OWNER) && call.name.equals("presentFrame")) presentations++;
        }
    }
    assertEquals(1, hooks);
    assertEquals(1, swaps);
    assertEquals(1, handlers);
    assertEquals(1, presentations);
  }

  @Test
  public void worldAndResourceTransitionsAreHookedOnceAndRemainVerifiable() throws Exception {
    ClassNode node = transformed("net.minecraft.client.Minecraft");
    int worlds = 0, begins = 0, ends = 0, returns = 0;
    for (MethodNode method : node.methods) {
      if (method.name.equals("refreshResources") || method.name.equals("func_110436_a"))
        for (AbstractInsnNode n : method.instructions.toArray())
          if (n.getOpcode() == Opcodes.RETURN) returns++;
      for (AbstractInsnNode n : method.instructions.toArray())
        if (n instanceof MethodInsnNode) {
          MethodInsnNode call = (MethodInsnNode) n;
          if (!call.owner.equals(OWNER)) continue;
          if (call.name.equals("worldChanging")) worlds++;
          if (call.name.equals("beginRefresh")) begins++;
          if (call.name.equals("endRefresh")) ends++;
        }
    }
    assertEquals(1, worlds);
    assertEquals(1, begins);
    assertTrue(returns > 0);
    assertEquals(returns, ends);
  }

  @Test
  public void nativeWaitLoopPumpsFramesAndProgressGateUsesTheConsoleInterval() throws Exception {
    ClassNode mc = transformed("net.minecraft.client.Minecraft");
    int waits = 0;
    for (MethodNode m : mc.methods)
      if (m.name.equals("launchIntegratedServer") || m.name.equals("func_71371_a"))
        for (AbstractInsnNode n : m.instructions.toArray())
          if (n instanceof MethodInsnNode) {
            MethodInsnNode c = (MethodInsnNode) n;
            if (c.owner.equals(OWNER) && c.name.equals("waitForServer")) waits++;
            assertFalse(c.owner.equals("java/lang/Thread") && c.name.equals("sleep"));
          }
    assertTrue(waits > 0);
    ClassNode loading = transformed("net.minecraft.client.LoadingScreenRenderer");
    int intervals = 0, begins = 0, ends = 0, returns = 0;
    for (MethodNode m : loading.methods)
      if (m.name.equals("setLoadingProgress") || m.name.equals("func_73718_a"))
        for (AbstractInsnNode n : m.instructions.toArray()) {
          if (n.getOpcode() == Opcodes.RETURN) returns++;
          if (n instanceof MethodInsnNode) {
            MethodInsnNode c = (MethodInsnNode) n;
            if (c.owner.equals(OWNER)) {
              if (c.name.equals("frameInterval")) intervals++;
              if (c.name.equals("beginFrame")) begins++;
              if (c.name.equals("endFrame")) ends++;
            }
          }
        }
    assertEquals(1, intervals);
    assertEquals(1, begins);
    assertEquals(returns, ends);
  }

  private ClassNode transformed(String name) throws Exception {
    byte[] original;
    try (InputStream in =
        getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
      assertNotNull(in);
      original = com.google.common.io.ByteStreams.toByteArray(in);
    }
    ClassNode node = new ClassNode();
    new ClassReader(new ConsoleTransformer().transform(name, name, original)).accept(node, 0);
    for (MethodNode method : node.methods)
      if (method.instructions.size() > 0)
        new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
    return node;
  }
}

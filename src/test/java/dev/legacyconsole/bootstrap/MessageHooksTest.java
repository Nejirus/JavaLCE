package dev.legacyconsole.bootstrap;

import static org.junit.Assert.*;

import java.io.InputStream;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

public class MessageHooksTest {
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

  @Test
  public void onlyTheNativePassengerMountHintIsRedirected() throws Exception {
    ClassNode node = transformed("net.minecraft.client.network.NetHandlerPlayClient");
    int hooks = 0;
    for (MethodNode method : node.methods)
      for (AbstractInsnNode n : method.instructions.toArray())
        if (n instanceof MethodInsnNode) {
          MethodInsnNode call = (MethodInsnNode) n;
          if (call.owner.equals("dev/legacyconsole/client/ConsoleMountHints")) {
            assertEquals("handleSetPassengers", method.name);
            assertEquals("overlay", call.name);
            assertEquals("(Lnet/minecraft/client/gui/GuiIngame;Ljava/lang/String;Z)V", call.desc);
            hooks++;
          }
        }
    assertEquals(1, hooks);
  }

  @Test
  public void sleepAnnouncementsRunAfterNativeSleepingFlagsAreUpdated() throws Exception {
    ClassNode node = transformed("net.minecraft.world.WorldServer");
    int hooks = 0, returns = 0, nativeFlags = 0;
    for (MethodNode method : node.methods)
      if (method.name.equals("updateAllPlayersSleepingFlag"))
        for (AbstractInsnNode n : method.instructions.toArray()) {
          if (n.getOpcode() == Opcodes.RETURN) returns++;
          if (n instanceof FieldInsnNode && n.getOpcode() == Opcodes.PUTFIELD) nativeFlags++;
          if (n instanceof MethodInsnNode
              && ((MethodInsnNode) n)
                  .owner.equals("dev/legacyconsole/world/LceSleepAnnouncements")) {
            assertEquals("update", ((MethodInsnNode) n).name);
            assertEquals(Opcodes.RETURN, n.getNext().getOpcode());
            hooks++;
          }
        }
    assertTrue(nativeFlags > 0);
    assertEquals(1, returns);
    assertEquals(returns, hooks);
  }
}

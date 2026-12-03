package dev.legacyconsole.bootstrap;

import static org.junit.Assert.*;

import java.io.InputStream;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

public class LegacyWorldHooksTest {
  @Test public void endPortalAndNetherHooksApplyToNativeClassesWithValidFrames() throws Exception {
    String[] names={"net.minecraft.item.ItemEnderEye","net.minecraft.world.WorldProviderHell",
        "net.minecraft.world.gen.structure.StructureNetherBridgePieces$Start",
        "net.minecraft.world.gen.structure.StructureNetherBridgePieces$Straight"};
    for(String name:names) {
      byte[] original;try(InputStream in=getClass().getClassLoader().getResourceAsStream(name.replace('.','/')+".class")){original=com.google.common.io.ByteStreams.toByteArray(in);}
      ClassNode node=new ClassNode();new ClassReader(new LegacyStructureTransformer().transform(name,name,original)).accept(node,0);int hooks=0;
      for(MethodNode method:node.methods) {
        if(method.instructions.size()>0)new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name,method);
        for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode&&((MethodInsnNode)insn).owner.startsWith("dev/legacyconsole/"))hooks++;
      }
      assertTrue(name,hooks>0);
    }
    ClassNode render=transformed("net.minecraft.client.renderer.RenderGlobal");int soundHooks=0;
    for(MethodNode m:render.methods)for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode&&((MethodInsnNode)insn).owner.equals("dev/legacyconsole/client/ConsolePortalAudio"))soundHooks++;
    assertEquals("World and global effect packet receivers",2,soundHooks);
  }
  @Test
  public void nativeMapCreationFallbackScalingAndEmptyItemAllUseLegacyHooks() throws Exception {
    ClassNode map = transformed("net.minecraft.item.ItemMap");
    int centers = 0, samplers = 0;
    for (MethodNode m : map.methods)
      for (AbstractInsnNode n : m.instructions.toArray())
        if (n instanceof MethodInsnNode) {
          MethodInsnNode call = (MethodInsnNode) n;
          if (call.owner.equals("dev/legacyconsole/crafting/LegacyMaps")) {
            if (call.name.equals("calculateCenter")) centers++;
            if (call.name.equals("sample")) samplers++;
          }
        }
    assertEquals("fresh maps, creative fallback and map enlargement", 3, centers);
    assertEquals(1, samplers);
    ClassNode empty = transformed("net.minecraft.item.ItemEmptyMap");
    int open = 0;
    for (MethodNode m : empty.methods)
      for (AbstractInsnNode n : m.instructions.toArray())
        if (n instanceof MethodInsnNode
            && ((MethodInsnNode) n).owner.equals("dev/legacyconsole/crafting/LegacyMaps")
            && ((MethodInsnNode) n).name.equals("open")) open++;
    assertEquals(1, open);
  }

  @Test
  public void nativeDimensionPacketsUseTheDestinationBorder() throws Exception {
    ClassNode list = transformed("net.minecraft.server.management.PlayerList");
    int hooks = 0;
    for (MethodNode m : list.methods)
      for (AbstractInsnNode n : m.instructions.toArray())
        if (n instanceof MethodInsnNode
            && ((MethodInsnNode) n).owner.equals("dev/legacyconsole/worldgen/LegacyWorldEvents")
            && ((MethodInsnNode) n).name.equals("playerBorder")) hooks++;
    assertEquals(1, hooks);
  }

  @Test
  public void nativeWorldBorderHookPreservesVerifiableFrames() throws Exception {
    ClassNode render = transformed("net.minecraft.client.renderer.RenderGlobal");
    int hooks = 0;
    for (MethodNode m : render.methods)
      if (m.name.equals("renderWorldBorder") || m.name.equals("func_180449_a")) {
        new Analyzer<BasicValue>(new BasicVerifier()).analyze(render.name, m);
        for (AbstractInsnNode n : m.instructions.toArray())
          if (n instanceof MethodInsnNode
              && ((MethodInsnNode) n)
                  .owner.equals("dev/legacyconsole/client/LegacyWorldPresentation")) hooks++;
      }
    assertEquals(1, hooks);
  }

  @Test
  public void commonTransformerAppliesPortalScaleToNativeProviderWithValidFrames() throws Exception {
    String name = "net.minecraft.world.WorldProvider";
    byte[] original;
    try (InputStream in = getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
      original = com.google.common.io.ByteStreams.toByteArray(in);
    }
    ClassNode node = new ClassNode();
    new ClassReader(new LegacyStructureTransformer().transform(name, name, original)).accept(node, 0);
    int hooks = 0;
    for (MethodNode method : node.methods) {
      if (method.instructions.size() > 0)
        new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
      for (AbstractInsnNode insn : method.instructions.toArray())
        if (insn instanceof MethodInsnNode
            && ((MethodInsnNode) insn).owner.equals("dev/legacyconsole/worldgen/LegacyNetherBorder")) hooks++;
    }
    assertTrue("Common provider must apply saved-size portal scaling", hooks > 0);
  }

  @Test
  public void commonWorldTickHookRetainsValidFramesAndOneOriginalSpawningDispatch() throws Exception {
    String name="net.minecraft.world.WorldServer";byte[] bytes;
    try(InputStream in=getClass().getClassLoader().getResourceAsStream(name.replace('.', '/')+".class")) {
      bytes=com.google.common.io.ByteStreams.toByteArray(in);
    }
    ClassNode node=new ClassNode();
    new ClassReader(new LegacyStructureTransformer().transform(name,name,bytes)).accept(node,0);
    int hooks=0;
    for(MethodNode method:node.methods) {
      if(method.instructions.size()>0)new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name,method);
      for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode) {
        MethodInsnNode call=(MethodInsnNode)insn;
        if(call.owner.equals("dev/legacyconsole/worldgen/LegacyPassiveSpawning")&&call.name.equals("spawn"))hooks++;
        assertFalse(call.owner.equals("net/minecraft/world/WorldEntitySpawner")&&call.name.equals("findChunksForSpawning"));
      }
    }
    assertEquals(1,hooks);
  }

  private ClassNode transformed(String name) throws Exception {
    byte[] original;
    try (InputStream in =
        getClass().getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
      assertNotNull(in);
      original = com.google.common.io.ByteStreams.toByteArray(in);
    }
    byte[] result = new ConsoleTransformer().transform(name, name, original);
    ClassNode node = new ClassNode();
    new ClassReader(result).accept(node, 0);
    for (MethodNode m : node.methods)
      if (m.instructions.size() > 0)
        new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, m);
    return node;
  }
}

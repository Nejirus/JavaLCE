package dev.legacyconsole.bootstrap;

import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.junit.Assert.*;

public class DisplayGammaHookTest implements Opcodes {
  @Test public void noOptifineLeavesShaderMacrosUnchangedWithoutNeedingAnOpenGlContext() {
    String source="#define ORIGINAL 1\n";
    assertSame(source,dev.legacyconsole.client.ConsoleDisplayGamma.shaderHeader(source));
  }

  @Test public void optionalG5HookPreservesTheOriginalMacroStringAndOtherMethods() {
    ClassWriter writer=new ClassWriter(0);
    writer.visit(V1_8,ACC_PUBLIC,"net/optifine/shaders/config/ShaderMacros",null,"java/lang/Object",null);
    for(String name:new String[]{"getFixedMacroLines","getOptionMacroLines"}) {
      MethodVisitor method=writer.visitMethod(ACC_PUBLIC|ACC_STATIC,name,"()Ljava/lang/String;",null,null);
      method.visitCode();method.visitLdcInsn("#define ORIGINAL 1\n");method.visitInsn(ARETURN);
      method.visitMaxs(1,0);method.visitEnd();
    }
    writer.visitEnd();byte[] original=writer.toByteArray();
    byte[] transformed=new ConsoleTransformer().transform("net.optifine.shaders.config.ShaderMacros",
        "net.optifine.shaders.config.ShaderMacros",original);
    ClassNode node=new ClassNode();new ClassReader(transformed).accept(node,0);
    for(MethodNode method:node.methods) {
      int hooks=0,originalStrings=0;
      for(AbstractInsnNode instruction:method.instructions.toArray()) {
        if(instruction instanceof MethodInsnNode) {
          MethodInsnNode call=(MethodInsnNode)instruction;
          assertEquals("dev/legacyconsole/client/ConsoleDisplayGamma",call.owner);
          assertEquals("shaderHeader",call.name);
          assertEquals("(Ljava/lang/String;)Ljava/lang/String;",call.desc);hooks++;
        }
        if(instruction instanceof LdcInsnNode)originalStrings++;
      }
      assertEquals(1,originalStrings);
      assertEquals(method.name.equals("getFixedMacroLines")?1:0,hooks);
    }
    assertSame(original,new ConsoleTransformer().transform("other.Type","other.Type",original));
  }
}

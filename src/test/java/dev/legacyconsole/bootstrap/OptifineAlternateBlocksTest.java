package dev.legacyconsole.bootstrap;

import static org.junit.Assert.*;
import java.lang.reflect.*;
import org.junit.Test;
import org.objectweb.asm.*;

/** The initializer changes; loading a saved choice and toggling the option still work. */
public class OptifineAlternateBlocksTest implements Opcodes {
  private byte[] settings(boolean optifine) {
    ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_FRAMES|ClassWriter.COMPUTE_MAXS);
    String owner="fixture/G5Settings";
    w.visit(V1_8,ACC_PUBLIC,owner,null,"java/lang/Object",null);
    if(optifine)w.visitField(ACC_PUBLIC,"ofAlternateBlocks","Z",null,null).visitEnd();
    MethodVisitor m=w.visitMethod(ACC_PUBLIC,"<init>","(ZZ)V",null,null);m.visitCode();
    m.visitVarInsn(ALOAD,0);m.visitMethodInsn(INVOKESPECIAL,"java/lang/Object","<init>","()V",false);
    if(optifine) {
      m.visitVarInsn(ALOAD,0);m.visitInsn(ICONST_1);m.visitFieldInsn(PUTFIELD,owner,"ofAlternateBlocks","Z");
      Label noSaved=new Label();m.visitVarInsn(ILOAD,1);m.visitJumpInsn(IFEQ,noSaved);
      m.visitVarInsn(ALOAD,0);m.visitVarInsn(ILOAD,2);m.visitFieldInsn(PUTFIELD,owner,"ofAlternateBlocks","Z");m.visitLabel(noSaved);
    }
    m.visitInsn(RETURN);m.visitMaxs(0,0);m.visitEnd();
    if(optifine) {
      m=w.visitMethod(ACC_PUBLIC,"resetSettings","()V",null,null);m.visitCode();
      m.visitVarInsn(ALOAD,0);m.visitInsn(ICONST_1);m.visitFieldInsn(PUTFIELD,owner,"ofAlternateBlocks","Z");
      m.visitInsn(RETURN);m.visitMaxs(0,0);m.visitEnd();
      m=w.visitMethod(ACC_PUBLIC,"setOptionValue","(Z)V",null,null);m.visitCode();
      m.visitVarInsn(ALOAD,0);m.visitVarInsn(ILOAD,1);m.visitFieldInsn(PUTFIELD,owner,"ofAlternateBlocks","Z");
      m.visitInsn(RETURN);m.visitMaxs(0,0);m.visitEnd();
    }
    w.visitEnd();return w.toByteArray();
  }
  private Class<?> patched() {
    byte[] bytes=new ConsoleTransformer().transform("fixture.G5Settings",
        "net.minecraft.client.settings.GameSettings",settings(true));
    return new ClassLoader(getClass().getClassLoader()) {
      Class<?> load(){return defineClass("fixture.G5Settings",bytes,0,bytes.length);}
    }.load();
  }
  @Test public void newProfileAndOptifineResetDefaultToOff() throws Exception {
    Class<?> type=patched();Object value=type.getConstructor(boolean.class,boolean.class).newInstance(false,false);
    assertFalse(type.getField("ofAlternateBlocks").getBoolean(value));
    type.getMethod("setOptionValue",boolean.class).invoke(value,true);
    assertTrue(type.getField("ofAlternateBlocks").getBoolean(value));
    type.getMethod("resetSettings").invoke(value);assertFalse(type.getField("ofAlternateBlocks").getBoolean(value));
  }
  @Test public void savedOnAndOffChoicesOverrideTheInitializer() throws Exception {
    Class<?> type=patched();
    for(boolean saved:new boolean[]{true,false}) {
      Object value=type.getConstructor(boolean.class,boolean.class).newInstance(true,saved);
      assertEquals(saved,type.getField("ofAlternateBlocks").getBoolean(value));
    }
  }
  @Test public void vanillaSettingsWithoutOptifineAreUnchanged() {
    byte[] plain=settings(false);
    assertSame(plain,new ConsoleTransformer().transform("fixture.G5Settings",
        "net.minecraft.client.settings.GameSettings",plain));
  }
}

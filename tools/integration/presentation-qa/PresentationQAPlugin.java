package dev.legacyqa;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

@IFMLLoadingPlugin.MCVersion("1.11.2")
@IFMLLoadingPlugin.SortingIndex(1002)
@IFMLLoadingPlugin.TransformerExclusions({"dev.legacyqa."})
public final class PresentationQAPlugin implements IFMLLoadingPlugin {
 public String[] getASMTransformerClass(){return new String[]{Transformer.class.getName()};}
 public String getModContainerClass(){return null;} public String getSetupClass(){return null;}
 public void injectData(Map<String,Object> data){} public String getAccessTransformerClass(){return null;}
 public static final class Transformer implements IClassTransformer {
  public byte[] transform(String name,String type,byte[] data){
   if(data==null)return null;
   boolean mc=type.equals("net.minecraft.client.Minecraft"),pano=type.equals("dev.legacyconsole.client.ui.Ps4Panorama");
   if(!mc&&!pano)return data;
   ClassNode n=new ClassNode();new ClassReader(data).accept(n,0);
   for(MethodNode m:n.methods){
    if(mc&&(m.name.equals("updateDisplay")||m.name.equals("func_175601_h")))m.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC,"dev/legacyqa/PresentationQA","beforeSwap","()V",false));
    if(pano&&m.name.equals("render")&&m.desc.equals("(II)V")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ILOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,1));
     m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"dev/legacyqa/PresentationQA","panorama","(II)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));
    }
   }
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }
 }
}

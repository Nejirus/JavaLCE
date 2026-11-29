package dev.legacyqa;
import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
@IFMLLoadingPlugin.MCVersion("1.11.2")
@IFMLLoadingPlugin.SortingIndex(1002)
@IFMLLoadingPlugin.TransformerExclusions({"dev.legacyqa."})
public final class HudQAPlugin implements IFMLLoadingPlugin {
 public String[] getASMTransformerClass(){return new String[]{Transformer.class.getName()};}
 public String getModContainerClass(){return null;}public String getSetupClass(){return null;}public void injectData(Map<String,Object> data){}public String getAccessTransformerClass(){return null;}
 public static final class Transformer implements IClassTransformer {
  public byte[] transform(String name,String transformed,byte[] data){
   if(data==null||!transformed.equals("dev.legacyconsole.client.input.ControllerInput"))return data;
   ClassNode node=new ClassNode();new ClassReader(data).accept(node,0);
   for(MethodNode m:node.methods)if(m.name.equals("tick"))for(AbstractInsnNode n:m.instructions.toArray())if(n instanceof MethodInsnNode){MethodInsnNode c=(MethodInsnNode)n;
    if(c.owner.equals("dev/legacyconsole/client/input/ControllerInput")&&c.name.equals("poll")){c.setOpcode(Opcodes.INVOKESTATIC);c.owner="dev/legacyqa/HudQA";c.desc="(Ldev/legacyconsole/client/input/ControllerInput;)Ldev/legacyconsole/client/input/PadState;";}
   }
   ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
  }
 }
}

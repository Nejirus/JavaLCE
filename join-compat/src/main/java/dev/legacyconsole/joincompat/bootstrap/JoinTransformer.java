package dev.legacyconsole.joincompat.bootstrap;

import java.util.Arrays;
import java.util.List;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Patches only the two supported Legacy Console entry points needed for mixed clients. */
public final class JoinTransformer implements IClassTransformer, Opcodes {
    private static final String TARGET = "dev.legacyconsole.LegacyConsole";
    private static final String TABLE = "(Lnet/minecraftforge/event/entity/player/PlayerInteractEvent$RightClickBlock;)V";
    private static final String CHECK = "(Ljava/util/Map;Lnet/minecraftforge/fml/relauncher/Side;)Z";
    private static final List<String> SUPPORTED_VERSIONS = Arrays.asList(
        "1.6.15", "1.7.0", "1.7.1", "1.7.2", "1.7.3", "1.8.0", "1.8.1", "1.8.2", "1.8.3",
        "1.8.4", "1.9.0", "1.9.1", "1.9.2", "1.9.3", "1.9.4", "1.9.5", "1.9.6",
        "1.13.2", "1.13.3", "1.13.4", "1.13.5", "1.13.6", "1.13.7", "1.14.0", "1.14.1", "1.14.2", "1.14.3", "1.14.4", "1.14.5", "1.14.6", "1.14.7", "1.15.0", "1.15.1", "1.15.2", "1.15.3", "1.15.4", "1.15.5");

    @Override public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !TARGET.equals(transformedName)) return bytes;
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        boolean supported = false;
        for (FieldNode field : node.fields) {
            if ("VERSION".equals(field.name) && SUPPORTED_VERSIONS.contains(field.value)) {
                supported = true;
                break;
            }
        }
        if (!supported) {
            throw new IllegalStateException(
                "Legacy Join Compatibility supports Legacy Console " + SUPPORTED_VERSIONS);
        }
        boolean handshake = false, table = false;
        for (MethodNode method : node.methods) {
            if (method.name.equals("compatible") && method.desc.equals(CHECK)) {
                LabelNode original = new LabelNode();
                InsnList guard = new InsnList();
                guard.add(new VarInsnNode(ALOAD, 2));
                guard.add(new FieldInsnNode(GETSTATIC, "net/minecraftforge/fml/relauncher/Side", "CLIENT", "Lnet/minecraftforge/fml/relauncher/Side;"));
                guard.add(new JumpInsnNode(IF_ACMPNE, original));
                guard.add(new VarInsnNode(ALOAD, 1));
                guard.add(new LdcInsnNode("legacyconsole"));
                guard.add(new MethodInsnNode(INVOKEINTERFACE, "java/util/Map", "containsKey", "(Ljava/lang/Object;)Z", true));
                guard.add(new JumpInsnNode(IFNE, original));
                guard.add(new InsnNode(ICONST_1));
                guard.add(new InsnNode(IRETURN));
                guard.add(original);
                guard.add(new FrameNode(F_SAME, 0, null, 0, null));
                method.instructions.insert(guard);
                handshake = true;
            } else if (method.name.equals("openTable") && method.desc.equals(TABLE)) {
                LabelNode original = new LabelNode();
                InsnList guard = new InsnList();
                guard.add(new VarInsnNode(ALOAD, 1));
                guard.add(new MethodInsnNode(INVOKEVIRTUAL,
                    "net/minecraftforge/event/entity/player/PlayerInteractEvent$RightClickBlock", "getEntityPlayer", "()Lnet/minecraft/entity/player/EntityPlayer;", false));
                guard.add(new MethodInsnNode(INVOKESTATIC,
                    "dev/legacyconsole/joincompat/LegacyJoinCompat", "supportsConsole", "(Lnet/minecraft/entity/player/EntityPlayer;)Z", false));
                guard.add(new JumpInsnNode(IFNE, original));
                guard.add(new InsnNode(RETURN));
                guard.add(original);
                guard.add(new FrameNode(F_SAME, 0, null, 0, null));
                method.instructions.insert(guard);
                table = true;
            }
        }
        if (!handshake || !table) throw new IllegalStateException("Unrecognized Legacy Console connection/crafting handlers; no compatibility patch applied");
        ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(out);
        return out.toByteArray();
    }
}

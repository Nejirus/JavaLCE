package dev.legacyconsole.crafting;

import static org.junit.Assert.*;

import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

/**
 * Regression guard for APIs that exist in ForgeGradle's merged JAR but are stripped on a server.
 */
public class ServerApiContractTest {
  @Test
  public void commonCodeDoesNotCallClientOnlyMinecraftApis() throws Exception {
    Path classes =
        Paths.get(RecipeCatalog.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    Map<String, ClassNode> cache = new HashMap<>();
    try (Stream<Path> files = Files.walk(classes.resolve("dev/legacyconsole"))) {
      for (Path file :
          (Iterable<Path>)
              files.filter(
                      p ->
                          p.toString().endsWith(".class")
                              && !p.toString().replace('\\', '/').contains("/client/"))
                  ::iterator) {
        ClassNode current = new ClassNode();
        new ClassReader(Files.readAllBytes(file))
            .accept(current, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        for (MethodNode method : current.methods)
          for (AbstractInsnNode instruction : method.instructions.toArray()) {
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if (!call.owner.startsWith("net/minecraft/")) continue;
            assertFalse(
                current.name + " references a client class: " + call.owner,
                call.owner.startsWith("net/minecraft/client/"));
            ClassNode target = cache.get(call.owner);
            if (target == null) {
              try (InputStream stream =
                  getClass().getClassLoader().getResourceAsStream(call.owner + ".class")) {
                if (stream == null) continue;
                target = new ClassNode();
                new ClassReader(stream)
                    .accept(
                        target,
                        ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                cache.put(call.owner, target);
              }
            }
            assertFalse("Client-only class: " + call.owner, clientOnly(target.visibleAnnotations));
            for (MethodNode declaration : target.methods)
              if (declaration.name.equals(call.name) && declaration.desc.equals(call.desc))
                assertFalse(
                    current.name
                        + "."
                        + method.name
                        + " calls client-only API "
                        + call.owner
                        + "."
                        + call.name,
                    clientOnly(declaration.visibleAnnotations));
          }
      }
    }
  }

  private boolean clientOnly(List<AnnotationNode> annotations) {
    if (annotations == null) return false;
    for (AnnotationNode annotation : annotations)
      if (annotation.desc.equals("Lnet/minecraftforge/fml/relauncher/SideOnly;")
          && annotation.values != null)
        for (Object value : annotation.values)
          if (value instanceof String[]
              && ((String[]) value).length == 2
              && ((String[]) value)[1].equals("CLIENT")) return true;
    return false;
  }
}

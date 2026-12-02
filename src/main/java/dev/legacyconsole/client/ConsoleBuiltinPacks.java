package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;

/** Installs the versioned bundled console pack into the native resource-pack repository. */
public final class ConsoleBuiltinPacks {
  public static final String PLASTIC_FILE = "LegacyConsole-Plastic-1.11.2-v1.zip";
  private static boolean installed;

  private ConsoleBuiltinPacks() {}

  public static void install() {
    Minecraft mc = Minecraft.getMinecraft();
    if (installed || mc.getResourcePackRepository() == null) return;
    Path directory = mc.mcDataDir.toPath().resolve("resourcepacks");
    Path target = directory.resolve(PLASTIC_FILE);
    try {
      if (!Files.exists(target)) {
        try (InputStream in =
            ConsoleBuiltinPacks.class.getResourceAsStream(
                "/assets/legacyconsole/packs/plastic-1.11.2-v1.zip")) {
          if (in == null) throw new IOException("Missing bundled Plastic pack");
          unpack(directory, in);
        }
        mc.getResourcePackRepository().updateRepositoryEntriesAll();
      }
      installed = true;
    } catch (IOException error) {
      installed = true;
      LegacyConsole.log.error("Cannot install the bundled Plastic texture pack", error);
    }
  }

  static boolean unpack(Path directory, InputStream in) throws IOException {
    Files.createDirectories(directory);
    Path target = directory.resolve(PLASTIC_FILE);
    if (Files.exists(target)) return false;
    Path temporary = Files.createTempFile(directory, "legacy-plastic-", ".tmp");
    try {
      Files.copy(in, temporary, StandardCopyOption.REPLACE_EXISTING);
      Files.move(temporary, target);
      return true;
    } finally {
      Files.deleteIfExists(temporary);
    }
  }

  public static String name(ResourcePackRepository.Entry entry) {
    return PLASTIC_FILE.equals(entry.getResourcePackName())
        ? "Plastic"
        : entry.getResourcePackName();
  }
}

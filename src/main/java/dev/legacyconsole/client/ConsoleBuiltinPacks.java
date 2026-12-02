package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;

/** Installs the versioned bundled console pack into the native resource-pack repository. */
public final class ConsoleBuiltinPacks {
  public static final String PLASTIC_FILE = "LegacyConsole-Plastic-1.11.2-v2.zip";
  private static final String PREVIOUS_FILE = "LegacyConsole-Plastic-1.11.2-v1.zip";
  private static final String PREVIOUS_SHA256 = "e24dc33df94c81f90a91c94e9284d9ab86680d91d08e3511c302d146c6e7e965";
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
                "/assets/legacyconsole/packs/plastic-1.11.2-v2.zip")) {
          if (in == null) throw new IOException("Missing bundled Plastic pack");
          unpack(directory, in);
        }
        mc.getResourcePackRepository().updateRepositoryEntriesAll();
      }
      installed = true;
      if (originalPreviousPack(directory) && mc.gameSettings.resourcePacks.contains(PREVIOUS_FILE)) {
        ResourcePackRepository repository=mc.getResourcePackRepository();
        repository.updateRepositoryEntriesAll();
        java.util.List<ResourcePackRepository.Entry> selected=new java.util.ArrayList<>();
        for(String name:mc.gameSettings.resourcePacks) {
          String replacement=PREVIOUS_FILE.equals(name)?PLASTIC_FILE:name;
          for(ResourcePackRepository.Entry entry:repository.getRepositoryEntriesAll())
            if(entry.getResourcePackName().equals(replacement)){selected.add(entry);break;}
        }
        repository.setRepositories(selected);
        java.util.Collections.replaceAll(mc.gameSettings.resourcePacks,PREVIOUS_FILE,PLASTIC_FILE);
        java.util.Collections.replaceAll(mc.gameSettings.incompatibleResourcePacks,PREVIOUS_FILE,PLASTIC_FILE);
        mc.gameSettings.saveOptions();mc.refreshResources();
      }
    } catch (IOException error) {
      installed = true;
      LegacyConsole.log.error("Cannot install the bundled Plastic texture pack", error);
    }
  }

  private static boolean originalPreviousPack(Path directory) throws IOException {
    Path old=directory.resolve(PREVIOUS_FILE);
    if(!Files.isRegularFile(old))return false;
    try {
      byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(old));
      StringBuilder hash=new StringBuilder();
      for(byte value:digest)hash.append(String.format(java.util.Locale.ROOT,"%02x",value&255));
      return PREVIOUS_SHA256.equals(hash.toString());
    } catch(java.security.NoSuchAlgorithmException impossible) {throw new IllegalStateException(impossible);}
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

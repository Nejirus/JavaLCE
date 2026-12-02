package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;

/** Installs the versioned bundled console pack into the native resource-pack repository. */
public final class ConsoleBuiltinPacks {
  public static final String PLASTIC_FILE = "LegacyConsole-Plastic-1.11.2-v4.zip";
  private static final java.util.Map<String,String> PREVIOUS = new java.util.LinkedHashMap<>();
  static {
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v1.zip","e24dc33df94c81f90a91c94e9284d9ab86680d91d08e3511c302d146c6e7e965");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v2.zip","de39198b7df02539f4ccc4d18bb52111fcb58724ca01733eeae8b861c7361f55");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v3.zip","371dc374bdaa03df22e3bde6ba975ec3c53ed8d92af8b5566ee46d2b3d7fc943");
  }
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
                "/assets/legacyconsole/packs/plastic-1.11.2-v4.zip")) {
          if (in == null) throw new IOException("Missing bundled Plastic pack");
          unpack(directory, in);
        }
        mc.getResourcePackRepository().updateRepositoryEntriesAll();
      }
      installed = true;
      java.util.Set<String> oldBundles=new java.util.HashSet<>();
      for(String name:PREVIOUS.keySet())if(originalPreviousPack(directory,name))oldBundles.add(name);
      if (mc.gameSettings.resourcePacks.stream().anyMatch(oldBundles::contains)) {
        ResourcePackRepository repository=mc.getResourcePackRepository();
        repository.updateRepositoryEntriesAll();
        java.util.List<ResourcePackRepository.Entry> selected=new java.util.ArrayList<>();
        for(String name:mc.gameSettings.resourcePacks) {
          String replacement=oldBundles.contains(name)?PLASTIC_FILE:name;
          for(ResourcePackRepository.Entry entry:repository.getRepositoryEntriesAll())
            if(entry.getResourcePackName().equals(replacement)){selected.add(entry);break;}
        }
        repository.setRepositories(selected);
        for(String name:oldBundles) {
          java.util.Collections.replaceAll(mc.gameSettings.resourcePacks,name,PLASTIC_FILE);
          java.util.Collections.replaceAll(mc.gameSettings.incompatibleResourcePacks,name,PLASTIC_FILE);
        }
        mc.gameSettings.saveOptions();mc.refreshResources();
      }
      boolean removed=false;
      ResourcePackRepository repository=mc.getResourcePackRepository();
      for(String name:oldBundles) {
        // Close inactive ZIP handles first, including on Windows. Resource
        // reload above has already moved any selected original bundle to v4.
        for(ResourcePackRepository.Entry entry:repository.getRepositoryEntriesAll())
          if(name.equals(entry.getResourcePackName()))entry.closeResourcePack();
        if(removeOriginalBundle(directory.resolve(name),PREVIOUS.get(name))) {
          removed=true;
          LegacyConsole.log.info("Removed superseded bundled texture pack {}",name);
        }
      }
      if(removed)repository.updateRepositoryEntriesAll();
    } catch (IOException error) {
      installed = true;
      LegacyConsole.log.error("Cannot install the bundled Plastic texture pack", error);
    }
  }

  private static boolean originalPreviousPack(Path directory,String name) throws IOException {
    return matchesBundle(directory.resolve(name),PREVIOUS.get(name));
  }

  private static boolean matchesBundle(Path old,String expected) throws IOException {
    if(!Files.isRegularFile(old))return false;
    try {
      byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(old));
      StringBuilder hash=new StringBuilder();
      for(byte value:digest)hash.append(String.format(java.util.Locale.ROOT,"%02x",value&255));
      return expected.equals(hash.toString());
    } catch(java.security.NoSuchAlgorithmException impossible) {throw new IllegalStateException(impossible);}
  }

  static boolean removeOriginalBundle(Path file,String expected) throws IOException {
    return matchesBundle(file,expected) && Files.deleteIfExists(file);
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

  public static boolean superseded(ResourcePackRepository.Entry entry) {
    String name=entry.getResourcePackName();
    if(!PREVIOUS.containsKey(name))return false;
    Path directory=Minecraft.getMinecraft().mcDataDir.toPath().resolve("resourcepacks");
    try {return Files.isRegularFile(directory.resolve(PLASTIC_FILE)) && originalPreviousPack(directory,name);}
    catch(IOException error){return false;}
  }

  public static String name(ResourcePackRepository.Entry entry) {
    return PLASTIC_FILE.equals(entry.getResourcePackName())
        ? "Plastic"
        : entry.getResourcePackName();
  }
}

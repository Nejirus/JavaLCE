package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;

/** Installs the versioned bundled console pack into the native resource-pack repository. */
public final class ConsoleBuiltinPacks {
  public static final String PLASTIC_FILE = "LegacyConsole-Plastic-1.11.2-v7.zip";
  public static final String LITTLEBIGPLANET_FILE="LegacyConsole-LittleBigPlanet-1.11.2-v3.zip";
  public static final String FESTIVE_FILE="LegacyConsole-Festive-1.11.2-v2.zip";
  public static final String CANDY_FILE="LegacyConsole-Candy-1.11.2-v2.zip";
  public static final String HALLOWEEN_FILE="LegacyConsole-Halloween2015-1.11.2-v2.zip";
  private static final java.util.Map<String,String> BUNDLES=new java.util.LinkedHashMap<>();
  private static final java.util.Map<String,String> NAMES=new java.util.LinkedHashMap<>();
  static {
    bundle(PLASTIC_FILE,"plastic-1.11.2-v7.zip","Plastic");
    bundle(LITTLEBIGPLANET_FILE,"littlebigplanet-1.11.2-v3.zip","LittleBigPlanet");
    bundle(FESTIVE_FILE,"festive-1.11.2-v2.zip","Festive");
    bundle(CANDY_FILE,"candy-1.11.2-v2.zip","Candy");
    bundle(HALLOWEEN_FILE,"halloween2015-1.11.2-v2.zip","Halloween 2015");
  }
  private static void bundle(String file,String resource,String name) {
    BUNDLES.put(file,resource);NAMES.put(file,name);
  }
  public static java.util.Set<String> files() {
    return java.util.Collections.unmodifiableSet(BUNDLES.keySet());
  }
  private static final java.util.Map<String,String> PREVIOUS = new java.util.LinkedHashMap<>();
  static {
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v1.zip","e24dc33df94c81f90a91c94e9284d9ab86680d91d08e3511c302d146c6e7e965");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v2.zip","de39198b7df02539f4ccc4d18bb52111fcb58724ca01733eeae8b861c7361f55");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v3.zip","371dc374bdaa03df22e3bde6ba975ec3c53ed8d92af8b5566ee46d2b3d7fc943");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v4.zip","61cb0fe27e887c1bb1e1ef70200e70bbb28596372450fd6a576c1a619b68ed21");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v5.zip","187fcb9371ae756e577dbb33fc138ac7d28b4008161920544abf73fd0f0efd89");
    PREVIOUS.put("LegacyConsole-Plastic-1.11.2-v6.zip","d5413a377c25cd48a2cfa9bd8d684e2e4a677d04f1544ad7a7099ad9e9c85922");
  }
  private static final java.util.Map<String,String> REPLACEMENTS=new java.util.HashMap<>();
  static {
    for(String name:PREVIOUS.keySet())REPLACEMENTS.put(name,PLASTIC_FILE);
    PREVIOUS.put("LegacyConsole-LittleBigPlanet-1.11.2-v2.zip","74b020d42e836a2c5005e1033ec1b59032fbb8f029095fef49719025b7d42103");REPLACEMENTS.put("LegacyConsole-LittleBigPlanet-1.11.2-v2.zip",LITTLEBIGPLANET_FILE);
    PREVIOUS.put("LegacyConsole-LittleBigPlanet-1.11.2-v1.zip","aa832fd8bdd434b78476cd24df95168fa7298b6edd0a677c8f55e0d57acb61f9");REPLACEMENTS.put("LegacyConsole-LittleBigPlanet-1.11.2-v1.zip",LITTLEBIGPLANET_FILE);
    PREVIOUS.put("LegacyConsole-Festive-1.11.2-v1.zip","c274c4632937350b3360374b7cb63f039a094862ed410b17cdee383c50a93f4f");REPLACEMENTS.put("LegacyConsole-Festive-1.11.2-v1.zip",FESTIVE_FILE);
    PREVIOUS.put("LegacyConsole-Candy-1.11.2-v1.zip","cbc9ffda2fc4a77fb260b07dbf66bf4e225554013478e593eaef1f7bcc19203c");REPLACEMENTS.put("LegacyConsole-Candy-1.11.2-v1.zip",CANDY_FILE);
    PREVIOUS.put("LegacyConsole-Halloween2015-1.11.2-v1.zip","a6a6f882619f5c85c094c356c8450506bc67ff6edd2c44649629708f848a20c9");REPLACEMENTS.put("LegacyConsole-Halloween2015-1.11.2-v1.zip",HALLOWEEN_FILE);
  }
  private static boolean installed;

  private ConsoleBuiltinPacks() {}

  public static void install() {
    Minecraft mc = Minecraft.getMinecraft();
    // Forge suppresses GameSettings.saveOptions while it is loading. Never
    // migrate/delete a selected bundle until its replacement can be saved.
    if (installed || mc.getResourcePackRepository() == null
        || net.minecraftforge.fml.client.FMLClientHandler.instance().isLoading()) return;
    Path directory = mc.mcDataDir.toPath().resolve("resourcepacks");
    try {
      boolean added=false;
      for(java.util.Map.Entry<String,String> bundle:BUNDLES.entrySet()) {
        if(Files.exists(directory.resolve(bundle.getKey())))continue;
        try (InputStream in =
            ConsoleBuiltinPacks.class.getResourceAsStream(
                "/assets/legacyconsole/packs/"+bundle.getValue())) {
          if (in == null) throw new IOException("Missing bundled pack "+bundle.getKey());
          added|=unpack(directory,bundle.getKey(),in);
        }
      }
      if(added)mc.getResourcePackRepository().updateRepositoryEntriesAll();
      installed = true;
      Path options=mc.mcDataDir.toPath().resolve("options.txt");
      java.util.List<String> saved=readSavedSelection(options);
      java.util.List<String> requested=restoreMissingSelection(
          directory,mc.gameSettings.resourcePacks,saved);
      java.util.Set<String> oldBundles=new java.util.HashSet<>();
      for(String name:PREVIOUS.keySet())
        if(originalPreviousPack(directory,name)
            || requested.contains(name) && !Files.exists(directory.resolve(name)))oldBundles.add(name);
      if (requested.stream().anyMatch(oldBundles::contains)) {
        ResourcePackRepository repository=mc.getResourcePackRepository();
        repository.updateRepositoryEntriesAll();
        java.util.List<ResourcePackRepository.Entry> selected=new java.util.ArrayList<>();
        java.util.Set<String> names=replacementSelection(requested,oldBundles);
        for(String name:names)
          for(ResourcePackRepository.Entry entry:repository.getRepositoryEntriesAll())
            if(entry.getResourcePackName().equals(name)){selected.add(entry);break;}
        repository.setRepositories(selected);
        mc.gameSettings.resourcePacks.clear();mc.gameSettings.incompatibleResourcePacks.clear();
        for(ResourcePackRepository.Entry entry:selected) {
          mc.gameSettings.resourcePacks.add(entry.getResourcePackName());
          if(entry.getPackFormat()!=3)mc.gameSettings.incompatibleResourcePacks.add(entry.getResourcePackName());
        }
        mc.gameSettings.saveOptions();
        if(!readSavedSelection(options).equals(mc.gameSettings.resourcePacks))
          throw new IOException("Pack selection was not saved; retaining the previous bundles");
        ConsoleAudio.refreshBuiltinPack(mc::refreshResources);
      }
      boolean removed=false;
      ResourcePackRepository repository=mc.getResourcePackRepository();
      for(String name:oldBundles) {
        // Close inactive ZIP handles first, including on Windows. Resource
        // reload above has already moved selected original bundles to replacements.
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
      LegacyConsole.log.error("Cannot install the bundled console texture packs", error);
    }
  }

  static java.util.Set<String> replacementSelection(java.util.List<String> requested,
      java.util.Set<String> originals) {
    java.util.Set<String> result=new java.util.LinkedHashSet<>();
    for(String name:requested)result.add(originals.contains(name)?REPLACEMENTS.get(name):name);
    return result;
  }

  /** Recover the old filename left on disk by a pre-1.14.4 startup migration. */
  static java.util.List<String> restoreMissingSelection(Path directory,
      java.util.List<String> current,java.util.List<String> saved) {
    for(String name:saved)
      if(PREVIOUS.containsKey(name) && !Files.exists(directory.resolve(name)))
        return new java.util.ArrayList<>(saved);
    return new java.util.ArrayList<>(current);
  }

  static java.util.List<String> readSavedSelection(Path options) throws IOException {
    if(!Files.isRegularFile(options))return java.util.Collections.emptyList();
    for(String line:Files.readAllLines(options,java.nio.charset.StandardCharsets.UTF_8)) {
      if(!line.startsWith("resourcePacks:"))continue;
      try {
        String[] names=new com.google.gson.Gson().fromJson(line.substring("resourcePacks:".length()),String[].class);
        return names==null?java.util.Collections.emptyList():java.util.Arrays.asList(names);
      } catch(com.google.gson.JsonParseException invalid) {
        throw new IOException("Invalid saved resource-pack selection",invalid);
      }
    }
    return java.util.Collections.emptyList();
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
    return unpack(directory,PLASTIC_FILE,in);
  }

  static boolean unpack(Path directory,String file,InputStream in) throws IOException {
    if(!BUNDLES.containsKey(file))throw new IOException("Unknown bundled texture pack "+file);
    Files.createDirectories(directory);
    Path target = directory.resolve(file);
    if (Files.exists(target)) return false;
    Path temporary = Files.createTempFile(directory, "legacy-pack-", ".tmp");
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
    try {return Files.isRegularFile(directory.resolve(REPLACEMENTS.get(name))) && originalPreviousPack(directory,name);}
    catch(IOException error){return false;}
  }

  public static String name(ResourcePackRepository.Entry entry) {
    return NAMES.getOrDefault(entry.getResourcePackName(),entry.getResourcePackName());
  }
}

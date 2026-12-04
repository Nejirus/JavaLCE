package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Installs versioned native packs, preserving the selected stack and user-edited files. */
public final class ConsoleBuiltinPacks {
  private static final Map<String,String> BUNDLES=new LinkedHashMap<>();
  private static final Map<String,String> PREVIOUS_HASHES=Map.of(
      "LegacyConsole-Plastic-1.17.1-v1.zip","8e557e02ad485722a11f3236857a15eaa6a75e93e843007e28514640402491eb",
      "LegacyConsole-LittleBigPlanet-1.17.1-v1.zip","8752b725b258c18afac4e07dea1db85208e5862119c756821113f7dc4606fd4e",
      "LegacyConsole-Halloween2015-1.17.1-v1.zip","130606fb741bf6fde63c9316d871578dbc706e5755b36d67bd7a84a0ed4bd194");
  private static final Set<String> superseded=new HashSet<>();
  static {
    BUNDLES.put("Plastic","plastic");BUNDLES.put("LittleBigPlanet","littlebigplanet");
    BUNDLES.put("Festive","festive");BUNDLES.put("Candy","candy");
    BUNDLES.put("Halloween2015","halloween2015");
  }
  private static boolean installed;
  private ConsoleBuiltinPacks() {}
  public static int revision(String slug) {
    return Set.of("plastic","littlebigplanet","halloween2015").contains(slug)?2:1;
  }
  public static String resource(String slug){return slug+"-1.17.1-v"+revision(slug)+".zip";}
  public static String filename(String title){return "LegacyConsole-"+title+"-1.17.1-v"+revision(BUNDLES.get(title))+".zip";}
  public static boolean superseded(String id){return superseded.contains(id);}

  public static void install() {
    Minecraft mc=Minecraft.getInstance();
    if(installed||mc.getResourcePackRepository()==null)return;
    Path directory=mc.gameDirectory.toPath().resolve("resourcepacks");
    try {
      var repository=mc.getResourcePackRepository();
      List<String> before=repository.getSelectedPacks().stream().map(p->p.getId()).toList();
      boolean added=unpack(directory);
      Set<String> official=new HashSet<>();
      for(var previous:PREVIOUS_HASHES.entrySet()) {
        Path old=directory.resolve(previous.getKey());
        String current=previous.getKey().replace("-v1.zip","-v2.zip");
        if(Files.isRegularFile(directory.resolve(current))&&(!Files.exists(old)||matches(old,previous.getValue()))) {
          official.add("file/"+previous.getKey());superseded.add("file/"+previous.getKey());
        }
      }
      List<String> saved=upgradeSelection(mc.options.resourcePacks,official);
      List<String> selected=upgradeSelection(before,official);
      for(String id:saved)if(!selected.contains(id))selected.add(id);
      if(added)repository.reload();
      boolean changed=!saved.equals(mc.options.resourcePacks)||!selected.equals(before);
      if(changed) {
        repository.setSelected(selected);
        mc.options.resourcePacks.clear();mc.options.resourcePacks.addAll(saved);
        mc.options.incompatibleResourcePacks.removeIf(official::contains);
        PlasticOptifine.apply(mc.options,saved);
        mc.options.save();
      }
      installed=true;
      if(changed)mc.reloadResourcePacks();
    }catch(IOException error){LegacyConsole.log.error("Cannot install PS4 texture packs",error);}
  }
  static List<String> upgradeSelection(Collection<String> input,Set<String> official) {
    LinkedHashSet<String> result=new LinkedHashSet<>();
    for(String id:input) {
      String next=official.contains(id)?id.replace("-v1.zip","-v2.zip"):id;
      result.remove(next);result.add(next); // Preserve the last selected pack's override priority.
    }
    return new ArrayList<>(result);
  }
  static boolean matches(Path path,String expected)throws IOException {
    try {
      MessageDigest digest=MessageDigest.getInstance("SHA-256");
      try(InputStream in=Files.newInputStream(path)){byte[] bytes=new byte[65536];int n;while((n=in.read(bytes))!=-1)digest.update(bytes,0,n);}
      StringBuilder hex=new StringBuilder();for(byte b:digest.digest())hex.append(String.format("%02x",b&255));
      return expected.contentEquals(hex);
    }catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
  }
  static boolean unpack(Path directory)throws IOException {
    Files.createDirectories(directory);boolean added=false;
    for(var bundle:BUNDLES.entrySet())try(InputStream in=ConsoleBuiltinPacks.class.getResourceAsStream("/assets/legacyconsole/packs/"+resource(bundle.getValue()))) {
      if(in==null)throw new IOException("Missing bundled pack "+bundle.getKey());
      added|=unpack(directory,filename(bundle.getKey()),in);
    }
    return added;
  }
  static boolean unpack(Path directory,String filename,InputStream in)throws IOException {
    Files.createDirectories(directory);Path target=directory.resolve(filename);
    if(Files.exists(target))return false;
    Path temporary=Files.createTempFile(directory,"legacy-pack-",".tmp");
    try {Files.copy(in,temporary,StandardCopyOption.REPLACE_EXISTING);Files.move(temporary,target);return true;}
    finally {Files.deleteIfExists(temporary);}
  }
}

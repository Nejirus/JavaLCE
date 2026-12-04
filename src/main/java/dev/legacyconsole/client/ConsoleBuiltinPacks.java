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
  private static final Map<String,String> PREVIOUS_HASHES=Map.ofEntries(
      Map.entry("LegacyConsole-Plastic-1.17.1-v1.zip","8e557e02ad485722a11f3236857a15eaa6a75e93e843007e28514640402491eb"),
      Map.entry("LegacyConsole-LittleBigPlanet-1.17.1-v1.zip","8752b725b258c18afac4e07dea1db85208e5862119c756821113f7dc4606fd4e"),
      Map.entry("LegacyConsole-Halloween2015-1.17.1-v1.zip","130606fb741bf6fde63c9316d871578dbc706e5755b36d67bd7a84a0ed4bd194"),
      Map.entry("LegacyConsole-Plastic-1.17.1-v2.zip","caf2fba8f2e089ce2a131c4c5aa989cf5145eb250d4799f69746c62e63f70995"),
      Map.entry("LegacyConsole-LittleBigPlanet-1.17.1-v2.zip","d92470c86498973f71d0e3ad67d11f3ffc098c204d5526ceeb6bbef949826740"),
      Map.entry("LegacyConsole-Halloween2015-1.17.1-v2.zip","066155097efc3daa1465a49870186bb0d63c83f1173fb9c7f4c61bd22b15c83a"),
      Map.entry("LegacyConsole-Candy-1.17.1-v1.zip","18a1328e1984db9ff101aefefa2af5ab41f950c57941d5ec783ec76af5e48c5a"),
      Map.entry("LegacyConsole-Festive-1.17.1-v1.zip","e33b23ff5caf49a2ca257c66929db8c3bdf9276443ce6d0748149102fcfd627a"),
      Map.entry("LegacyConsole-Plastic-1.17.1-v3.zip","27fd90b6b2a58a0bb49ccfa82a1b13910798af910978da645317877c4f011f23"),
      Map.entry("LegacyConsole-LittleBigPlanet-1.17.1-v3.zip","d7cefe65ee5abbed44914613c660c3d9fe14246112714bf676928d82ca835194"),
      Map.entry("LegacyConsole-Festive-1.17.1-v3.zip","bc8ea4635a367a58aa30b4511461df6f2e2a2014b2ad3ac8402d9fcc40d8eef2"),
      Map.entry("LegacyConsole-Candy-1.17.1-v3.zip","e3bc8d312bffd670f44faa816907bd63148eaa4dadd20e82aef44db98a85d3f2"),
      Map.entry("LegacyConsole-Halloween2015-1.17.1-v3.zip","0db33fdfe5e3dfc4205bb18b77f713ff03f17f123b7210fbf9715c9ea12dc7ce"));
  private static final Set<String> superseded=new HashSet<>();
  static {
    BUNDLES.put("Plastic","plastic");BUNDLES.put("LittleBigPlanet","littlebigplanet");
    BUNDLES.put("Festive","festive");BUNDLES.put("Candy","candy");
    BUNDLES.put("Halloween2015","halloween2015");
  }
  private static boolean installed;
  private ConsoleBuiltinPacks() {}
  public static int revision(String slug) {
    return 4;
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
        String current=replacement(previous.getKey());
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
  private static String replacement(String id) {
    for(String title:BUNDLES.keySet())for(int revision=1;revision<revision(BUNDLES.get(title));revision++) {
      String old="LegacyConsole-"+title+"-1.17.1-v"+revision+".zip";
      if(id.equals(old))return filename(title);
      if(id.equals("file/"+old))return "file/"+filename(title);
    }
    return id;
  }
  static List<String> upgradeSelection(Collection<String> input,Set<String> official) {
    LinkedHashSet<String> result=new LinkedHashSet<>();
    for(String id:input) {
      String next=official.contains(id)?replacement(id):id;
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

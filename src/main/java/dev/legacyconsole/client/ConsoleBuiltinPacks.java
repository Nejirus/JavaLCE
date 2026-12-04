package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Installs original 1.95 DLC packs as ordinary, independently selectable Java packs. */
public final class ConsoleBuiltinPacks {
  private static final Map<String,String> BUNDLES=new LinkedHashMap<>();
  static {
    BUNDLES.put("Plastic","plastic");BUNDLES.put("LittleBigPlanet","littlebigplanet");
    BUNDLES.put("Festive","festive");BUNDLES.put("Candy","candy");
    BUNDLES.put("Halloween2015","halloween2015");
  }
  private static boolean installed;
  private ConsoleBuiltinPacks() {}
  public static void install() {
    Minecraft mc=Minecraft.getInstance();
    if(installed||mc.getResourcePackRepository()==null)return;
    Path directory=mc.gameDirectory.toPath().resolve("resourcepacks");
    try {
      boolean added=unpack(directory);
      if(added)mc.getResourcePackRepository().reload();
      installed=true;
    } catch(IOException error) {LegacyConsole.log.error("Cannot install PS4 texture packs",error);}
  }
  static boolean unpack(Path directory)throws IOException {
    Files.createDirectories(directory);boolean added=false;
    for(var bundle:BUNDLES.entrySet()) {
      Path target=directory.resolve("LegacyConsole-"+bundle.getKey()+"-1.17.1-v1.zip");
      if(Files.exists(target))continue;
      try(InputStream in=ConsoleBuiltinPacks.class.getResourceAsStream("/assets/legacyconsole/packs/"+bundle.getValue()+"-1.17.1-v1.zip")) {
        if(in==null)throw new IOException("Missing bundled pack "+bundle.getKey());
        Path temporary=Files.createTempFile(directory,"legacy-pack-",".tmp");
        try {Files.copy(in,temporary,StandardCopyOption.REPLACE_EXISTING);Files.move(temporary,target);added=true;}
        finally {Files.deleteIfExists(temporary);}
      }
    }
    return added;
  }
}

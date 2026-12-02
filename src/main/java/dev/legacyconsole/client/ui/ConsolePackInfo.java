package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.ResourceLocation;

/** Optional, per-pack console catalog information; previewing does not apply the pack. */
final class ConsolePackInfo {
  private static final ResourceLocation INFO=new ResourceLocation("legacyconsole","pack_information.json");
  private static final ResourceLocation IMAGE=new ResourceLocation("legacyconsole","textures/pack_comparison.png");
  private JsonObject languages;
  BufferedImage comparison;

  static ConsolePackInfo read(IResourcePack pack) {
    ConsolePackInfo info=new ConsolePackInfo();
    if(pack.resourceExists(INFO))try(Reader reader=new InputStreamReader(pack.getInputStream(INFO),StandardCharsets.UTF_8)) {
      info.languages=new JsonParser().parse(reader).getAsJsonObject().getAsJsonObject("languages");
    } catch(IOException|RuntimeException ignored) { /* Ordinary Java packs still use pack.mcmeta. */ }
    if(pack.resourceExists(IMAGE))try(InputStream in=pack.getInputStream(IMAGE)) {
      info.comparison=ImageIO.read(in);
    } catch(IOException ignored) { /* Artwork is optional. */ }
    return info;
  }

  String text(String language,String key,String fallback) {
    if(languages==null)return fallback;
    String[] parts=language.replace('-','_').split("_");
    String nativeCode=parts[0].toLowerCase(Locale.ROOT)+"-"+(parts.length>1?parts[1].toUpperCase(Locale.ROOT):parts[0].toUpperCase(Locale.ROOT));
    JsonObject strings=languages.getAsJsonObject(nativeCode);
    if(strings==null)strings=languages.getAsJsonObject("en-EN");
    if(strings==null || !strings.has(key))return fallback;
    String value=strings.get(key).getAsString();
    return value.isEmpty()?fallback:value;
  }
}

package dev.legacyconsole.client;

import java.lang.reflect.Field;
import java.util.Collection;

/** Plastic's authored blocks use one variant; OptiFine remains optional. */
public final class PlasticOptifine {
  public static final String PACK_ID="file/LegacyConsole-Plastic-1.17.1-v4.zip";
  private PlasticOptifine() {}
  public static boolean apply(Object options,Collection<String> selected) {
    if(!selected.contains(PACK_ID)&&!selected.contains(PACK_ID.replace("-v4.zip","-v1.zip"))&&!selected.contains(PACK_ID.replace("-v4.zip","-v2.zip"))&&!selected.contains(PACK_ID.replace("-v4.zip","-v3.zip")))return false;
    for(Class<?> type=options.getClass();type!=null;type=type.getSuperclass())try {
      Field field=type.getDeclaredField("ofAlternateBlocks");
      if(field.getType()!=boolean.class)return false;
      field.setAccessible(true);
      if(!field.getBoolean(options))return false;
      field.setBoolean(options,false);return true;
    }catch(NoSuchFieldException absent) { /* Vanilla Options has no OptiFine fields. */ }
    catch(IllegalAccessException error) {throw new IllegalStateException("Cannot apply Plastic block variants",error);}
    return false;
  }
}

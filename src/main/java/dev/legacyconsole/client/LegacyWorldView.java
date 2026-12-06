package dev.legacyconsole.client;

import dev.legacyconsole.worldgen.*;
import dev.legacyconsole.network.LegacyWorldProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.world.level.Level;

/** Original LCE ocean view and 2D biome selection for a finite Overworld. */
public final class LegacyWorldView {
 private static net.minecraft.client.multiplayer.ClientLevel level;
 private static LegacyBiomeSource source;
 private static Ps4WorldSize size;
 private LegacyWorldView(){}
 public static boolean active(){return level!=null&&Minecraft.getInstance().level==level&&level.dimension()==Level.OVERWORLD&&source!=null;}
 public static boolean finiteNether(){return level!=null&&Minecraft.getInstance().level==level&&level.dimension()==Level.NETHER&&size!=null;}
 public static void clear(){if(level!=null)LegacyBiomeLookup.unbind(level.getBiomeManager());level=null;source=null;size=null;}
 public static void accept(LegacyWorldProfile profile){
  clear();var current=Minecraft.getInstance().level;if(current==null)return;
  for(var value:Ps4WorldSize.values())if(value.blocks==profile.width){level=current;size=value;if(current.dimension()==Level.OVERWORLD){source=new LegacyBiomeSource(current.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY),profile.seed,value,profile.scale);LegacyBiomeLookup.bind(current.getBiomeManager(),source);}return;}
 }
}

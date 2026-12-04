package dev.legacyconsole.client;

import java.io.IOException;
import java.util.Random;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.server.packs.resources.*;

/** PS4 1.95 0x76196b: nextInt(6), saved as SkinId; layers built at 0x761310. */
public final class Ps4VillagerSkins implements ResourceManagerReloadListener {
  private static ResourceLocation[] active;
  static int skin(UUID id) {return new Random(id.getMostSignificantBits()^id.getLeastSignificantBits()).nextInt(6);}
  @Override public void onResourceManagerReload(ResourceManager resources) {
    active=null;
    try(var base=resources.getResource(new ResourceLocation("minecraft","textures/entity/villager/villager.png"))) {
      ResourceLocation[] variants=new ResourceLocation[6];
      for(int i=0;i<variants.length;i++) {
        variants[i]=new ResourceLocation("legacyconsole","textures/ps4/villager/base_"+i+".png");
        try(var variant=resources.getResource(variants[i])) {
          if(!variant.getSourceName().equals(base.getSourceName()))return;
        }
      }
      active=variants;
    }catch(IOException absent) { /* Standard/partial packs use their native Java renderer. */ }
  }
  static ResourceLocation texture(UUID id){return active==null?null:active[skin(id)];}
  public static ResourceLocation texture(Villager villager) {
    // Java lacks PS4's saved SkinId. A UUID-seeded draw keeps the six choices
    // stable across reloads without adding entity-data packets. A higher pack
    // that overrides Java's villager base still takes priority.
    return texture(villager.getUUID());
  }
}

package dev.legacyconsole.client;

import com.google.gson.Gson;
import dev.legacyconsole.LegacyConsole;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.BedBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=LegacyConsole.ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class Ps4BedItems {
  private static final class Color {int id,rgb;String name;}
  private static final class Data {List<Color> colors;}
  private static final Data DATA;
  static {
    try(var input=Ps4BedItems.class.getResourceAsStream("/assets/legacyconsole/ps4_bed_items.json")){
      DATA=new Gson().fromJson(new InputStreamReader(input,StandardCharsets.UTF_8),Data.class);
    }catch(Exception failure){throw new ExceptionInInitializerError(failure);}
  }
  private Ps4BedItems() {}
  public static int color(int id,int layer){Color color=DATA.colors.get(id>=0&&id<16?id:0);return layer==0?dev.legacyconsole.client.ui.ConsolePackPalette.color("Bed_"+color.name,color.rgb):-1;}
  @SubscribeEvent public static void register(ColorHandlerEvent.Item event){
    Item[] items=DATA.colors.stream().map(c->Registry.ITEM.get(new ResourceLocation("minecraft",c.name+"_bed"))).toArray(Item[]::new);
    event.getItemColors().register((stack,layer)->stack.getItem() instanceof BedItem bed&&bed.getBlock() instanceof BedBlock block?color(block.getColor().getId(),layer):-1,items);
  }
}

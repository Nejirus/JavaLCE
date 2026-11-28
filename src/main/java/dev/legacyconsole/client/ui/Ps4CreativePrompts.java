package dev.legacyconsole.client.ui;

import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** PS4 UIScene_CreativeMenu::overrideTooltips (0xa36bb0). */
public final class Ps4CreativePrompts {
  public static final int OUTSIDE=-1,HOTBAR=0x15,CATALOG=0x16,NONE=-1;
  public record Actions(int cross,int square,int triangle) {}
  private Ps4CreativePrompts() {}

  public static Actions override(int section,boolean item,boolean stackable,int baseCross) {
    int cross=baseCross,triangle=NONE;
    if(section==CATALOG&&item){cross=2;if(stackable)triangle=3;}
    return new Actions(cross,18,triangle);
  }

  public static Actions actions(Slot slot,ItemStack carried,Player player,boolean outsidePanel) {
    int section=slot==null||!slot.isActive()?OUTSIDE:slot.index<CreativePage.SIZE?CATALOG:HOTBAR;
    ItemStack stack=section==OUTSIDE?ItemStack.EMPTY:slot.getItem();
    int cross=NONE;
    if(section==HOTBAR) {
      if(carried.isEmpty()) {if(!stack.isEmpty()&&slot.mayPickup(player))cross=stack.getCount()>1?3:2;}
      else if(slot.mayPlace(carried)) {
        boolean same=!stack.isEmpty()&&ItemStack.isSame(stack,carried)&&ItemStack.tagMatches(stack,carried);
        if(!stack.isEmpty()&&!same){if(slot.mayPickup(player))cross=12;}
        else {
          int remaining=slot.getMaxStackSize(carried)-(same?stack.getCount():0);
          if(remaining>0)cross=carried.getCount()>1?(remaining>=carried.getCount()?8:6):5;
        }
      }
    }
    if(section==OUTSIDE&&outsidePanel&&!carried.isEmpty())cross=carried.getCount()>1?11:9;
    return override(section,!stack.isEmpty(),stack.isStackable(),cross);
  }

  public static String label(int action) {
    return Ps4UiArt.text(switch(action){case 1->"ded2ef45";case 2->"3d8502af";case 3->"1d6a6d67";
      case 5->"987f8d08";case 6->"b3a67e6d";case 8->"9a298990";case 9->"92835202";
      case 11->"8dfd872a";case 12->"86ab3498";case 18->"9f741e39";default->throw new IllegalArgumentException("Creative action "+action);});
  }
  public static String[] prompts(Slot slot,ItemStack carried,Player player,boolean outsidePanel) {
    var actions=actions(slot,carried,player,outsidePanel);var out=new ArrayList<String>();
    if(actions.cross()!=NONE)Collections.addAll(out,"cross",label(actions.cross()));
    Collections.addAll(out,"square",label(actions.square()));
    if(actions.triangle()!=NONE)Collections.addAll(out,"triangle",label(actions.triangle()));
    Collections.addAll(out,"circle",label(1));return out.toArray(String[]::new);
  }
}

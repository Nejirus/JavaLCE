package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.world.gen.*;

/** LegacyFlatWorldScreen's reversed layer list and mutations on the 1.11 generator format. */
final class FlatWorldModel {
  FlatGeneratorInfo info;
  FlatWorldModel(String preset) {preset(preset);}
  void preset(String value) {
    info=FlatGeneratorInfo.createFlatGeneratorFromString(value);
    if(info==null)info=FlatGeneratorInfo.getDefaultFlatGenerator();
    info.updateLayers();
  }
  int size() {return info.getFlatLayers().size();}
  int height() {return info.getFlatLayers().stream().mapToInt(FlatLayerInfo::getLayerCount).sum();}
  FlatLayerInfo layer(int topIndex) {return info.getFlatLayers().get(size()-1-topIndex);}
  int available(int topIndex,boolean edit) {return 256-height()+(edit?layer(topIndex).getLayerCount():0);}
  void put(int topIndex,boolean edit,int height,Block block,int metadata) {
    if(height<1 || height>available(topIndex,edit) || block==null)throw new IllegalArgumentException("Layer exceeds the 256-block world height");
    FlatLayerInfo layer=new FlatLayerInfo(3,height,block,metadata);
    if(edit)info.getFlatLayers().set(size()-1-topIndex,layer);
    else info.getFlatLayers().add(size()-topIndex,layer);
    info.updateLayers();
  }
  boolean remove(int topIndex) {
    if(size()<=1)return false;
    info.getFlatLayers().remove(size()-1-topIndex);info.updateLayers();return true;
  }
  void move(int from,int to) {
    if(from<0 || to<0 || from>=size() || to>=size())return;
    Collections.swap(info.getFlatLayers(),size()-1-from,size()-1-to);info.updateLayers();
  }
  void toggle(String feature) {
    Map<String,Map<String,String>> features=info.getWorldFeatures();
    if(features.containsKey(feature))features.remove(feature);
    else features.put(feature,new HashMap<>());
  }
  String preset() {info.updateLayers();return info.toString();}
}

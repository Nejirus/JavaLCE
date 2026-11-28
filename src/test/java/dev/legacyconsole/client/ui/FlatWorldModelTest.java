package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;
import net.minecraft.init.*;
import net.minecraft.world.gen.*;
import org.junit.*;

public class FlatWorldModelTest {
  @BeforeClass public static void registry() {Bootstrap.register();}
  @Test public void editingAndReorderingRetainBottomToTopSerializationAndMetadata() {
    FlatWorldModel m=new FlatWorldModel("3;minecraft:bedrock,2*minecraft:dirt,minecraft:grass;1;village(size=3)");
    assertSame(Blocks.GRASS,m.layer(0).getLayerMaterial().getBlock());
    m.put(0,true,4,Blocks.WOOL,14);m.put(1,false,3,Blocks.SAND,1);m.move(0,1);
    FlatGeneratorInfo parsed=FlatGeneratorInfo.createFlatGeneratorFromString(m.preset());
    assertEquals(10,m.height());assertEquals(4,parsed.getFlatLayers().size());
    assertEquals(14,Blocks.WOOL.getMetaFromState(m.layer(1).getLayerMaterial()));
    assertEquals("3",parsed.getWorldFeatures().get("village").get("size"));
    assertEquals(1,parsed.getBiome());
  }
  @Test public void maximumHeightRejectsOverflowWithoutPartialChanges() {
    FlatWorldModel m=new FlatWorldModel("3;256*minecraft:stone;1;");String before=m.preset();
    try {m.put(0,false,1,Blocks.DIRT,0);fail();}catch(IllegalArgumentException expected){}
    assertEquals(before,m.preset());assertEquals(256,m.available(0,true));
    m.put(0,true,255,Blocks.STONE,0);m.put(0,false,1,Blocks.GRASS,0);assertEquals(256,m.height());
  }
  @Test public void biomeFeatureEditsRoundTripAndRemovingLastLayerIsRejected() {
    FlatWorldModel m=new FlatWorldModel("3;minecraft:bedrock;2;village");assertFalse(m.remove(0));
    m.info.setBiome(12);m.toggle("village");m.toggle("decoration");m.toggle("lake");
    FlatGeneratorInfo parsed=FlatGeneratorInfo.createFlatGeneratorFromString(m.preset());
    assertEquals(12,parsed.getBiome());assertFalse(parsed.getWorldFeatures().containsKey("village"));
    assertTrue(parsed.getWorldFeatures().containsKey("decoration"));assertTrue(parsed.getWorldFeatures().containsKey("lake"));
  }
  @Test public void draftDoesNotMutateAnotherEditorOrPreset() {
    String preset="3;minecraft:bedrock,2*minecraft:dirt,minecraft:grass;1;village";
    FlatWorldModel a=new FlatWorldModel(preset),b=new FlatWorldModel(preset);a.remove(0);
    assertEquals(3,b.size());assertEquals(preset,b.preset());assertEquals(2,a.size());
  }
}

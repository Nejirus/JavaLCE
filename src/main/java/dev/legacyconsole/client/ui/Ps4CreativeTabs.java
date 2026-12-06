package dev.legacyconsole.client.ui;

/** Selected-tab geometry follows the authored PS4 scene, including pack overrides. */
final class Ps4CreativeTabs {
 static final String[] ICONS={"structures","decoration","Redstone_and_Transport","Materials","food","tools","brewing","misc"};
 private Ps4CreativeTabs(){}
 static float[] selected(Ps4MenuArt.Scene scene,int tab){
  var selected=scene.groups.get("CreativeTabs");
  var first=icon(scene,0);var target=icon(scene,tab);
  float dx=target.matrix[4]-first.matrix[4],dy=target.matrix[5]-first.matrix[5];
  var frame=selected.get(0).matrix;var glyph=selected.get(1).matrix;
  // CreativeMenu1080 Misc frame uses X=839, not seven equal 120-unit strides.
  // Its icon inset is 26 rather than 25, so the icon stays on the existing column.
  float edge=tab==ICONS.length-1?1:0;
  return new float[]{frame[4]+dx-edge,frame[5]+dy,glyph[4]+dx,glyph[5]+dy};
 }
 private static Ps4MenuArt.Node icon(Ps4MenuArt.Scene scene,int tab){
  String name="skinHDGraphicsInGame:icon_"+ICONS[tab];
  return scene.groups.get("BackgroundPanel").stream().filter(n->n.widget.equals(name)).findFirst().orElseThrow();
 }
}

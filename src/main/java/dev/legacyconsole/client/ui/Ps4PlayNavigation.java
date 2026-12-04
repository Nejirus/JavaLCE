package dev.legacyconsole.client.ui;


/** Independent Load, Create and Join lists from LoadCreateJoinMenu1080. */
final class Ps4PlayNavigation {
  final int[] count = new int[3], selected = new int[3], first = new int[3];
  int tab;
  int rows = 6;
  Ps4PlayNavigation(int initial) { tab = Math.max(0, Math.min(2, initial)); }
  void update(int worlds, int packs, int games) {
    count[0]=worlds; count[1]=packs; count[2]=games;
    for(int i=0;i<3;i++) {
      selected[i]=Math.max(0,Math.min(selected[i],count[i]-1));
      first[i]=Math.max(0,Math.min(first[i],Math.max(0,count[i]-rows)));
    }
    reveal();
  }
  private void reveal() {
    if(selected[tab]<first[tab])first[tab]=selected[tab];
    if(selected[tab]>=first[tab]+rows)first[tab]=selected[tab]-rows+1;
  }
  boolean select(int index) {
    int before=selected[tab];
    selected[tab]=Math.max(0,Math.min(index,count[tab]-1));reveal();
    return before!=selected[tab];
  }
  boolean move(int delta) { return select(selected[tab]+delta); }
  boolean page(int direction) { return move(direction*rows); }
  void switchTab(int delta) { tab=Math.floorMod(tab+delta,3);reveal(); }
  int id() { return 100+selected[tab]; }
  boolean canScrollUp() { return first[tab] > 0; }
  boolean canScrollDown() { return first[tab] + rows < count[tab]; }

  /** FJ_List's bottom-aligned 48x33 arrow pair, in the requested Down/Up order. */
  static float[] arrowBounds(float[] list, float scale, boolean up) {
    return new float[] {list[0]+list[2]-(up?48:96)*scale,
        list[1]+list[3]-33*scale,48*scale,33*scale};
  }
}

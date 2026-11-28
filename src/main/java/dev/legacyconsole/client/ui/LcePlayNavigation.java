package dev.legacyconsole.client.ui;

/** FJ_ButtonList: independent child focus, five visible rows, bounded and paged scrolling. */
final class LcePlayNavigation {
  final int[] count={1,0}, selected={0,0}, first={0,0};
  int column;
  private final int rows;

  LcePlayNavigation(int rows,int preferredColumn) {
    this.rows=rows;column=preferredColumn==1?1:0;
  }
  void update(int worlds,int games) {
    count[0]=Math.max(0,worlds)+1;count[1]=Math.max(0,games);
    for(int c=0;c<2;c++)clamp(c);
    if(count[column]==0)column=0;
  }
  private void clamp(int c) {
    selected[c]=Math.max(0,Math.min(selected[c],count[c]-1));
    first[c]=Math.max(0,Math.min(first[c],Math.max(0,count[c]-rows)));
    if(selected[c]<first[c])first[c]=selected[c];
    if(selected[c]>=first[c]+rows)first[c]=selected[c]-rows+1;
  }
  boolean select(int c,int index) {
    if(c<0 || c>1 || count[c]==0)return false;
    int oldColumn=column,oldIndex=selected[column];
    column=c;selected[c]=Math.max(0,Math.min(index,count[c]-1));clamp(c);
    return column!=oldColumn || selected[c]!=oldIndex;
  }
  boolean switchColumn() {return select(1-column,selected[1-column]);}
  boolean move(int delta) {return select(column,selected[column]+delta);}
  boolean page(int direction) {
    int index=selected[column],top=first[column];
    int next=direction<0?(index>top?top:index-rows)
        :(index<top+rows-1?top+rows-1:index+rows);
    return select(column,next);
  }
  int id() {return id(column,selected[column]);}
  static int id(int column,int index) {return 100+index*2+column;}
}

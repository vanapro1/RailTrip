package railtrip;
public final class Route {
 public enum Cell { OPEN, CUT, SOLID, WATER, RAIL, PROTECTED }
 public static boolean allowed(Cell floor,Cell feet,Cell head,Cell top,boolean middle){
  return floor!=Cell.PROTECTED && floor!=Cell.RAIL &&
   (feet==Cell.OPEN||feet==Cell.CUT||middle&&feet==Cell.RAIL) &&
   (head==Cell.OPEN||head==Cell.CUT) && (top==Cell.OPEN||top==Cell.CUT);
 }
 // Relative surface height. Large cliffs are bridged or tunnelled.
 public static int grade(int incoming,int surface,int beyond){
  if(surface>0 && surface<=6 && incoming>=0)return 1;
  if(surface<0 && beyond<0)return -1;
  return 0;
 }
 public static int plan(int incoming,int[] heights){
  int result=grade(incoming,heights[0],heights[1]);
  // Keep the deck at the near bank if terrain recovers within 12 cells.
  if(result<0){
   for(int i=1;i<heights.length;i++)if(heights[i]>=0)return 0;
  }
  // Ignore a lone bump and climb early only for a sustained steep slope.
  if(result>0&&heights[0]==1&&heights[1]<=0)return 0;
  if(result==0&&incoming>=0&&heights[0]==0&&heights[1]>=2&&heights[1]<=5&&heights[2]>=2)return 1;
  return result;
 }
 public static int incline(int incoming,int outgoing){
  if(incoming<0&&outgoing>0)throw new IllegalArgumentException("single-block valley");
  return incoming<0?-1:outgoing>0?1:0;
 }
 public static boolean bridge(Cell floor){return floor!=Cell.SOLID;}
}




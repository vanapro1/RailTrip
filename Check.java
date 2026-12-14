import railtrip.Route;
import static railtrip.Route.Cell.*;
class Check {
 static int count;
 static void check(boolean ok){if(!ok)throw new AssertionError(count);count++;}
 static void profile(String name,int start,int[] heights,int expected){
  int y=start,prev=0;
  var log=new StringBuilder();
  for(int i=0;i<heights.length;i++){
   int[] view=new int[6];
   for(int j=0;j<6;j++)view[j]=heights[Math.min(i+j,heights.length-1)]-y;
   int grade=Route.plan(prev,view);
   check(Math.abs(grade)<=1);
   Route.incline(prev,grade);
   prev=grade;y+=grade;
   log.append(y+" ");
  }
  System.out.println(name+" "+log);
  check(y==expected);
 }
 public static void main(String[] args){
  check(Route.allowed(SOLID,RAIL,OPEN,OPEN,true));
  check(Route.allowed(OPEN,OPEN,OPEN,OPEN,true)&&Route.bridge(OPEN));
  check(Route.allowed(WATER,OPEN,OPEN,OPEN,true)&&Route.bridge(WATER));
  check(Route.allowed(SOLID,CUT,CUT,CUT,true));
  check(Route.allowed(SOLID,CUT,CUT,CUT,false));
  check(!Route.allowed(SOLID,RAIL,OPEN,OPEN,false));
  check(!Route.allowed(PROTECTED,OPEN,OPEN,OPEN,true));
  check(!Route.allowed(SOLID,OPEN,PROTECTED,OPEN,true));
  check(!Route.allowed(SOLID,WATER,OPEN,OPEN,true));
  check(!Route.bridge(SOLID));
  int bridges=0;
  for(int n=0;n<100;n++){
   var f=n==4?OPEN:n>=20&&n<60?WATER:SOLID;
   check(Route.allowed(f,OPEN,OPEN,OPEN,true));
   if(Route.bridge(f))bridges++;
  }
  check(bridges==41);
  check(Route.grade(0,1,1)==1);
  check(Route.grade(1,1,2)==1);
  check(Route.grade(0,-1,-2)==-1);
  check(Route.grade(-1,-1,-1)==-1);
  check(Route.grade(0,-1,0)==0);
  check(Route.grade(0,-2,-2)==-1);
  check(Route.grade(0,2,2)==1);
  check(Route.grade(-1,1,1)==0);
  check(Route.incline(-1,-1)==-1);
  check(Route.incline(1,-1)==0);
  check(Route.incline(1,1)==1);
  check(Route.incline(-1,0)==-1);
  int y=0,previous=0;
  int[] ground={0,1,2,3,3,2,1,0,0,-1,0,0};
  for(int i=1;i<ground.length-1;i++){
   int h=Route.grade(previous,ground[i]-y,ground[i+1]-y);
   Route.incline(previous,h);
   y+=h;previous=h;
   check(y==(i==9?0:ground[i]));
  }
  profile("cliff",12,new int[16],0);
  profile("mountain",0,new int[]{0,1,2,3,4,5,6,6,6,4,2,0,0,0,0,0,0},0);
  profile("tunnel",0,new int[]{20,20,20,20,20,20,20,20,20,20,20,0,0,0},0);
  profile("hole",0,new int[]{0,-10,0,0},0);
  profile("river",4,new int[]{2,1,0,0,0,0,0,0,0,1,2,2,2},2);
  profile("tunnel descent",8,new int[]{30,30,30,30,30,30,30,1,1,1,1,1,1,1,1,1},1);
  for(int width=1;width<=12;width++)for(int depth=1;depth<=12;depth++){
   int[] view=new int[13];
   java.util.Arrays.fill(view,0,width,-depth);
   check(Route.plan(0,view)==0);
  }
  int[] longSlope=new int[13];java.util.Arrays.fill(longSlope,-3);
  check(Route.plan(0,longSlope)==-1);
  System.out.println(count+" checks OK");
 }
}




package railtrip;
import java.nio.file.*;
import java.util.Properties;
public final class Options {
 public static final String[] keys={"speed","terrain","trees","mobs","bridges","tunnels","lights","fences","preview","sparks"};
 public static final int[] sizes={3,2,2,2,2,2,5,5,3,2};
 private static final int[] defaults={1,1,1,1,1,1,0,4,1,0};
 private static final Path file=Path.of("config","railtrip.properties");
 private static volatile int[] values=defaults.clone();
 static {
  if(Files.isRegularFile(file))try(var in=Files.newInputStream(file)){
   Properties p=new Properties();p.load(in);
   for(int i=0;i<keys.length;i++){
    int v=Integer.parseInt(p.getProperty(keys[i],""+defaults[i]));
    if(v>=0&&v<sizes[i])values[i]=v;
   }
  }catch(Exception e){System.err.println("RailTrip: "+e);}
 }
 public static int get(int i){return values[i];}
 public static boolean on(int i){return get(i)>0;}
 public static synchronized void change(int i){
  int[] a=values.clone();
  if(i<0)a=defaults.clone();else a[i]=(a[i]+1)%sizes[i];
  values=a;
  Properties p=new Properties();
  for(int j=0;j<a.length;j++)p.setProperty(keys[j],""+a[j]);
  try{Files.createDirectories(file.getParent());try(var out=Files.newOutputStream(file)){p.store(out,"RailTrip 1.6.1");}}
  catch(Exception e){System.err.println("RailTrip: "+e);}
 }
}

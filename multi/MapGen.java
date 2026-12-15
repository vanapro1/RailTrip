import net.fabricmc.mappingio.*;
import net.fabricmc.mappingio.tree.*;
import net.fabricmc.mappingio.adapter.*;
import net.fabricmc.mappingio.format.*;
import java.util.*;
import java.util.zip.*;
import java.nio.file.*;
import java.io.*;
class MapGen{
 public static void main(String[] args)throws Exception{
  var tree=new MemoryMappingTree();
  MappingReader.read(Path.of("mappings.txt"),new MappingNsRenamer(tree,Map.of("source","named","target","official")));
  System.out.println(tree.getSrcNamespace()+" "+tree.getDstNamespaces());
  try(var z=new ZipFile("inter.jar")){
   var stream=z.getInputStream(z.getEntry("mappings/mappings.tiny"));
   MappingReader.read(new InputStreamReader(stream),tree);
  }
  System.out.println(tree.getSrcNamespace()+" "+tree.getDstNamespaces());
  try(var w=MappingWriter.create(Path.of("all.tiny"),MappingFormat.TINY_2_FILE)){tree.accept(w);}
 }
}

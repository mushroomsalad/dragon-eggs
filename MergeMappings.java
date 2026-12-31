import java.nio.file.*;import java.util.*;
import net.fabricmc.mappingio.*;import net.fabricmc.mappingio.tree.*;import net.fabricmc.mappingio.format.*;import net.fabricmc.mappingio.adapter.*;
public class MergeMappings {
 public static void main(String[] args)throws Exception {
  var merged=new MemoryMappingTree();
  MappingReader.read(Path.of("intermediary.tiny"),merged);
  var switched=new MappingSourceNsSwitch(merged,"official");
  var renamer=new MappingNsRenamer(switched,Map.of("source","named","target","official"));
  MappingReader.read(Path.of("server_mappings.txt"),renamer);
  System.out.println(merged.getSrcNamespace()+" -> "+merged.getDstNamespaces()+" ("+merged.getClasses().size()+" classes)");
  try(var writer=MappingWriter.create(Path.of("combined.tiny"),MappingFormat.TINY_2_FILE)){merged.accept(writer,VisitOrder.createByName());}
 }
}

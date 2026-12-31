import java.nio.file.*;import java.util.*;
import net.fabricmc.mappingio.*;import net.fabricmc.mappingio.tree.*;import net.fabricmc.mappingio.format.*;import net.fabricmc.mappingio.adapter.*;
public class MappingPrep {
 public static void main(String[] args)throws Exception{
  var pro=Path.of("server_mappings.txt"); System.out.println(MappingReader.getNamespaces(pro));
  var mojang=new MemoryMappingTree(); MappingReader.read(pro,mojang);System.out.println(mojang.getSrcNamespace()+" -> "+mojang.getDstNamespaces());
  try(var writer=MappingWriter.create(Path.of("named-to-obf.tiny"),MappingFormat.TINY_2_FILE)){mojang.accept(writer,VisitOrder.createByName());}
 }
}

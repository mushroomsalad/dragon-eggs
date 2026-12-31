import java.nio.file.*;import java.util.*;import java.util.stream.*;
import net.fabricmc.tinyremapper.*;import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;
public class RemapMod {
 public static void main(String[] args)throws Exception{
  var remapper=TinyRemapper.newRemapper().withMappings(TinyUtils.createTinyMappingProvider(Path.of("combined.tiny"),"named","intermediary")).extension(new MixinExtension()).build();
  Path input=Path.of("dev-mod.jar"), output=Path.of("salad-dragon-eggs-1.0.0-beta.4+1.21.1-PRIVATE.jar");
  List<Path> cp=new ArrayList<>();cp.add(Path.of("named-game.jar"));cp.add(Path.of("api/object-named.jar"));
  try(var paths=Files.walk(Path.of("META-INF/libraries"))){paths.filter(p->p.toString().endsWith(".jar")).forEach(cp::add);}
  try(var paths=Files.list(Path.of("lib"))){paths.filter(p->p.toString().endsWith(".jar")&&!p.toString().contains("fabric-api-")).forEach(cp::add);}
  try(var out=new OutputConsumerPath.Builder(output).build()){
   out.addNonClassFiles(input);remapper.readClassPath(cp.toArray(Path[]::new));remapper.readInputs(input);remapper.apply(out);
  }finally{remapper.finish();}
 }
}

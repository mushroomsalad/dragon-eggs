import java.nio.file.*;
import java.util.*;
import net.fabricmc.tinyremapper.*;
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;
public class RemapDragon {
 public static void main(String[] args)throws Exception{
  var t=Path.of(args[0]);
  var remapper=TinyRemapper.newRemapper().withMappings(TinyUtils.createTinyMappingProvider(t.resolve("1.20.1/fabric.tiny"),"named","intermediary")).extension(new MixinExtension()).build();
  Path input=Path.of("dist/named.jar"), output=Path.of("dist/salad-dragon-eggs-1.0.0-beta.5+1.20.1-fabric-PRIVATE.jar");
  List<Path> cp=new ArrayList<>();cp.add(t.resolve("1.20.1/named.jar")); cp.add(t.resolve("fabric-loader-0.16.14.jar"));
  for(String dir:List.of("1.20.1/META-INF/libraries","fapi120-named","fabric-runtime")){try(var paths=Files.walk(t.resolve(dir))){paths.filter(p->p.toString().endsWith(".jar")).forEach(cp::add);}}
  try(var out=new OutputConsumerPath.Builder(output).build()){
   out.addNonClassFiles(input);remapper.readClassPath(cp.toArray(Path[]::new));remapper.readInputs(input);remapper.apply(out);
  }finally{remapper.finish();}
 }
}

import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
/** Apply the exact public access Forge's shipped AT declares, for local compile only. */
public class ForgeAccess {
 private static final Set<String> TARGETS=Set.of("net/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier","net/minecraft/world/item/CreativeModeTab$Output","net/minecraft/world/item/CreativeModeTab$TabVisibility");
 private static int access(int flags){return (flags & ~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED))|Opcodes.ACC_PUBLIC;}
 public static void main(String[] args)throws Exception{
  try(var z=new ZipFile("named-game.jar")){for(var e:Collections.list(z.entries())){if(!e.getName().endsWith(".class"))continue;var className=e.getName().substring(0,e.getName().length()-6);if(!(className.startsWith("net/minecraft/world/level/block/entity/BlockEntityType")||className.startsWith("net/minecraft/world/item/CreativeModeTab")))continue;
    var cr=new ClassReader(z.getInputStream(e));var cw=new ClassWriter(0);cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public void visit(int version,int a,String n,String signature,String superName,String[] interfaces){super.visit(version,TARGETS.contains(n)?access(a):a,n,signature,superName,interfaces);}public void visitInnerClass(String n,String outer,String inner,int a){super.visitInnerClass(n,outer,inner,TARGETS.contains(n)?access(a):a);}},0);
    var out=Path.of("forge-access-only",e.getName());Files.createDirectories(out.getParent());Files.write(out,cw.toByteArray());
  }}
 }
}

package salad.eggs;
import java.util.*;
import java.nio.file.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.slf4j.LoggerFactory;
public final class Eggs {
 public enum Shade {
  BLACK("Black",0xff55ff), AMETHYST("Amethyst",0xff55ff), PEARL("Pearl",0xff55ff),
  CRIMSON("Ruby",0xff55ff), GOLDEN("Golden",0xff55ff), NETHERITE("Netherite",0xff55ff);
  public final String title; public final int rgb;
  Shade(String t,int c){title=t;rgb=c;}
  public String key(){return "salad_eggs:"+name().toLowerCase(Locale.ROOT);}
 }
 public static Shade pick(int i){
  if(i<0||i>=400) throw new IllegalArgumentException();
  return i<200?Shade.BLACK:i<300?Shade.AMETHYST:i<350?Shade.PEARL:i<375?Shade.CRIMSON:i<391?Shade.GOLDEN:Shade.NETHERITE;
 }
 public static String label(Shade s){return s==Shade.BLACK?"Dragon Egg":s.title+" Dragon Egg";}
 public static ItemStack create(Shade s,String number){
  var egg=new ItemStack(s==Shade.BLACK?Items.DRAGON_EGG:Trophy.items.get(s));
  // Modern ITEM_MODEL did not exist on 1.21.1. Colored variants have independent block items.
  // The first egg remains a real vanilla dragon egg, identified only by our private marker.
  if(s==Shade.BLACK){var tag=new CompoundTag();tag.putBoolean("salad_eggs_black",true);egg.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));}
  egg.set(DataComponents.ITEM_NAME,Component.literal(label(s)).withColor(s.rgb));
  egg.set(DataComponents.LORE,new ItemLore(List.of(Component.literal("Dragon generation  ").withColor(0xaaa4c0).append(Component.literal("#"+number).withColor(0xffdb8c)))));
  return egg;
 }
 static String serial(ServerLevel level){
  Path p=level.getServer().getWorldPath(LevelResource.ROOT).resolve("salad-eggs-counter.txt");
  try{
   long n=Files.exists(p)?Math.addExact(Long.parseLong(Files.readString(p).trim()),1):1;
   var tmp=Files.createTempFile(p.getParent(),"salad-egg-", ".tmp");
   Files.writeString(tmp,Long.toString(n));Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
   return Long.toString(Math.addExact(n,1));
  }catch(Exception e){LoggerFactory.getLogger("SaladEggs").error("Cannot save rematch counter",e);return "?";}
 }
 public static void award(ServerLevel l,BlockPos base,boolean repeat){
  Shade s=repeat?pick(l.getRandom().nextInt(400)):Shade.BLACK;
  String n=repeat?serial(l):"1";
  var stack=create(s,n);var block=Trophy.blocks.get(s);
  // Prefer the first open, supported cell above the actual pillar, even under a roof.
  for(int radius=0;radius<=8;radius++){
   for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
    if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
    var column=base.offset(dx,0,dz);
    for(int y=radius==0?4:1;y<=(radius==0?l.getMaxBuildHeight()-1-base.getY():16);y++){
     var pos=column.above(y);
     if(!l.isInWorldBounds(pos)||!l.getWorldBorder().isWithinBounds(pos)||!l.isEmptyBlock(pos))continue;
     var floor=l.getBlockState(pos.below());
     if(!(floor.getBlock() instanceof Trophy)&&!floor.is(net.minecraft.world.level.block.Blocks.DRAGON_EGG)
       &&!floor.isFaceSturdy(l,pos.below(),net.minecraft.core.Direction.UP))continue;
     if(!l.setBlockAndUpdate(pos,block.defaultBlockState()))continue;
     block.setPlacedBy(l,pos,block.defaultBlockState(),null,stack);
     LoggerFactory.getLogger("SaladEggs").info("Generation #{} {} at {}",n,s,pos);
     return;
    }
   }
  }
  // Extreme obstruction. Preserve one recoverable stack rather than overwrite a block.
  var safe=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,base.offset(10,0,0));
  var fallback=new ItemEntity(l,safe.getX()+.5,safe.getY()+.25,safe.getZ()+.5,stack,0,0,0);
  fallback.setUnlimitedLifetime();l.addFreshEntity(fallback);
  LoggerFactory.getLogger("SaladEggs").warn("Fountain blocked. Recovery item #{} at {}",n,safe);
 }
 public static Shade shade(ItemStack stack){
  if(stack.is(Items.DRAGON_EGG)){
   var custom=stack.get(DataComponents.CUSTOM_DATA);
   return custom!=null && custom.copyTag().getBoolean("salad_eggs_black")?Shade.BLACK:null;
  }
  for(var s:Shade.values())if(s!=Shade.BLACK && Trophy.items.get(s)!=null && stack.is(Trophy.items.get(s)))return s;
  return null;
 }
 public static ItemStack recovery(Shade s){return create(s,"?");}
}

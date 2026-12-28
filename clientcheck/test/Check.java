package test;
import salad.eggs.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.component.DataComponents;
public class Check {
 public static void run(net.minecraft.server.level.ServerLevel l){
  for(var s:Eggs.Shade.values()){
   var b=Trophy.blocks.get(s).defaultBlockState();
   if(b.getSoundType()!=Blocks.SNIFFER_EGG.defaultBlockState().getSoundType())throw new AssertionError(s);
   var st=Eggs.create(s,"7");
   boolean safe=s==Eggs.Shade.NETHERITE;
   if(!st.get(DataComponents.ITEM_MODEL).toString().equals(s.key())||Eggs.shade(st)!=s||!st.getHoverName().getString().equals(Eggs.label(s))||!st.get(DataComponents.LORE).lines().getFirst().getString().endsWith("#7"))throw new AssertionError(st);
   var item=new ItemEntity(l,0,70,0,st);
   if(item.fireImmune()!=safe||st.canBeHurtBy(l.damageSources().lava())==safe||st.canBeHurtBy(l.damageSources().inFire())==safe)throw new AssertionError(s+" fire");
   if(safe&&(item.hurtServer(l,l.damageSources().lava(),100)||item.hurtServer(l,l.damageSources().inFire(),100)||!item.isAlive()))throw new AssertionError("burned");
   System.out.println("CHECK "+s+" "+st.getHoverName()+" fire immune "+item.fireImmune()+" sound "+b.getSoundType().getStepSound());
  }
 }
}

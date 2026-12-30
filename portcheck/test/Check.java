package test;
import salad.eggs.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.component.DataComponents;
public class Check {
 public static void run(net.minecraft.server.level.ServerLevel l){
  for(String id:new String[]{"amethyst_egg","pearl_egg","crimson_egg","golden_egg","netherite_egg","all_eggs"}){
   var loaded=l.getServer().getAdvancements().get(net.minecraft.resources.Identifier.parse("salad_eggs:"+id));
   if(loaded==null)throw new AssertionError("Missing advancement "+id);
  }
  System.out.println("CHECK all six advancements registered");
  var base=new net.minecraft.core.BlockPos(0,100,0);l.getChunk(base);
  l.setBlockAndUpdate(base.above(3),Blocks.STONE.defaultBlockState());
  l.removeBlock(base.above(4),false);l.removeBlock(base.above(5),false);
  Eggs.award(l,base,false);Eggs.award(l,base,true);
  for(int i=0;i<2;i++){
   var pos=base.above(4+i);
   if(!(l.getBlockState(pos).getBlock() instanceof Trophy t)||!(l.getBlockEntity(pos) instanceof Trophy.Storage stored))throw new AssertionError("placed reward "+i);
   var state=l.getBlockState(pos);var st=stored.item();var lore=st.get(DataComponents.LORE).lines().getFirst().getString();
   if(!lore.endsWith("#"+(i+1)) || Eggs.shade(st)!=t.shade || (i==0 && t.shade!=Eggs.Shade.BLACK))throw new AssertionError("reward lore "+lore);
   var dropped=net.minecraft.world.level.block.Block.getDrops(state,l,pos,stored,null,net.minecraft.world.item.ItemStack.EMPTY);
   if(dropped.size()!=1||!net.minecraft.world.item.ItemStack.isSameItemSameComponents(st,dropped.getFirst()))throw new AssertionError("drop did not preserve lore");
   System.out.println("CHECK placed reward "+i+" "+t.shade+" "+lore+" drop preserves components");
  }
  for(var s:Eggs.Shade.values()){
   var b=Trophy.blocks.get(s).defaultBlockState();
   if(!b.getSounds().equals(Blocks.SNIFFER_EGG.defaultBlockState().getSounds()))throw new AssertionError(s);
   var st=Eggs.create(s,"7");
   boolean safe=s==Eggs.Shade.NETHERITE;
   if(!st.get(DataComponents.ITEM_MODEL).toString().equals(s.key())||Eggs.shade(st)!=s||!st.getHoverName().getString().equals(Eggs.label(s))||!st.get(DataComponents.LORE).lines().getFirst().getString().endsWith("#7"))throw new AssertionError(st);
   var item=new ItemEntity(l,0,70,0,st);
   if(item.fireImmune()!=safe||st.canBeHurtBy(l.damageSources().lava())==safe||st.canBeHurtBy(l.damageSources().inFire())==safe)throw new AssertionError(s+" fire");
   if(safe&&(item.hurtServer(l,l.damageSources().lava(),100)||item.hurtServer(l,l.damageSources().inFire(),100)||!item.isAlive()))throw new AssertionError("burned");
   System.out.println("CHECK "+s+" "+st.getHoverName()+" fire immune "+item.fireImmune()+" sound "+b.getSounds());
  }
 }
}

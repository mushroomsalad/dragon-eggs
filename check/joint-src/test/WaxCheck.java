package test;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import salad.waxedeggs.WaxBlocks;
public class WaxCheck {
 static void ok(boolean result,String msg){if(!result)throw new AssertionError(msg);System.out.println("PASS "+msg);}
 public static void run(net.minecraft.server.level.ServerLevel l) {
  try {
   var p=new net.minecraft.server.level.ServerPlayer(l.getServer(),l,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"wax-test")){
    @Override public void awardStat(net.minecraft.stats.Stat<?> stat,int count){}
   };
   GameType.SURVIVAL.updatePlayerAbilities(p.getAbilities());
   var s=l.getSharedSpawnPos().offset(32,6,32);var t=s.east(2);p.setPos(s.getX(),s.getY()+1,s.getZ());
   l.setBlockAndUpdate(s.below(),Blocks.DIRT.defaultBlockState());l.setBlockAndUpdate(t.below(),Blocks.SAND.defaultBlockState());
   var sn=Blocks.SNIFFER_EGG.defaultBlockState().setValue(SnifferEggBlock.HATCH,1);
   var tu=Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.HATCH,1).setValue(TurtleEggBlock.EGGS,3);
   l.setBlockAndUpdate(s,sn);l.setBlockAndUpdate(t,tu);
   var honey=new ItemStack(Items.HONEYCOMB,4);
   p.setItemInHand(InteractionHand.MAIN_HAND,honey);
   var hitS=new BlockHitResult(Vec3.atCenterOf(s),Direction.UP,s,false);
   var hitT=new BlockHitResult(Vec3.atCenterOf(t),Direction.UP,t,false);
   ok(UseBlockCallback.EVENT.invoker().interact(p,l,InteractionHand.MAIN_HAND,hitS).consumesAction()&&honey.getCount()==3,"sniffer interaction consumes one");
   ok(UseBlockCallback.EVENT.invoker().interact(p,l,InteractionHand.MAIN_HAND,hitT).consumesAction()&&honey.getCount()==2,"turtle interaction consumes one");
   var ws=l.getBlockState(s);var wt=l.getBlockState(t);
   ok(ws.is(WaxBlocks.SNIFFER)&&wt.is(WaxBlocks.TURTLE),"waxed world block identities");
   ok(ws.getValue(SnifferEggBlock.HATCH)==1&&wt.getValue(TurtleEggBlock.HATCH)==1&&wt.getValue(TurtleEggBlock.EGGS)==3,"world hatch and cluster preserved");
   ok(!UseBlockCallback.EVENT.invoker().interact(p,l,InteractionHand.MAIN_HAND,hitT).consumesAction()&&honey.getCount()==2,"duplicate waxing does not consume");
   ws.tick(l,s,l.getRandom());ok(l.getBlockState(s)==ws,"waxed sniffer scheduled tick cannot hatch");
   l.setDayTime(22000);
   for(int i=0;i<20;i++)wt.randomTick(l,t,l.getRandom());
   ok(l.getBlockState(t)==wt,"waxed turtle random ticks cannot hatch");
   for(int i=0;i<50;i++){wt.getBlock().stepOn(l,t,wt,p);wt.getBlock().fallOn(l,wt,t,p,0.0f);}
   ok(l.getBlockState(t)==wt,"waxed turtle survives repeated stepping/falling");
   p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));
   ok(UseBlockCallback.EVENT.invoker().interact(p,l,InteractionHand.MAIN_HAND,hitS).consumesAction()&&l.getBlockState(s)==sn,"axe restores vanilla sniffer stage");
   ok(UseBlockCallback.EVENT.invoker().interact(p,l,InteractionHand.MAIN_HAND,hitT).consumesAction()&&l.getBlockState(t)==tu,"axe restores vanilla turtle stage and count");
   for(var pair:java.util.List.of(java.util.Map.entry(Items.SNIFFER_EGG,WaxBlocks.SNIFFER_ITEM),java.util.Map.entry(Items.TURTLE_EGG,WaxBlocks.TURTLE_ITEM))){
    var input=new net.minecraft.world.inventory.TransientCraftingContainer(p.inventoryMenu,2,2,net.minecraft.core.NonNullList.of(ItemStack.EMPTY,new ItemStack(pair.getKey()),ItemStack.EMPTY,ItemStack.EMPTY,new ItemStack(Items.HONEYCOMB)));
    var recipe=l.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,l).orElseThrow();
    var output=recipe.assemble(input,l.registryAccess());
    ok(output.is(pair.getValue())&&output.getCount()==1,"shapeless recipe produces waxed egg: "+pair.getKey());
    var inputReverse=new net.minecraft.world.inventory.TransientCraftingContainer(p.inventoryMenu,2,2,net.minecraft.core.NonNullList.of(ItemStack.EMPTY,new ItemStack(Items.HONEYCOMB),ItemStack.EMPTY,ItemStack.EMPTY,new ItemStack(pair.getKey())));
    ok(recipe.matches(inputReverse,l),"recipe ingredient order independent: "+pair.getKey());
   }
   System.out.println("WORLD PROBE COMPLETE");
  } catch(Throwable e){e.printStackTrace();throw new RuntimeException(e);}
 }
}

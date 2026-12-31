package test;
import java.util.Arrays;
import salad.eggs.*;
import salad.eggs.EggOdds.Shade;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
public final class Start implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
 static int passed=0;
 static void ok(boolean result,String msg){if(!result)throw new AssertionError(msg);System.out.println("PASS "+(++passed)+" "+msg);}
 public void onPreLaunch(){
  try {
   SharedConstants.tryDetectVersion();Bootstrap.bootStrap();
   net.fabricmc.loader.impl.game.minecraft.Hooks.startServer(new java.io.File("."),null);
   for(Class<?> c:new Class<?>[]{net.minecraft.world.level.dimension.end.EndDragonFight.class,net.minecraft.server.level.ServerPlayerGameMode.class,net.minecraft.world.entity.item.FallingBlockEntity.class}){c.getDeclaredMethods();ok(true,"target loaded and required injections resolved: "+c.getName());}
   int[] buckets=new int[6];for(int i=0;i<400;i++)buckets[EggOdds.pick(i).ordinal()]++;
   ok(Arrays.equals(buckets,new int[]{200,100,50,25,16,9}),"exact variant weights 200/100/50/25/16/9");
   var counter=new Eggs.Counter();ok(counter.allocate().equals("2")&&counter.allocate().equals("3"),"first rematch 2 and next 3");
   ok(Eggs.Counter.load(counter.save(new CompoundTag())).allocate().equals("4"),"saved counter advances 3 to 4");
   for(Shade shade:Shade.values()){
    var b=EggRegistry.block(shade);var item=EggRegistry.item(shade);var stack=Eggs.create(shade,"123");
    ok(BuiltInRegistries.BLOCK.getKey(b).toString().equals("salad_eggs:"+shade.path()),"native block registered "+shade);
    ok(b.asItem()==item&&stack.is(item),"native block-item mapping "+shade);
    ok(stack.getRarity()==Rarity.EPIC,"purple item rarity "+shade);
    ok(item.isFireResistant()==(shade==Shade.NETHERITE),"netherite only fire resistant "+shade);
    ok(TrophyItem.generation(ItemStack.of(stack.save(new CompoundTag()))).equals("123"),"item NBT generation round trip "+shade);
    var state=b.defaultBlockState();var be=new TrophyStorage(BlockPos.ZERO,state);be.setGeneration("123");
    var next=new TrophyStorage(BlockPos.ZERO,state);next.load(be.saveWithoutMetadata());
    ok(next.generation().equals("123")&&next.item().is(item),"block entity NBT generation round trip "+shade);
    ok(Block.stateById(Block.getId(state))==state,"native block state id round trip "+shade);
   }
   ok(TrophyItem.generation(Eggs.create(Shade.BLACK,"bad")).equals("?"),"invalid generation guarded");
   ok(EggRegistry.item(Shade.BLACK)!=Items.DRAGON_EGG,"legacy black trophy is independent, vanilla egg untouched");
   System.out.println("REGISTRY PROBE COMPLETE");
   var access=net.minecraft.world.level.storage.LevelStorageSource.createDefault(java.nio.file.Path.of("worlds")).createAccess("dragon-test");
   var pack=net.minecraft.server.packs.repository.ServerPacksSource.createPackRepository(access);
   var fake=new net.minecraft.gametest.framework.TestFunction("dragon","dragon_mechanics","dragon_port_check:empty",200,0,true,h->h.succeed());
   net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server->{
    try{WorldCheck.run(server); WaxCheck.run(server.overworld()); System.exit(0);}catch(Throwable e){e.printStackTrace();System.exit(7);}
   });
   net.minecraft.server.MinecraftServer.spin(thread->net.minecraft.gametest.framework.GameTestServer.create(thread,access,pack,java.util.List.of(new net.minecraft.gametest.framework.GameTestBatch("dragon",java.util.List.of(fake),null,null)),new BlockPos(0,80,0)));
   Thread.sleep(90000);System.exit(9);
  }catch(Throwable e){e.printStackTrace();System.exit(7);}
 }
}

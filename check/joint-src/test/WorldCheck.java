package test;
import salad.eggs.*;
import salad.eggs.EggOdds.Shade;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
public class WorldCheck {
 static void ok(boolean v,String s){Start.ok(v,s);}
 static TrophyStorage record(ServerLevel l,BlockPos p){return (TrophyStorage)l.getBlockEntity(p);}
 static void place(ServerLevel l,BlockPos p,Shade s,String gen){
  l.setBlockAndUpdate(p,EggRegistry.block(s).defaultBlockState());
  record(l,p).setGeneration(gen);
 }
 static void run(MinecraftServer server){
  var l=server.overworld(); var b=l.getSharedSpawnPos().offset(48,8,48);var s=b.above(1);
  for(int dx=-16;dx<=16;dx++)for(int dz=-16;dz<=16;dz++)l.setBlockAndUpdate(b.offset(dx,0,dz),Blocks.STONE.defaultBlockState());
  var player=new ServerPlayer(server,l,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"dragon-test")){
   @Override public void awardStat(net.minecraft.stats.Stat<?> stat,int count){}
   // No network connection is used by this fake player, so suppress effect packets only.
   @Override protected void onEffectAdded(net.minecraft.world.effect.MobEffectInstance effect,net.minecraft.world.entity.Entity source){}
   @Override protected void onEffectUpdated(net.minecraft.world.effect.MobEffectInstance effect,boolean reapply,net.minecraft.world.entity.Entity source){}
  };
  GameType.SURVIVAL.updatePlayerAbilities(player.getAbilities());
  place(l,s,Shade.BLACK,"7");var blk=EggRegistry.block(Shade.BLACK);var in=l.getBlockState(s);
  ok(TrophyItem.generation(blk.getCloneItemStack(l,s,in)).equals("7"),"placed trophy clone keeps generation");
  var loot=blk.getDrops(in,new LootParams.Builder(l).withParameter(LootContextParams.BLOCK_ENTITY,record(l,s)));
  ok(loot.size()==1&&TrophyItem.generation(loot.get(0)).equals("7"),"normal block loot is one matching generation");
  blk.move(l,s);
  ok(l.isEmptyBlock(s),"regular egg teleports from source");
  int count=0;for(int dx=-16;dx<=16;dx++)for(int dz=-16;dz<=16;dz++)for(int dy=0;dy<=9;dy++){
   var p=b.offset(dx,dy,dz);if(l.getBlockEntity(p) instanceof TrophyStorage be&&be.generation().equals("7")) count++;
  }
  ok(count==1,"teleport retains exactly one generation #7");
  var f=b.offset(20,4,0);l.setBlockAndUpdate(f.below(3),Blocks.STONE.defaultBlockState());
  l.setBlockAndUpdate(f.below(2),Blocks.TORCH.defaultBlockState());
  place(l,f,Shade.CRIMSON,"8");
  EggRegistry.block(Shade.CRIMSON).tick(l.getBlockState(f),l,f,l.getRandom());
  var falling=l.getEntitiesOfClass(FallingBlockEntity.class,new AABB(f).inflate(3));
  ok(falling.size()==1&&falling.get(0).blockData.getString(TrophyStorage.KEY).equals("8"),"gravity carries exact generation data");
  var entity=falling.get(0);for(int i=0;i<80&&!entity.isRemoved();i++)entity.tick();
  var items=l.getEntitiesOfClass(ItemEntity.class,new AABB(f).inflate(6),e->e.getItem().is(EggRegistry.item(Shade.CRIMSON)));
  ok(items.size()==1&&TrophyItem.generation(items.get(0).getItem()).equals("8"),"falling trophy drops one item on torch with generation");
  for(Shade shade: new Shade[]{Shade.CRIMSON,Shade.GOLDEN}){
   var tmp=b.offset(0,2,0);place(l,tmp,shade,"9");
   var real=record(l,tmp);
   ok(real.generation().equals("9"),"world placement generation "+shade);
  }
  EggRegistry.block(Shade.CRIMSON).refresh(player);
  ok(player.isOnFire(),"ruby refresh ignites a survival player");
  var goldenPos=b.offset(0,2,0);
  player.setPos(goldenPos.getX()+.5,goldenPos.getY()+1,goldenPos.getZ()+.5);
  player.mainSupportingBlockPos=Optional.of(goldenPos);player.setOnGround(true);
  Trophy.standing(player);
  ok(player.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING),"standing on Golden refreshes Glowing");
  var netherite=new ItemEntity(l,b.getX(),b.getY()+2,b.getZ(),Eggs.create(Shade.NETHERITE,"10"));
  var ruby=new ItemEntity(l,b.getX(),b.getY()+2,b.getZ(),Eggs.create(Shade.CRIMSON,"10"));
  for(int i=0;i<8;i++){netherite.hurt(l.damageSources().lava(),4);ruby.hurt(l.damageSources().lava(),4);}
  ok(!netherite.isRemoved()&&ruby.isRemoved(),"natural netherite trophy item resists actual lava damage; ruby does not");
  int rare=0;for(String id:new String[]{"amethyst_egg","pearl_egg","crimson_egg","golden_egg","netherite_egg","all_eggs"}){
    var adv=server.getAdvancements().getAdvancement(new ResourceLocation("salad_eggs",id));
    ok(adv!=null,"actual world advancement loaded "+id);
    ok(adv.getCriteria().size()==(id.equals("all_eggs")?9:1),"advancement criterion count "+id);
    if(!id.equals("all_eggs"))rare++;
  }
  ok(rare==5,"five rare variant advancements");
  // Actual EndDragonFight#setDragonKilled callback in the End dimension with controlled fight UUIDs.
  var end=server.getLevel(Level.END);
  ok(end!=null,"real End dimension available");
  var origin=BlockPos.ZERO;var podium=new BlockPos(0,64,0);
  end.getChunk(0,0);
  var dragon=EntityType.ENDER_DRAGON.create(end);var data=new EndDragonFight.Data(false,false,false,false,Optional.of(dragon.getUUID()),Optional.of(podium),Optional.of(List.of()));
  var fight=new EndDragonFight(end,0L,data,origin);fight.removeAllGateways();fight.setDragonKilled(dragon);
  var first=find(end,podium,"1");
  ok(first!=null&&end.getBlockState(first).is(EggRegistry.block(Shade.BLACK)),"first dragon-killed hook awards one native black generation #1");
  var next=EntityType.ENDER_DRAGON.create(end);var secondData=new EndDragonFight.Data(false,false,true,false,Optional.of(next.getUUID()),Optional.of(podium),Optional.of(List.of()));
  var rematch=new EndDragonFight(end,0L,secondData,origin);rematch.removeAllGateways();rematch.setDragonKilled(next);
  var second=find(end,podium,"2");
  ok(second!=null&&find(end,podium,"1")!=null&&!second.equals(first),"actual rematch hook awards separate generation #2, preserves #1");
  rematch.setDragonKilled(next);
  ok(find(end,podium,"3")==null,"duplicate death callback does not generate another trophy");
  System.out.println("WORLD PROBE COMPLETE: "+Start.passed+" checks");
 }
 static BlockPos find(ServerLevel l,BlockPos p,String gen){
  BlockPos found=null;for(int dx=-8;dx<=8;dx++)for(int dz=-8;dz<=8;dz++)for(int y=0;y<24;y++){
   var q=p.offset(dx,y,dz);if(l.getBlockEntity(q) instanceof TrophyStorage be&&gen.equals(be.generation())){
    if(found!=null)throw new AssertionError("duplicate generation "+gen);found=q;
   }
  }return found;
 }
}
